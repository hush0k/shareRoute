package com.hush0k.shareRoute.search.internal.dto;

import java.util.List;

/** The first matches of one kind plus the total number of matches (for the tab counters). */
public record SearchSection<T>(List<T> items, long total) {}
