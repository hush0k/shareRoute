package com.hush0k.shareRoute.post.internal.dto.request;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record PostCreateDto(

        /** Required to publish; a draft may leave it empty. */
        UUID cityId,

        /** Required to publish; a draft may leave it empty. */
        UUID countryId,

        @Size(max=2000)
        String content,

        @Size(max=10)
        List<@Size(max=2048) String> imgUrls,

        /** Client-generated id for offline use: resending the same clientId returns the already created post. */
        UUID clientId,

        /** PUBLISHED (default) or DRAFTED: a draft is visible only to its author until published. */
        PublicationStatus status

) {
    public PostCreateDto {
        imgUrls = imgUrls == null ? List.of() : imgUrls;
        status = status == null ? PublicationStatus.PUBLISHED : status;
    }
}
