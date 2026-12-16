package com.hush0k.shareRoute.companion.internal.enums;

/** Who may send a join request to a trip. */
public enum JoinPolicy {
    /** Anyone. */
    ALL,
    /** Only people the author follows back (mutual follow). */
    FRIENDS,
    /** Only people who follow the author. */
    FOLLOWERS
}
