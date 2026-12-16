package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.JoinRequestCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.JoinRequestResponseDto;
import com.hush0k.shareRoute.companion.internal.dto.response.TripResponseDto;
import com.hush0k.shareRoute.companion.internal.enums.JoinPolicy;
import com.hush0k.shareRoute.companion.internal.exception.JoinNotAllowedException;
import com.hush0k.shareRoute.followers.FollowersLookupPort;
import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.exception.DuplicateJoinRequestException;
import com.hush0k.shareRoute.companion.internal.exception.JoinRequestNotFoundException;
import com.hush0k.shareRoute.companion.internal.exception.OwnTripRequestException;
import com.hush0k.shareRoute.companion.internal.exception.RequestAlreadyDecidedException;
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

import java.time.Instant;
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
    private final FollowersLookupPort followersLookupPort;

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
        checkJoinPolicy(trip, userId);

        CompanionRequest request = requestRepository.save(CompanionRequest.builder()
                .tripId(tripId)
                .tripOwnerId(trip.getUserId())
                .requesterId(userId)
                .contact(dto.contact().trim())
                .message(dto.message() == null || dto.message().isBlank() ? null : dto.message().trim())
                .seen(false)
                .status(JoinRequestStatus.PENDING)
                .build());
        log.info("User {} asked to join companion trip {}", userId, tripId);
        eventPublisher.publishEvent(new JoinRequestCreatedEvent(request.getId(), trip.getUserId()));
        eventPublisher.publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(trip.getUserId(), userId,
                com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.JOIN_REQUEST, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.TRIP, tripId, request.getId(), null));
        return toResponses(List.of(request)).get(0);
    }

    private void checkJoinPolicy(CompanionTrip trip, UUID userId) {
        UUID owner = trip.getUserId();
        boolean follows = trip.getJoinPolicy() == JoinPolicy.ALL
                || followersLookupPort.followedAmong(userId, List.of(owner)).contains(owner);
        boolean allowed = switch (trip.getJoinPolicy()) {
            case ALL -> true;
            case FOLLOWERS -> follows;
            case FRIENDS -> follows && followersLookupPort.followedAmong(owner, List.of(userId)).contains(userId);
        };
        if (!allowed) {
            log.warn("User {} is not allowed by join policy {} to join trip {}", userId, trip.getJoinPolicy(), trip.getId());
            throw new JoinNotAllowedException(trip.getId());
        }
    }

    /**
     * Takes back your own request (leaves the group if it was accepted). A rejected request stays, so that it
     * cannot be resent over and over.
     */
    public void withdraw(UUID tripId, UUID userId) {
        CompanionRequest request = requestRepository.findByTripIdAndRequesterId(tripId, userId)
                .orElseThrow(() -> new JoinRequestNotFoundException(tripId));
        if (request.getStatus() == JoinRequestStatus.REJECTED) {
            throw new RequestAlreadyDecidedException(request.getId());
        }
        requestRepository.delete(request);
        log.info("User {} withdrew the request to companion trip {}", userId, tripId);
    }

    /** The trip author accepts a request; the requester is notified. Idempotent; a rejected request cannot be accepted. */
    public JoinRequestResponseDto accept(UUID requestId, UUID userId) {
        return decide(requestId, userId, JoinRequestStatus.ACCEPTED);
    }

    /** The trip author rejects a request; the requester sees the status REJECTED and is notified. Idempotent. */
    public JoinRequestResponseDto reject(UUID requestId, UUID userId) {
        return decide(requestId, userId, JoinRequestStatus.REJECTED);
    }

    private JoinRequestResponseDto decide(UUID requestId, UUID userId, JoinRequestStatus decision) {
        CompanionRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new JoinRequestNotFoundException(requestId));
        if (!request.getTripOwnerId().equals(userId)) {
            log.warn("User {} tried to decide request {} of trip owner {}", userId, requestId, request.getTripOwnerId());
            throw new TripAccessDeniedException(request.getTripId());
        }
        if (request.getStatus() == decision) {
            return toResponses(List.of(request)).get(0);
        }
        if (request.getStatus() != JoinRequestStatus.PENDING) {
            throw new RequestAlreadyDecidedException(requestId);
        }
        request.setStatus(decision);
        request.setDecidedAt(Instant.now());
        request.setSeen(true);
        requestRepository.save(request);
        log.info("User {} set request {} of trip {} to {}", userId, requestId, request.getTripId(), decision);
        eventPublisher.publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(
                request.getRequesterId(), userId,
                decision == JoinRequestStatus.ACCEPTED
                        ? com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.JOIN_ACCEPTED
                        : com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.JOIN_REJECTED,
                com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.TRIP,
                request.getTripId(), requestId, null));
        return toResponses(List.of(request)).get(0);
    }

    /** Requests the user has sent, with their status (PENDING / ACCEPTED / REJECTED). */
    @Transactional(readOnly = true)
    public PageResponse<JoinRequestResponseDto> getSent(Pageable pageable, UUID userId) {
        Page<CompanionRequest> page = requestRepository.findAllByRequesterId(userId, pageable);
        return PageResponse.of(new PageImpl<>(toResponses(page.getContent(), userId), pageable, page.getTotalElements()));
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
        return toResponses(requests, null);
    }

    /** With a non-null {@code tripViewerId} each response also carries the whole trip, as seen by that user. */
    private List<JoinRequestResponseDto> toResponses(List<CompanionRequest> requests, UUID tripViewerId) {
        if (requests.isEmpty()) return List.of();
        List<UUID> userIds = requests.stream().map(CompanionRequest::getRequesterId).distinct().toList();
        Map<UUID, UserBriefDto> users = userLookupPort.findBriefByUserId(userIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        List<CompanionTrip> tripList = tripRepository
                .findAllById(requests.stream().map(CompanionRequest::getTripId).distinct().toList());
        Map<UUID, CompanionTrip> trips = tripList.stream()
                .collect(Collectors.toMap(CompanionTrip::getId, Function.identity()));
        Map<UUID, TripResponseDto> described = tripViewerId == null ? Map.of()
                : tripService.describe(tripList, tripViewerId).stream()
                .collect(Collectors.toMap(TripResponseDto::id, Function.identity()));

        return requests.stream().map(r -> new JoinRequestResponseDto(
                r.getId(), r.getTripId(), trips.get(r.getTripId()).getDestination(),
                trips.get(r.getTripId()).getStartDate(), trips.get(r.getTripId()).getEndDate(),
                described.get(r.getTripId()), users.get(r.getRequesterId()),
                r.getContact(), r.getMessage(), r.isSeen(), r.getStatus(), r.getCreatedAt(), r.getDecidedAt())).toList();
    }
}
