package com.hush0k.shareRoute.post.internal.repository;

import com.hush0k.shareRoute.post.internal.domain.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID> {

    @Query(value = "select p from Post p where size(p.imgUrls) > 0 order by p.createdAt desc",
            countQuery = "select count(p) from Post p where size(p.imgUrls) > 0")
    Page<Post> findWithPhotos(Pageable pageable);
}
