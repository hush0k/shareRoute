package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.TripCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.request.PlanStepDto;
import com.hush0k.shareRoute.companion.internal.dto.request.TripFilter;
import com.hush0k.shareRoute.companion.internal.dto.request.TripUpdateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.CountryFacetDto;
import com.hush0k.shareRoute.companion.internal.dto.response.PopularDestinationDto;
import com.hush0k.shareRoute.companion.internal.domain.TripPlanStep;
import com.hush0k.shareRoute.companion.internal.enums.JoinPolicy;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
import com.hush0k.shareRoute.companion.internal.exception.InvalidPeopleCountException;
import com.hush0k.shareRoute.companion.internal.exception.TripClosedException;
import com.hush0k.shareRoute.companion.internal.exception.TripRouteNotFoundException;
import com.hush0k.shareRoute.companion.internal.exception.TripTransportRequiredException;
import com.hush0k.shareRoute.route.RouteLookupPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import com.hush0k.shareRoute.companion.internal.repository.CompanionTripSpecs;
import com.hush0k.shareRoute.followers.FollowersLookupPort;
import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.companion.internal.dto.response.TripResponseDto;
import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.exception.InvalidTripDatesException;
import com.hush0k.shareRoute.companion.internal.exception.TripAccessDeniedException;
import com.hush0k.shareRoute.companion.internal.exception.TripNotFoundException;
import com.hush0k.shareRoute.companion.internal.repository.CompanionRequestRepository;
import com.hush0k.shareRoute.companion.internal.repository.CompanionTripRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CompanionTripService {

    private final CompanionTripRepository tripRepository;
    private final CompanionRequestRepository requestRepository;
    private final UserLookupPort userLookupPort;
    private final GeographyLookupPort geographyLookupPort;
    private final FollowersLookupPort followersLookupPort;
    private final RouteLookupPort routeLookupPort;
    private final EntityManager entityManager;

    private static final int MAX_ACCEPTED_MEMBERS = 5;
    private static final Set<String> SORTABLE = Set.of("createdAt", "startDate", "budgetPerPerson");

    public TripResponseDto create(TripCreateDto dto, UUID userId) {
        if (dto.endDate().isBefore(dto.startDate())) {
            throw new InvalidTripDatesException();
        }
        Set<TripTransportType> transports = mergeTransports(dto.transportType(), dto.transportTypes());
        CompanionTrip trip = tripRepository.save(CompanionTrip.builder()
                .userId(userId)
                .originLat(dto.originLat())
                .originLng(dto.originLng())
                .originName(blankToNull(dto.originName()))
                .destination(dto.destination().trim())
                .startDate(dto.startDate())
                .endDate(dto.endDate())
                .peopleCount(dto.peopleCount())
                .transportType(transports.iterator().next())
                .transportTypes(transports)
                .description(blankToNull(dto.description()))
                .countryId(geographyLookupPort.resolveCountryId(dto.countryId(), null))
                .budgetPerPerson(dto.budgetPerPerson())
                .tags(dto.tags() == null ? new HashSet<>() : new HashSet<>(dto.tags()))
                .joinPolicy(dto.joinPolicy() == null ? JoinPolicy.ALL : dto.joinPolicy())
                .routeId(resolveRoute(dto.routeId(), userId))
                .plan(toSteps(dto.plan()))
                .status(TripStatus.OPEN)
                .build());
        log.info("User {} published companion trip {}", userId, trip.getId());
        return toResponses(List.of(trip), userId).get(0);
    }

    /** Edits your open trip; fields that are null are left as they are. */
    public TripResponseDto update(UUID tripId, TripUpdateDto dto, UUID userId) {
        CompanionTrip trip = findTrip(tripId);
        if (!trip.getUserId().equals(userId)) {
            log.warn("User {} tried to edit trip {} of user {}", userId, tripId, trip.getUserId());
            throw new TripAccessDeniedException(tripId);
        }
        if (trip.getStatus() == TripStatus.CLOSED) {
            throw new TripClosedException(tripId);
        }
        LocalDate start = dto.startDate() != null ? dto.startDate() : trip.getStartDate();
        LocalDate end = dto.endDate() != null ? dto.endDate() : trip.getEndDate();
        if (end.isBefore(start)) {
            throw new InvalidTripDatesException();
        }
        if (dto.peopleCount() != null) {
            int minimum = (int) requestRepository.countByTripIdAndStatus(tripId, JoinRequestStatus.ACCEPTED) + 1;
            if (dto.peopleCount() < minimum) {
                throw new InvalidPeopleCountException(minimum);
            }
            trip.setPeopleCount(dto.peopleCount());
        }
        trip.setStartDate(start);
        trip.setEndDate(end);
        if (dto.originLat() != null) trip.setOriginLat(dto.originLat());
        if (dto.originLng() != null) trip.setOriginLng(dto.originLng());
        if (dto.originName() != null) trip.setOriginName(blankToNull(dto.originName()));
        if (dto.destination() != null) trip.setDestination(dto.destination().trim());
        if (dto.description() != null) trip.setDescription(blankToNull(dto.description()));
        if (dto.countryId() != null) trip.setCountryId(geographyLookupPort.resolveCountryId(dto.countryId(), null));
        if (dto.budgetPerPerson() != null) trip.setBudgetPerPerson(dto.budgetPerPerson());
        if (dto.joinPolicy() != null) trip.setJoinPolicy(dto.joinPolicy());
        if (dto.routeId() != null) trip.setRouteId(resolveRoute(dto.routeId(), userId));
        if (dto.transportTypes() != null) {
            Set<TripTransportType> transports = mergeTransports(null, dto.transportTypes());
            trip.setTransportType(transports.iterator().next());
            trip.getTransportTypes().clear();
            trip.getTransportTypes().addAll(transports);
        }
        if (dto.tags() != null) {
            trip.getTags().clear();
            trip.getTags().addAll(dto.tags());
        }
        if (dto.plan() != null) {
            trip.getPlan().clear();
            trip.getPlan().addAll(toSteps(dto.plan()));
        }
        tripRepository.save(trip);
        log.info("User {} edited companion trip {}", userId, tripId);
        return toResponses(List.of(trip), userId).get(0);
    }

    private static Set<TripTransportType> mergeTransports(TripTransportType main, Set<TripTransportType> all) {
        Set<TripTransportType> result = new LinkedHashSet<>();
        if (main != null) result.add(main);
        if (all != null) result.addAll(all);
        if (result.isEmpty()) throw new TripTransportRequiredException();
        return result;
    }

    private UUID resolveRoute(UUID routeId, UUID userId) {
        if (routeId == null) return null;
        if (!routeLookupPort.findAuthorId(routeId).filter(userId::equals).isPresent()) {
            throw new TripRouteNotFoundException(routeId);
        }
        return routeId;
    }

    private static List<TripPlanStep> toSteps(List<PlanStepDto> plan) {
        if (plan == null) return new ArrayList<>();
        List<PlanStepDto> sorted = new ArrayList<>(plan);
        sorted.sort(Comparator.comparing(PlanStepDto::order, Comparator.nullsLast(Comparator.naturalOrder())));
        return sorted.stream().map(p -> new TripPlanStep(p.title().trim())).collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Open trips that have not started yet, narrowed by the filter. Sortable by createdAt, startDate and
     * budgetPerPerson (anything else is ignored); soonest first if no valid sort is given.
     */
    @Transactional(readOnly = true)
    public PageResponse<TripResponseDto> search(TripFilter filter, Pageable pageable, UUID viewerId) {
        Pageable paging = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), safeSort(pageable.getSort()));
        Page<CompanionTrip> page = tripRepository.findAll(CompanionTripSpecs.openUpcoming(filter, LocalDate.now()), paging);
        return toPageResponse(page, paging, viewerId);
    }

    private static Sort safeSort(Sort requested) {
        List<Sort.Order> orders = requested.stream().filter(o -> SORTABLE.contains(o.getProperty())).toList();
        return orders.isEmpty() ? Sort.by(Sort.Direction.ASC, "startDate") : Sort.by(orders);
    }

    /** Open upcoming trips starting within {@code radiusKm} of the point, nearest first. */
    @Transactional(readOnly = true)
    public PageResponse<TripResponseDto> searchNearby(double lat, double lng, double radiusKm, String destination,
                                                      Pageable pageable, UUID viewerId) {
        Pageable paging = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
        Page<CompanionTripRepository.NearbyTrip> page = tripRepository.findNearby(
                lat, lng, radiusKm * 1000, LocalDate.now(), likePattern(destination), paging);
        if (page.isEmpty()) {
            return PageResponse.of(new PageImpl<>(List.of(), paging, page.getTotalElements()));
        }
        Map<UUID, CompanionTrip> trips = tripRepository
                .findAllById(page.getContent().stream().map(CompanionTripRepository.NearbyTrip::getId).toList()).stream()
                .collect(Collectors.toMap(CompanionTrip::getId, Function.identity()));
        List<CompanionTrip> ordered = page.getContent().stream().map(n -> trips.get(n.getId())).toList();
        Map<UUID, Double> distances = page.getContent().stream().collect(Collectors.toMap(
                CompanionTripRepository.NearbyTrip::getId, n -> Math.round(n.getDistanceMeters() / 100.0) / 10.0));
        List<TripResponseDto> content = toResponses(ordered, viewerId).stream()
                .map(d -> d.withDistanceKm(distances.get(d.id()))).toList();
        return PageResponse.of(new PageImpl<>(content, paging, page.getTotalElements()));
    }

    /**
     * Number of listed trips per country, for the "Direction" checkboxes. Every other filter applies, but the
     * country filter itself does not, so the list of countries does not collapse once one is ticked.
     */
    @Transactional(readOnly = true)
    public List<CountryFacetDto> countryFacets(TripFilter filter) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<CompanionTrip> root = query.from(CompanionTrip.class);
        Predicate narrowed = CompanionTripSpecs.openUpcoming(filter.withoutCountries(), LocalDate.now())
                .toPredicate(root, query, cb);
        query.multiselect(root.get("countryId"), cb.count(root))
                .where(narrowed, cb.isNotNull(root.get("countryId")))
                .groupBy(root.get("countryId"))
                .orderBy(cb.desc(cb.count(root)));
        return entityManager.createQuery(query).getResultList().stream()
                .map(t -> new CountryFacetDto(t.get(0, UUID.class), t.get(1, Long.class))).toList();
    }

    /** Most popular destinations among open upcoming trips. */
    @Transactional(readOnly = true)
    public List<PopularDestinationDto> popularDestinations(int limit) {
        return tripRepository.popularDestinations(TripStatus.OPEN, LocalDate.now(), PageRequest.of(0, limit)).stream()
                .map(row -> new PopularDestinationDto((String) row[0], (Long) row[1])).toList();
    }

    /** Public so that other services (e.g. the caller's sent requests) can show the whole trip. */
    @Transactional(readOnly = true)
    public List<TripResponseDto> describe(List<CompanionTrip> trips, UUID viewerId) {
        return toResponses(trips, viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<TripResponseDto> getMine(Pageable pageable, UUID userId) {
        return toPageResponse(tripRepository.findAllByUserId(userId, pageable), pageable, userId);
    }

    @Transactional(readOnly = true)
    public TripResponseDto get(UUID tripId, UUID viewerId) {
        return toResponses(List.of(findTrip(tripId)), viewerId).get(0);
    }

    /** Closing an already closed trip is a no-op. */
    public TripResponseDto close(UUID tripId, UUID userId) {
        CompanionTrip trip = findTrip(tripId);
        if (!trip.getUserId().equals(userId)) {
            log.warn("User {} tried to close trip {} of user {}", userId, tripId, trip.getUserId());
            throw new TripAccessDeniedException(tripId);
        }
        if (trip.getStatus() != TripStatus.CLOSED) {
            trip.setStatus(TripStatus.CLOSED);
            trip.setClosedAt(Instant.now());
            tripRepository.save(trip);
            log.info("User {} closed companion trip {}", userId, tripId);
        }
        return toResponses(List.of(trip), userId).get(0);
    }

    public CompanionTrip findTrip(UUID tripId) {
        return tripRepository.findById(tripId).orElseThrow(() -> {
            log.warn("Companion trip {} not found", tripId);
            return new TripNotFoundException(tripId);
        });
    }

    private PageResponse<TripResponseDto> toPageResponse(Page<CompanionTrip> page, Pageable pageable, UUID viewerId) {
        return PageResponse.of(new PageImpl<>(toResponses(page.getContent(), viewerId), pageable, page.getTotalElements()));
    }

    private List<TripResponseDto> toResponses(List<CompanionTrip> trips, UUID viewerId) {
        if (trips.isEmpty()) return List.of();
        List<UUID> userIds = trips.stream().map(CompanionTrip::getUserId).distinct().toList();
        Map<UUID, UserBriefDto> users = userLookupPort.findBriefByUserId(userIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        List<UUID> tripIds = trips.stream().map(CompanionTrip::getId).toList();
        Map<UUID, List<UUID>> acceptedIds = new HashMap<>();
        requestRepository.findAcceptedMembers(tripIds).forEach(row ->
                acceptedIds.computeIfAbsent((UUID) row[0], k -> new ArrayList<>()).add((UUID) row[1]));
        acceptedIds.replaceAll((k, v) -> v.size() > MAX_ACCEPTED_MEMBERS ? v.subList(0, MAX_ACCEPTED_MEMBERS) : v);
        Map<UUID, UserBriefDto> members = users;
        List<UUID> missing = acceptedIds.values().stream().flatMap(List::stream)
                .filter(id -> !users.containsKey(id)).distinct().toList();
        if (!missing.isEmpty()) {
            members = new HashMap<>(users);
            for (UserBriefDto u : userLookupPort.findBriefByUserId(missing)) members.put(u.id(), u);
        }
        Map<UUID, Long> mutual = viewerId == null ? Map.of()
                : followersLookupPort.mutualFollowCounts(viewerId, userIds);
        Map<UUID, UserBriefDto> memberUsers = members;
        Map<UUID, JoinRequestStatus> myStatuses = new HashMap<>();
        if (viewerId != null) {
            requestRepository.findMyRequestStatuses(viewerId, tripIds)
                    .forEach(row -> myStatuses.put((UUID) row[0], (JoinRequestStatus) row[1]));
        }
        Map<UUID, Long> accepted = new HashMap<>();
        requestRepository.countByStatusPerTrip(JoinRequestStatus.ACCEPTED, tripIds)
                .forEach(row -> accepted.put((UUID) row[0], (Long) row[1]));

        return trips.stream().map(t -> new TripResponseDto(
                t.getId(), users.get(t.getUserId()),
                t.getOriginLat(), t.getOriginLng(), t.getOriginName(),
                t.getDestination(), t.getStartDate(), t.getEndDate(),
                (int) ChronoUnit.DAYS.between(t.getStartDate(), t.getEndDate()) + 1,
                t.getPeopleCount(), accepted.getOrDefault(t.getId(), 0L), t.getTransportType(),
                t.getDescription(), t.getStatus(), myStatuses.containsKey(t.getId()), myStatuses.get(t.getId()), null,
                t.getCreatedAt(), t.getClosedAt(),
                t.getCountryId(), t.getBudgetPerPerson(),
                t.getTags().stream().sorted().toList(),
                acceptedIds.getOrDefault(t.getId(), List.of()).stream().map(memberUsers::get)
                        .filter(Objects::nonNull).toList(),
                t.getUserId().equals(viewerId) ? 0L : mutual.getOrDefault(t.getUserId(), 0L),
                t.getTransportTypes().stream().sorted().toList(), t.getJoinPolicy(), t.getRouteId(),
                java.util.stream.IntStream.range(0, t.getPlan().size())
                        .mapToObj(i -> new PlanStepDto(i + 1, t.getPlan().get(i).getTitle())).toList())).toList();
    }

    private static String likePattern(String destination) {
        return "%" + (destination == null ? "" : destination.trim().toLowerCase()) + "%";
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
