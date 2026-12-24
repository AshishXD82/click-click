package com.clickclick.config;

/**
 * Internal technical defaults for CLICK-CLICK.
 * No custom UI, settings screen, HUD, or overlay is exposed.
 */
public final class ModConfig {
    public static final double DEFAULT_MIN_CPS = 30.0;
    public static final double DEFAULT_MAX_CPS = 50.0;

    private final double minCps;
    private final double maxCps;
    private final boolean stopOnSimultaneousMouseButtons;
    private final boolean localSingleplayerOnly;

    public ModConfig() {
        this(DEFAULT_MIN_CPS, DEFAULT_MAX_CPS, true, true);
    }

    public ModConfig(
            double minCps,
            double maxCps,
            boolean stopOnSimultaneousMouseButtons,
            boolean localSingleplayerOnly
    ) {
        double clampedMin = Math.max(DEFAULT_MIN_CPS, Math.min(minCps, DEFAULT_MAX_CPS - 1.0));
        double clampedMax = Math.min(DEFAULT_MAX_CPS, Math.max(maxCps, clampedMin + 1.0));
        this.minCps = clampedMin;
        this.maxCps = clampedMax;
        this.stopOnSimultaneousMouseButtons = stopOnSimultaneousMouseButtons;
        this.localSingleplayerOnly = localSingleplayerOnly;
    }

    public double getMinCps() {
        return minCps;
    }

    public double getMaxCps() {
        return maxCps;
    }

    public boolean shouldStopOnSimultaneousMouseButtons() {
        return stopOnSimultaneousMouseButtons;
    }

    public boolean isLocalSingleplayerOnly() {
        return localSingleplayerOnly;
    }
}
