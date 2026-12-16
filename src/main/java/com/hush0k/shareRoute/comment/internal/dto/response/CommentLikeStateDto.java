package com.hush0k.shareRoute.comment.internal.dto.response;

import java.util.UUID;

public record CommentLikeStateDto(UUID commentId, boolean liked, long likesCount) {}
