package com.hush0k.shareRoute.comment.internal.controller;

import com.hush0k.shareRoute.auth.CurrentUser;
import com.hush0k.shareRoute.comment.internal.dto.request.CommentCreateDto;
import com.hush0k.shareRoute.comment.internal.dto.request.CommentUpdateDto;
import com.hush0k.shareRoute.comment.internal.dto.response.CommentResponseDto;
import com.hush0k.shareRoute.comment.internal.service.CommentService;
import com.hush0k.shareRoute.common.exception.ErrorResponse;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Comment", description = "Comments on posts and replies to comments")
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/post/{postId}/comments")
    @Operation(summary = "Comment on a post or reply to a comment",
            description = "Pass parentId to reply. Replies are one level deep: replying to a reply attaches to its top-level comment")
    @ApiResponse(responseCode = "404", description = "Post or parent comment not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid content or parent belongs to another post",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<CommentResponseDto> create(
            @PathVariable UUID postId,
            @Valid @RequestBody CommentCreateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.create(postId, dto, userId));
    }

    @GetMapping("/post/{postId}/comments")
    @Operation(summary = "Top-level comments of a post (newest first by default), with repliesCount")
    @ApiResponse(responseCode = "404", description = "Post not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<CommentResponseDto>> getComments(
            @PathVariable UUID postId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(commentService.getPostComments(postId, pageable));
    }

    @GetMapping("/comment/{commentId}/replies")
    @Operation(summary = "Replies to a comment (oldest first by default)")
    @ApiResponse(responseCode = "404", description = "Comment not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<PageResponse<CommentResponseDto>> getReplies(
            @PathVariable UUID commentId,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return ResponseEntity.ok(commentService.getReplies(commentId, pageable));
    }

    @PatchMapping("/comment/{commentId}")
    @Operation(summary = "Edit your comment")
    @ApiResponse(responseCode = "404", description = "Comment not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Comment belongs to another user",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<CommentResponseDto> update(
            @PathVariable UUID commentId,
            @Valid @RequestBody CommentUpdateDto dto,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        return ResponseEntity.ok(commentService.update(commentId, dto, userId));
    }

    @DeleteMapping("/comment/{commentId}")
    @Operation(summary = "Delete a comment with its replies",
            description = "Allowed for the comment author and the author of the post")
    @ApiResponse(responseCode = "204", description = "Comment deleted")
    @ApiResponse(responseCode = "404", description = "Comment not found",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "403", description = "Neither comment nor post author",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public ResponseEntity<Void> delete(
            @PathVariable UUID commentId,
            @Parameter(hidden = true) @CurrentUser UUID userId
    ) {
        commentService.delete(commentId, userId);
        return ResponseEntity.noContent().build();
    }
}
