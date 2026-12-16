package com.hush0k.shareRoute.gamefication.internal.exp;

import java.util.UUID;

/** Published after a user's total exp was updated; drives EXP-based achievements. */
public record ExpTotalChangedEvent(UUID userId, int total) {}
