package com.hush0k.shareRoute.route.internal.repository;

import com.hush0k.shareRoute.route.internal.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, UUID> {

    List<Ticket> findByRouteIdOrderByCreatedAtAsc(UUID routeId);

    Optional<Ticket> findByIdAndRouteId(UUID id, UUID routeId);
}
