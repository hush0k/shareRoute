package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.Apartment;
import com.hush0k.shareRoute.route.internal.dto.request.ApartmentCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.ApartmentUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.ApartmentResponseDto;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface ApartmentMapper {

    ApartmentResponseDto toApartmentResponseDto(Apartment apartment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", constant = "APARTMENT")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Apartment toApartment(ApartmentCreateDto dto, UUID routeId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "routeId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateApartmentFromDto(ApartmentUpdateDto dto, @MappingTarget Apartment apartment);
}
