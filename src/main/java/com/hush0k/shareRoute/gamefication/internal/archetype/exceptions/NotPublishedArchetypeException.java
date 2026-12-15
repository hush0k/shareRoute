package com.hush0k.shareRoute.gamefication.internal.archetype.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class NotPublishedArchetypeException extends MessageKeyException {
    public NotPublishedArchetypeException(UUID archetypeId) {
        super("archetype.notPublished", archetypeId);
    }
}