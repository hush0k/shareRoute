package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.Route;
import com.hush0k.shareRoute.route.internal.dto.CoordinateDto;
import com.hush0k.shareRoute.route.internal.dto.request.RouteCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.RouteUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.RouteResponseDto;
import com.hush0k.shareRoute.user.UserBriefDto;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.PrecisionModel;
import org.mapstruct.*;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface RouteMapper {

    GeometryFactory GEOMETRY_FACTORY = new GeometryFactory(new PrecisionModel(), 4326);

    @Mapping(target = "id", source = "route.id")
    @Mapping(target = "user", source = "user")
    RouteResponseDto toRouteResponseDto(Route route, UserBriefDto user,
                                        double ratingAverage, long ratingsCount, Integer myRating);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Route toRoute(RouteCreateDto dto, UUID userId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateRouteFromDto(RouteUpdateDto dto, @MappingTarget Route route);

    /** x = longitude, y = latitude (WGS84, SRID 4326). */
    default LineString toLineString(List<CoordinateDto> points) {
        if (points == null || points.size() < 2) {
            return null;
        }
        Coordinate[] coordinates = points.stream()
                .map(p -> new Coordinate(p.lng(), p.lat()))
                .toArray(Coordinate[]::new);
        return GEOMETRY_FACTORY.createLineString(coordinates);
    }

    default List<CoordinateDto> toCoordinates(LineString path) {
        if (path == null) {
            return null;
        }
        return Arrays.stream(path.getCoordinates())
                .map(c -> new CoordinateDto(c.getY(), c.getX()))
                .toList();
    }
}
