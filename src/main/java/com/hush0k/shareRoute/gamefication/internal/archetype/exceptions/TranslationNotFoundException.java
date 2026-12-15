package com.hush0k.shareRoute.gamefication.internal.archetype.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class TranslationNotFoundException extends MessageKeyException {
    public TranslationNotFoundException(UUID translationId) {
        super("archetype.translation.notFound", translationId);
    }

    public TranslationNotFoundException(UUID archetypeId, String languageCode) {
        super("archetype.translation.notFoundByArchetypeAndLanguage", archetypeId, languageCode);
    }
}
