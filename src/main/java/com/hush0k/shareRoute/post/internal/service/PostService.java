package com.hush0k.shareRoute.post.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.media.StoredImage;
import com.hush0k.shareRoute.post.internal.domain.Post;
import com.hush0k.shareRoute.post.internal.dto.request.PostCreateDto;
import com.hush0k.shareRoute.post.internal.dto.request.PostUpdateDto;
import com.hush0k.shareRoute.post.internal.dto.response.PostResponseDto;
import com.hush0k.shareRoute.post.internal.exception.PostAccessDeniedException;
import com.hush0k.shareRoute.post.internal.exception.PostImageNotFoundException;
import com.hush0k.shareRoute.post.internal.exception.PostImagesLimitException;
import com.hush0k.shareRoute.post.internal.exception.PostNotFoundException;
import com.hush0k.shareRoute.post.internal.exception.PostNotPublishableException;
import com.hush0k.shareRoute.post.internal.mapper.PostMapper;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import org.springframework.context.ApplicationEventPublisher;
import com.hush0k.shareRoute.common.event.EntityDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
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
public class PostService {

    private final PostRepository postRepository;
    private final PostMapper postMapper;
    private final UserLookupPort userLookupPort;
    private final ImageStorage imageStorage;
    private final PostLikeService postLikeService;
    private final PostSaveService postSaveService;
    private final ApplicationEventPublisher eventPublisher;

    private static final int MAX_IMAGES_PER_POST = 10;

    public PostResponseDto createPost(PostCreateDto postCreateDto, UUID userId) {
        return createPost(postCreateDto, List.of(), userId);
    }

    /**
     * Creates a post together with freshly uploaded photos in ONE transaction: if any photo is rejected or
     * fails to upload, the whole call fails and no post is created (photos already put to storage are removed).
     */
    public PostResponseDto createPost(PostCreateDto postCreateDto, List<MultipartFile> files, UUID userId) {
        List<MultipartFile> uploads = files == null ? List.of() : files;
        if (postCreateDto.clientId() != null) {
            Optional<Post> existing = postRepository.findByUserIdAndClientId(userId, postCreateDto.clientId());
            if (existing.isPresent()) {
                log.info("Post with clientId {} already exists, returning it", postCreateDto.clientId());
                return toResponse(existing.get(), userLookupPort.getUserById(userId), userId);
            }
        }
        if (postCreateDto.imgUrls().size() + uploads.size() > MAX_IMAGES_PER_POST) {
            throw new PostImagesLimitException(MAX_IMAGES_PER_POST);
        }
        if (postCreateDto.status() == PublicationStatus.PUBLISHED) {
            requirePublishable(postCreateDto.cityId(), postCreateDto.countryId());
        }
        imageStorage.requireOwnedUrls(postCreateDto.imgUrls(), userId);
        UserBriefDto author = userLookupPort.getUserById(userId);
        if (!uploads.isEmpty()) {
            // all-or-nothing: throws before any post row exists, so nothing is left behind
            List<String> urls = new ArrayList<>(postCreateDto.imgUrls());
            imageStorage.uploadAll(uploads, ImageFolder.POSTS, userId).forEach(img -> urls.add(img.fullUrl()));
            postCreateDto = new PostCreateDto(postCreateDto.cityId(), postCreateDto.countryId(),
                    postCreateDto.content(), urls, postCreateDto.clientId(), postCreateDto.status());
        }
        Post saved = postRepository.save(postMapper.toPost(postCreateDto, userId));
        if (saved.getStatus() == PublicationStatus.PUBLISHED) {
            eventPublisher.publishEvent(ExpEvent.award(userId, ExpReward.POST_CREATED));
        }
        return postMapper.toPostResponseDto(saved, author, 0, false, false);
    }


    public PostResponseDto updatePost(UUID postId, PostUpdateDto postUpdateDto, UUID userId) {
        Post post = postIsExist(postId);
        checkOwner(post, userId);
        UserBriefDto author = userLookupPort.getUserById(userId);
        postMapper.updatePostFromDto(postUpdateDto, post);
        return toResponse(post, author, userId);
    }

    /** Draft -> published. Idempotent for an already published post (no second exp reward). */
    public PostResponseDto publishPost(UUID postId, UUID userId) {
        Post post = postIsExist(postId);
        checkOwner(post, userId);
        if (post.getStatus() != PublicationStatus.PUBLISHED) {
            requirePublishable(post.getCityId(), post.getCountryId());
            post.setStatus(PublicationStatus.PUBLISHED);
            eventPublisher.publishEvent(ExpEvent.award(userId, ExpReward.POST_CREATED));
        }
        return toResponse(post, userLookupPort.getUserById(userId), userId);
    }

