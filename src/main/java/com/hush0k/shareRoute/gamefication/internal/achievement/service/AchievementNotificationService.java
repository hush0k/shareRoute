package com.hush0k.shareRoute.gamefication.internal.achievement.service;

import com.hush0k.shareRoute.gamefication.internal.achievement.domain.Achievement;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.AchievementTranslation;
import com.hush0k.shareRoute.gamefication.internal.achievement.domain.UserAchievement;
import com.hush0k.shareRoute.gamefication.internal.achievement.dto.response.AchievementUnlockedDto;
import com.hush0k.shareRoute.gamefication.internal.achievement.repository.AchievementTranslationRepository;
import com.hush0k.shareRoute.gamefication.internal.achievement.repository.UserAchievementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Real-time delivery of unlocked achievements. The client keeps one SSE stream open and shows a popup per
 * {@code achievement} event. Anything the client missed (offline, stream dropped) stays "unseen" and is
 * returned by {@link #getUnseen} until acknowledged.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AchievementNotificationService {

    private static final String DEFAULT_LANGUAGE = "en";
    private static final long STREAM_TIMEOUT_MS = 30 * 60 * 1000L;

    private final UserAchievementRepository userAchievementRepository;
    private final AchievementTranslationRepository translationRepository;

    private record Subscriber(SseEmitter emitter, String language) {}

    private final Map<UUID, List<Subscriber>> subscribers = new ConcurrentHashMap<>();

    public SseEmitter subscribe(UUID userId, String language) {
        SseEmitter emitter = new SseEmitter(STREAM_TIMEOUT_MS);
        Subscriber subscriber = new Subscriber(emitter, language);
        subscribers.computeIfAbsent(userId, id -> new CopyOnWriteArrayList<>()).add(subscriber);
        Runnable cleanup = () -> remove(userId, subscriber);
        emitter.onCompletion(cleanup);
        emitter.onTimeout(cleanup);
        emitter.onError(e -> cleanup.run());
        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"));
        } catch (IOException e) {
            cleanup.run();
        }
        return emitter;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onUnlocked(AchievementUnlockedEvent event) {
        List<Subscriber> list = subscribers.get(event.userId());
        if (list == null || list.isEmpty()) return; // stays unseen, fetched later via /unseen
        UserAchievement ua = userAchievementRepository
                .findByUserIdAndAchievementId(event.userId(), event.achievementId()).orElse(null);
        if (ua == null) return;

        boolean delivered = false;
        for (Subscriber s : list) {
            try {
                s.emitter().send(SseEmitter.event().name("achievement").id(ua.getId().toString())
                        .data(toDto(ua, s.language())));
                delivered = true;
            } catch (Exception e) {
                remove(event.userId(), s);
            }
        }
        if (delivered) {
            ua.setSeen(true);
            userAchievementRepository.save(ua);
        }
    }

    @Transactional(readOnly = true)
    public List<AchievementUnlockedDto> getUnseen(UUID userId, String language) {
        return userAchievementRepository.findUnseen(userId).stream().map(ua -> toDto(ua, language)).toList();
    }

    @Transactional
    public void markSeen(UUID userId, List<UUID> achievementIds) {
        List<UserAchievement> unseen = userAchievementRepository.findUnseen(userId);
        for (UserAchievement ua : unseen) {
            if (achievementIds == null || achievementIds.isEmpty()
                    || achievementIds.contains(ua.getAchievement().getId())) {
                ua.setSeen(true);
            }
        }
        userAchievementRepository.saveAll(unseen);
    }

    private AchievementUnlockedDto toDto(UserAchievement ua, String language) {
        Achievement a = ua.getAchievement();
        AchievementTranslation t = translationRepository.findOneByAchievementIdAndLanguageCode(a.getId(), language)
                .or(() -> translationRepository.findOneByAchievementIdAndLanguageCode(a.getId(), DEFAULT_LANGUAGE))
                .orElse(null);
        return new AchievementUnlockedDto(a.getId(),
                t != null ? t.getName() : null, t != null ? t.getDescription() : null,
                a.getLevel(), a.getExp(), a.getImage(), ua.getAchievedAt());
    }

    private void remove(UUID userId, Subscriber subscriber) {
        List<Subscriber> list = subscribers.get(userId);
        if (list != null) list.remove(subscriber);
    }
}
