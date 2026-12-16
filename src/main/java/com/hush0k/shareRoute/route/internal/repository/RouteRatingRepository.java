package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.RouteRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RouteRatingRepository extends JpaRepository<RouteRating, UUID> {

    Optional<RouteRating> findByRouteIdAndUserId(UUID routeId, UUID userId);

    /** Race-safe insert-or-update of the caller's single rating for a route. */
    @Modifying
    @Query(value = """
            insert into route.route_rating (id, route_id, user_id, rating, created_at, updated_at)
            values (gen_random_uuid(), :routeId, :userId, :rating, now(), now())
            on conflict (route_id, user_id) do update set rating = excluded.rating, updated_at = now()
            """, nativeQuery = true)
    void upsert(@Param("routeId") UUID routeId, @Param("userId") UUID userId, @Param("rating") int rating);

    @Modifying
    @Query("delete from RouteRating r where r.routeId = :routeId and r.userId = :userId")
    void deleteByRouteIdAndUserId(@Param("routeId") UUID routeId, @Param("userId") UUID userId);

    @Query("select r.routeId as routeId, avg(r.rating) as average, count(r) as votes from RouteRating r " +
            "where r.routeId in :routeIds group by r.routeId")
    List<RatingStats> statsByRouteIds(@Param("routeIds") Collection<UUID> routeIds);

    @Query("select r from RouteRating r where r.userId = :userId and r.routeId in :routeIds")
    List<RouteRating> findByUserIdAndRouteIdIn(@Param("userId") UUID userId, @Param("routeIds") Collection<UUID> routeIds);

    interface RatingStats {
        UUID getRouteId();
        Double getAverage();
        long getVotes();
    }
}
