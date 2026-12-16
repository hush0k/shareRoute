package com.hush0k.shareRoute.followers.internal;

import com.hush0k.shareRoute.followers.FollowersLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FollowersLookupService implements FollowersLookupPort {

    private final FollowersRepository followersRepository;

    @Override
    public Set<UUID> followedAmong(UUID followerId, Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Set.of();
        }
        return followersRepository.findFollowingIdsAmong(followerId, List.copyOf(userIds));
    }

    @Override
    public Map<UUID, Long> mutualFollowCounts(UUID viewerId, Collection<UUID> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return followersRepository.countFollowedByViewerWhoFollow(viewerId, List.copyOf(userIds)).stream()
                .collect(Collectors.toMap(FollowersRepository.FollowersCount::getUserId,
                        FollowersRepository.FollowersCount::getFollowers));
    }
}
