package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.RouteMedia;
import com.hush0k.shareRoute.route.internal.dto.response.RouteMediaResponseDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RouteMediaMapper {
    RouteMediaResponseDto toRouteMediaResponseDto(RouteMedia routeMedia);
}
