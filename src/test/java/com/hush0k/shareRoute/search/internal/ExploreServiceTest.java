package com.hush0k.shareRoute.search.internal;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.post.PostTile;
import com.hush0k.shareRoute.post.PostTilePage;
import com.hush0k.shareRoute.route.RouteLookupPort;
import com.hush0k.shareRoute.route.RouteSummary;
import com.hush0k.shareRoute.route.RouteSummaryPage;
import com.hush0k.shareRoute.search.internal.dto.ExploreTileDto;
import com.hush0k.shareRoute.search.internal.dto.ExploreTileDto.ExploreTileType;
import com.hush0k.shareRoute.search.internal.service.ExploreService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExploreServiceTest {

    @Mock RouteLookupPort routeLookup;
    @Mock PostLookupPort postLookup;

    @InjectMocks ExploreService service;

    private static RouteSummary route() {
        return new RouteSummary(UUID.randomUUID(), "Charyn", UUID.randomUUID(), null, 3, "full", "thumb", 4.5, 2, 0);
    }

    private static PostTile post(int photos) {
        return new PostTile(UUID.randomUUID(), UUID.randomUUID(), "full", "thumb", photos, 0);
    }

    @Test
    void mixesOneRouteWithTwoPostsAndAsksForTheMatchingPageSizes() {
        when(routeLookup.latestRoutes(0, 5)).thenReturn(new RouteSummaryPage(List.of(route(), route()), 7, 2));
        when(postLookup.latestPostsWithPhotos(0, 10)).thenReturn(new PostTilePage(List.of(post(1), post(4), post(1)), 30, 3));

        PageResponse<ExploreTileDto> result = service.explore(0, 15);

        assertThat(result.content()).extracting(ExploreTileDto::type).containsExactly(
                ExploreTileType.ROUTE, ExploreTileType.POST, ExploreTileType.POST,
                ExploreTileType.ROUTE, ExploreTileType.POST);
        assertThat(result.content().get(2).photosCount()).isEqualTo(4);
        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.totalElements()).isEqualTo(37);
    }
}
