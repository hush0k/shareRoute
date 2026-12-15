package com.hush0k.shareRoute.route.internal.mapper;

import com.hush0k.shareRoute.route.internal.domain.Ticket;
import com.hush0k.shareRoute.route.internal.dto.request.TicketCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.TicketUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.TicketResponseDto;
import org.mapstruct.*;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TicketMapper {

    TicketResponseDto toTicketResponseDto(Ticket ticket);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", constant = "TICKET")
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    Ticket toTicket(TicketCreateDto dto, UUID routeId);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "routeId", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    void updateTicketFromDto(TicketUpdateDto dto, @MappingTarget Ticket ticket);
}
