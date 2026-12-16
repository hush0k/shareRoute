package com.hush0k.shareRoute.post;

import java.util.UUID;

/** A post reduced to what the explore mosaic needs. */
public record PostTile(UUID id, UUID userId, String coverUrl, String coverThumbUrl, int photosCount, long commentsCount) {}
