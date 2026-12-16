package com.hush0k.shareRoute.sync.internal.service;

import com.hush0k.shareRoute.comment.CommentLookupPort;
import com.hush0k.shareRoute.common.event.EntityDeletedEvent.Type;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.route.RouteLookupPort;
import com.hush0k.shareRoute.sync.internal.domain.Deletion;
import com.hush0k.shareRoute.sync.internal.dto.SyncResponseDto;
import com.hush0k.shareRoute.sync.internal.dto.SyncResponseDto.Changes;
import com.hush0k.shareRoute.sync.internal.repository.DeletionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SyncService {

    /**
     * The returned cursor lags behind the clock so that rows whose transaction committed
     * slightly after their timestamp was taken are not missed; clients must treat ids idempotently.
     */
    static final Duration CURSOR_OVERLAP = Duration.ofSeconds(5);

    private final PostLookupPort postLookupPort;
    private final RouteLookupPort routeLookupPort;
    private final CommentLookupPort commentLookupPort;
    private final DeletionRepository deletionRepository;

    public SyncResponseDto changesSince(UUID userId, Instant since) {
        Instant cursor = Instant.now().minus(CURSOR_OVERLAP);
        Instant from = since == null ? Instant.EPOCH : since;
        List<Deletion> deletions = deletionRepository.findByOwnerIdSince(userId, from);

        return new SyncResponseDto(cursor,
                new Changes(postLookupPort.findIdsChangedSince(userId, from), deletedIds(deletions, Type.POST)),
                new Changes(routeLookupPort.findIdsChangedSince(userId, from), deletedIds(deletions, Type.ROUTE)),
                new Changes(commentLookupPort.findIdsChangedSince(userId, from), deletedIds(deletions, Type.COMMENT)));
    }

    private static List<UUID> deletedIds(List<Deletion> deletions, Type type) {
        return deletions.stream().filter(d -> d.getEntityType() == type).map(Deletion::getEntityId).toList();
    }
}
