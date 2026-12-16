package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.common.global_dto.PageResponse;
import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.domain.RouteMedia;
import com.hush0k.shareRoute.route.internal.dto.request.RouteCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.RouteUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteRatingDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteResponseDto;
import com.hush0k.shareRoute.route.internal.exception.InvalidRouteDatesException;
import com.hush0k.shareRoute.route.internal.mapper.RouteMapper;
import com.hush0k.shareRoute.route.internal.repository.RouteMediaRepository;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import org.springframework.context.ApplicationEventPublisher;
import com.hush0k.shareRoute.common.event.EntityDeletedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class RouteService {

    private final RouteRepository routeRepository;
    private final RouteMapper routeMapper;
    private final RouteAccessService routeAccessService;
    private final UserLookupPort userLookupPort;
    private final GeographyLookupPort geographyLookupPort;
    private final RouteMediaRepository routeMediaRepository;
    private final ImageStorage imageStorage;
    private final RouteRatingService routeRatingService;
    private final ApplicationEventPublisher eventPublisher;

    public RouteResponseDto createRoute(RouteCreateDto dto, UUID userId) {
        UserBriefDto author = userLookupPort.getUserById(userId);
        if (dto.clientId() != null) {
            Optional<Route> existing = routeRepository.findByUserIdAndClientId(userId, dto.clientId());
            if (existing.isPresent()) {
                log.info("Route with clientId {} already exists, returning it", dto.clientId());
                return toResponse(existing.get(), author, userId);
            }
        }
        validateDates(dto.startedAt(), dto.endedAt());

        Route route = routeMapper.toRoute(dto, userId);
        route.setCountryId(geographyLookupPort.resolveCountryId(dto.countryId(), dto.cityId()));
        Route saved = routeRepository.save(route);
        if (saved.getStatus() == PublicationStatus.PUBLISHED) {
            eventPublisher.publishEvent(ExpEvent.award(userId, ExpReward.ROUTE_CREATED));
        }
        return routeMapper.toRouteResponseDto(saved, author, 0.0, 0, null);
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
        return toResponse(routeRepository.save(route), author, userId);
    }

    /** Draft -> published. Idempotent for an already published route (no second exp reward). */
    public RouteResponseDto publishRoute(UUID routeId, UUID userId) {
        Route route = routeAccessService.getOwnedRoute(routeId, userId);
        if (route.getStatus() != PublicationStatus.PUBLISHED) {
            route.setStatus(PublicationStatus.PUBLISHED);
            eventPublisher.publishEvent(ExpEvent.award(userId, ExpReward.ROUTE_CREATED));
        }
        return toResponse(routeRepository.save(route), userLookupPort.getUserById(userId), userId);
    }

    public void deleteRoute(UUID routeId, UUID userId) {
        Route route = routeAccessService.getOwnedRoute(routeId, userId);
        List<String> urls = routeMediaRepository.findByRouteIdOrderByPositionAsc(routeId).stream()
                .map(RouteMedia::getFullUrl)
                .toList();
        boolean wasPublished = route.getStatus() == PublicationStatus.PUBLISHED;
        routeRepository.delete(route);
        if (wasPublished) {
            eventPublisher.publishEvent(ExpEvent.revoke(userId, ExpReward.ROUTE_CREATED));
        }
        eventPublisher.publishEvent(new EntityDeletedEvent(userId, EntityDeletedEvent.Type.ROUTE, routeId));
        imageStorage.deleteAfterCommit(urls);
    }

    @Transactional(readOnly = true)
    public RouteResponseDto getRoute(UUID routeId, UUID viewerId) {
        Route route = routeAccessService.getRoute(routeId);
        return toResponse(route, userLookupPort.getUserById(route.getUserId()), viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<RouteResponseDto> getRoutes(Pageable pageable, UUID viewerId) {
        return toPageResponse(routeRepository.findByStatus(PublicationStatus.PUBLISHED, pageable), viewerId);
    }

    @Transactional(readOnly = true)
    public PageResponse<RouteResponseDto> getRoutesByUser(UUID userId, Pageable pageable, UUID viewerId) {
        userLookupPort.getUserById(userId);
        // other people see only published routes; the author sees drafts too
        Page<Route> routes = userId.equals(viewerId)
                ? routeRepository.findByUserId(userId, pageable)
                : routeRepository.findByUserIdAndStatus(userId, PublicationStatus.PUBLISHED, pageable);
        return toPageResponse(routes, viewerId);
    }

    /** The caller's own drafts. */
    @Transactional(readOnly = true)
    public PageResponse<RouteResponseDto> getMyDrafts(Pageable pageable, UUID userId) {
        return toPageResponse(routeRepository.findByUserIdAndStatus(userId, PublicationStatus.DRAFTED, pageable), userId);
    }

    private RouteResponseDto toResponse(Route route, UserBriefDto author, UUID viewerId) {
        RouteRatingDto rating = routeRatingService.getRating(route.getId(), viewerId);
        return routeMapper.toRouteResponseDto(route, author, rating.average(), rating.ratingsCount(), rating.myRating());
    }

    private PageResponse<RouteResponseDto> toPageResponse(Page<Route> routes, UUID viewerId) {
        List<UUID> authorIds = routes.stream().map(Route::getUserId).distinct().toList();
        Map<UUID, UserBriefDto> authors = userLookupPort.findBriefByUserId(authorIds).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        Map<UUID, RouteRatingDto> ratings = routeRatingService.ratingsFor(routes.stream().map(Route::getId).toList(), viewerId);
        return PageResponse.of(routes.map(r -> {
            RouteRatingDto rating = ratings.get(r.getId());
            return routeMapper.toRouteResponseDto(r, authors.get(r.getUserId()),
                    rating.average(), rating.ratingsCount(), rating.myRating());
        }));
    }

    private void validateDates(LocalDate startedAt, LocalDate endedAt) {
        if (startedAt != null && endedAt != null && endedAt.isBefore(startedAt)) {
            throw new InvalidRouteDatesException();
        }
    }
}
