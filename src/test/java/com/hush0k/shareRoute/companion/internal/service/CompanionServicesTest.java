package com.hush0k.shareRoute.companion.internal.service;

import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.JoinRequestCreateDto;
import com.hush0k.shareRoute.companion.internal.dto.response.JoinRequestResponseDto;
import com.hush0k.shareRoute.companion.internal.dto.response.TripResponseDto;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.exception.*;
import com.hush0k.shareRoute.companion.internal.repository.CompanionRequestRepository;
import com.hush0k.shareRoute.companion.internal.repository.CompanionTripRepository;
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
    @Mock ApplicationEventPublisher eventPublisher;

    CompanionTripService tripService;
    CompanionRequestService requestService;

    final UUID ownerId = UUID.randomUUID();
    final UUID userId = UUID.randomUUID();
    final UUID tripId = UUID.randomUUID();
    CompanionTrip trip;

    @BeforeEach
    void setUp() {
        tripService = new CompanionTripService(tripRepository, requestRepository, userLookupPort);
        requestService = new CompanionRequestService(requestRepository, tripRepository, tripService, userLookupPort, eventPublisher);
        trip = CompanionTrip.builder().id(tripId).userId(ownerId).destination("Almaty")
                .startDate(LocalDate.now().plusDays(3)).durationDays(5).status(TripStatus.OPEN).build();
        when(tripRepository.findById(tripId)).thenReturn(Optional.of(trip));
        when(tripRepository.save(any(CompanionTrip.class))).thenAnswer(i -> i.getArgument(0));
        when(requestRepository.save(any(CompanionRequest.class))).thenAnswer(i -> {
            CompanionRequest r = i.getArgument(0);
            r.setId(UUID.randomUUID());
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
    void unknownTrip() {
        assertThatThrownBy(() -> tripService.get(UUID.randomUUID(), userId)).isInstanceOf(TripNotFoundException.class);
    }
}
