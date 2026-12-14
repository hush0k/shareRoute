package com.hush0k.shareRoute.user;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface UserLookupPort {
    List<UserBriefDto> findBriefByUserId(List<UUID> userId);
    UserBriefDto getUserById(UUID userId);
    boolean isEmailExists  (String email);
    boolean isNicknameExists(String nickname);
    UUID getUserIdByNickname(String nickname);

    /** Ids of the most experienced registered users that are not in {@code excluded}. */
    List<UUID> findTopUserIds(Collection<UUID> excluded, int limit);

    /** Users whose nickname or name contains {@code query} (case-insensitive), best matches first. */
    UserSearchResult searchUsers(String query, int limit);
}
