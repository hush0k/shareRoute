package com.hush0k.shareRoute.post.internal.domain;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="post", schema = "post")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Post {

    @Id
    @EqualsAndHashCode.Include
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(name = "user_id")
    UUID userId;

    /** Maintained by CommentCountChangedEvent listeners; JPA never writes it. */
    @Column(name = "comments_count", insertable = false, updatable = false)
    long commentsCount;

    @Column(name = "client_id", updatable = false)
    UUID clientId;

    @Column(name = "city_id")
    UUID cityId;

    @Column(name = "country_id")
    UUID countryId;

    @Column(name = "content", nullable = true)
    String content;

    @ElementCollection
    @CollectionTable(
            name = "post_images",
            schema = "post",
            joinColumns = @JoinColumn(name = "post_id")
    )
    @OrderColumn(name = "position")
    @Builder.Default
    @Column(name = "img_url")
    List<String> imgUrls = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    PublicationStatus status = PublicationStatus.PUBLISHED;

    @Column(name = "shared_count")
    int sharedCount;

    @Builder.Default
    @Column(name = "exp")
    int exp = 20;

    @Column(name = "created_at")
    Instant createdAt;

    @Column(name = "updated_at")
    Instant updatedAt;


    @PrePersist
    public void prePersist(){
        createdAt = Instant.now();
        updatedAt = Instant.now();
    }

    @PreUpdate
    public void preUpdate(){
        updatedAt = Instant.now();
    }
}
