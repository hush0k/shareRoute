package com.hush0k.shareRoute.companion.internal.dto.response;

import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.companion.internal.dto.request.PlanStepDto;
import com.hush0k.shareRoute.companion.internal.enums.JoinPolicy;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripTag;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TripResponseDto(

        UUID id,
        UserBriefDto user,
        double originLat,
        double originLng,
        String originName,
        String destination,
        LocalDate startDate,
        LocalDate endDate,
        /** Inclusive number of days between startDate and endDate. */
        int durationDays,
        /** How many people the trip is for, the author included. */
        int peopleCount,
        /** Accepted companions so far. */
        long acceptedCount,
        TripTransportType transportType,
        String description,
        TripStatus status,
        /** Whether the caller has already sent a request to join this trip. */
        boolean requestedByMe,
        /** Status of the caller's own request to this trip (PENDING / ACCEPTED / REJECTED); null if none. */
        JoinRequestStatus myRequestStatus,
        /** Distance from the searched point to the start, km; only set by the "nearby" search. */
        Double distanceKm,
        Instant createdAt,
        Instant closedAt,
        UUID countryId,
        /** Expected spending per person, in tenge; null if not set. */
        Integer budgetPerPerson,
        List<TripTag> tags,
        /** The first accepted companions (at most 5), for the avatar row. */
        List<UserBriefDto> acceptedMembers,
        /** People the caller follows who follow the trip's author; 0 for the author and anonymous callers. */
        long mutualFriendsCount,
        /** All transport types; transportType is the main one. */
        List<TripTransportType> transportTypes,
        JoinPolicy joinPolicy,
        UUID routeId,
        /** Draft route plan, order is 1-based. */
        List<PlanStepDto> plan

) {
    public TripResponseDto withDistanceKm(Double distanceKm) {
        return new TripResponseDto(id, user, originLat, originLng, originName, destination, startDate, endDate,
                durationDays, peopleCount, acceptedCount, transportType, description, status, requestedByMe,
                myRequestStatus, distanceKm, createdAt, closedAt, countryId, budgetPerPerson, tags, acceptedMembers,
                mutualFriendsCount, transportTypes, joinPolicy, routeId, plan);
    }
}
