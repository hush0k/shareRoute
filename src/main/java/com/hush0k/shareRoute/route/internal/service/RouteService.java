package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.domain.RouteMedia;
import com.hush0k.shareRoute.route.internal.dto.request.RouteCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.RouteUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteResponseDto;
import com.hush0k.shareRoute.route.internal.exception.InvalidRouteDatesException;
import com.hush0k.shareRoute.route.internal.mapper.RouteMapper;
import com.hush0k.shareRoute.route.internal.repository.RouteMediaRepository;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteMapper routeMapper;
    private final RouteAccessService routeAccessService;
    private final UserLookupPort userLookupPort;
    private final GeographyLookupPort geographyLookupPort;
    private final RouteMediaRepository routeMediaRepository;
    private final ImageStorage imageStorage;

    public RouteResponseDto createRoute(RouteCreateDto dto, UUID userId) {
        validateDates(dto.startedAt(), dto.endedAt());
        UserBriefDto author = userLookupPort.getUserById(userId);

        Route route = routeMapper.toRoute(dto, userId);
        route.setCountryId(geographyLookupPort.resolveCountryId(dto.countryId(), dto.cityId()));
        return routeMapper.toRouteResponseDto(routeRepository.save(route), author);
    }

    public RouteResponseDto updateRoute(UUID routeId, RouteUpdateDto dto, UUID userId) {
        Route route = routeAccessService.getOwnedRoute(routeId, userId);
        UserBriefDto author = userLookupPort.getUserById(userId);

        UUID resolvedCountryId = null;
        boolean geographyChanged = dto.cityId() != null || dto.countryId() != null;
        if (geographyChanged) {
            // a new city alone re-derives the country; a new country alone is checked against the stored city
            UUID cityId = dto.cityId() != null ? dto.cityId() : route.getCityId();
            UUID countryId = dto.countryId() != null ? dto.countryId()
                    : (dto.cityId() != null ? null : route.getCountryId());
            resolvedCountryId = geographyLookupPort.resolveCountryId(countryId, cityId);
        }

        routeMapper.updateRouteFromDto(dto, route);
        if (geographyChanged) {
            route.setCountryId(resolvedCountryId);
        }
        validateDates(route.getStartedAt(), route.getEndedAt());
        return routeMapper.toRouteResponseDto(routeRepository.save(route), author);
    }

    public void deleteRoute(UUID routeId, UUID userId) {
        Route route = routeAccessService.getOwnedRoute(routeId, userId);
        List<String> urls = routeMediaRepository.findByRouteIdOrderByPositionAsc(routeId).stream()
                .map(RouteMedia::getFullUrl)
                .toList();
        routeRepository.delete(route);
        imageStorage.deleteAfterCommit(urls);
    }

    @Transactional(readOnly = true)
    public RouteResponseDto getRoute(UUID routeId) {
        Route route = routeAccessService.getRoute(routeId);
        return routeMapper.toRouteResponseDto(route, userLookupPort.getUserById(route.getUserId()));
    }

    @Transactional(readOnly = true)
    public PageResponse<RouteResponseDto> getRoutes(Pageable pageable) {
        return toPageResponse(routeRepository.findAll(pageable));
    }

    @Transactional(readOnly = true)
    public PageResponse<RouteResponseDto> getRoutesByUser(UUID userId, Pageable pageable) {
        userLookupPort.getUserById(userId);
        return toPageResponse(routeRepository.findByUserId(userId, pageable));
    }

    private PageResponse<RouteResponseDto> toPageResponse(Page<Route> routes) {
        List<UUID> authorIds = routes.stream().map(Route::getUserId).distinct().toList();
        Map<UUID, UserBriefDto> authors = userLookupPort.findBriefByUserId(authorIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        return PageResponse.of(routes.map(r -> routeMapper.toRouteResponseDto(r, authors.get(r.getUserId()))));
    }

    private void validateDates(LocalDate startedAt, LocalDate endedAt) {
        if (startedAt != null && endedAt != null && endedAt.isBefore(startedAt)) {
            throw new InvalidRouteDatesException();
        }
    }
}
