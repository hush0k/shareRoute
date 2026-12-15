package com.hush0k.shareRoute.gamefication.internal.archetype.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class UserArchetypeNotFoundException extends MessageKeyException {
    public UserArchetypeNotFoundException(UUID userArchetypeId) {
        super("archetype.user.notFound", userArchetypeId);
    }
}
