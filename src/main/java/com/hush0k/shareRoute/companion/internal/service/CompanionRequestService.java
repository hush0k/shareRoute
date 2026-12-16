package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.JoinRequestCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.JoinRequestResponseDto;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.exception.DuplicateJoinRequestException;
import com.hush0k.shareRoute.companion.internal.exception.OwnTripRequestException;
import com.hush0k.shareRoute.companion.internal.exception.TripAccessDeniedException;
import com.hush0k.shareRoute.companion.internal.exception.TripClosedException;
import com.hush0k.shareRoute.companion.internal.repository.CompanionRequestRepository;
import com.hush0k.shareRoute.companion.internal.repository.CompanionTripRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CompanionRequestService {

    private final CompanionRequestRepository requestRepository;
    private final CompanionTripRepository tripRepository;
    private final CompanionTripService tripService;
    private final UserLookupPort userLookupPort;
    private final ApplicationEventPublisher eventPublisher;

    /** Sends a request to join; the trip author is notified (see {@link CompanionNotificationService}). */
    public JoinRequestResponseDto create(UUID tripId, JoinRequestCreateDto dto, UUID userId) {
        CompanionTrip trip = tripService.findTrip(tripId);
        if (trip.getUserId().equals(userId)) {
            throw new OwnTripRequestException(tripId);
        }
        if (trip.getStatus() == TripStatus.CLOSED) {
            throw new TripClosedException(tripId);
        }
        if (requestRepository.existsByTripIdAndRequesterId(tripId, userId)) {
            throw new DuplicateJoinRequestException(tripId);
        }

        CompanionRequest request = requestRepository.save(CompanionRequest.builder()
                .tripId(tripId)
                .tripOwnerId(trip.getUserId())
                .requesterId(userId)
                .contact(dto.contact().trim())
                .message(dto.message() == null || dto.message().isBlank() ? null : dto.message().trim())
                .seen(false)
                .build());
        log.info("User {} asked to join companion trip {}", userId, tripId);
        eventPublisher.publishEvent(new JoinRequestCreatedEvent(request.getId(), trip.getUserId()));
        eventPublisher.publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(trip.getUserId(), userId,
                com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.JOIN_REQUEST, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.TRIP, tripId, request.getId(), null));
        return toResponses(List.of(request)).get(0);
    }

    /** Requests for one trip; only its author may read them (they contain contacts). */
    @Transactional(readOnly = true)
    public PageResponse<JoinRequestResponseDto> getForTrip(UUID tripId, Pageable pageable, UUID userId) {
        CompanionTrip trip = tripService.findTrip(tripId);
        if (!trip.getUserId().equals(userId)) {
            log.warn("User {} tried to read requests of trip {} of user {}", userId, tripId, trip.getUserId());
            throw new TripAccessDeniedException(tripId);
        }
        return toPageResponse(requestRepository.findAllByTripId(tripId, pageable), pageable);
    }

    /** Requests for all trips of the user. */
    @Transactional(readOnly = true)
    public PageResponse<JoinRequestResponseDto> getIncoming(Pageable pageable, UUID userId) {
        return toPageResponse(requestRepository.findAllByTripOwnerId(userId, pageable), pageable);
    }

    @Transactional(readOnly = true)
    public List<JoinRequestResponseDto> getUnseen(UUID userId) {
        return toResponses(requestRepository.findUnseen(userId));
    }

    /** Marks given requests (or all when {@code requestIds} is null/empty) as seen. */
    public void markSeen(UUID userId, List<UUID> requestIds) {
        List<CompanionRequest> unseen = requestRepository.findUnseen(userId);
        unseen.stream()
                .filter(r -> requestIds == null || requestIds.isEmpty() || requestIds.contains(r.getId()))
                .forEach(r -> r.setSeen(true));
        requestRepository.saveAll(unseen);
    }

    @Transactional(readOnly = true)
    public JoinRequestResponseDto getOne(UUID requestId) {
        return requestRepository.findById(requestId).map(r -> toResponses(List.of(r)).get(0)).orElse(null);
    }

    public void markSeen(UUID requestId) {
        requestRepository.findById(requestId).ifPresent(r -> {
            r.setSeen(true);
            requestRepository.save(r);
        });
    }

    private PageResponse<JoinRequestResponseDto> toPageResponse(Page<CompanionRequest> page, Pageable pageable) {
        return PageResponse.of(new PageImpl<>(toResponses(page.getContent()), pageable, page.getTotalElements()));
    }

    private List<JoinRequestResponseDto> toResponses(List<CompanionRequest> requests) {
        if (requests.isEmpty()) return List.of();
        List<UUID> userIds = requests.stream().map(CompanionRequest::getRequesterId).distinct().toList();
        Map<UUID, UserBriefDto> users = userLookupPort.findBriefByUserId(userIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        Map<UUID, String> destinations = tripRepository
                .findAllById(requests.stream().map(CompanionRequest::getTripId).distinct().toList()).stream()
                .collect(Collectors.toMap(CompanionTrip::getId, CompanionTrip::getDestination));

        return requests.stream().map(r -> new JoinRequestResponseDto(
                r.getId(), r.getTripId(), destinations.get(r.getTripId()), users.get(r.getRequesterId()),
                r.getContact(), r.getMessage(), r.isSeen(), r.getCreatedAt())).toList();
    }
}
