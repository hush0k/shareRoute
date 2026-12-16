package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.post.internal.dto.response.PostLikeStateDto;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.repository.PostLikeRepository;
import com.hush0k.shareRoute.post.internal.repository.PostLikeRepository.LikesCount;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import com.hush0k.shareRoute.user.UserLookupPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostLikeServiceTest {

    @Mock PostLikeRepository postLikeRepository;
    @Mock PostRepository postRepository;
    @Mock UserLookupPort userLookupPort;

    @InjectMocks PostLikeService service;

    private final UUID postId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();

    @Test
    void likeInsertsAndReturnsFreshCount() {
        when(postRepository.existsById(postId)).thenReturn(true);
        when(postLikeRepository.countByPostId(postId)).thenReturn(5L);

        PostLikeStateDto state = service.like(postId, userId);

        verify(postLikeRepository).insertIfAbsent(postId, userId);
        assertThat(state).isEqualTo(new PostLikeStateDto(postId, true, 5));
    }

    @Test
    void unlikeDeletesAndReturnsFreshCount() {
        when(postRepository.existsById(postId)).thenReturn(true);
        when(postLikeRepository.countByPostId(postId)).thenReturn(4L);

        PostLikeStateDto state = service.unlike(postId, userId);

        verify(postLikeRepository).deleteByPostIdAndUserId(postId, userId);
        assertThat(state).isEqualTo(new PostLikeStateDto(postId, false, 4));
    }

    @Test
    void likingMissingPostFails() {
        when(postRepository.existsById(postId)).thenReturn(false);

        assertThatThrownBy(() -> service.like(postId, userId)).isInstanceOf(PostNotFoundException.class);
        verify(postLikeRepository, never()).insertIfAbsent(postId, userId);
    }

    @Test
    void countsDefaultToZeroForPostsWithoutLikes() {
        UUID liked = UUID.randomUUID();
        when(postLikeRepository.countByPostIds(List.of(liked, postId))).thenReturn(List.of(new LikesCount() {
            public UUID getPostId() { return liked; }
            public long getLikes() { return 7; }
        }));

        Map<UUID, Long> counts = service.countLikes(List.of(liked, postId));

        assertThat(counts).containsEntry(liked, 7L).containsEntry(postId, 0L);
    }

    @Test
    void anonymousViewerLikedNothing() {
        assertThat(service.likedAmong(List.of(postId), null)).isEmpty();
        assertThat(service.isLikedBy(postId, null)).isFalse();
    }

    @Test
    void likedAmongDelegatesForAuthenticatedViewer() {
        when(postLikeRepository.findLikedPostIds(userId, List.of(postId))).thenReturn(Set.of(postId));

        assertThat(service.likedAmong(List.of(postId), userId)).containsExactly(postId);
    }
}
