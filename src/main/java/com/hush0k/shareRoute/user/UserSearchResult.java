package com.hush0k.shareRoute.user;

import java.util.List;

/** A page of matching users plus how many users matched in total. */
public record UserSearchResult(List<UserBriefDto> items, long total) {}
