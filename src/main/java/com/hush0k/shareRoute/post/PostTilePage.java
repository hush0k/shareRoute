package com.hush0k.shareRoute.post;

import java.util.List;

public record PostTilePage(List<PostTile> items, long total, int totalPages) {}
