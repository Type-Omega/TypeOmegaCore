package com.typeomega.core.infohud;

import net.minecraftforge.common.ForgeConfigSpec;

/** The player's choice to show the world info HUD; the position is kept by the lib's HUD editor (key H). */
public final class InfoHudConfig {

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue ENABLED;

    static {
        var builder = new ForgeConfigSpec.Builder();
        ENABLED = builder.comment("Show the world info HUD (day, time, FPS, position). Also toggled in the HUD editor.")
                .define("hud", true);
        SPEC = builder.build();
    }

    private InfoHudConfig() {}

    public static boolean enabled() {
        try {
            return ENABLED.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    public static void set(boolean enabled) {
        try {
            ENABLED.set(enabled);
            SPEC.save();
        } catch (IllegalStateException notLoaded) {
            // The config file is not loaded yet; the choice is made again at the next toggle.
        }
    }
}
