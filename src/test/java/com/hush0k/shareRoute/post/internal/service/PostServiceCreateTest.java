package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.media.StoredImage;
import com.hush0k.shareRoute.media.internal.exception.InvalidImageException;
import com.hush0k.shareRoute.post.internal.domain.Post;
import com.hush0k.shareRoute.post.internal.dto.request.PostCreateDto;
import com.hush0k.shareRoute.post.internal.dto.response.PostResponseDto;
import com.hush0k.shareRoute.post.internal.exception.PostImagesLimitException;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.exception.PostNotPublishableException;
import com.hush0k.shareRoute.post.internal.mapper.PostMapper;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import com.hush0k.shareRoute.user.UserLookupPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceCreateTest {

    @Mock PostRepository postRepository;
    @Mock PostMapper postMapper;
    @Mock UserLookupPort userLookupPort;
    @Mock ImageStorage imageStorage;
    @Mock PostLikeService postLikeService;
    @Mock PostSaveService postSaveService;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks PostService service;

    final UUID userId = UUID.randomUUID();
    final PostCreateDto dto = new PostCreateDto(UUID.randomUUID(), UUID.randomUUID(), "hi", List.of(), null, null);
    final List<MultipartFile> files = List.of(new MockMultipartFile("files", "a.webp", "image/webp", new byte[]{1}));

    @Test
    void rejectedPhotoMeansNoPostAndNoExp() {
        when(imageStorage.uploadAll(anyList(), eq(ImageFolder.POSTS), eq(userId)))
                .thenThrow(new InvalidImageException("unsupported format"));

        assertThatThrownBy(() -> service.createPost(dto, files, userId)).isInstanceOf(InvalidImageException.class);

        verify(postRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
    }

    @Test
    void uploadedPhotosAreAttachedToTheSavedPost() {
        when(imageStorage.uploadAll(anyList(), eq(ImageFolder.POSTS), eq(userId)))
                .thenReturn(List.of(new StoredImage("t", "full-url")));
        when(postMapper.toPost(any(), eq(userId))).thenReturn(new Post());
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));
        when(postMapper.toPostResponseDto(any(), any(), anyLong(), anyBoolean(), anyBoolean()))
                .thenReturn(mock(PostResponseDto.class));

        service.createPost(dto, files, userId);

        ArgumentCaptor<PostCreateDto> captor = ArgumentCaptor.forClass(PostCreateDto.class);
        verify(postMapper).toPost(captor.capture(), eq(userId));
        assertThat(captor.getValue().imgUrls()).containsExactly("full-url");
    }

    @Test
    void tooManyPhotosFailsBeforeAnyUpload() {
        PostCreateDto nine = new PostCreateDto(dto.cityId(), dto.countryId(), "hi",
                java.util.Collections.nCopies(9, "u"), null, null);
        List<MultipartFile> two = List.of(files.get(0), files.get(0));

        assertThatThrownBy(() -> service.createPost(nine, two, userId)).isInstanceOf(PostImagesLimitException.class);

        verifyNoInteractions(imageStorage);
        verify(postRepository, never()).save(any());
    }

    @Test
    void draftNeedsNoCityAndEarnsNoExp() {
        PostCreateDto draft = new PostCreateDto(null, null, "wip", List.of(), null, PublicationStatus.DRAFTED);
        Post entity = new Post();
        entity.setStatus(PublicationStatus.DRAFTED);
        when(postMapper.toPost(any(), eq(userId))).thenReturn(entity);
        when(postRepository.save(any(Post.class))).thenAnswer(i -> i.getArgument(0));
        when(postMapper.toPostResponseDto(any(), any(), anyLong(), anyBoolean(), anyBoolean()))
                .thenReturn(mock(PostResponseDto.class));

        service.createPost(draft, List.of(), userId);

        verify(postRepository).save(entity);
        verify(eventPublisher, never()).publishEvent(any(ExpEvent.class));
    }

    @Test
    void publishedPostWithoutCityIsRejected() {
        PostCreateDto noCity = new PostCreateDto(null, null, "x", List.of(), null, null);

        assertThatThrownBy(() -> service.createPost(noCity, List.of(), userId))
                .isInstanceOf(PostNotPublishableException.class);

        verify(postRepository, never()).save(any());
    }

    @Test
    void publishingADraftAwardsExpOnce() {
        Post draft = new Post();
        draft.setUserId(userId);
        draft.setCityId(UUID.randomUUID());
        draft.setCountryId(UUID.randomUUID());
        draft.setStatus(PublicationStatus.DRAFTED);
        when(postRepository.findById(any())).thenReturn(java.util.Optional.of(draft));
        when(postMapper.toPostResponseDto(any(), any(), anyLong(), anyBoolean(), anyBoolean()))
                .thenReturn(mock(PostResponseDto.class));

        service.publishPost(UUID.randomUUID(), userId);
        service.publishPost(UUID.randomUUID(), userId);

        assertThat(draft.getStatus()).isEqualTo(PublicationStatus.PUBLISHED);
        verify(eventPublisher, times(1)).publishEvent(any(ExpEvent.class));
    }

    @Test
    void draftIsNotFoundForOtherUsers() {
        Post draft = new Post();
        draft.setUserId(userId);
        draft.setStatus(PublicationStatus.DRAFTED);
        when(postRepository.findById(any())).thenReturn(java.util.Optional.of(draft));

        assertThatThrownBy(() -> service.getPost(UUID.randomUUID(), UUID.randomUUID()))
                .isInstanceOf(PostNotFoundException.class);
        assertThatThrownBy(() -> service.getPost(UUID.randomUUID(), null))
                .isInstanceOf(PostNotFoundException.class);
    }
}
