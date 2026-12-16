package com.hush0k.shareRoute.gamefication.internal.achievement.service;

import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.Achievement;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.AchievementCondition;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.UserAchievement;
import com.hush0k.shareRoute.gamefication.internal.achievement.enums.ConditionType;
import com.hush0k.shareRoute.gamefication.internal.achievement.repository.AchievementConditionRepository;
import com.hush0k.shareRoute.gamefication.internal.achievement.repository.UserAchievementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementProgressServiceTest {

    @Mock AchievementConditionRepository conditionRepository;
    @Mock UserAchievementRepository userAchievementRepository;
    @Mock ApplicationEventPublisher events;
    @InjectMocks AchievementProgressService service;

    private final UUID userId = UUID.randomUUID();

    private AchievementCondition condition(Achievement a, long n) {
        return AchievementCondition.builder().achievement(a).conditionType(ConditionType.POST).numberOfAction(n).build();
    }

    @Test
    void unlocksAndAwardsExpWhenTargetReached() {
        Achievement a = Achievement.builder().id(UUID.randomUUID()).exp(10).level(1).build();
        when(conditionRepository.findAllByType(ConditionType.POST)).thenReturn(List.of(condition(a, 1)));
        when(userAchievementRepository.findAllByUserIdAndAchievementIdIn(any(), any())).thenReturn(List.of());

        service.addProgress(userId, ConditionType.POST, 1);

        verify(events).publishEvent(new AchievementUnlockedEvent(userId, a.getId()));
        verify(events).publishEvent(new ExpEvent(userId, ExpReward.ACHIEVEMENT, 10));
    }

    @Test
    void partialProgressDoesNotUnlock() {
        Achievement a = Achievement.builder().id(UUID.randomUUID()).exp(10).level(1).build();
        when(conditionRepository.findAllByType(ConditionType.POST)).thenReturn(List.of(condition(a, 5)));
        when(userAchievementRepository.findAllByUserIdAndAchievementIdIn(any(), any())).thenReturn(List.of());

        service.addProgress(userId, ConditionType.POST, 1);

        verify(events, never()).publishEvent(any(Object.class));
    }

    @Test
    void alreadyAchievedIsNotRepeated() {
        Achievement a = Achievement.builder().id(UUID.randomUUID()).exp(10).level(1).build();
        UserAchievement done = UserAchievement.builder().userId(userId).achievement(a).completedCount(1L).isAchieved(true).build();
        when(conditionRepository.findAllByType(ConditionType.POST)).thenReturn(List.of(condition(a, 1)));
        when(userAchievementRepository.findAllByUserIdAndAchievementIdIn(any(), any())).thenReturn(List.of(done));

        service.addProgress(userId, ConditionType.POST, 1);

        verify(events, never()).publishEvent(any(Object.class));
        verify(userAchievementRepository, never()).save(any());
    }
}
