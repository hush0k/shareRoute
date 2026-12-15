package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.Apartment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApartmentRepository extends JpaRepository<Apartment, UUID> {

    List<Apartment> findByRouteIdOrderByCreatedAtAsc(UUID routeId);

    Optional<Apartment> findByIdAndRouteId(UUID id, UUID routeId);
}
