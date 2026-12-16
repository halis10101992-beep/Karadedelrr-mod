package com.karadedeler.mod;

public final class KaraDedelerModCore {
    public static final String MOD_ID = "kara_dedeler";
    public static final String MOD_NAME = "Kara Dedeler";
    public static final String VERSION = "1.0.0";
    public static final int SURVIVAL_DAYS = 15;
    public static final String LEGEND_ORIGIN = "1988 Davutlu Köyü";

    private static boolean initialized = false;

    private KaraDedelerModCore() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        System.out.println("[" + MOD_NAME + "] Initializing " + MOD_ID + " v" + VERSION
            + " (" + LEGEND_ORIGIN + ", " + SURVIVAL_DAYS + "-day survival)");
    }

    public static boolean isInitialized() {
        return initialized;
    }
}
