package com.hush0k.shareRoute.comment.internal.service;

import com.hush0k.shareRoute.comment.internal.domain.Comment;
import com.hush0k.shareRoute.comment.internal.dto.response.CommentLikeStateDto;
import com.hush0k.shareRoute.comment.internal.exception.CommentNotFoundException;
import com.hush0k.shareRoute.comment.internal.repository.CommentLikeRepository;
import com.hush0k.shareRoute.comment.internal.repository.CommentRepository;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import com.hush0k.shareRoute.user.UserLookupPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommentLikeServiceTest {

    @Mock CommentLikeRepository likeRepository;
    @Mock CommentRepository commentRepository;
    @Mock UserLookupPort userLookupPort;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks CommentLikeService service;

    final UUID commentId = UUID.randomUUID();
    final UUID authorId = UUID.randomUUID();
    final UUID userId = UUID.randomUUID();

    private void commentExists() {
        when(commentRepository.findById(commentId))
                .thenReturn(Optional.of(Comment.builder().id(commentId).userId(authorId).build()));
    }

    @Test
    void likeAwardsExpToAuthor() {
        commentExists();
        when(likeRepository.insertIfAbsent(commentId, userId)).thenReturn(1);
        when(likeRepository.countByCommentId(commentId)).thenReturn(1L);

        CommentLikeStateDto dto = service.like(commentId, userId);

        assertThat(dto.liked()).isTrue();
        assertThat(dto.likesCount()).isEqualTo(1);
        verify(eventPublisher).publishEvent(ExpEvent.award(authorId, ExpReward.LIKE_RECEIVED));
    }

    @Test
    void repeatedLikeGivesNoExp() {
        commentExists();
        when(likeRepository.insertIfAbsent(commentId, userId)).thenReturn(0);

        service.like(commentId, userId);

        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void ownCommentLikeGivesNoExp() {
        commentExists();
        when(likeRepository.insertIfAbsent(commentId, authorId)).thenReturn(1);

        service.like(commentId, authorId);

        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void unlikeRevokesExp() {
        commentExists();
        when(likeRepository.deleteByCommentIdAndUserId(commentId, userId)).thenReturn(1);

        assertThat(service.unlike(commentId, userId).liked()).isFalse();
        verify(eventPublisher).publishEvent(ExpEvent.revoke(authorId, ExpReward.LIKE_RECEIVED));
    }

    @Test
    void unknownComment() {
        when(commentRepository.findById(commentId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.like(commentId, userId)).isInstanceOf(CommentNotFoundException.class);
    }
}
