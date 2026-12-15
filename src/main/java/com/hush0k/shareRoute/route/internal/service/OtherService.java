package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Other;
import com.hush0k.shareRoute.route.internal.dto.request.OtherCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.OtherUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.OtherResponseDto;
import com.hush0k.shareRoute.route.internal.exception.RoutePointNotFoundException;
import com.hush0k.shareRoute.route.internal.mapper.OtherMapper;
import com.hush0k.shareRoute.route.internal.repository.OtherRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class OtherService {

    private final OtherRepository otherRepository;
    private final OtherMapper otherMapper;
    private final RouteAccessService routeAccessService;

    public OtherResponseDto createOther(UUID routeId, OtherCreateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Other other = otherMapper.toOther(dto, routeId);
        return otherMapper.toOtherResponseDto(otherRepository.save(other));
    }

    @Transactional(readOnly = true)
    public List<OtherResponseDto> getOthers(UUID routeId) {
        routeAccessService.getRoute(routeId);
        return otherRepository.findByRouteIdOrderByCreatedAtAsc(routeId).stream()
                .map(otherMapper::toOtherResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public OtherResponseDto getOther(UUID routeId, UUID otherId) {
        routeAccessService.getRoute(routeId);
        return otherMapper.toOtherResponseDto(findOther(routeId, otherId));
    }

    public OtherResponseDto updateOther(UUID routeId, UUID otherId, OtherUpdateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Other other = findOther(routeId, otherId);
        otherMapper.updateOtherFromDto(dto, other);
        return otherMapper.toOtherResponseDto(otherRepository.save(other));
    }

    public void deleteOther(UUID routeId, UUID otherId, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        otherRepository.delete(findOther(routeId, otherId));
    }

    private Other findOther(UUID routeId, UUID otherId) {
        return otherRepository.findByIdAndRouteId(otherId, routeId).orElseThrow(() -> {
            log.warn("Other {} not found in route {}", otherId, routeId);
            return new RoutePointNotFoundException(otherId, routeId);
        });
    }
}
