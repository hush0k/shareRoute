package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Food;
import com.hush0k.shareRoute.route.internal.dto.request.FoodCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.FoodUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.FoodResponseDto;
import com.hush0k.shareRoute.route.internal.exception.RoutePointNotFoundException;
import com.hush0k.shareRoute.route.internal.mapper.FoodMapper;
import com.hush0k.shareRoute.route.internal.repository.FoodRepository;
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
public class FoodService {

    private final FoodRepository foodRepository;
    private final FoodMapper foodMapper;
    private final RouteAccessService routeAccessService;

    public FoodResponseDto createFood(UUID routeId, FoodCreateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Food food = foodMapper.toFood(dto, routeId);
        return foodMapper.toFoodResponseDto(foodRepository.save(food));
    }

    @Transactional(readOnly = true)
    public List<FoodResponseDto> getFoods(UUID routeId) {
        routeAccessService.getRoute(routeId);
        return foodRepository.findByRouteIdOrderByCreatedAtAsc(routeId).stream()
                .map(foodMapper::toFoodResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public FoodResponseDto getFood(UUID routeId, UUID foodId) {
        routeAccessService.getRoute(routeId);
        return foodMapper.toFoodResponseDto(findFood(routeId, foodId));
    }

    public FoodResponseDto updateFood(UUID routeId, UUID foodId, FoodUpdateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Food food = findFood(routeId, foodId);
        foodMapper.updateFoodFromDto(dto, food);
        return foodMapper.toFoodResponseDto(foodRepository.save(food));
    }

    public void deleteFood(UUID routeId, UUID foodId, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        foodRepository.delete(findFood(routeId, foodId));
    }

    private Food findFood(UUID routeId, UUID foodId) {
        return foodRepository.findByIdAndRouteId(foodId, routeId).orElseThrow(() -> {
            log.warn("Food {} not found in route {}", foodId, routeId);
            return new RoutePointNotFoundException(foodId, routeId);
        });
    }
}
