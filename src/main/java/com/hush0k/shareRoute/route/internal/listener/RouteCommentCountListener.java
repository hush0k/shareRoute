package com.hush0k.shareRoute.route.internal.listener;

import com.hush0k.shareRoute.common.event.CommentCountChangedEvent;
import com.hush0k.shareRoute.route.internal.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Keeps {@code route.comments_count} in sync; runs inside the publisher's transaction. */
@Component
@RequiredArgsConstructor
public class RouteCommentCountListener {

    private final RouteRepository repository;

    @EventListener
    public void onCommentCountChanged(CommentCountChangedEvent event) {
        if (event.target() == CommentCountChangedEvent.Target.ROUTE) {
            repository.addToCommentsCount(event.targetId(), event.delta());
        }
    }
}
