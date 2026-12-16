package com.hush0k.shareRoute.companion.internal.repository;

import com.hush0k.shareRoute.companion.internal.domain.CompanionRequest;
import com.hush0k.shareRoute.companion.internal.domain.CompanionTrip;
import com.hush0k.shareRoute.companion.internal.dto.request.TripFilter;
import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class CompanionTripSpecs {

    private CompanionTripSpecs() {
    }

    /** Open trips that have not started yet (or, with ownerId, all of that user's trips), narrowed by the filter. */
    public static Specification<CompanionTrip> openUpcoming(TripFilter f, LocalDate today) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (f.ownerId() != null) {
                p.add(cb.equal(root.get("userId"), f.ownerId()));
            } else {
                p.add(cb.equal(root.get("status"), TripStatus.OPEN));
                p.add(cb.greaterThanOrEqualTo(root.get("startDate"), today));
            }

            if (f.destination() != null && !f.destination().isBlank()) {
                String pattern = "%" + f.destination().trim().toLowerCase() + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.get("destination")), pattern),
                        cb.like(cb.lower(root.get("originName")), pattern)));
            }
            if (f.countryIds() != null && !f.countryIds().isEmpty()) {
                p.add(root.get("countryId").in(f.countryIds()));
            }
            if (f.dateFrom() != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("endDate"), f.dateFrom()));
            }
            if (f.dateTo() != null) {
                p.add(cb.lessThanOrEqualTo(root.get("startDate"), f.dateTo()));
            }
            if (f.budgetMin() != null) {
                p.add(cb.greaterThanOrEqualTo(root.<Integer>get("budgetPerPerson"), f.budgetMin()));
            }
            if (f.budgetMax() != null) {
                p.add(cb.lessThanOrEqualTo(root.<Integer>get("budgetPerPerson"), f.budgetMax()));
            }
            if (f.transportTypes() != null && !f.transportTypes().isEmpty()) {
                Subquery<java.util.UUID> byTransport = query.subquery(java.util.UUID.class);
                Root<CompanionTrip> t = byTransport.from(CompanionTrip.class);
                Join<CompanionTrip, ?> transport = t.join("transportTypes");
                byTransport.select(t.get("id")).where(cb.equal(t.get("id"), root.get("id")), transport.in(f.transportTypes()));
                p.add(cb.exists(byTransport));
            }
            if (f.minFreeSeats() != null && f.minFreeSeats() > 0) {
                // peopleCount includes the author: accepted + author + wanted free seats must still fit
                Subquery<Long> accepted = query.subquery(Long.class);
                Root<CompanionRequest> r = accepted.from(CompanionRequest.class);
                accepted.select(cb.count(r)).where(
                        cb.equal(r.get("tripId"), root.get("id")),
                        cb.equal(r.get("status"), JoinRequestStatus.ACCEPTED));
                p.add(cb.le(cb.sum(accepted, (long) f.minFreeSeats() + 1), root.<Integer>get("peopleCount")));
            }
            if (f.tags() != null && !f.tags().isEmpty()) {
                Subquery<java.util.UUID> tagged = query.subquery(java.util.UUID.class);
                Root<CompanionTrip> t = tagged.from(CompanionTrip.class);
                Join<CompanionTrip, ?> tag = t.join("tags");
                tagged.select(t.get("id")).where(cb.equal(t.get("id"), root.get("id")), tag.in(f.tags()));
                p.add(cb.exists(tagged));
            }
            return cb.and(p.toArray(Predicate[]::new));
        };
    }
}
