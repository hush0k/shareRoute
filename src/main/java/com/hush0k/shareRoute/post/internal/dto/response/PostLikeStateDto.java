package com.hush0k.shareRoute.post.internal.dto.response;

import java.util.UUID;

public record PostLikeStateDto(UUID postId, boolean liked, long likesCount) {}
