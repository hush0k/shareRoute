package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.Other;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OtherRepository extends JpaRepository<Other, UUID> {

    List<Other> findByRouteIdOrderByCreatedAtAsc(UUID routeId);

    Optional<Other> findByIdAndRouteId(UUID id, UUID routeId);
}
