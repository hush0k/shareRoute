package com.hush0k.shareRoute.gamefication.internal.exp;

import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import com.hush0k.shareRoute.gamefication.internal.rank.domain.Rank;
import com.hush0k.shareRoute.gamefication.internal.rank.repository.RankRepository;
import com.hush0k.shareRoute.user.UserExpPort;
import com.hush0k.shareRoute.common.event.UserNotificationEvent;
import com.hush0k.shareRoute.user.UserBriefDto;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpEventListenerTest {

    @Mock UserExpPort userExpPort;
    @Mock com.hush0k.shareRoute.user.UserLookupPort userLookupPort;
    @Mock RankRepository rankRepository;
    @Mock org.springframework.context.ApplicationEventPublisher events;
    @InjectMocks ExpEventListener listener;

    private final UUID userId = UUID.randomUUID();

    @Test
    void rewardTableMatchesSpec() {
        org.assertj.core.api.Assertions.assertThat(new int[]{
                ExpReward.LIKE_RECEIVED.points(), ExpReward.COMMENT_CREATED.points(),
                ExpReward.POST_CREATED.points(), ExpReward.ROUTE_CREATED.points()})
                .containsExactly(2, 10, 25, 50);
    }

    @Test
    void crossingThresholdAssignsRank() {
        Rank rank = Rank.builder().id(UUID.randomUUID()).exp(250).build();
        when(userExpPort.addExp(userId, 50)).thenReturn(OptionalInt.of(260));
        when(rankRepository.findFirstByExpLessThanEqualOrderByExpDesc(260)).thenReturn(Optional.of(rank));
        when(userLookupPort.getUserById(userId)).thenReturn(UserBriefDto.builder().id(userId).rankId(null).build());

        listener.onExpEvent(ExpEvent.award(userId, ExpReward.ROUTE_CREATED));

        verify(userExpPort).setRank(userId, rank.getId());
        ArgumentCaptor<Object> published = ArgumentCaptor.forClass(Object.class);
        verify(events, atLeastOnce()).publishEvent(published.capture());
        assertThat(published.getAllValues()).contains(new UserNotificationEvent(userId, null,
                UserNotificationEvent.Type.RANK_UP, UserNotificationEvent.TargetType.RANK, rank.getId(), null, null));
    }

    @Test
    void sameRankDoesNotNotify() {
        Rank rank = Rank.builder().id(UUID.randomUUID()).exp(250).build();
        when(userExpPort.addExp(userId, 10)).thenReturn(OptionalInt.of(260));
        when(rankRepository.findFirstByExpLessThanEqualOrderByExpDesc(260)).thenReturn(Optional.of(rank));
        when(userLookupPort.getUserById(userId)).thenReturn(UserBriefDto.builder().id(userId).rankId(rank.getId()).build());

        listener.onExpEvent(ExpEvent.award(userId, ExpReward.COMMENT_CREATED));

        verify(events, never()).publishEvent(any(UserNotificationEvent.class));
    }

    @Test
    void revokeNeverNotifies() {
        when(userExpPort.addExp(userId, -2)).thenReturn(OptionalInt.of(260));
        when(rankRepository.findFirstByExpLessThanEqualOrderByExpDesc(260))
                .thenReturn(Optional.of(Rank.builder().id(UUID.randomUUID()).exp(250).build()));

        listener.onExpEvent(ExpEvent.revoke(userId, ExpReward.LIKE_RECEIVED));

        verify(events, never()).publishEvent(any(UserNotificationEvent.class));
    }

    @Test
    void belowFirstThresholdClearsRank() {
        when(userExpPort.addExp(userId, 25)).thenReturn(OptionalInt.of(25));
        when(rankRepository.findFirstByExpLessThanEqualOrderByExpDesc(25)).thenReturn(Optional.empty());

        listener.onExpEvent(ExpEvent.award(userId, ExpReward.POST_CREATED));

        verify(userExpPort).setRank(userId, null);
    }

    @Test
    void revokeAppliesNegativeDelta() {
        when(userExpPort.addExp(userId, -2)).thenReturn(OptionalInt.of(0));
        when(rankRepository.findFirstByExpLessThanEqualOrderByExpDesc(0)).thenReturn(Optional.empty());

        listener.onExpEvent(ExpEvent.revoke(userId, ExpReward.LIKE_RECEIVED));

        verify(userExpPort).addExp(userId, -2);
    }

    @Test
    void unknownUserIsSkipped() {
        when(userExpPort.addExp(userId, 10)).thenReturn(OptionalInt.empty());

        listener.onExpEvent(ExpEvent.award(userId, ExpReward.COMMENT_CREATED));

        verify(userExpPort, never()).setRank(any(), any());
    }

    @Test
    void failuresAreSwallowed() {
        when(userExpPort.addExp(userId, 10)).thenThrow(new IllegalStateException("db down"));

        listener.onExpEvent(ExpEvent.award(userId, ExpReward.COMMENT_CREATED));
    }
}
