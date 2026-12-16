package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.post.internal.dto.response.PostSaveStateDto;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import com.hush0k.shareRoute.post.internal.repository.PostSaveRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostSaveServiceTest {

    @Mock PostSaveRepository postSaveRepository;
    @Mock PostRepository postRepository;
    @InjectMocks PostSaveService service;

    final UUID postId = UUID.randomUUID();
    final UUID userId = UUID.randomUUID();

    @Test
    void saveIsIdempotentAndReturnsState() {
        when(postRepository.existsByIdAndStatus(postId, PublicationStatus.PUBLISHED)).thenReturn(true);

        assertThat(service.save(postId, userId)).isEqualTo(new PostSaveStateDto(postId, true));
        assertThat(service.save(postId, userId)).isEqualTo(new PostSaveStateDto(postId, true));
        verify(postSaveRepository, times(2)).insertIfAbsent(postId, userId);
    }

    @Test
    void unsaveSucceedsEvenIfNotSaved() {
        when(postRepository.existsByIdAndStatus(postId, PublicationStatus.PUBLISHED)).thenReturn(true);
        when(postSaveRepository.deleteByPostIdAndUserId(postId, userId)).thenReturn(0);

        assertThat(service.unsave(postId, userId)).isEqualTo(new PostSaveStateDto(postId, false));
    }

    @Test
    void unknownPost() {
        when(postRepository.existsByIdAndStatus(postId, PublicationStatus.PUBLISHED)).thenReturn(false);
        assertThatThrownBy(() -> service.save(postId, userId)).isInstanceOf(PostNotFoundException.class);
        assertThatThrownBy(() -> service.unsave(postId, userId)).isInstanceOf(PostNotFoundException.class);
    }

    @Test
    void anonymousViewerHasNothingSaved() {
        assertThat(service.isSavedBy(postId, null)).isFalse();
        assertThat(service.savedAmong(List.of(postId), null)).isEmpty();
        verifyNoInteractions(postSaveRepository);
    }

    @Test
    void savedAmongDelegates() {
        when(postSaveRepository.findSavedPostIds(userId, List.of(postId))).thenReturn(Set.of(postId));
        assertThat(service.savedAmong(List.of(postId), userId)).containsExactly(postId);
    }
}
