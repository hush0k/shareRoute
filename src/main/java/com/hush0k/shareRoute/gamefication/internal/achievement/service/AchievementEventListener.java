package com.hush0k.shareRoute.gamefication.internal.achievement.service;

import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.ExpReward;
import com.hush0k.shareRoute.gamefication.internal.achievement.enums.ConditionType;
import com.hush0k.shareRoute.gamefication.internal.exp.ExpTotalChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Turns user actions (already announced as {@link ExpEvent}) into achievement progress. */
@Component
@RequiredArgsConstructor
@Slf4j
public class AchievementEventListener {

    private final AchievementProgressService progressService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onExpEvent(ExpEvent event) {
        if (event.delta() <= 0) return; // undone actions never take an achievement away
        ConditionType type = switch (event.reward()) {
            case POST_CREATED -> ConditionType.POST;
            case ROUTE_CREATED -> ConditionType.ROUTE;
            case COMMENT_CREATED -> ConditionType.COMMENT;
            case LIKE_RECEIVED -> ConditionType.LIKE_RECEIVED;
            case ACHIEVEMENT -> null;
        };
        if (type == null) return;
        try {
            progressService.addProgress(event.userId(), type, 1);
        } catch (Exception e) {
            log.error("Failed to update achievement progress {} for user {}", type, event.userId(), e);
        }
    }

    /** Fired by the exp listener after the user's total exp changed. */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onExpTotal(ExpTotalChangedEvent event) {
        try {
            progressService.setProgress(event.userId(), ConditionType.EXP, event.total());
        } catch (Exception e) {
            log.error("Failed to update EXP achievements for user {}", event.userId(), e);
        }
    }
}
