package com.hush0k.shareRoute.comment.internal.service;

import com.hush0k.shareRoute.comment.CommentLookupPort;
import com.hush0k.shareRoute.comment.internal.repository.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommentLookupService implements CommentLookupPort {

    private final CommentRepository commentRepository;

    @Override
    public List<UUID> findIdsChangedSince(UUID userId, Instant since) {
        return commentRepository.findIdsChangedSince(userId, since);
    }
}
