package com.juniorscenter.minikadimlar.core.utils;

import java.time.ZoneId;

public final class AppTime {

    public static final String ZONE_ID = "Europe/Istanbul";
    public static final ZoneId ZONE = ZoneId.of(ZONE_ID);

    private AppTime() {
    }
}
