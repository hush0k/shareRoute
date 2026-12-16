package com.hush0k.shareRoute.post.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.post.internal.dto.request.PostCreateDto;
import com.hush0k.shareRoute.post.internal.dto.request.PostUpdateDto;
import com.hush0k.shareRoute.post.internal.dto.response.PostResponseDto;
import com.hush0k.shareRoute.post.internal.dto.response.PostLikeStateDto;
import com.hush0k.shareRoute.post.internal.service.PostLikeService;
import com.hush0k.shareRoute.post.internal.service.PostSaveService;
import com.hush0k.shareRoute.post.internal.dto.response.PostSaveStateDto;
import com.hush0k.shareRoute.post.internal.service.PostService;
import com.hush0k.shareRoute.auth.AuthenticatedUser;
import com.hush0k.shareRoute.user.UserBriefDto;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PutMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/post")
@RequiredArgsConstructor
@Tag(name = "Post", description = "Post model management")
public class PostController {

    private final PostService postService;
    private final PostLikeService postLikeService;
    private final PostSaveService postSaveService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a post model (JSON; photos, if any, are already uploaded urls)")
    public ResponseEntity<PostResponseDto> createPost(
            @Valid @RequestBody PostCreateDto postCreateDto,
            @Parameter(hidden = true)@CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.createPost(postCreateDto, userId));
    }

    @GetMapping("/drafts")
    @Operation(summary = "Get your own drafts (posts with status DRAFTED)")
    public ResponseEntity<PageResponse<PostResponseDto>> getMyDrafts(
            Pageable pageable,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.getMyDrafts(pageable, userId));
    }

    @PutMapping("/{postId}/publish")
    @Operation(summary = "Publish a draft", description = "Idempotent: publishing an already published post changes nothing. "
            + "The post needs a city and a country (400 POST_NOT_PUBLISHABLE otherwise).")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Post belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostResponseDto> publishPost(
            @PathVariable UUID postId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.publishPost(postId, userId));
    }

    @GetMapping("/{postId}")
    @Operation(summary = "Get a post by id", description = "A draft is returned only to its author (404 for everyone else)")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostResponseDto> getPost(
            @PathVariable UUID postId
    ) {
        return ResponseEntity.ok(postService.getPost(postId, viewerId()));
    }

    @GetMapping
    @Operation(summary = "Get all posts")
    public ResponseEntity<PageResponse<PostResponseDto>> getPosts(
            Pageable pageable
    ) {
        return ResponseEntity.ok(postService.getPosts(pageable, viewerId()));
    }

    @PatchMapping("/{postId}")
    @Operation(summary = "Update a post model")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Post belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostResponseDto> updatePost(
            @PathVariable UUID postId,
            @Valid @RequestBody PostUpdateDto postUpdateDto,
            @Parameter(hidden = true)@CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.updatePost(postId, postUpdateDto, userId));
    }

    @DeleteMapping("/{postId}")
    @Operation(summary = "Delete a post model")
    @ApiResponse(responseCode = "204", description = "Post deleted")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Post belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> deletePost(
            @PathVariable UUID postId,
            @Parameter(hidden = true)@CurrentUser UUID userId
    ) {
        postService.deletePost(postId, userId);
        return ResponseEntity.noContent().build();
    }


    @PostMapping(value = "/{postId}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload photos to a post (auto-compressed to thumb + Full HD, up to 10 per post)")
    @ApiResponse(responseCode = "400", description = "Invalid image or too many images",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostResponseDto> addImages(
            @PathVariable UUID postId,
            @RequestParam("files") List<MultipartFile> files,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.addImages(postId, files, userId));
    }

    @DeleteMapping("/{postId}/images")
    @Operation(summary = "Remove a photo from a post (also deletes it from storage)")
    @ApiResponse(responseCode = "404", description = "Post or image not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostResponseDto> removeImage(
            @PathVariable UUID postId,
            @RequestParam("url") String url,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.removeImage(postId, url, userId));
    }

    @PutMapping("/{postId}/like")
    @Operation(summary = "Like a post", description = "Idempotent: liking an already liked post changes nothing")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostLikeStateDto> likePost(
            @PathVariable UUID postId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postLikeService.like(postId, userId));
    }

    @DeleteMapping("/{postId}/like")
    @Operation(summary = "Remove your like from a post", description = "Idempotent: succeeds even if the post was not liked")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostLikeStateDto> unlikePost(
            @PathVariable UUID postId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postLikeService.unlike(postId, userId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Create a post together with its photos, atomically",
            description = "multipart/form-data: part 'post' = PostCreateDto as application/json, part 'files' = photos "
                    + "(repeatable, up to 10 in total with imgUrls). If any photo is rejected (400 INVALID_IMAGE, 413, "
                    + "503) the post is NOT created.")
    @ApiResponse(responseCode = "400", description = "Invalid image or too many images; nothing was created",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostResponseDto> createPostWithImages(
            @Valid @RequestPart("post") PostCreateDto postCreateDto,
            @RequestPart(value = "files", required = false) List<MultipartFile> files,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postService.createPost(postCreateDto, files, userId));
    }

    @PutMapping("/{postId}/save")
    @Operation(summary = "Save (bookmark) a post", description = "Idempotent: saving an already saved post changes nothing")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostSaveStateDto> savePost(
            @PathVariable UUID postId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postSaveService.save(postId, userId));
    }

    @DeleteMapping("/{postId}/save")
    @Operation(summary = "Remove a post from your saved", description = "Idempotent: succeeds even if the post was not saved")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PostSaveStateDto> unsavePost(
            @PathVariable UUID postId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(postSaveService.unsave(postId, userId));
    }

    @GetMapping("/{postId}/likes")
    @Operation(summary = "Get the users who liked a post (newest first by default paging order)")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<UserBriefDto>> getLikes(
            @PathVariable UUID postId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(postLikeService.getLikers(postId, pageable));
    }

    /** Viewer id for public endpoints: null when the caller is anonymous. */
    private static UUID viewerId() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getPrincipal() instanceof AuthenticatedUser u ? u.userId() : null;
    }
}
