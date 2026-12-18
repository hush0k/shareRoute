package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.route.internal.domain.Route;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.List;
import java.util.UUID;

@Repository
public interface RouteRepository extends JpaRepository<Route, UUID> {

    Page<Route> findByUserId(UUID userId, Pageable pageable);

    Page<Route> findByUserIdAndStatus(UUID userId, PublicationStatus status, Pageable pageable);

    Page<Route> findByStatus(PublicationStatus status, Pageable pageable);

    long countByStatus(PublicationStatus status);

    @Modifying
    @Query(value = "update route.route set comments_count = greatest(0, comments_count + :delta) where id = :id",
            nativeQuery = true)
    int addToCommentsCount(@Param("id") UUID id, @Param("delta") int delta);

    Optional<Route> findByUserIdAndClientId(UUID userId, UUID clientId);

    @Query("select r.id from Route r where r.userId = :userId and r.updatedAt > :since")
    List<UUID> findIdsChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);

    @Query(value = "select r from Route r where r.status = com.hush0k.shareRoute.common.enums.PublicationStatus.PUBLISHED and lower(r.name) like lower(concat('%', :q, '%')) " +
            "order by case when lower(r.name) like lower(concat(:q, '%')) then 0 else 1 end, r.createdAt desc",
            countQuery = "select count(r) from Route r where r.status = com.hush0k.shareRoute.common.enums.PublicationStatus.PUBLISHED and lower(r.name) like lower(concat('%', :q, '%'))")
    Page<Route> search(@Param("q") String query, Pageable pageable);

    Page<Route> findByStatusOrderByCreatedAtDesc(PublicationStatus status, Pageable pageable);

    @Query("select r.countryId, count(r) from Route r where r.status = com.hush0k.shareRoute.common.enums.PublicationStatus.PUBLISHED and r.countryId in :ids group by r.countryId")
    List<Object[]> countByCountryIds(@Param("ids") Collection<UUID> ids);

    @Query("select r.cityId, count(r) from Route r where r.status = com.hush0k.shareRoute.common.enums.PublicationStatus.PUBLISHED and r.cityId in :ids group by r.cityId")
    List<Object[]> countByCityIds(@Param("ids") Collection<UUID> ids);

    @Query("select r from Route r where r.pricesIndexedYear < :year and r.id > :afterId order by r.id")
    List<Route> findNotIndexedUpTo(@Param("year") int year, @Param("afterId") UUID afterId, Pageable pageable);

    @Query("select count(r) from Route r where r.pricesIndexedYear < :year")
    long countNotIndexedUpTo(@Param("year") int year);

    /** One row: sums of apartments, food, transportation, tickets (total_price) and other prices of the route. */
    @Query(value = """
            select
              (select coalesce(sum(price), 0) from route.apartment where route_id = :routeId),
              (select coalesce(sum(price), 0) from route.food where route_id = :routeId),
              (select coalesce(sum(price), 0) from route.transportation where route_id = :routeId),
              (select coalesce(sum(coalesce(total_price, price)), 0) from route.ticket where route_id = :routeId),
              (select coalesce(sum(price), 0) from route.other where route_id = :routeId)
            """, nativeQuery = true)
    List<Object[]> sumPricesByKind(@Param("routeId") UUID routeId);
}
