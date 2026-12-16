package com.hush0k.shareRoute.comment.internal.service;

import com.hush0k.shareRoute.comment.internal.domain.Comment;
import com.hush0k.shareRoute.comment.internal.dto.request.CommentCreateDto;
import com.hush0k.shareRoute.comment.internal.dto.request.CommentUpdateDto;
import com.hush0k.shareRoute.comment.internal.dto.response.CommentResponseDto;
import com.hush0k.shareRoute.comment.internal.exception.CommentAccessDeniedException;
import com.hush0k.shareRoute.comment.internal.exception.CommentNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.CommentPostNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.InvalidCommentParentException;
import com.hush0k.shareRoute.comment.internal.enums.CommentSort;
import com.hush0k.shareRoute.comment.internal.repository.CommentLikeRepository;
import com.hush0k.shareRoute.comment.internal.repository.CommentRepository;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import org.springframework.context.ApplicationEventPublisher;
import com.hush0k.shareRoute.common.event.EntityDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class CommentService {

    private final CommentRepository commentRepository;
    private final CommentLikeRepository likeRepository;
    private final PostLookupPort postLookupPort;
    private final UserLookupPort userLookupPort;
    private final ApplicationEventPublisher eventPublisher;

    /**
     * Replies are one level deep: replying to a reply attaches the new comment to the
     * top-level comment of that thread.
     */
    public CommentResponseDto create(UUID postId, CommentCreateDto dto, UUID userId) {
        requirePostAuthor(postId);

        if (dto.clientId() != null) {
            Optional<Comment> existing = commentRepository.findByUserIdAndClientId(userId, dto.clientId());
            if (existing.isPresent()) {
                log.info("Comment with clientId {} already exists, returning it", dto.clientId());
                return toResponses(List.of(existing.get()), userId).get(0);
            }
        }

        UUID rootId = null;
        if (dto.parentId() != null) {
            Comment parent = commentRepository.findById(dto.parentId())
                    .orElseThrow(() -> new CommentNotFoundException(dto.parentId()));
            if (!parent.getPostId().equals(postId)) {
                log.warn("Parent comment {} does not belong to post {}", parent.getId(), postId);
                throw new InvalidCommentParentException(parent.getId(), postId);
            }
            rootId = parent.getParentId() != null ? parent.getParentId() : parent.getId();
        }

        Comment saved = commentRepository.save(Comment.builder()
                .postId(postId)
                .userId(userId)
                .parentId(rootId)
                .clientId(dto.clientId())
                .content(dto.content().strip())
                .build());
        eventPublisher.publishEvent(ExpEvent.award(userId, ExpReward.COMMENT_CREATED));
        return toResponses(List.of(saved), userId).get(0);
    }

    public CommentResponseDto update(UUID commentId, CommentUpdateDto dto, UUID userId) {
        Comment comment = findComment(commentId);
        if (!comment.getUserId().equals(userId)) {
            log.warn("User {} tried to edit comment {} owned by {}", userId, commentId, comment.getUserId());
            throw new CommentAccessDeniedException(commentId);
        }
        comment.setContent(dto.content().strip());
        return toResponses(List.of(commentRepository.save(comment)), userId).get(0);
    }

    /** Allowed for the comment author and for the author of the post. Replies are deleted with their parent. */
    public void delete(UUID commentId, UUID userId) {
        Comment comment = findComment(commentId);
        boolean isAuthor = comment.getUserId().equals(userId);
        boolean isPostAuthor = postLookupPort.findAuthorId(comment.getPostId())
                .map(userId::equals).orElse(false);
        if (!isAuthor && !isPostAuthor) {
            log.warn("User {} tried to delete comment {} of user {}", userId, commentId, comment.getUserId());
            throw new CommentAccessDeniedException(commentId);
        }
        commentRepository.delete(comment);
        eventPublisher.publishEvent(ExpEvent.revoke(comment.getUserId(), ExpReward.COMMENT_CREATED));
        eventPublisher.publishEvent(new EntityDeletedEvent(comment.getUserId(), EntityDeletedEvent.Type.COMMENT, commentId));
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponseDto> getPostComments(UUID postId, CommentSort sort, Pageable pageable, UUID viewerId) {
        requirePostAuthor(postId);
        Pageable paging = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                sort == CommentSort.POPULAR ? Sort.unsorted() : Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Comment> page = sort == CommentSort.POPULAR
                ? commentRepository.findTopLevelByPostIdPopular(postId, paging)
                : commentRepository.findAllByPostIdAndParentIdIsNull(postId, paging);
        return toPageResponse(page, paging, viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponseDto> getReplies(UUID commentId, Pageable pageable, UUID viewerId) {
        findComment(commentId);
        Page<Comment> page = commentRepository.findAllByParentId(commentId, pageable);
        return toPageResponse(page, pageable, viewerId);
    }

    @Transactional(readOnly = true)
    public long countPostComments(UUID postId) {
        return commentRepository.countByPostId(postId);
    }

    private PageResponse<CommentResponseDto> toPageResponse(Page<Comment> page, Pageable pageable, UUID viewerId) {
        return PageResponse.of(new PageImpl<>(toResponses(page.getContent(), viewerId), pageable, page.getTotalElements()));
    }

    private List<CommentResponseDto> toResponses(List<Comment> comments, UUID viewerId) {
        if (comments.isEmpty()) {
            return List.of();
        }
        List<UUID> userIds = comments.stream().map(Comment::getUserId).distinct().toList();
        Map<UUID, UserBriefDto> users = userLookupPort.findBriefByUserId(userIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));

        List<UUID> topLevelIds = comments.stream().filter(c -> c.getParentId() == null).map(Comment::getId).toList();
        Map<UUID, Long> replies = new HashMap<>();
        if (!topLevelIds.isEmpty()) {
            commentRepository.countRepliesByParentIds(topLevelIds)
                    .forEach(r -> replies.put(r.getParentId(), r.getReplies()));
        }

        List<UUID> ids = comments.stream().map(Comment::getId).toList();
        Map<UUID, Long> likes = new HashMap<>();
        likeRepository.countByCommentIds(ids).forEach(l -> likes.put(l.getCommentId(), l.getLikes()));
        Set<UUID> liked = viewerId == null ? Set.of() : likeRepository.findLikedCommentIds(viewerId, ids);

        return comments.stream()
                .map(c -> new CommentResponseDto(c.getId(), c.getClientId(), c.getPostId(), c.getParentId(),
                        users.get(c.getUserId()), c.getContent(), replies.getOrDefault(c.getId(), 0L),
                        likes.getOrDefault(c.getId(), 0L), liked.contains(c.getId()),
                        c.getCreatedAt(), c.getUpdatedAt()))
                .toList();
    }

    private Comment findComment(UUID commentId) {
        return commentRepository.findById(commentId).orElseThrow(() -> {
            log.warn("Comment with id {} not found", commentId);
            return new CommentNotFoundException(commentId);
        });
    }

    private void requirePostAuthor(UUID postId) {
        postLookupPort.findAuthorId(postId).orElseThrow(() -> {
            log.warn("Post with id {} not found", postId);
            return new CommentPostNotFoundException(postId);
        });
    }
}
