package com.hush0k.shareRoute.post.internal.exception;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

/** A post can be published only with a city and a country. */
public class PostNotPublishableException extends MessageKeyException {
    public PostNotPublishableException() {
        super("post.notPublishable");
    }
}
