package com.hush0k.shareRoute.followers.internal;

import com.hush0k.shareRoute.followers.internal.FollowersRepository.FollowersCount;
import com.hush0k.shareRoute.followers.internal.FollowersRepository.MutualCount;
import com.hush0k.shareRoute.followers.internal.dto.response.RecommendedUserDto;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserLookupPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock FollowersRepository followersRepository;
    @Mock UserLookupPort userLookup;

    @InjectMocks RecommendationService service;

    private final UUID me = UUID.randomUUID();
    private final UUID friendOfFriend = UUID.randomUUID();
    private final UUID popular = UUID.randomUUID();

    private static MutualCount mutual(UUID id, long count) {
        return new MutualCount() {
            public UUID getUserId() { return id; }
            public long getMutual() { return count; }
        };
    }

    private static FollowersCount followers(UUID id, long count) {
        return new FollowersCount() {
            public UUID getUserId() { return id; }
            public long getFollowers() { return count; }
        };
    }

    private static UserBriefDto brief(UUID id) {
        return UserBriefDto.builder().id(id).nickname("n-" + id).build();
    }

    @Test
    void friendsOfFriendsComeFirstAndTheRestIsFilledWithTopUsers() {
        when(followersRepository.findFriendsOfFriends(me, 2)).thenReturn(List.of(mutual(friendOfFriend, 3)));
        when(followersRepository.findFollowingIds(me)).thenReturn(List.of());
        when(userLookup.findTopUserIds(anyCollection(), anyInt())).thenReturn(List.of(popular));
        when(userLookup.findBriefByUserId(List.of(friendOfFriend, popular)))
                .thenReturn(List.of(brief(popular), brief(friendOfFriend)));
        when(followersRepository.countFollowersOf(anyCollection())).thenReturn(List.of(followers(popular, 12000)));

        List<RecommendedUserDto> result = service.recommend(me, 2);

        assertThat(result).extracting(RecommendedUserDto::id).containsExactly(friendOfFriend, popular);
        assertThat(result).extracting(RecommendedUserDto::mutualFriendsCount).containsExactly(3, 0);
        assertThat(result).extracting(RecommendedUserDto::followersCount).containsExactly(0L, 12000L);
    }

    @Test
    void emptyWhenNobodyIsLeftToRecommend() {
        when(followersRepository.findFriendsOfFriends(me, 2)).thenReturn(List.of());
        when(followersRepository.findFollowingIds(me)).thenReturn(List.of());
        when(userLookup.findTopUserIds(anyCollection(), anyInt())).thenReturn(List.of());

        assertThat(service.recommend(me, 2)).isEmpty();
    }
}
