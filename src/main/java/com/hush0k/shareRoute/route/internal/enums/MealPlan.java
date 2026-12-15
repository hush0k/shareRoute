package com.hush0k.shareRoute.route.internal.enums;

public enum MealPlan {
    ROOM_ONLY("RO"),
    BREAKFAST_ONLY("BB"),
    HALF_BOARD("HB"),
    FULL_BOARD("FB"),
    ALL_INCLUSIVE("AI"),
    ULTRA_ALL_INCLUSIVE("UAI");

    private final String code;

    MealPlan(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}