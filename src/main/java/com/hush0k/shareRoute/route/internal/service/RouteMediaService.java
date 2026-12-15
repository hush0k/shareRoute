package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.media.ImageFolder;
import com.hush0k.shareRoute.media.ImageStorage;
import com.hush0k.shareRoute.media.StoredImage;
import com.hush0k.shareRoute.route.internal.domain.RouteMedia;
import com.hush0k.shareRoute.route.internal.dto.response.RouteMediaResponseDto;
import com.hush0k.shareRoute.route.internal.exception.RouteMediaNotFoundException;
import com.hush0k.shareRoute.route.internal.mapper.RouteMediaMapper;
import com.hush0k.shareRoute.route.internal.repository.RouteMediaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class RouteMediaService {

    private final RouteMediaRepository routeMediaRepository;
    private final RouteMediaMapper routeMediaMapper;
    private final RouteAccessService routeAccessService;
    private final ImageStorage imageStorage;

    /** Загружает фото (thumb + Full HD) и добавляет в конец списка медиа маршрута. */
    public List<RouteMediaResponseDto> addMedia(UUID routeId, List<MultipartFile> files, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        List<StoredImage> stored = imageStorage.uploadAll(files, ImageFolder.ROUTES, userId);
        int position = routeMediaRepository.nextPosition(routeId);
        List<RouteMedia> items = new ArrayList<>();
        for (StoredImage img : stored) {
            RouteMedia media = new RouteMedia();
            media.setRouteId(routeId);
            media.setFullUrl(img.fullUrl());
            media.setThumbUrl(img.thumbUrl());
            media.setPosition(position++);
            items.add(media);
        }
        return routeMediaRepository.saveAll(items).stream()
                .map(routeMediaMapper::toRouteMediaResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RouteMediaResponseDto> getMedia(UUID routeId) {
        routeAccessService.getRoute(routeId);
        return routeMediaRepository.findByRouteIdOrderByPositionAsc(routeId).stream()
                .map(routeMediaMapper::toRouteMediaResponseDto)
                .toList();
    }

    public void deleteMedia(UUID routeId, UUID routeMediaId, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        RouteMedia media = routeMediaRepository.findByIdAndRouteId(routeMediaId, routeId).orElseThrow(() -> {
            log.warn("Route media {} not found in route {}", routeMediaId, routeId);
            return new RouteMediaNotFoundException(routeMediaId, routeId);
        });
        routeMediaRepository.delete(media);
        imageStorage.deleteAfterCommit(List.of(media.getFullUrl()));
    }
}
