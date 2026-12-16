package com.hush0k.shareRoute.companion.internal.domain;

import com.hush0k.shareRoute.companion.internal.enums.TripStatus;
import com.hush0k.shareRoute.companion.internal.enums.TripTransportType;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** A published "looking for companions" trip: where it starts (picked on the map), where it goes, from which to which date, how many people and by what transport. */
@Entity
@Table(name = "trip", schema = "companion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CompanionTrip {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "origin_lat", nullable = false)
    private double originLat;

    @Column(name = "origin_lng", nullable = false)
    private double originLng;

    /** Optional human-readable label of the starting point (e.g. reverse-geocoded by the client). */
    @Column(name = "origin_name")
    private String originName;

    @Column(name = "destination", nullable = false)
    private String destination;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    /** Last day of the trip (inclusive). */
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    /** How many people the trip is for, the author included. */
    @Column(name = "people_count", nullable = false)
    private int peopleCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type")
    private TripTransportType transportType;

    @Column(name = "description")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TripStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
        if (status == null) status = TripStatus.OPEN;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }
}
