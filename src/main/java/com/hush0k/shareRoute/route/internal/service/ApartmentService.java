package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Apartment;
import com.hush0k.shareRoute.route.internal.dto.request.ApartmentCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.ApartmentUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.ApartmentResponseDto;
import com.hush0k.shareRoute.route.internal.exception.RoutePointNotFoundException;
import com.hush0k.shareRoute.route.internal.mapper.ApartmentMapper;
import com.hush0k.shareRoute.route.internal.repository.ApartmentRepository;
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
public class ApartmentService {

    private final ApartmentRepository apartmentRepository;
    private final ApartmentMapper apartmentMapper;
    private final RouteAccessService routeAccessService;

    public ApartmentResponseDto createApartment(UUID routeId, ApartmentCreateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Apartment apartment = apartmentMapper.toApartment(dto, routeId);
        return apartmentMapper.toApartmentResponseDto(apartmentRepository.save(apartment));
    }

    @Transactional(readOnly = true)
    public List<ApartmentResponseDto> getApartments(UUID routeId) {
        routeAccessService.getRoute(routeId);
        return apartmentRepository.findByRouteIdOrderByCreatedAtAsc(routeId).stream()
                .map(apartmentMapper::toApartmentResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ApartmentResponseDto getApartment(UUID routeId, UUID apartmentId) {
        routeAccessService.getRoute(routeId);
        return apartmentMapper.toApartmentResponseDto(findApartment(routeId, apartmentId));
    }

    public ApartmentResponseDto updateApartment(UUID routeId, UUID apartmentId, ApartmentUpdateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Apartment apartment = findApartment(routeId, apartmentId);
        apartmentMapper.updateApartmentFromDto(dto, apartment);
        return apartmentMapper.toApartmentResponseDto(apartmentRepository.save(apartment));
    }

    public void deleteApartment(UUID routeId, UUID apartmentId, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        apartmentRepository.delete(findApartment(routeId, apartmentId));
    }

    private Apartment findApartment(UUID routeId, UUID apartmentId) {
        return apartmentRepository.findByIdAndRouteId(apartmentId, routeId).orElseThrow(() -> {
            log.warn("Apartment {} not found in route {}", apartmentId, routeId);
            return new RoutePointNotFoundException(apartmentId, routeId);
        });
    }
}
