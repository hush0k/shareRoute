package com.hush0k.shareRoute.post.internal.repository;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.post.internal.domain.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    @Modifying
    @Query(value = "update post.post set comments_count = greatest(0, comments_count + :delta) where id = :id",
            nativeQuery = true)
    int addToCommentsCount(@Param("id") UUID id, @Param("delta") int delta);

    Optional<Post> findByUserIdAndClientId(UUID userId, UUID clientId);

    @Query("select p.id from Post p where p.userId = :userId and p.updatedAt > :since")
    List<UUID> findIdsChangedSince(@Param("userId") UUID userId, @Param("since") Instant since);

    Page<Post> findByStatus(PublicationStatus status, Pageable pageable);

    Page<Post> findByUserIdAndStatus(UUID userId, PublicationStatus status, Pageable pageable);

    long countByStatus(PublicationStatus status);

    boolean existsByIdAndStatus(UUID id, PublicationStatus status);

    @Query(value = "select p from Post p where p.status = com.hush0k.shareRoute.common.enums.PublicationStatus.PUBLISHED and size(p.imgUrls) > 0 order by p.createdAt desc",
            countQuery = "select count(p) from Post p where p.status = com.hush0k.shareRoute.common.enums.PublicationStatus.PUBLISHED and size(p.imgUrls) > 0")
    Page<Post> findWithPhotos(Pageable pageable);
}
