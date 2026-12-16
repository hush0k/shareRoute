package com.hush0k.shareRoute.comment.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CommentCreateDto(

        @NotBlank
        @Size(max = 2000)
        String content,

        /** Comment being replied to; omit for a top-level comment. */
        UUID parentId

) {}
