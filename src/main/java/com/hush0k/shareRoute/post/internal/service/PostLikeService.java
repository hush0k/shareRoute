package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.post.internal.domain.PostLike;
import com.hush0k.shareRoute.post.internal.dto.response.PostLikeStateDto;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.repository.PostLikeRepository;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import org.springframework.context.ApplicationEventPublisher;
import com.hush0k.shareRoute.post.internal.domain.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final UserLookupPort userLookupPort;
    private final ApplicationEventPublisher eventPublisher;

    /** Idempotent: liking an already liked post changes nothing. */
    public PostLikeStateDto like(UUID postId, UUID userId) {
        Post post = requirePost(postId);
        if (postLikeRepository.insertIfAbsent(postId, userId) > 0 && !post.getUserId().equals(userId)) {
            eventPublisher.publishEvent(ExpEvent.award(post.getUserId(), ExpReward.LIKE_RECEIVED));
            eventPublisher.publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(post.getUserId(), userId,
                    com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.POST_LIKE, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.POST, postId, null, null));
        }
        return new PostLikeStateDto(postId, true, postLikeRepository.countByPostId(postId));
    }

    /** Idempotent: removing a missing like is not an error. */
    public PostLikeStateDto unlike(UUID postId, UUID userId) {
        Post post = requirePost(postId);
        if (postLikeRepository.deleteByPostIdAndUserId(postId, userId) > 0 && !post.getUserId().equals(userId)) {
            eventPublisher.publishEvent(ExpEvent.revoke(post.getUserId(), ExpReward.LIKE_RECEIVED));
        }
        return new PostLikeStateDto(postId, false, postLikeRepository.countByPostId(postId));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserBriefDto> getLikers(UUID postId, Pageable pageable) {
        requirePost(postId);
        Page<PostLike> likes = postLikeRepository.findAllByPostId(postId, pageable);
        List<UUID> userIds = likes.getContent().stream().map(PostLike::getUserId).toList();
        if (userIds.isEmpty()) {
            return PageResponse.of(Page.empty(pageable));
        }
        Map<UUID, UserBriefDto> briefs = new HashMap<>();
        userLookupPort.findBriefByUserId(userIds).forEach(b -> briefs.put(b.id(), b));
        List<UserBriefDto> ordered = userIds.stream().map(briefs::get).filter(java.util.Objects::nonNull).toList();
        return PageResponse.of(new PageImpl<>(ordered, pageable, likes.getTotalElements()));
    }

    @Transactional(readOnly = true)
    public long countLikes(UUID postId) {
        return postLikeRepository.countByPostId(postId);
    }

    @Transactional(readOnly = true)
    public boolean isLikedBy(UUID postId, UUID viewerId) {
        return viewerId != null && postLikeRepository.existsByPostIdAndUserId(postId, viewerId);
    }

    /** Like counts for many posts in one query; posts without likes are present with 0. */
    @Transactional(readOnly = true)
    public Map<UUID, Long> countLikes(Collection<UUID> postIds) {
        Map<UUID, Long> counts = new HashMap<>();
        postIds.forEach(id -> counts.put(id, 0L));
        if (!postIds.isEmpty()) {
            postLikeRepository.countByPostIds(postIds).forEach(c -> counts.put(c.getPostId(), c.getLikes()));
        }
        return counts;
    }

    /** Which of {@code postIds} the viewer has liked; empty for anonymous viewers. */
    @Transactional(readOnly = true)
    public Set<UUID> likedAmong(Collection<UUID> postIds, UUID viewerId) {
        if (viewerId == null || postIds.isEmpty()) {
            return Set.of();
        }
        return postLikeRepository.findLikedPostIds(viewerId, postIds);
    }

    private Post requirePost(UUID postId) {
        return postRepository.findById(postId).filter(post -> post.getStatus() == PublicationStatus.PUBLISHED).orElseThrow(() -> {
            log.warn("Post with id {} not found", postId);
            return new PostNotFoundException(postId);
        });
    }
}
