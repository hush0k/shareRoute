package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.RouteMedia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RouteMediaRepository extends JpaRepository<RouteMedia, UUID> {

    List<RouteMedia> findByRouteIdOrderByPositionAsc(UUID routeId);

    Optional<RouteMedia> findByIdAndRouteId(UUID id, UUID routeId);

    @Query("select m from RouteMedia m where m.routeId in :routeIds and m.position = " +
            "(select min(m2.position) from RouteMedia m2 where m2.routeId = m.routeId)")
    List<RouteMedia> findCovers(@Param("routeIds") Collection<UUID> routeIds);

    @Query("select coalesce(max(m.position), -1) + 1 from RouteMedia m where m.routeId = :routeId")
    int nextPosition(@Param("routeId") UUID routeId);
}
