package com.hush0k.shareRoute.companion.internal.repository;

import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface CompanionRequestRepository extends JpaRepository<CompanionRequest, UUID> {

    boolean existsByTripIdAndRequesterId(UUID tripId, UUID requesterId);

    Page<CompanionRequest> findAllByTripId(UUID tripId, Pageable pageable);

    Page<CompanionRequest> findAllByTripOwnerId(UUID ownerId, Pageable pageable);

    @Query("select r from CompanionRequest r where r.tripOwnerId = :ownerId and r.seen = false order by r.createdAt")
    List<CompanionRequest> findUnseen(@Param("ownerId") UUID ownerId);

    @Query("select r.tripId from CompanionRequest r where r.requesterId = :requesterId and r.tripId in :tripIds")
    List<UUID> findRequestedTripIds(@Param("requesterId") UUID requesterId, @Param("tripIds") Collection<UUID> tripIds);
}
