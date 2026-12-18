package com.hush0k.shareRoute.route.internal.domain;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.route.internal.enums.Difficulty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.locationtech.jts.geom.LineString;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;
import java.util.UUID;

@Entity
@Table(name = "route", schema = "route")
@Getter
@Setter
@NoArgsConstructor
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    /** Maintained by CommentCountChangedEvent listeners; JPA never writes it. */
    @Column(name = "comments_count", insertable = false, updatable = false)
    private long commentsCount;

    @Column(name = "client_id", updatable = false)
    private UUID clientId;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty")
    private Difficulty difficulty;

    @Column(name = "country_id")
    private UUID countryId;

    @Column(name = "city_id")
    private UUID cityId;

    @Column(name = "started_at")
    private LocalDate startedAt;

    @Column(name = "ended_at")
    private LocalDate endedAt;

    @Column(name = "travelers_count")
    private Integer travelersCount;

    @Column(name = "distance_kilometers")
    private BigDecimal distanceKilometers;

    @Column(name = "path", columnDefinition = "geometry(LineString,4326)")
    private LineString path;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private PublicationStatus status = PublicationStatus.PUBLISHED;

    @Column(name = "description")
    private String description;

    /** Year up to which the prices were adjusted for inflation (see RoutePriceIndexationService). */
    @Column(name = "prices_indexed_year", nullable = false)
    private Integer pricesIndexedYear;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
        if (pricesIndexedYear == null) {
            pricesIndexedYear = Year.now().getValue();
        }
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }
}
