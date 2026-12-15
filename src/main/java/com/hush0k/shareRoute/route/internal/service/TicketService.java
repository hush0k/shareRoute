package com.hush0k.shareRoute.route.internal.service;

import com.hush0k.shareRoute.route.internal.domain.Ticket;
import com.hush0k.shareRoute.route.internal.dto.request.TicketCreateDto;
import com.hush0k.shareRoute.route.internal.dto.request.TicketUpdateDto;
import com.hush0k.shareRoute.route.internal.dto.response.TicketResponseDto;
import com.hush0k.shareRoute.route.internal.exception.RoutePointNotFoundException;
import com.hush0k.shareRoute.route.internal.mapper.TicketMapper;
import com.hush0k.shareRoute.route.internal.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketMapper ticketMapper;
    private final RouteAccessService routeAccessService;

    public TicketResponseDto createTicket(UUID routeId, TicketCreateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Ticket ticket = ticketMapper.toTicket(dto, routeId);
        ticket.setTotalPrice(calculateTotal(ticket));
        return ticketMapper.toTicketResponseDto(ticketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<TicketResponseDto> getTickets(UUID routeId) {
        routeAccessService.getRoute(routeId);
        return ticketRepository.findByRouteIdOrderByCreatedAtAsc(routeId).stream()
                .map(ticketMapper::toTicketResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponseDto getTicket(UUID routeId, UUID ticketId) {
        routeAccessService.getRoute(routeId);
        return ticketMapper.toTicketResponseDto(findTicket(routeId, ticketId));
    }

    public TicketResponseDto updateTicket(UUID routeId, UUID ticketId, TicketUpdateDto dto, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        Ticket ticket = findTicket(routeId, ticketId);
        ticketMapper.updateTicketFromDto(dto, ticket);
        ticket.setTotalPrice(calculateTotal(ticket));
        return ticketMapper.toTicketResponseDto(ticketRepository.save(ticket));
    }

    public void deleteTicket(UUID routeId, UUID ticketId, UUID userId) {
        routeAccessService.getOwnedRoute(routeId, userId);
        ticketRepository.delete(findTicket(routeId, ticketId));
    }

    private Ticket findTicket(UUID routeId, UUID ticketId) {
        return ticketRepository.findByIdAndRouteId(ticketId, routeId).orElseThrow(() -> {
            log.warn("Ticket {} not found in route {}", ticketId, routeId);
            return new RoutePointNotFoundException(ticketId, routeId);
        });
    }

    private BigDecimal calculateTotal(Ticket ticket) {
        return ticket.getPrice() == null ? null : ticket.getPrice().multiply(BigDecimal.valueOf(ticket.getQuantity()));
    }
}
