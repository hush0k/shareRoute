package com.hush0k.shareRoute.post.internal.dto.response;

import com.hush0k.shareRoute.common.enums.PublicationStatus;
import com.hush0k.shareRoute.user.UserBriefDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record PostResponseDto(

        UUID id,
        UUID clientId,
        UserBriefDto user,
        UUID countryId,
        UUID cityId,
        String content,
        List<String> imgUrls,
        List<String> imgThumbUrls,
        int sharedCount,
        long likesCount,
        /** Comments on the post, replies included. */
        long commentsCount,
        boolean likedByMe,
        /** Whether the caller has saved (bookmarked) this post. */
        boolean savedByMe,
        int exp,
        /** PUBLISHED or DRAFTED (drafts are visible only to their author). */
        PublicationStatus status,
        Instant createdAt,
        Instant updatedAt

) {}
