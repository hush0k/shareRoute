package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.Food;
import com.hush0k.shareRoute.route.internal.dto.request.FoodCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.FoodUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.FoodResponseDto;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface FoodMapper {

    FoodResponseDto toFoodResponseDto(Food food);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", constant = "FOOD")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Food toFood(FoodCreateDto dto, UUID routeId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "routeId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateFoodFromDto(FoodUpdateDto dto, @MappingTarget Food food);
}
