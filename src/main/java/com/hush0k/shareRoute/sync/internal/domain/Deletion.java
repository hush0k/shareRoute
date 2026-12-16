package com.hush0k.shareRoute.sync.internal.domain;

import com.hush0k.shareRoute.common.event.EntityDeletedEvent;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/** Tombstone of a deleted entity, kept so offline clients can remove it locally. */
@Entity
@Table(name = "deletion", schema = "sync")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Deletion {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_id")
    private UUID ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type")
    private EntityDeletedEvent.Type entityType;

    @Column(name = "entity_id")
    private UUID entityId;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @PrePersist
    public void prePersist() {
        deletedAt = Instant.now();
    }
}
