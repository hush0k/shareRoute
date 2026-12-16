package com.hush0k.shareRoute.comment.internal.service;

import com.hush0k.shareRoute.comment.internal.domain.Comment;
import com.hush0k.shareRoute.comment.internal.domain.CommentLike;
import com.hush0k.shareRoute.comment.internal.dto.response.CommentLikeStateDto;
import com.hush0k.shareRoute.comment.internal.exception.CommentNotFoundException;
import com.hush0k.shareRoute.comment.internal.repository.CommentLikeRepository;
import com.hush0k.shareRoute.comment.internal.repository.CommentRepository;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CommentLikeService {

    private final CommentLikeRepository likeRepository;
    private final CommentRepository commentRepository;
    private final UserLookupPort userLookupPort;
    private final ApplicationEventPublisher eventPublisher;

    /** Idempotent: liking an already liked comment changes nothing. */
    public CommentLikeStateDto like(UUID commentId, UUID userId) {
        Comment comment = requireComment(commentId);
        if (likeRepository.insertIfAbsent(commentId, userId) > 0 && !comment.getUserId().equals(userId)) {
            eventPublisher.publishEvent(ExpEvent.award(comment.getUserId(), ExpReward.LIKE_RECEIVED));
            boolean onPost = comment.getPostId() != null;
            eventPublisher.publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(comment.getUserId(), userId, com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.COMMENT_LIKE,
                    onPost ? com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.POST : com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.ROUTE,
                    onPost ? comment.getPostId() : comment.getRouteId(), commentId,
                    com.hush0k.shareRoute.common.event.UserNotificationEvent.snippet(comment.getContent())));
        }
        return new CommentLikeStateDto(commentId, true, likeRepository.countByCommentId(commentId));
    }

    /** Idempotent: removing a missing like is not an error. */
    public CommentLikeStateDto unlike(UUID commentId, UUID userId) {
        Comment comment = requireComment(commentId);
        if (likeRepository.deleteByCommentIdAndUserId(commentId, userId) > 0 && !comment.getUserId().equals(userId)) {
            eventPublisher.publishEvent(ExpEvent.revoke(comment.getUserId(), ExpReward.LIKE_RECEIVED));
        }
        return new CommentLikeStateDto(commentId, false, likeRepository.countByCommentId(commentId));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserBriefDto> getLikers(UUID commentId, Pageable pageable) {
        requireComment(commentId);
        Page<CommentLike> likes = likeRepository.findAllByCommentId(commentId, pageable);
        List<UUID> userIds = likes.getContent().stream().map(CommentLike::getUserId).toList();
        if (userIds.isEmpty()) {
            return PageResponse.of(Page.empty(pageable));
        }
        Map<UUID, UserBriefDto> briefs = new HashMap<>();
        userLookupPort.findBriefByUserId(userIds).forEach(b -> briefs.put(b.id(), b));
        List<UserBriefDto> ordered = userIds.stream().map(briefs::get).filter(Objects::nonNull).toList();
        return PageResponse.of(new PageImpl<>(ordered, pageable, likes.getTotalElements()));
    }

    private Comment requireComment(UUID commentId) {
        return commentRepository.findById(commentId).orElseThrow(() -> {
            log.warn("Comment with id {} not found", commentId);
            return new CommentNotFoundException(commentId);
        });
    }
}
