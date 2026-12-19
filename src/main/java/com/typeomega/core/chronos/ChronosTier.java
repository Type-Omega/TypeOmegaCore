package com.typeomega.core.chronos;

import com.gregtechceu.gtceu.api.GTValues;

import com.typeomega.lib.tooltip.TooltipTheme;

/**
 * Tier definitions for Type Omega's Chronos Bottles (tiered Time in a Bottle).
 */
public enum ChronosTier {

    STEAM("steam_chronos_vial", "Steam Chronos Vial",
            0, GTValues.LV, 16, 3_600L, 0L, 0L,
            TooltipTheme.STEAM, "Steam-LV"),
    MK1("chronos_bottle_mk1", "Chronos Bottle Mk.I",
            GTValues.MV, GTValues.IV, 64, 14_400L, 200_000_000L, 1L,
            TooltipTheme.ELECTRIC, "MV-IV"),
    OMEGA("chronos_bottle_omega", "Chronos Bottle Mk.Ω",
            GTValues.IV, GTValues.MAX, 256, 86_400L, 20_000_000_000L, 2L,
            TooltipTheme.NEXUS_NETWORK, "IV+");

    public static final int BOOST_DURATION_TICKS = 30 * 20;

    private final String id;
    private final String displayName;
    private final int minTier;
    private final int maxTier;
    private final int maxSpeed;
    private final long maxStoredSeconds;
    private final long maxEnergy;
    private final long euFactor;
    private final TooltipTheme tooltipTheme;
    private final String tierLabel;

    ChronosTier(String id, String displayName, int minTier, int maxTier, int maxSpeed,
                long maxStoredSeconds, long maxEnergy, long euFactor,
                TooltipTheme tooltipTheme, String tierLabel) {
        this.id = id;
        this.displayName = displayName;
        this.minTier = minTier;
        this.maxTier = maxTier;
        this.maxSpeed = maxSpeed;
        this.maxStoredSeconds = maxStoredSeconds;
        this.maxEnergy = maxEnergy;
        this.euFactor = euFactor;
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

    public long maxStoredSeconds() {
        return maxStoredSeconds;
    }

    public long maxStoredTicks() {
        return maxStoredSeconds * 20L;
    }

    public long maxEnergy() {
        return maxEnergy;
    }

    public boolean usesEnergy() {
        return maxEnergy > 0L;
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

    /**
     * EU required to apply a 30-second boost step at the given speed multiplier and machine tier.
     * Scales with the machine's voltage tier so accelerating high-tier machines demands real power.
     */
    public long euCostForBoost(int machineTier, int speedMultiplier) {
        if (!usesEnergy()) {
            return 0L;
        }
        int clamped = Math.max(GTValues.ULV, Math.min(machineTier, GTValues.MAX));
        long voltage = GTValues.V[clamped];
        return Math.max(voltage, voltage * speedMultiplier * euFactor / 2L);
    }

    /** Time consumed from the bottle (in ticks) when applying or doubling a boost step. */
    public long timeCostTicks(int speedMultiplier) {
        return (long) BOOST_DURATION_TICKS * Math.max(1, speedMultiplier / 2);
    }
}
