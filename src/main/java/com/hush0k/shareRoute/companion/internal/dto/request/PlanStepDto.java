package com.hush0k.shareRoute.companion.internal.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A step of the draft route plan. On input the steps are sorted by {@code order}; on output order is 1-based. */
public record PlanStepDto(

        Integer order,

        @NotBlank @Size(max = 255)
        String title

) {}
