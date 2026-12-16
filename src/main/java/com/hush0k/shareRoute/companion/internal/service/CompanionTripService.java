package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.TripCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.TripResponseDto;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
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
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
        CompanionTrip trip = tripRepository.save(CompanionTrip.builder()
                .userId(userId)
                .originLat(dto.originLat())
                .originLng(dto.originLng())
                .originName(blankToNull(dto.originName()))
                .destination(dto.destination().trim())
                .startDate(dto.startDate())
                .durationDays(dto.durationDays())
                .description(blankToNull(dto.description()))
                .status(TripStatus.OPEN)
                .build());
        log.info("User {} published companion trip {}", userId, trip.getId());
        return toResponses(List.of(trip), userId).get(0);
    }

    /** Open trips that have not started yet, soonest first by default; optional destination filter. */
    @Transactional(readOnly = true)
    public PageResponse<TripResponseDto> search(String destination, Pageable pageable, UUID viewerId) {
        String pattern = "%" + (destination == null ? "" : destination.trim().toLowerCase()) + "%";
        Page<CompanionTrip> page = tripRepository.search(TripStatus.OPEN, LocalDate.now(), pattern, pageable);
        return toPageResponse(page, pageable, viewerId);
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
        Set<UUID> requested = viewerId == null ? Set.of() : new HashSet<>(requestRepository.findRequestedTripIds(
                viewerId, trips.stream().map(CompanionTrip::getId).toList()));

        return trips.stream().map(t -> new TripResponseDto(
                t.getId(), users.get(t.getUserId()),
                t.getOriginLat(), t.getOriginLng(), t.getOriginName(),
                t.getDestination(), t.getStartDate(), t.getDurationDays(),
                t.getStartDate().plusDays(t.getDurationDays() - 1L),
                t.getDescription(), t.getStatus(), requested.contains(t.getId()),
                t.getCreatedAt(), t.getClosedAt())).toList();
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
