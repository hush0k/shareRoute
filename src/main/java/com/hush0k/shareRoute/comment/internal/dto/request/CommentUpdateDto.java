package com.hush0k.shareRoute.comment.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentUpdateDto(

        @NotBlank
        @Size(max = 2000)
        String content

) {}
