package com.hush0k.shareRoute.gamefication.internal.achievement.service;

import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.Achievement;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.AchievementCondition;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.UserAchievement;
import com.hush0k.shareRoute.gamefication.internal.achievement.enums.ConditionType;
import com.hush0k.shareRoute.gamefication.internal.achievement.repository.AchievementConditionRepository;
import com.hush0k.shareRoute.gamefication.internal.achievement.repository.UserAchievementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Moves user progress forward for every achievement of a condition type and unlocks the completed ones. */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AchievementProgressService {

    private final AchievementConditionRepository conditionRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final ApplicationEventPublisher events;

    /** Counter-style conditions (POST, ROUTE, ...): adds {@code delta} to the user's count. */
    public void addProgress(UUID userId, ConditionType type, long delta) {
        apply(userId, type, current -> current + delta);
    }

    /** Absolute conditions (EXP): progress equals the current total. */
    public void setProgress(UUID userId, ConditionType type, long value) {
        apply(userId, type, current -> Math.max(current, value));
    }

    private void apply(UUID userId, ConditionType type, java.util.function.LongUnaryOperator next) {
        List<AchievementCondition> conditions = conditionRepository.findAllByType(type);
        if (conditions.isEmpty()) return;

        Map<UUID, UserAchievement> existing = userAchievementRepository
                .findAllByUserIdAndAchievementIdIn(userId,
                        conditions.stream().map(c -> c.getAchievement().getId()).toList())
                .stream().collect(Collectors.toMap(u -> u.getAchievement().getId(), Function.identity()));

        for (AchievementCondition condition : conditions) {
            Achievement achievement = condition.getAchievement();
            UserAchievement progress = existing.computeIfAbsent(achievement.getId(), id ->
                    UserAchievement.builder().userId(userId).achievement(achievement).build());
            if (Boolean.TRUE.equals(progress.getIsAchieved())) continue;

            long target = condition.getNumberOfAction();
            long value = Math.min(next.applyAsLong(progress.getCompletedCount()), target);
            progress.setCompletedCount(value);
            if (value >= target) {
                progress.setIsAchieved(true);
                progress.setAchievedAt(Instant.now());
                userAchievementRepository.save(progress);
                log.info("User {} unlocked achievement {}", userId, achievement.getId());
                events.publishEvent(new AchievementUnlockedEvent(userId, achievement.getId()));
                events.publishEvent(new com.hush0k.shareRoute.common.event.UserNotificationEvent(userId, null,
                        com.hush0k.shareRoute.common.event.UserNotificationEvent.Type.ACHIEVEMENT, com.hush0k.shareRoute.common.event.UserNotificationEvent.TargetType.ACHIEVEMENT, achievement.getId(), null, null));
                if (achievement.getExp() != null && achievement.getExp() > 0) {
                    events.publishEvent(new ExpEvent(userId, ExpReward.ACHIEVEMENT, achievement.getExp()));
                }
            } else {
                userAchievementRepository.save(progress);
            }
        }
    }
}
