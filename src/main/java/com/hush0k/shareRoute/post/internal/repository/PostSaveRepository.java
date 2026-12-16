package com.hush0k.shareRoute.post.internal.repository;

import com.hush0k.shareRoute.post.internal.domain.PostSave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

@Repository
public interface PostSaveRepository extends JpaRepository<PostSave, UUID> {

    boolean existsByPostIdAndUserId(UUID postId, UUID userId);

    /** Race-safe: a concurrent duplicate save is silently ignored thanks to the unique constraint. */
    @Modifying
    @Query(value = """
            insert into post.post_save (id, post_id, user_id, created_at)
            values (gen_random_uuid(), :postId, :userId, now())
            on conflict (post_id, user_id) do nothing
            """, nativeQuery = true)
    int insertIfAbsent(@Param("postId") UUID postId, @Param("userId") UUID userId);

    @Modifying
    @Query("delete from PostSave s where s.postId = :postId and s.userId = :userId")
    int deleteByPostIdAndUserId(@Param("postId") UUID postId, @Param("userId") UUID userId);

    @Query("select s.postId from PostSave s where s.userId = :userId and s.postId in :postIds")
    Set<UUID> findSavedPostIds(@Param("userId") UUID userId, @Param("postIds") Collection<UUID> postIds);
}
