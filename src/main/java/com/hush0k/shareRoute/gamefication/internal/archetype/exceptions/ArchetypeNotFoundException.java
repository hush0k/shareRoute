package com.hush0k.shareRoute.gamefication.internal.archetype.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class ArchetypeNotFoundException extends MessageKeyException {
    public ArchetypeNotFoundException(UUID archetypeId) {
        super("archetype.notFound", archetypeId);
    }
}