    public void deletePost(UUID postId, UUID userId) {
        Post post = postIsExist(postId);
        checkOwner(post, userId);
        List<String> imgUrls = List.copyOf(post.getImgUrls());
        boolean wasPublished = post.getStatus() == PublicationStatus.PUBLISHED;
        postRepository.delete(post);
        if (wasPublished) {
            eventPublisher.publishEvent(ExpEvent.revoke(userId, ExpReward.POST_CREATED));
        }
        eventPublisher.publishEvent(new EntityDeletedEvent(userId, EntityDeletedEvent.Type.POST, postId));
        imageStorage.deleteAfterCommit(imgUrls);
    }

    /** Загружает фото (сжимаются в thumb + Full HD) и добавляет их в конец поста. */
    public PostResponseDto addImages(UUID postId, List<MultipartFile> files, UUID userId) {
        Post post = postIsExist(postId);
        checkOwner(post, userId);
        if (post.getImgUrls().size() + files.size() > MAX_IMAGES_PER_POST) {
            throw new PostImagesLimitException(MAX_IMAGES_PER_POST);
        }
        List<StoredImage> stored = imageStorage.uploadAll(files, ImageFolder.POSTS, userId);
        stored.forEach(img -> post.getImgUrls().add(img.fullUrl()));
        return toResponse(post, userLookupPort.getUserById(userId), userId);
    }

    public PostResponseDto removeImage(UUID postId, String imgUrl, UUID userId) {
        Post post = postIsExist(postId);
        checkOwner(post, userId);
        if (!post.getImgUrls().remove(imgUrl)) {
            throw new PostImageNotFoundException(postId);
        }
        imageStorage.deleteAfterCommit(List.of(imgUrl));
        return toResponse(post, userLookupPort.getUserById(userId), userId);
    }

    @Transactional(readOnly = true)
    public PostResponseDto getPost(UUID postId, UUID viewerId) {
        Post post = postIsExist(postId);
        if (post.getStatus() != PublicationStatus.PUBLISHED && !post.getUserId().equals(viewerId)) {
            throw new PostNotFoundException(postId); // drafts are private to their author
        }
        UserBriefDto author = userLookupPort.getUserById(post.getUserId());
        return toResponse(post, author, viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostResponseDto> getPosts(Pageable pageable, UUID viewerId) {
        return toPageResponse(postRepository.findByStatus(PublicationStatus.PUBLISHED, pageable), viewerId);
    }

    /** The caller's own drafts. */
    @Transactional(readOnly = true)
    public PageResponse<PostResponseDto> getMyDrafts(Pageable pageable, UUID userId) {
        return toPageResponse(postRepository.findByUserIdAndStatus(userId, PublicationStatus.DRAFTED, pageable), userId);
    }

    private PageResponse<PostResponseDto> toPageResponse(Page<Post> posts, UUID viewerId) {
        List<UUID> authorIds = posts.stream().map(Post::getUserId).distinct().toList();

        Map<UUID, UserBriefDto> authors = userLookupPort.findBriefByUserId(authorIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        List<UUID> postIds = posts.stream().map(Post::getId).toList();
        Map<UUID, Long> likeCounts = postLikeService.countLikes(postIds);
        Set<UUID> liked = postLikeService.likedAmong(postIds, viewerId);
        Set<UUID> saved = postSaveService.savedAmong(postIds, viewerId);
        return PageResponse.of(posts.map(post -> postMapper.toPostResponseDto(
                post, authors.get(post.getUserId()), likeCounts.getOrDefault(post.getId(), 0L),
                liked.contains(post.getId()), saved.contains(post.getId()))));
    }

    private PostResponseDto toResponse(Post post, UserBriefDto author, UUID viewerId) {
        return postMapper.toPostResponseDto(post, author,
                postLikeService.countLikes(post.getId()), postLikeService.isLikedBy(post.getId(), viewerId),
                postSaveService.isSavedBy(post.getId(), viewerId));
    }

    private static void requirePublishable(UUID cityId, UUID countryId) {
        if (cityId == null || countryId == null) {
            throw new PostNotPublishableException();
        }
    }

    private void checkOwner(Post post, UUID userId) {
        if (!post.getUserId().equals(userId)) {
            log.warn("User {} tried to modify post {} owned by user {}", userId, post.getId(), post.getUserId());
            throw new PostAccessDeniedException(post.getId());
        }
    }

    private Post postIsExist(UUID postId) {
        return postRepository.findById(postId).orElseThrow(
                () -> {
                    log.warn("Post with id {} not found", postId);
                    return new PostNotFoundException(postId);
                }
        );
    }

}
