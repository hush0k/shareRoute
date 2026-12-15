package com.hush0k.shareRoute.route;

import java.util.List;

public record RouteSummaryPage(List<RouteSummary> items, long total, int totalPages) {}
