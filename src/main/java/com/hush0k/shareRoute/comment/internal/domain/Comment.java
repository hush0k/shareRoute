package com.hush0k.shareRoute.comment.internal.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "comment", schema = "comment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Comment {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "post_id")
    private UUID postId;

    /** Route this comment is on; exactly one of postId / routeId is set. */
    @Column(name = "route_id")
    private UUID routeId;

    @Column(name = "user_id")
    private UUID userId;

    /** Null for top-level comments; otherwise the id of the top-level comment this one replies to. */
    @Column(name = "parent_id")
    private UUID parentId;

    @Column(name = "client_id", updatable = false)
    private UUID clientId;

    @Column(name = "content")
    private String content;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }
}
