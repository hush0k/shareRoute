package com.hush0k.shareRoute.sync.internal.listener;

import com.hush0k.shareRoute.common.event.EntityDeletedEvent;
import com.hush0k.shareRoute.sync.internal.domain.Deletion;
import com.hush0k.shareRoute.sync.internal.repository.DeletionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class DeletionListener {

    private final DeletionRepository deletionRepository;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onDeleted(EntityDeletedEvent event) {
        try {
            deletionRepository.save(Deletion.builder()
                    .ownerId(event.ownerId())
                    .entityType(event.type())
                    .entityId(event.entityId())
                    .build());
        } catch (Exception e) {
            log.error("Failed to record deletion of {} {}", event.type(), event.entityId(), e);
        }
    }
}
