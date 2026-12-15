package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.Other;
import com.hush0k.shareRoute.route.internal.dto.request.OtherCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.OtherUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.OtherResponseDto;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface OtherMapper {

    OtherResponseDto toOtherResponseDto(Other other);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", constant = "OTHER")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Other toOther(OtherCreateDto dto, UUID routeId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "routeId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateOtherFromDto(OtherUpdateDto dto, @MappingTarget Other other);
}
