package com.hush0k.shareRoute.auth;

import java.util.Optional;
import java.util.UUID;

/**
 * Resolves a raw access token to a user id, for transports that cannot go through the HTTP filter chain
 * (e.g. the WebSocket handshake). Empty if the token is invalid, expired, not an access token or blacklisted.
 */
public interface TokenAuthenticator {

    Optional<UUID> authenticate(String token);
}
