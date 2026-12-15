package com.hush0k.shareRoute.post;

public interface PostLookupPort {
    /** Newest posts that have at least one photo; {@code page} is zero-based. */
    PostTilePage latestPostsWithPhotos(int page, int size);
}
