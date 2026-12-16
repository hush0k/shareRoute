package com.hush0k.shareRoute.post.internal.repository;

import com.hush0k.shareRoute.post.internal.domain.PostLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public interface PostLikeRepository extends JpaRepository<PostLike, UUID> {

    boolean existsByPostIdAndUserId(UUID postId, UUID userId);

    long countByPostId(UUID postId);

    Page<PostLike> findAllByPostId(UUID postId, Pageable pageable);

    /** Race-safe: a concurrent duplicate like is silently ignored thanks to the unique constraint. */
    @Modifying
    @Query(value = """
            insert into post.post_like (id, post_id, user_id, created_at)
            values (gen_random_uuid(), :postId, :userId, now())
            on conflict (post_id, user_id) do nothing
            """, nativeQuery = true)
    void insertIfAbsent(@Param("postId") UUID postId, @Param("userId") UUID userId);

    @Modifying
    @Query("delete from PostLike l where l.postId = :postId and l.userId = :userId")
    void deleteByPostIdAndUserId(@Param("postId") UUID postId, @Param("userId") UUID userId);

    @Query("select l.postId as postId, count(l) as likes from PostLike l " +
            "where l.postId in :postIds group by l.postId")
    List<LikesCount> countByPostIds(@Param("postIds") Collection<UUID> postIds);

    @Query("select l.postId from PostLike l where l.userId = :userId and l.postId in :postIds")
    Set<UUID> findLikedPostIds(@Param("userId") UUID userId, @Param("postIds") Collection<UUID> postIds);

    interface LikesCount {
        UUID getPostId();
        long getLikes();
    }
}
