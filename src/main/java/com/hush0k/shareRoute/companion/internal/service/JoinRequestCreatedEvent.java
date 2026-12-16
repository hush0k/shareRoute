package com.hush0k.shareRoute.companion.internal.service;

import java.util.UUID;

/** Internal event: someone asked to join a trip; the trip author must be notified. */
public record JoinRequestCreatedEvent(UUID requestId, UUID tripOwnerId) {}
