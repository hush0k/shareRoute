package com.hush0k.shareRoute.followers.internal;

import com.hush0k.shareRoute.followers.FollowersLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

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
}
