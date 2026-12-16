package com.hush0k.shareRoute.companion.internal.domain;

import com.hush0k.shareRoute.companion.internal.enums.JoinRequestStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/** A request to join a trip. Doubles as the notification for the trip author ({@code seen} = shown to them). */
@Entity
@Table(name = "join_request", schema = "companion")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class CompanionRequest {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "trip_id", nullable = false, updatable = false)
    private UUID tripId;

    /** Denormalized trip author: who gets notified and who may read this request. */
    @Column(name = "trip_owner_id", nullable = false, updatable = false)
    private UUID tripOwnerId;

    @Column(name = "requester_id", nullable = false, updatable = false)
    private UUID requesterId;

    /** How the trip author can reach the requester: phone, telegram, e-mail... free text. */
    @Column(name = "contact", nullable = false)
    private String contact;

    @Column(name = "message")
    private String message;

    @Column(name = "seen", nullable = false)
    private boolean seen;

    /** PENDING until the trip author accepts or rejects it. */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private JoinRequestStatus status = JoinRequestStatus.PENDING;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }
}
