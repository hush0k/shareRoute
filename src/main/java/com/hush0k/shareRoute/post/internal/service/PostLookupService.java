package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.media.ImageUrls;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.post.PostTile;
import com.hush0k.shareRoute.post.PostTilePage;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hush0k.shareRoute.post.internal.domain.Post;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostLookupService implements PostLookupPort {

    private final PostRepository postRepository;

    @Override
    public PostTilePage latestPostsWithPhotos(int page, int size) {
        Page<Post> posts = postRepository.findWithPhotos(PageRequest.of(page, size));
        return new PostTilePage(
                posts.getContent().stream()
                        .map(post -> new PostTile(post.getId(), post.getUserId(), post.getImgUrls().get(0),
                                ImageUrls.thumbOf(post.getImgUrls().get(0)), post.getImgUrls().size(), post.getCommentsCount()))
                        .toList(),
                posts.getTotalElements(), posts.getTotalPages());
    }

    @Override
    public List<UUID> findIdsChangedSince(UUID userId, Instant since) {
        return postRepository.findIdsChangedSince(userId, since);
    }

    @Override
    public Optional<UUID> findAuthorId(UUID postId) {
        return postRepository.findById(postId)
                .filter(post -> post.getStatus() == PublicationStatus.PUBLISHED)
                .map(Post::getUserId);
    }
}
