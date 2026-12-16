package com.hush0k.shareRoute.post.internal.dto.response;

import java.util.UUID;

public record PostSaveStateDto(UUID postId, boolean saved) {}
