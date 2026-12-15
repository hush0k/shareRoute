package com.hush0k.shareRoute.gamefication.internal.rank.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class RankTranslationNotFoundException extends MessageKeyException {
    public RankTranslationNotFoundException(UUID rankId, String languageCode) {
        super("rank.translation.notFoundByRankAndLanguage", rankId, languageCode);
    }
}
