package com.hush0k.shareRoute.comment.internal.service;

import com.hush0k.shareRoute.comment.internal.domain.Comment;
import com.hush0k.shareRoute.comment.internal.dto.request.CommentCreateDto;
import com.hush0k.shareRoute.comment.internal.dto.request.CommentUpdateDto;
import com.hush0k.shareRoute.comment.internal.dto.response.CommentResponseDto;
import com.hush0k.shareRoute.comment.internal.exception.CommentAccessDeniedException;
import com.hush0k.shareRoute.comment.internal.exception.CommentNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.CommentPostNotFoundException;
import com.hush0k.shareRoute.comment.internal.exception.InvalidCommentParentException;
import com.hush0k.shareRoute.comment.internal.repository.CommentRepository;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import org.springframework.context.ApplicationEventPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceTest {

    @Mock CommentRepository commentRepository;
    @Mock com.hush0k.shareRoute.comment.internal.repository.CommentLikeRepository likeRepository;
    @Mock PostLookupPort postLookupPort;
    @Mock com.hush0k.shareRoute.route.RouteLookupPort routeLookupPort;
    @Mock UserLookupPort userLookupPort;
    @Mock ApplicationEventPublisher eventPublisher;

    @InjectMocks CommentService service;

    private final UUID postId = UUID.randomUUID();
    private final UUID postAuthorId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    private Comment saved() {
        when(commentRepository.save(any(Comment.class))).thenAnswer(i -> i.getArgument(0));
        return null;
    }

    @Test
    void createTopLevelComment() {
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        saved();

        CommentResponseDto dto = service.create(postId, new CommentCreateDto("  hi  ", null, null), userId);

        assertThat(dto.content()).isEqualTo("hi");
        assertThat(dto.parentId()).isNull();
        verify(eventPublisher).publishEvent(ExpEvent.award(userId, ExpReward.COMMENT_CREATED));
    }

    @Test
    void resendingSameClientIdReturnsExistingCommentWithoutNewExp() {
        UUID clientId = UUID.randomUUID();
        Comment existing = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(userId)
                .clientId(clientId).content("hi").build();
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        when(commentRepository.findByUserIdAndClientId(userId, clientId)).thenReturn(Optional.of(existing));

        CommentResponseDto dto = service.create(postId, new CommentCreateDto("hi", null, clientId), userId);

        assertThat(dto.id()).isEqualTo(existing.getId());
        assertThat(dto.clientId()).isEqualTo(clientId);
        verify(commentRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void replyToReplyAttachesToTopLevelComment() {
        UUID rootId = UUID.randomUUID();
        Comment reply = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(postAuthorId).parentId(rootId).build();
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        when(commentRepository.findById(reply.getId())).thenReturn(Optional.of(reply));
        saved();

        service.create(postId, new CommentCreateDto("re", reply.getId(), null), userId);

        ArgumentCaptor<Comment> captor = ArgumentCaptor.forClass(Comment.class);
        verify(commentRepository).save(captor.capture());
        assertThat(captor.getValue().getParentId()).isEqualTo(rootId);
    }

    @Test
    void createRejectsMissingPost() {
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(postId, new CommentCreateDto("x", null, null), userId))
                .isInstanceOf(CommentPostNotFoundException.class);
        verify(commentRepository, never()).save(any());
    }

    @Test
    void createRejectsParentFromAnotherPost() {
        Comment parent = Comment.builder().id(UUID.randomUUID()).postId(UUID.randomUUID()).build();
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        when(commentRepository.findById(parent.getId())).thenReturn(Optional.of(parent));

        assertThatThrownBy(() -> service.create(postId, new CommentCreateDto("x", parent.getId(), null), userId))
                .isInstanceOf(InvalidCommentParentException.class);
    }

    @Test
    void createRejectsMissingParent() {
        UUID parentId = UUID.randomUUID();
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        when(commentRepository.findById(parentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(postId, new CommentCreateDto("x", parentId, null), userId))
                .isInstanceOf(CommentNotFoundException.class);
    }

    @Test
    void onlyAuthorCanEdit() {
        Comment c = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(postAuthorId).build();
        when(commentRepository.findById(c.getId())).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.update(c.getId(), new CommentUpdateDto("new"), userId))
                .isInstanceOf(CommentAccessDeniedException.class);
    }

    @Test
    void postAuthorCanDeleteForeignComment() {
        Comment c = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(userId).build();
        when(commentRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));

        service.delete(c.getId(), postAuthorId);

        verify(commentRepository).delete(c);
        verify(eventPublisher).publishEvent(ExpEvent.revoke(userId, ExpReward.COMMENT_CREATED));
        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.EntityDeletedEvent(
                userId, com.hush0k.shareRoute.common.event.EntityDeletedEvent.Type.COMMENT, c.getId()));
    }

    @Test
    void strangerCannotDelete() {
        Comment c = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(postAuthorId).build();
        when(commentRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));

        assertThatThrownBy(() -> service.delete(c.getId(), userId))
                .isInstanceOf(CommentAccessDeniedException.class);
        verify(commentRepository, never()).delete(any(Comment.class));
    }

    // ---- comments on routes ----

    private final UUID routeId = UUID.randomUUID();

    @Test
    void createCommentOnRoute() {
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.of(postAuthorId));
        saved();

        CommentResponseDto dto = service.createOnRoute(routeId, new CommentCreateDto("nice", null, null), userId);

        assertThat(dto.routeId()).isEqualTo(routeId);
        assertThat(dto.postId()).isNull();
        verify(eventPublisher).publishEvent(ExpEvent.award(userId, ExpReward.COMMENT_CREATED));
    }

    @Test
    void routeMustExist() {
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.createOnRoute(routeId, new CommentCreateDto("x", null, null), userId))
                .isInstanceOf(com.hush0k.shareRoute.comment.internal.exception.CommentRouteNotFoundException.class);
    }

    @Test
    void cannotReplyToPostCommentOnRoute() {
        Comment parent = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(postAuthorId).build();
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.of(postAuthorId));
        when(commentRepository.findById(parent.getId())).thenReturn(Optional.of(parent));

        assertThatThrownBy(() -> service.createOnRoute(routeId, new CommentCreateDto("x", parent.getId(), null), userId))
                .isInstanceOf(InvalidCommentParentException.class);
    }

    @Test
    void routeAuthorCanDeleteForeignCommentOnRoute() {
        Comment c = Comment.builder().id(UUID.randomUUID()).routeId(routeId).userId(userId).build();
        when(commentRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.of(postAuthorId));

        service.delete(c.getId(), postAuthorId);

        verify(commentRepository).delete(c);
    }

    // ---- comments count ----

    @Test
    void creatingCommentIncrementsPostCount() {
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        saved();

        service.create(postId, new CommentCreateDto("hi", null, null), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.CommentCountChangedEvent(
                com.hush0k.shareRoute.common.event.CommentCountChangedEvent.Target.POST, postId, 1));
    }

    @Test
    void creatingCommentIncrementsRouteCount() {
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.of(postAuthorId));
        saved();

        service.createOnRoute(routeId, new CommentCreateDto("hi", null, null), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.CommentCountChangedEvent(
                com.hush0k.shareRoute.common.event.CommentCountChangedEvent.Target.ROUTE, routeId, 1));
    }

    @Test
    void deletingTopLevelCommentDecrementsByItselfPlusReplies() {
        Comment c = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(userId).build();
        when(commentRepository.findById(c.getId())).thenReturn(Optional.of(c));
        when(commentRepository.countByParentId(c.getId())).thenReturn(3L);

        service.delete(c.getId(), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.CommentCountChangedEvent(
                com.hush0k.shareRoute.common.event.CommentCountChangedEvent.Target.POST, postId, -4));
    }

    @Test
    void deletingReplyDecrementsByOne() {
        Comment c = Comment.builder().id(UUID.randomUUID()).routeId(routeId).parentId(UUID.randomUUID()).userId(userId).build();
        when(commentRepository.findById(c.getId())).thenReturn(Optional.of(c));

        service.delete(c.getId(), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.CommentCountChangedEvent(
                com.hush0k.shareRoute.common.event.CommentCountChangedEvent.Target.ROUTE, routeId, -1));
        verify(commentRepository, never()).countByParentId(any());
    }

    // ---- notifications ----

    @Test
    void topLevelCommentNotifiesPostAuthor() {
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        saved();

        service.create(postId, new CommentCreateDto("hello", null, null), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(postAuthorId, userId,
                com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.COMMENT, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.POST, postId, null, "hello"));
    }

    @Test
    void replyNotifiesCommentAuthorNotPostAuthor() {
        UUID parentAuthor = UUID.randomUUID();
        Comment parent = Comment.builder().id(UUID.randomUUID()).postId(postId).userId(parentAuthor).build();
        when(postLookupPort.findAuthorId(postId)).thenReturn(Optional.of(postAuthorId));
        when(commentRepository.findById(parent.getId())).thenReturn(Optional.of(parent));
        saved();

        service.create(postId, new CommentCreateDto("re", parent.getId(), null), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(parentAuthor, userId,
                com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.REPLY, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.POST, postId, null, "re"));
    }

    @Test
    void routeCommentNotifiesRouteAuthor() {
        when(routeLookupPort.findAuthorId(routeId)).thenReturn(Optional.of(postAuthorId));
        saved();

        service.createOnRoute(routeId, new CommentCreateDto("nice", null, null), userId);

        verify(eventPublisher).publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(postAuthorId, userId,
                com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.COMMENT, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.ROUTE, routeId, null, "nice"));
    }
}
