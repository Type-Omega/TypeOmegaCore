package com.typeomega.core.chronos;

import com.gregtechceu.gtceu.api.GTValues;

import com.typeomega.lib.tooltip.TooltipTheme;

/**
 * Tier definitions for Type Omega's Chronos Bottles (tiered Time in a Bottle).
 * Only stored time is consumed; there is no stored time cap and no EU cost.
 */
public enum ChronosTier {

    STEAM("steam_chronos_vial", "Steam Chronos Vial",
            0, GTValues.LV, 16, TooltipTheme.STEAM, "Steam-LV"),
    MK1("chronos_bottle_mk1", "Chronos Bottle Mk.I",
            GTValues.MV, GTValues.IV, 64, TooltipTheme.ELECTRIC, "MV-IV"),
    OMEGA("chronos_bottle_omega", "Chronos Bottle Mk.Ω",
            GTValues.IV, GTValues.MAX, 256, TooltipTheme.NEXUS_NETWORK, "IV+");

    public static final int BOOST_DURATION_TICKS = 30 * 20;

    private final String id;
    private final String displayName;
    private final int minTier;
    private final int maxTier;
    private final int maxSpeed;
    private final TooltipTheme tooltipTheme;
    private final String tierLabel;

    ChronosTier(String id, String displayName, int minTier, int maxTier, int maxSpeed,
                TooltipTheme tooltipTheme, String tierLabel) {
        this.id = id;
        this.displayName = displayName;
        this.minTier = minTier;
        this.maxTier = maxTier;
        this.maxSpeed = maxSpeed;
        this.tooltipTheme = tooltipTheme;
        this.tierLabel = tierLabel;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public int minTier() {
        return minTier;
    }

    public int maxTier() {
        return maxTier;
    }

    public int maxSpeed() {
        return maxSpeed;
    }

    public TooltipTheme tooltipTheme() {
        return tooltipTheme;
    }

    public String tierLabel() {
        return tierLabel;
    }

    public boolean supportsMachineTier(int machineTier) {
        return machineTier >= minTier && machineTier <= maxTier;
    }

    /** Time consumed from the bottle (in ticks) when applying or doubling a boost step. */
    public long timeCostTicks(int speedMultiplier) {
        return (long) BOOST_DURATION_TICKS * Math.max(1, speedMultiplier / 2);
    }
}
