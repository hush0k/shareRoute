package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.Transportation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TransportationRepository extends JpaRepository<Transportation, UUID> {

    List<Transportation> findByRouteIdOrderByCreatedAtAsc(UUID routeId);

    Optional<Transportation> findByIdAndRouteId(UUID id, UUID routeId);
}
