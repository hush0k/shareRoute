package com.hush0k.shareRoute.post.internal.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record PostCreateDto(

        @NotNull
        UUID cityId,

        @NotNull
        UUID countryId,

        @Size(max=2000)
        String content,

        @Size(max=10)
        List<@Size(max=2048) String> imgUrls,

        /** Client-generated id for offline use: resending the same clientId returns the already created post. */
        UUID clientId

) {
    public PostCreateDto {
        imgUrls = imgUrls == null ? List.of() : imgUrls;
    }
}
