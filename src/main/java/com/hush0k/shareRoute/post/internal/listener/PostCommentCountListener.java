package com.hush0k.shareRoute.post.internal.listener;

import com.hush0k.shareRoute.common.event.CommentCountChangedEvent;
import com.hush0k.shareRoute.post.internal.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Keeps {@code post.comments_count} in sync; runs inside the publisher's transaction. */
@Component
@RequiredArgsConstructor
public class PostCommentCountListener {

    private final PostRepository repository;

    @EventListener
    public void onCommentCountChanged(CommentCountChangedEvent event) {
        if (event.target() == CommentCountChangedEvent.Target.POST) {
            repository.addToCommentsCount(event.targetId(), event.delta());
        }
    }
}
