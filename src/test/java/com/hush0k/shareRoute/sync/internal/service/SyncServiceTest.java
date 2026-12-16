package com.hush0k.shareRoute.sync.internal.service;

import com.hush0k.shareRoute.comment.CommentLookupPort;
import com.hush0k.shareRoute.common.event.EntityDeletedEvent.Type;
import com.hush0k.shareRoute.post.PostLookupPort;
import com.hush0k.shareRoute.route.RouteLookupPort;
import com.hush0k.shareRoute.sync.internal.domain.Deletion;
import com.hush0k.shareRoute.sync.internal.dto.SyncResponseDto;
import com.hush0k.shareRoute.sync.internal.repository.DeletionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SyncServiceTest {

    @Mock PostLookupPort postLookupPort;
    @Mock RouteLookupPort routeLookupPort;
    @Mock CommentLookupPort commentLookupPort;
    @Mock DeletionRepository deletionRepository;
    @InjectMocks SyncService service;

    private final UUID userId = UUID.randomUUID();

    @Test
    void groupsChangedAndDeletedIdsByType() {
        Instant since = Instant.parse("2026-12-01T00:00:00Z");
        UUID post = UUID.randomUUID(), route = UUID.randomUUID(), comment = UUID.randomUUID();
        UUID deadPost = UUID.randomUUID(), deadRoute = UUID.randomUUID();
        when(postLookupPort.findIdsChangedSince(userId, since)).thenReturn(List.of(post));
        when(routeLookupPort.findIdsChangedSince(userId, since)).thenReturn(List.of(route));
        when(commentLookupPort.findIdsChangedSince(userId, since)).thenReturn(List.of(comment));
        when(deletionRepository.findByOwnerIdSince(userId, since)).thenReturn(List.of(
                Deletion.builder().entityType(Type.POST).entityId(deadPost).build(),
                Deletion.builder().entityType(Type.ROUTE).entityId(deadRoute).build()));

        SyncResponseDto dto = service.changesSince(userId, since);

        assertThat(dto.posts().changed()).containsExactly(post);
        assertThat(dto.posts().deleted()).containsExactly(deadPost);
        assertThat(dto.routes().changed()).containsExactly(route);
        assertThat(dto.routes().deleted()).containsExactly(deadRoute);
        assertThat(dto.comments().changed()).containsExactly(comment);
        assertThat(dto.comments().deleted()).isEmpty();
    }

    @Test
    void firstSyncStartsFromEpochAndCursorLagsBehindClock() {
        when(postLookupPort.findIdsChangedSince(userId, Instant.EPOCH)).thenReturn(List.of());
        when(routeLookupPort.findIdsChangedSince(userId, Instant.EPOCH)).thenReturn(List.of());
        when(commentLookupPort.findIdsChangedSince(userId, Instant.EPOCH)).thenReturn(List.of());
        when(deletionRepository.findByOwnerIdSince(userId, Instant.EPOCH)).thenReturn(List.of());
        Instant before = Instant.now();

        SyncResponseDto dto = service.changesSince(userId, null);

        assertThat(dto.serverTime()).isBefore(before);
    }
}
