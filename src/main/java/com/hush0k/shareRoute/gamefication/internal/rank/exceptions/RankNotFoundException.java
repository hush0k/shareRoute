package com.hush0k.shareRoute.gamefication.internal.rank.exceptions;

import java.util.UUID;

import com.hush0k.shareRoute.common.exception.MessageKeyException;

public class RankNotFoundException extends MessageKeyException {
    public RankNotFoundException(UUID rankId) {
        super("rank.notFound", rankId);
    }
}