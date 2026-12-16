package com.hush0k.shareRoute.comment.internal.repository;

import com.hush0k.shareRoute.comment.internal.domain.CommentLike;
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
public interface CommentLikeRepository extends JpaRepository<CommentLike, UUID> {

    long countByCommentId(UUID commentId);

    Page<CommentLike> findAllByCommentId(UUID commentId, Pageable pageable);

    /** Race-safe: a concurrent duplicate like is silently ignored thanks to the unique constraint. */
    @Modifying
    @Query(value = """
            insert into comment.comment_like (id, comment_id, user_id, created_at)
            values (gen_random_uuid(), :commentId, :userId, now())
            on conflict (comment_id, user_id) do nothing
            """, nativeQuery = true)
    int insertIfAbsent(@Param("commentId") UUID commentId, @Param("userId") UUID userId);

    @Modifying
    @Query("delete from CommentLike l where l.commentId = :commentId and l.userId = :userId")
    int deleteByCommentIdAndUserId(@Param("commentId") UUID commentId, @Param("userId") UUID userId);

    @Query("select l.commentId as commentId, count(l) as likes from CommentLike l " +
            "where l.commentId in :commentIds group by l.commentId")
    List<LikesCount> countByCommentIds(@Param("commentIds") Collection<UUID> commentIds);

    @Query("select l.commentId from CommentLike l where l.userId = :userId and l.commentId in :commentIds")
    Set<UUID> findLikedCommentIds(@Param("userId") UUID userId, @Param("commentIds") Collection<UUID> commentIds);

    interface LikesCount {
        UUID getCommentId();
        long getLikes();
    }
}
