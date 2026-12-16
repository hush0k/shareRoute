package com.hush0k.shareRoute.companion.internal.repository;

import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface CompanionTripRepository extends JpaRepository<CompanionTrip, UUID>, JpaSpecificationExecutor<CompanionTrip> {

    /** Rows of {destination, count} of open upcoming trips, most popular first (case-insensitive grouping). */
    @Query("select min(t.destination), count(t) from CompanionTrip t where t.status = :status and t.startDate >= :from " +
            "group by lower(t.destination) order by count(t) desc, min(t.destination)")
    List<Object[]> popularDestinations(@Param("status") TripStatus status, @Param("from") LocalDate from, Pageable pageable);

    Page<CompanionTrip> findAllByUserId(UUID userId, Pageable pageable);

    /** Open, not yet started trips whose start point is within {@code radiusMeters} of the point, nearest first. */
    @Query(value = """
            select t.id as id, ST_Distance(t.origin, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography) as distanceMeters
            from companion.trip t
            where t.status = 'OPEN' and t.start_date >= :from
              and ST_DWithin(t.origin, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :radiusMeters)
              and lower(t.destination) like :pattern
            order by distanceMeters, t.start_date
            """,
            countQuery = """
            select count(*) from companion.trip t
            where t.status = 'OPEN' and t.start_date >= :from
              and ST_DWithin(t.origin, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :radiusMeters)
              and lower(t.destination) like :pattern
            """,
            nativeQuery = true)
    Page<NearbyTrip> findNearby(@Param("lat") double lat, @Param("lng") double lng,
                                @Param("radiusMeters") double radiusMeters, @Param("from") LocalDate from,
                                @Param("pattern") String pattern, Pageable pageable);

    interface NearbyTrip {
        UUID getId();
        double getDistanceMeters();
    }
}
