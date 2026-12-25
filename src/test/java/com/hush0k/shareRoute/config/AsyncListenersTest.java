package com.hush0k.shareRoute.config;

import com.hush0k.shareRoute.companion.internal.service.CompanionNotificationService;
import com.hush0k.shareRoute.gamefication.internal.achievement.service.AchievementEventListener;
import com.hush0k.shareRoute.gamefication.internal.achievement.service.AchievementNotificationService;
import com.hush0k.shareRoute.gamefication.internal.exp.ExpEventListener;
import com.hush0k.shareRoute.notification.internal.service.NotificationService;
import com.hush0k.shareRoute.sync.internal.listener.DeletionListener;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Async;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class AsyncListenersTest {

    @Test
    void afterCommitListenersThatUseTheDatabaseRunOffTheRequestThread() {
        var listeners = Stream.of(ExpEventListener.class, AchievementEventListener.class,
                        AchievementNotificationService.class, NotificationService.class,
                        CompanionNotificationService.class, DeletionListener.class)
                .flatMap(type -> Arrays.stream(type.getDeclaredMethods()))
                .filter(method -> method.isAnnotationPresent(TransactionalEventListener.class))
                .toList();

        assertThat(listeners).hasSize(7)
                .allMatch(method -> method.isAnnotationPresent(Async.class), "is @Async");
    }
}
