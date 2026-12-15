package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.Transportation;
import com.hush0k.shareRoute.route.internal.dto.request.TransportationCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.TransportationUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.TransportationResponseDto;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TransportationMapper {

    TransportationResponseDto toTransportationResponseDto(Transportation transportation);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", constant = "TRANSPORTATION")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Transportation toTransportation(TransportationCreateDto dto, UUID routeId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "routeId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateTransportationFromDto(TransportationUpdateDto dto, @MappingTarget Transportation transportation);
}
