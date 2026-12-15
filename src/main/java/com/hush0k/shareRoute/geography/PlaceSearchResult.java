package com.hush0k.shareRoute.geography;

import java.util.List;

public record PlaceSearchResult(List<PlaceHit> items, long total) {}
