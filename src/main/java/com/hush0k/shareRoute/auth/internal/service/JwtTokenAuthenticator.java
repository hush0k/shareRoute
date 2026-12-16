package com.hush0k.shareRoute.auth.internal.service;

import com.hush0k.shareRoute.auth.TokenAuthenticator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JwtTokenAuthenticator implements TokenAuthenticator {

    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;

    @Override
    public Optional<UUID> authenticate(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        if (!jwtService.isTokenValid(token) || !jwtService.isAccessToken(token)) return Optional.empty();
        if (blacklistService.isBlacklisted(token)) return Optional.empty();
        return Optional.of(jwtService.extractUserId(token));
    }
}
