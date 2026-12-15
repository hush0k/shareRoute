package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.geography.GeographyLookupPort;
import com.hush0k.shareRoute.route.internal.domain.Transportation;
import com.hush0k.shareRoute.route.internal.dto.request.TransportationCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.TransportationUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.TransportationResponseDto;
import com.hush0k.shareRoute.route.internal.exception.RoutePointNotFoundException;
import com.hush0k.shareRoute.route.internal.mapper.TransportationMapper;
import com.hush0k.shareRoute.route.internal.repository.TransportationRepository;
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
public class TransportationService {

    private final TransportationRepository transportationRepository;
    private final TransportationMapper transportationMapper;
    private final RouteAccessService routeAccessService;
    private final GeographyLookupPort geographyLookupPort;

    public TransportationResponseDto createTransportation(UUID routeId, TransportationCreateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        validateCities(dto.cityFromId(), dto.cityToId());
        Transportation transportation = transportationMapper.toTransportation(dto, routeId);
        return transportationMapper.toTransportationResponseDto(transportationRepository.save(transportation));
    }

    @Transactional(readOnly = true)
    public List<TransportationResponseDto> getTransportations(UUID routeId) {
        routeAccessService.getRoute(routeId);
        return transportationRepository.findByRouteIdOrderByCreatedAtAsc(routeId).stream()
                .map(transportationMapper::toTransportationResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TransportationResponseDto getTransportation(UUID routeId, UUID transportationId) {
        routeAccessService.getRoute(routeId);
        return transportationMapper.toTransportationResponseDto(findTransportation(routeId, transportationId));
    }

    public TransportationResponseDto updateTransportation(UUID routeId, UUID transportationId, TransportationUpdateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        validateCities(dto.cityFromId(), dto.cityToId());
        Transportation transportation = findTransportation(routeId, transportationId);
        transportationMapper.updateTransportationFromDto(dto, transportation);
        return transportationMapper.toTransportationResponseDto(transportationRepository.save(transportation));
    }

    public void deleteTransportation(UUID routeId, UUID transportationId, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        transportationRepository.delete(findTransportation(routeId, transportationId));
    }

    private Transportation findTransportation(UUID routeId, UUID transportationId) {
        return transportationRepository.findByIdAndRouteId(transportationId, routeId).orElseThrow(() -> {
            log.warn("Transportation {} not found in route {}", transportationId, routeId);
            return new RoutePointNotFoundException(transportationId, routeId);
        });
    }

    private void validateCities(UUID cityFromId, UUID cityToId) {
        if (cityFromId != null) {
            geographyLookupPort.resolveCountryId(null, cityFromId);
        }
        if (cityToId != null) {
            geographyLookupPort.resolveCountryId(null, cityToId);
        }
    }
}
