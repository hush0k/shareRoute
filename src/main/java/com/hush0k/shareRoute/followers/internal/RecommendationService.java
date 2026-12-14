package com.hush0k.shareRoute.followers.internal;

import com.hush0k.shareRoute.followers.internal.FollowersRepository.FollowersCount;
import com.hush0k.shareRoute.followers.internal.FollowersRepository.MutualCount;
import com.hush0k.shareRoute.followers.internal.dto.response.RecommendedUserDto;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecommendationService {

    private final FollowersRepository followersRepository;
    private final UserLookupPort userLookup;

    /**
     * People the user may know: friends of friends first (most mutual friends first),
     * then the most experienced users the user does not follow yet.
     */
    public List<RecommendedUserDto> recommend(UUID userId, int size) {
        Map<UUID, Integer> mutual = new LinkedHashMap<>();
        for (MutualCount row : followersRepository.findFriendsOfFriends(userId, size)) {
            mutual.put(row.getUserId(), (int) row.getMutual());
        }

        if (mutual.size() < size) {
            Set<UUID> excluded = new HashSet<>(followersRepository.findFollowingIds(userId));
            excluded.add(userId);
            excluded.addAll(mutual.keySet());
            for (UUID id : userLookup.findTopUserIds(excluded, size - mutual.size())) {
                mutual.put(id, 0);
            }
        }
        if (mutual.isEmpty()) {
            return List.of();
        }

        Map<UUID, UserBriefDto> briefs = userLookup.findBriefByUserId(new ArrayList<>(mutual.keySet())).stream()
                .collect(Collectors.toMap(UserBriefDto::id, Function.identity()));
        Map<UUID, Long> followers = followersRepository.countFollowersOf(mutual.keySet()).stream()
                .collect(Collectors.toMap(FollowersCount::getUserId, FollowersCount::getFollowers));

        return mutual.entrySet().stream()
                .filter(entry -> briefs.containsKey(entry.getKey()))
                .map(entry -> {
                    UserBriefDto user = briefs.get(entry.getKey());
                    return new RecommendedUserDto(user.id(), user.firstName(), user.lastName(), user.nickname(),
                            user.avatar(), user.rankId(), entry.getValue(), followers.getOrDefault(user.id(), 0L));
                })
                .toList();
    }
}
