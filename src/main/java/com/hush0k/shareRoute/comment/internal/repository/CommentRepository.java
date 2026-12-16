package com.hush0k.shareRoute.comment.internal.repository;

import com.hush0k.shareRoute.comment.internal.domain.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface CommentRepository extends JpaRepository<Comment, UUID> {

    Page<Comment> findAllByPostIdAndParentIdIsNull(UUID postId, Pageable pageable);

    Page<Comment> findAllByParentId(UUID parentId, Pageable pageable);

    long countByPostId(UUID postId);

    @Query("select c.parentId as parentId, count(c) as replies from Comment c " +
            "where c.parentId in :parentIds group by c.parentId")
    List<RepliesCount> countRepliesByParentIds(@Param("parentIds") Collection<UUID> parentIds);

    interface RepliesCount {
        UUID getParentId();
        long getReplies();
    }
}
