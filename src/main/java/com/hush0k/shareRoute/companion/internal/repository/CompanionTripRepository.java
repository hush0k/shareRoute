package com.hush0k.shareRoute.companion.internal.repository;

import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.UUID;

@Repository
public interface CompanionTripRepository extends JpaRepository<CompanionTrip, UUID> {

    @Query("select t from CompanionTrip t where t.status = :status and t.startDate >= :from " +
            "and lower(t.destination) like :pattern")
    Page<CompanionTrip> search(@Param("status") TripStatus status, @Param("from") LocalDate from,
                               @Param("pattern") String pattern, Pageable pageable);

    Page<CompanionTrip> findAllByUserId(UUID userId, Pageable pageable);
}
