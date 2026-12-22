package com.hush0k.shareRoute.auth.internal.dto.request;

import jakarta.validation.constraints.NotBlank;

public record GoogleLoginDto(
        @NotBlank(message = "{auth.google.token.blank}")
        String idToken
) {}
