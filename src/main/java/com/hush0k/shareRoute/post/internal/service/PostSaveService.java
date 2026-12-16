package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.post.internal.dto.response.PostSaveStateDto;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import com.hush0k.shareRoute.post.internal.repository.PostSaveRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class PostSaveService {

    private final PostSaveRepository postSaveRepository;
    private final PostRepository postRepository;

    /** Idempotent: saving an already saved post changes nothing. */
    public PostSaveStateDto save(UUID postId, UUID userId) {
        requirePost(postId);
        postSaveRepository.insertIfAbsent(postId, userId);
        return new PostSaveStateDto(postId, true);
    }

    /** Idempotent: removing a missing save is not an error. */
    public PostSaveStateDto unsave(UUID postId, UUID userId) {
        requirePost(postId);
        postSaveRepository.deleteByPostIdAndUserId(postId, userId);
        return new PostSaveStateDto(postId, false);
    }

    @Transactional(readOnly = true)
    public boolean isSavedBy(UUID postId, UUID viewerId) {
        return viewerId != null && postSaveRepository.existsByPostIdAndUserId(postId, viewerId);
    }

    /** Which of {@code postIds} the viewer has saved; empty for anonymous viewers. */
    @Transactional(readOnly = true)
    public Set<UUID> savedAmong(Collection<UUID> postIds, UUID viewerId) {
        if (viewerId == null || postIds.isEmpty()) {
            return Set.of();
        }
        return postSaveRepository.findSavedPostIds(viewerId, postIds);
    }

    private void requirePost(UUID postId) {
        if (!postRepository.existsByIdAndStatus(postId, PublicationStatus.PUBLISHED)) {
            log.warn("Post with id {} not found", postId);
            throw new PostNotFoundException(postId);
        }
    }
}
