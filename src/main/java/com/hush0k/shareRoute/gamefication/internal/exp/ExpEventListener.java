package com.hush0k.shareRoute.gamefication.internal.exp;

import com.hush0k.shareRoute.gamefication.ExpEvent;
import com.hush0k.shareRoute.gamefication.internal.rank.domain.Rank;
import com.hush0k.shareRoute.gamefication.internal.rank.repository.RankRepository;
import com.hush0k.shareRoute.common.event.UserNotificationEvent;
import com.hush0k.shareRoute.user.UserBriefDto;
import com.hush0k.shareRoute.user.UserExpPort;
import com.hush0k.shareRoute.user.UserLookupPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.OptionalInt;
import java.util.UUID;

/**
 * Applies exp changes after the originating action has committed, so a failure here
 * never rolls back (or breaks) creating a post, comment, like or route.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExpEventListener {

    private final UserExpPort userExpPort;
    private final UserLookupPort userLookupPort;
    private final RankRepository rankRepository;
    private final org.springframework.context.ApplicationEventPublisher events;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onExpEvent(ExpEvent event) {
        try {
            OptionalInt total = userExpPort.addExp(event.userId(), event.delta());
            if (total.isEmpty()) {
                log.warn("Exp event {} skipped: user {} not found", event.reward(), event.userId());
                return;
            }
            UUID rankId = rankRepository.findFirstByExpLessThanEqualOrderByExpDesc(total.getAsInt())
                    .map(Rank::getId).orElse(null);
            // addExp does not touch rank_id, so this is still the rank from before this event
            UserBriefDto before = event.delta() > 0 ? userLookupPort.getUserById(event.userId()) : null;
            userExpPort.setRank(event.userId(), rankId);
            if (before != null && rankId != null && !rankId.equals(before.rankId())) {
                events.publishEvent(new UserNotificationEvent(event.userId(), null, UserNotificationEvent.Type.RANK_UP,
                        UserNotificationEvent.TargetType.RANK, rankId, null, null));
            }
            events.publishEvent(new ExpTotalChangedEvent(event.userId(), total.getAsInt()));
            log.info("User {} exp {} ({}) -> total {}, rank {}",
                    event.userId(), event.delta(), event.reward(), total.getAsInt(), rankId);
        } catch (Exception e) {
            log.error("Failed to apply exp event {} for user {}", event.reward(), event.userId(), e);
        }
    }
}
