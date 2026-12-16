package com.hush0k.shareRoute.comment.internal.dto.response;

import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.util.UUID;

public record CommentResponseDto(

        UUID id,
        UUID clientId,
        UUID postId,
        /** Top-level comment this one replies to; null for top-level comments. */
        UUID parentId,
        UserBriefDto user,
        String content,
        /** Number of replies; always 0 for replies themselves. */
        long repliesCount,
        long likesCount,
        /** Whether the caller has liked this comment. */
        boolean likedByMe,
        Instant createdAt,
        Instant updatedAt

) {}
