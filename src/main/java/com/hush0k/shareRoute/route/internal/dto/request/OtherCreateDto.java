package com.hush0k.shareRoute.route.internal.dto.request;

import com.hush0k.shareRoute.route.internal.enums.OtherExpenseType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record OtherCreateDto(

        @NotBlank @Size(max = 255)
        String name,

        @Size(max = 2048)
        String website,

        @Size(max = 50)
        String phoneNumber,

        @Size(max = 2000)
        String description,

        @PositiveOrZero
        BigDecimal price,

        @Pattern(regexp = "[A-Z]{3}")
        String currency,

        OtherExpenseType otherExpenseType

) {}
