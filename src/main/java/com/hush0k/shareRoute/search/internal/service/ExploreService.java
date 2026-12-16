package com.hush0k.shareRoute.search.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.post.PostTile;
import com.hush0k.shareRoute.post.PostTilePage;
import com.hush0k.shareRoute.route.RouteLookupPort;
import com.hush0k.shareRoute.route.RouteSummary;
import com.hush0k.shareRoute.route.RouteSummaryPage;
import com.hush0k.shareRoute.search.internal.dto.ExploreTileDto;
import com.hush0k.shareRoute.search.internal.dto.ExploreTileDto.ExploreTileType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExploreService {

    // One route per three tiles, the rest are posts
    private static final int ROUTE_SHARE = 3;

    private final RouteLookupPort routeLookup;
    private final PostLookupPort postLookup;

    public PageResponse<ExploreTileDto> explore(int page, int size) {
        int routesSize = Math.max(1, size / ROUTE_SHARE);
        int postsSize = Math.max(1, size - routesSize);
        RouteSummaryPage routes = routeLookup.latestRoutes(page, routesSize);
        PostTilePage posts = postLookup.latestPostsWithPhotos(page, postsSize);

        List<ExploreTileDto> tiles = mix(routes.items(), posts.items());
        return new PageResponse<>(tiles, page, size, routes.total() + posts.total(),
                Math.max(routes.totalPages(), posts.totalPages()));
    }

    // Route, post, post, route, ...; whichever list is longer fills the tail
    static List<ExploreTileDto> mix(List<RouteSummary> routes, List<PostTile> posts) {
        List<ExploreTileDto> tiles = new ArrayList<>();
        int r = 0;
        int p = 0;
        while (r < routes.size() || p < posts.size()) {
            if (r < routes.size()) {
                RouteSummary route = routes.get(r++);
                tiles.add(new ExploreTileDto(ExploreTileType.ROUTE, route.id(), route.userId(), route.name(),
                        route.durationDays(), route.coverUrl(), route.coverThumbUrl(), route.coverUrl() == null ? 0 : 1,
                        route.ratingAverage(), route.ratingsCount(),
                        route.commentsCount()));
            }
            for (int i = 0; i < 2 && p < posts.size(); i++) {
                PostTile post = posts.get(p++);
                tiles.add(new ExploreTileDto(ExploreTileType.POST, post.id(), post.userId(), null, null,
                        post.coverUrl(), post.coverThumbUrl(), post.photosCount(), null, null,
                        post.commentsCount()));
            }
        }
        return tiles;
    }
}
