package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.JoinRequestCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.JoinRequestResponseDto;
import com.hush0k.shareRoute.companion.internal.dto.response.TripResponseDto;
import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
import com.hush0k.shareRoute.companion.internal.dto.request.TripCreateDto;
import com.hush0k.shareRoute.companion.internal.exception.*;
import com.hush0k.shareRoute.companion.internal.repository.CompanionRequestRepository;
import com.hush0k.shareRoute.companion.internal.repository.CompanionTripRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CompanionServicesTest {

    @Mock CompanionTripRepository tripRepository;
    @Mock CompanionRequestRepository requestRepository;
    @Mock UserLookupPort userLookupPort;
    @Mock com.hush0k.shareRoute.geography.GeographyLookupPort geographyLookupPort;
    @Mock com.hush0k.shareRoute.followers.FollowersLookupPort followersLookupPort;
    @Mock com.hush0k.shareRoute.route.RouteLookupPort routeLookupPort;
    @Mock jakarta.persistence.EntityManager entityManager;
    @Mock ApplicationEventPublisher eventPublisher;

    CompanionTripService tripService;
    CompanionRequestService requestService;

    final UUID ownerId = UUID.randomUUID();
    final UUID userId = UUID.randomUUID();
    final UUID tripId = UUID.randomUUID();
    CompanionTrip trip;

    @BeforeEach
    void setUp() {
        tripService = new CompanionTripService(tripRepository, requestRepository, userLookupPort, geographyLookupPort, followersLookupPort, routeLookupPort, entityManager);
        requestService = new CompanionRequestService(requestRepository, tripRepository, tripService, userLookupPort, eventPublisher, followersLookupPort);
        trip = CompanionTrip.builder().id(tripId).userId(ownerId).destination("Almaty")
                .startDate(LocalDate.now().plusDays(3)).endDate(LocalDate.now().plusDays(7)).peopleCount(3).status(TripStatus.OPEN).build();
        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(CompanionTrip.class))).thenAnswer(i -> i.getArgument(0));
        when(requestRepository.save(any(CompanionRequest.class))).thenAnswer(i -> {
            CompanionRequest r = i.getArgument(0);
            if (r.getId() == null) r.setId(UUID.randomUUID());
            return r;
        });
        when(tripRepository.findAllById(any())).thenReturn(List.of(trip));
    }

    @Test
    void requestIsSavedAndOwnerNotified() {
        JoinRequestResponseDto dto = requestService.create(tripId, new JoinRequestCreateDto("  @tg  ", null), userId);

        assertThat(dto.contact()).isEqualTo("@tg");
        assertThat(dto.seen()).isFalse();
        verify(eventPublisher).publishEvent(new JoinRequestCreatedEvent(dto.id(), ownerId));
    }

    @Test
    void cannotRequestOwnTrip() {
        assertThatThrownBy(() -> requestService.create(tripId, new JoinRequestCreateDto("x", null), ownerId))
                .isInstanceOf(OwnTripRequestException.class);
        verify(requestRepository, never()).save(any());
    }

    @Test
    void cannotRequestClosedTrip() {
        trip.setStatus(TripStatus.CLOSED);
        assertThatThrownBy(() -> requestService.create(tripId, new JoinRequestCreateDto("x", null), userId))
                .isInstanceOf(TripClosedException.class);
    }

    @Test
    void cannotRequestTwice() {
        when(requestRepository.existsByTripIdAndRequesterId(tripId, userId)).thenReturn(true);
        assertThatThrownBy(() -> requestService.create(tripId, new JoinRequestCreateDto("x", null), userId))
                .isInstanceOf(DuplicateJoinRequestException.class);
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void onlyOwnerCanReadRequestsOfTrip() {
        assertThatThrownBy(() -> requestService.getForTrip(tripId, org.springframework.data.domain.Pageable.unpaged(), userId))
                .isInstanceOf(TripAccessDeniedException.class);
    }

    @Test
    void ownerClosesTrip() {
        TripResponseDto dto = tripService.close(tripId, ownerId);
        assertThat(dto.status()).isEqualTo(TripStatus.CLOSED);
        assertThat(trip.getClosedAt()).isNotNull();
    }

    @Test
    void strangerCannotCloseTrip() {
        assertThatThrownBy(() -> tripService.close(tripId, userId)).isInstanceOf(TripAccessDeniedException.class);
        assertThat(trip.getStatus()).isEqualTo(TripStatus.OPEN);
    }

    @Test
    void newRequestIsPending() {
        JoinRequestResponseDto dto = requestService.create(tripId, new JoinRequestCreateDto("+7 700", null), userId);
        assertThat(dto.status()).isEqualTo(JoinRequestStatus.PENDING);
    }

    private CompanionRequest pendingRequest() {
        CompanionRequest r = CompanionRequest.builder().id(UUID.randomUUID()).tripId(tripId).tripOwnerId(ownerId)
                .requesterId(userId).contact("c").status(JoinRequestStatus.PENDING).build();
        when(requestRepository.findById(r.getId())).thenReturn(Optional.of(r));
        return r;
    }

    @Test
    void ownerAcceptsAndRequesterIsNotified() {
        CompanionRequest r = pendingRequest();
        JoinRequestResponseDto dto = requestService.accept(r.getId(), ownerId);
        assertThat(dto.status()).isEqualTo(JoinRequestStatus.ACCEPTED);
        assertThat(r.getDecidedAt()).isNotNull();
        verify(eventPublisher).publishEvent(any(com.hush0k.shareRoute.common.event.UserNotificationEvent.class));
    }

    @Test
    void ownerRejectsAndRequesterSeesRejected() {
        CompanionRequest r = pendingRequest();
        assertThat(requestService.reject(r.getId(), ownerId).status()).isEqualTo(JoinRequestStatus.REJECTED);
        assertThat(r.getStatus()).isEqualTo(JoinRequestStatus.REJECTED);
    }

    @Test
    void decisionIsIdempotentButCannotBeFlipped() {
        CompanionRequest r = pendingRequest();
        requestService.reject(r.getId(), ownerId);
        requestService.reject(r.getId(), ownerId);
        verify(eventPublisher, times(1)).publishEvent(any(com.hush0k.shareRoute.common.event.UserNotificationEvent.class));
        assertThatThrownBy(() -> requestService.accept(r.getId(), ownerId))
                .isInstanceOf(RequestAlreadyDecidedException.class);
    }

    @Test
    void onlyTripOwnerCanDecide() {
        CompanionRequest r = pendingRequest();
        assertThatThrownBy(() -> requestService.accept(r.getId(), userId)).isInstanceOf(TripAccessDeniedException.class);
        assertThat(r.getStatus()).isEqualTo(JoinRequestStatus.PENDING);
    }

    @Test
    void tripEndBeforeStartIsRejected() {
        TripCreateDto bad = new TripCreateDto(43.0, 76.0, "Almaty", "Astana", LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2), 2, TripTransportType.TRAIN, null, null, null, null, null, null, null, null);
        assertThatThrownBy(() -> tripService.create(bad, userId)).isInstanceOf(InvalidTripDatesException.class);
        verify(tripRepository, never()).save(any());
    }

    @Test
    void createStoresCountryBudgetAndTags() {
        UUID countryId = UUID.randomUUID();
        when(geographyLookupPort.resolveCountryId(countryId, null)).thenReturn(countryId);
        TripCreateDto dto = new TripCreateDto(43.0, 76.0, null, "Issyk-Kul", LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(6), 4, TripTransportType.PERSONAL_CAR, null, countryId, 45_000,
                java.util.Set.of(com.hush0k.shareRoute.companion.internal.enums.TripTag.HIKING,
                        com.hush0k.shareRoute.companion.internal.enums.TripTag.BUDGET),
                null, null, null, null);

        var result = tripService.create(dto, ownerId);

        assertThat(result.countryId()).isEqualTo(countryId);
        assertThat(result.budgetPerPerson()).isEqualTo(45_000);
        assertThat(result.tags()).containsExactly(com.hush0k.shareRoute.companion.internal.enums.TripTag.HIKING,
                com.hush0k.shareRoute.companion.internal.enums.TripTag.BUDGET);
    }

    @Test
    void responseHasAcceptedMembersAndMutualFriends() {
        UUID memberId = UUID.randomUUID();
        UserBriefDto member = UserBriefDto.builder().id(memberId).build();
        when(userLookupPort.findBriefByUserId(any())).thenAnswer(i -> ((List<UUID>) i.getArgument(0)).stream()
                .map(id -> UserBriefDto.builder().id(id).build()).toList());
        when(requestRepository.findAcceptedMembers(any())).thenReturn(List.<Object[]>of(new Object[]{tripId, memberId}));
        when(followersLookupPort.mutualFollowCounts(eq(userId), any())).thenReturn(java.util.Map.of(ownerId, 3L));

        var dto = tripService.get(tripId, userId);

        assertThat(dto.acceptedMembers()).extracting(UserBriefDto::id).containsExactly(memberId);
        assertThat(dto.mutualFriendsCount()).isEqualTo(3);
        assertThat(tripService.get(tripId, ownerId).mutualFriendsCount()).isZero();
    }

    @Test
    void createRequiresTransport() {
        TripCreateDto dto = new TripCreateDto(43.0, 76.0, null, "X", LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(3), 2, null, null, null, null, null, null, null, null, null);
        assertThatThrownBy(() -> tripService.create(dto, ownerId))
                .isInstanceOf(com.hush0k.shareRoute.companion.internal.exception.TripTransportRequiredException.class);
    }

    @Test
    void createKeepsAllTransportsAndPlanInOrder() {
        TripCreateDto dto = new TripCreateDto(43.0, 76.0, null, "X", LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(3), 2, null, null, null, null, null,
                new java.util.LinkedHashSet<>(List.of(TripTransportType.WALKING, TripTransportType.PERSONAL_CAR)),
                com.hush0k.shareRoute.companion.internal.enums.JoinPolicy.FOLLOWERS, null,
                List.of(new com.hush0k.shareRoute.companion.internal.dto.request.PlanStepDto(2, "Summit"),
                        new com.hush0k.shareRoute.companion.internal.dto.request.PlanStepDto(1, "Base camp")));

        var result = tripService.create(dto, ownerId);

        assertThat(result.transportType()).isEqualTo(TripTransportType.WALKING);
        assertThat(result.transportTypes()).containsExactlyInAnyOrder(TripTransportType.WALKING, TripTransportType.PERSONAL_CAR);
        assertThat(result.joinPolicy()).isEqualTo(com.hush0k.shareRoute.companion.internal.enums.JoinPolicy.FOLLOWERS);
        assertThat(result.plan()).extracting(com.hush0k.shareRoute.companion.internal.dto.request.PlanStepDto::title)
                .containsExactly("Base camp", "Summit");
        assertThat(result.plan()).extracting(com.hush0k.shareRoute.companion.internal.dto.request.PlanStepDto::order)
                .containsExactly(1, 2);
    }

    @Test
    void attachedRouteMustBeYours() {
        UUID routeId = UUID.randomUUID();
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.of(UUID.randomUUID()));
        TripCreateDto dto = new TripCreateDto(43.0, 76.0, null, "X", LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(3), 2, TripTransportType.TRAIN, null, null, null, null, null, null, routeId, null);
        assertThatThrownBy(() -> tripService.create(dto, ownerId))
                .isInstanceOf(com.hush0k.shareRoute.companion.internal.exception.TripRouteNotFoundException.class);
    }

    @Test
    void followersPolicyRejectsStrangersAndAcceptsFollowers() {
        trip.setJoinPolicy(com.hush0k.shareRoute.companion.internal.enums.JoinPolicy.FOLLOWERS);
        when(followersLookupPort.followedAmong(userId, List.of(ownerId))).thenReturn(java.util.Set.of());
        assertThatThrownBy(() -> requestService.create(tripId, new JoinRequestCreateDto("x", null), userId))
                .isInstanceOf(com.hush0k.shareRoute.companion.internal.exception.JoinNotAllowedException.class);

        when(followersLookupPort.followedAmong(userId, List.of(ownerId))).thenReturn(java.util.Set.of(ownerId));
        assertThat(requestService.create(tripId, new JoinRequestCreateDto("x", null), userId).status())
                .isEqualTo(JoinRequestStatus.PENDING);
    }

    @Test
    void friendsPolicyNeedsFollowBackFromAuthor() {
        trip.setJoinPolicy(com.hush0k.shareRoute.companion.internal.enums.JoinPolicy.FRIENDS);
        when(followersLookupPort.followedAmong(userId, List.of(ownerId))).thenReturn(java.util.Set.of(ownerId));
        when(followersLookupPort.followedAmong(ownerId, List.of(userId))).thenReturn(java.util.Set.of());
        assertThatThrownBy(() -> requestService.create(tripId, new JoinRequestCreateDto("x", null), userId))
                .isInstanceOf(com.hush0k.shareRoute.companion.internal.exception.JoinNotAllowedException.class);

        when(followersLookupPort.followedAmong(ownerId, List.of(userId))).thenReturn(java.util.Set.of(userId));
        requestService.create(tripId, new JoinRequestCreateDto("x", null), userId);
    }

    @Test
    void withdrawDeletesPendingButNotRejected() {
        CompanionRequest pending = pendingRequest();
        when(requestRepository.findByTripIdAndRequesterId(tripId, userId)).thenReturn(Optional.of(pending));
        requestService.withdraw(tripId, userId);
        verify(requestRepository).delete(pending);

        pending.setStatus(JoinRequestStatus.REJECTED);
        assertThatThrownBy(() -> requestService.withdraw(tripId, userId)).isInstanceOf(RequestAlreadyDecidedException.class);

        when(requestRepository.findByTripIdAndRequesterId(tripId, userId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> requestService.withdraw(tripId, userId)).isInstanceOf(JoinRequestNotFoundException.class);
    }

    @Test
    void onlyOwnerCanEditAndNotBelowAcceptedCount() {
        var rename = new com.hush0k.shareRoute.companion.internal.dto.request.TripUpdateDto(null, null, null, "Kolsai",
                null, null, null, null, null, null, null, null, null, null, null);
        assertThatThrownBy(() -> tripService.update(tripId, rename, userId)).isInstanceOf(TripAccessDeniedException.class);

        assertThat(tripService.update(tripId, rename, ownerId).destination()).isEqualTo("Kolsai");

        when(requestRepository.countByTripIdAndStatus(tripId, JoinRequestStatus.ACCEPTED)).thenReturn(2L);
        var shrink = new com.hush0k.shareRoute.companion.internal.dto.request.TripUpdateDto(null, null, null, null,
                null, null, 2, null, null, null, null, null, null, null, null);
        assertThatThrownBy(() -> tripService.update(tripId, shrink, ownerId))
                .isInstanceOf(com.hush0k.shareRoute.companion.internal.exception.InvalidPeopleCountException.class);
    }

    @Test
    void closedTripCannotBeEdited() {
        trip.setStatus(TripStatus.CLOSED);
        var rename = new com.hush0k.shareRoute.companion.internal.dto.request.TripUpdateDto(null, null, null, "Kolsai",
                null, null, null, null, null, null, null, null, null, null, null);
        assertThatThrownBy(() -> tripService.update(tripId, rename, ownerId)).isInstanceOf(TripClosedException.class);
    }

    @Test
    void unknownTrip() {
        assertThatThrownBy(() -> tripService.get(UUID.randomUUID(), userId)).isInstanceOf(TripNotFoundException.class);
    }
}
