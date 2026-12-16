package com.hush0k.shareRoute.search.internal.service;

import com.hush0k.shareRoute.followers.FollowersLookupPort;
import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.geography.PlaceHit;
import com.hush0k.shareRoute.geography.PlaceSearchResult;
import com.hush0k.shareRoute.geography.PlaceType;
import com.hush0k.shareRoute.route.RouteLookupPort;
import com.hush0k.shareRoute.route.RouteSummaryPage;
import com.hush0k.shareRoute.search.internal.dto.PersonHitDto;
import com.hush0k.shareRoute.search.internal.dto.PlaceHitDto;
import com.hush0k.shareRoute.search.internal.dto.RouteHitDto;
import com.hush0k.shareRoute.search.internal.dto.SearchResponseDto;
import com.hush0k.shareRoute.search.internal.dto.SearchSection;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.user.UserSearchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final UserLookupPort userLookup;
    private final RouteLookupPort routeLookup;
    private final GeographyLookupPort geographyLookup;
    private final FollowersLookupPort followersLookup;

    public SearchResponseDto search(UUID currentUserId, String query, String language, int limit) {
        if (query.isBlank()) {
            return new SearchResponseDto(empty(), empty(), empty());
        }
        return new SearchResponseDto(people(currentUserId, query, limit), routes(query, limit), places(query, language, limit));
    }

    private static <T> SearchSection<T> empty() {
        return new SearchSection<>(List.of(), 0);
    }

    private SearchSection<PersonHitDto> people(UUID currentUserId, String query, int limit) {
        UserSearchResult found = userLookup.searchUsers(query, limit);
        Set<UUID> followed = followersLookup.followedAmong(currentUserId, found.items().stream().map(UserBriefDto::id).toList());
        List<PersonHitDto> items = found.items().stream()
                .map(u -> new PersonHitDto(u.id(), u.firstName(), u.lastName(), u.nickname(), u.avatar(), u.rankId(),
                        followed.contains(u.id())))
                .toList();
        return new SearchSection<>(items, found.total());
    }

    private SearchSection<RouteHitDto> routes(String query, int limit) {
        RouteSummaryPage found = routeLookup.searchRoutes(query, limit);
        List<RouteHitDto> items = found.items().stream()
                .map(r -> new RouteHitDto(r.id(), r.name(), r.userId(), r.distanceKilometers(), r.durationDays(),
                        r.coverUrl(), r.coverThumbUrl(), r.ratingAverage(), r.ratingsCount(), r.commentsCount()))
                .toList();
        return new SearchSection<>(items, found.total());
    }

    private SearchSection<PlaceHitDto> places(String query, String language, int limit) {
        PlaceSearchResult found = geographyLookup.searchPlaces(query, language, limit);
        Map<UUID, Long> byCountry = routeLookup.countByCountryIds(idsOf(found, PlaceType.COUNTRY));
        Map<UUID, Long> byCity = routeLookup.countByCityIds(idsOf(found, PlaceType.CITY));
        List<PlaceHitDto> items = found.items().stream()
                .map(p -> new PlaceHitDto(p.id(), p.type(), p.name(), p.countryName(),
                        (p.type() == PlaceType.COUNTRY ? byCountry : byCity).getOrDefault(p.id(), 0L)))
                .toList();
        return new SearchSection<>(items, found.total());
    }

    private static List<UUID> idsOf(PlaceSearchResult found, PlaceType type) {
        return found.items().stream().filter(p -> p.type() == type).map(PlaceHit::id).toList();
    }
}
