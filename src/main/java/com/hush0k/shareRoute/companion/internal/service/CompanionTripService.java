package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.TripCreateDto;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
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

    public TripResponseDto create(TripCreateDto dto, UUID userId) {
        if (dto.endDate().isBefore(dto.startDate())) {
            throw new InvalidTripDatesException();
        }
        CompanionTrip trip = tripRepository.save(CompanionTrip.builder()
                .userId(userId)
                .originLat(dto.originLat())
                .originLng(dto.originLng())
                .originName(blankToNull(dto.originName()))
                .destination(dto.destination().trim())
                .startDate(dto.startDate())
                .endDate(dto.endDate())
                .peopleCount(dto.peopleCount())
                .transportType(dto.transportType())
                .description(blankToNull(dto.description()))
                .status(TripStatus.OPEN)
                .build());
        log.info("User {} published companion trip {}", userId, trip.getId());
        return toResponses(List.of(trip), userId).get(0);
    }

    /** Open trips that have not started yet, soonest first by default; optional destination filter. */
    @Transactional(readOnly = true)
    public PageResponse<TripResponseDto> search(String destination, Pageable pageable, UUID viewerId) {
        Page<CompanionTrip> page = tripRepository.search(TripStatus.OPEN, LocalDate.now(), likePattern(destination), pageable);
        return toPageResponse(page, pageable, viewerId);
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
                t.getCreatedAt(), t.getClosedAt())).toList();
    }

    private static String likePattern(String destination) {
        return "%" + (destination == null ? "" : destination.trim().toLowerCase()) + "%";
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
