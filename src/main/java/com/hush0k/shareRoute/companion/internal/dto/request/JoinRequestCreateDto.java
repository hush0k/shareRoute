package com.hush0k.shareRoute.companion.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record JoinRequestCreateDto(

        /** How to reach the requester: phone, telegram, e-mail... */
        @NotBlank @Size(max = 255)
        String contact,

        @Size(max = 1000)
        String message

) {}
