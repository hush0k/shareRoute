package com.hush0k.shareRoute.auth.internal.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.hush0k.shareRoute.auth.internal.exception.InvalidCredentialsExceptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/** Verifies a Google ID token (signature, expiry, issuer, audience) and extracts the profile. */
@Service
@Slf4j
public class GoogleIdTokenService {

    public record GoogleProfile(String sub, String email, String givenName, String familyName) {}

    private final GoogleIdTokenVerifier verifier;

    public GoogleIdTokenService(@Value("${google.client-ids:}") String clientIds) {
        List<String> audience = Arrays.stream(clientIds.split(","))
                .map(String::strip)
                .filter(id -> !id.isEmpty())
                .toList();
        this.verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                .setAudience(audience)
                .build();
        if (audience.isEmpty()) {
            log.warn("google.client-ids is empty: Google sign-in will reject every token");
        }
    }

    public GoogleProfile verify(String idToken) {
        GoogleIdToken token;
        try {
            token = verifier.verify(idToken);
        } catch (Exception e) {
            log.warn("Google ID token verification failed: {}", e.getMessage());
            throw new InvalidCredentialsExceptions();
        }
        if (token == null) {
            throw new InvalidCredentialsExceptions();
        }

        GoogleIdToken.Payload payload = token.getPayload();
        if (!Boolean.TRUE.equals(payload.getEmailVerified()) || payload.getEmail() == null) {
            throw new InvalidCredentialsExceptions();
        }
        return new GoogleProfile(
                payload.getSubject(),
                payload.getEmail().toLowerCase(),
                (String) payload.get("given_name"),
                (String) payload.get("family_name"));
    }
}
