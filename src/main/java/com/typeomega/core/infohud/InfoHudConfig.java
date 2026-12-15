package com.typeomega.core.infohud;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.List;

/**
 * The player's choices for the world info HUD, kept in his client config ({@code typeomega-info-hud.toml}): on or
 * off, its width and height scale and the lines he hid. Changed in game with {@code /omegahud}; the position is kept by
 * the lib's
 * HUD editor (key H).
 */
public final class InfoHudConfig {

    /** Every line the HUD can show, in its order; the ids used by the command. */
    public static final List<String> LINES = List.of("player", "local_time", "playtime", "tps", "day", "weather",
            "dimension", "biome", "xyz", "chunk", "light", "kardashev", "wireless");
    public static final double MIN_SCALE = 0.5, MAX_SCALE = 2.0;

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue ENABLED;
    private static final ForgeConfigSpec.DoubleValue SCALE_X, SCALE_Y;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> HIDDEN;

    static {
        var builder = new ForgeConfigSpec.Builder();
        ENABLED = builder.comment("Show the world info HUD (day, time, FPS, position). Also toggled in the HUD editor.")
                .define("hud", true);
        SCALE_X = builder.comment("Width of the HUD, 0.5 to 2. Also set with /omegahud scale <width> [height].")
                .defineInRange("scale_x", 1.0, MIN_SCALE, MAX_SCALE);
        SCALE_Y = builder.comment("Height of the HUD, 0.5 to 2. Also set with /omegahud scale <width> [height].")
                .defineInRange("scale_y", 1.0, MIN_SCALE, MAX_SCALE);
        HIDDEN = builder.comment("Lines the HUD leaves out. Also set with /omegahud hide|show <line>.",
                "Lines: " + String.join(", ", LINES))
                .defineListAllowEmpty(List.of("hidden"), List::of, o -> o instanceof String s && LINES.contains(s));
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

    public static double scaleX() {
        return get(SCALE_X);
    }

    public static double scaleY() {
        return get(SCALE_Y);
    }

    private static double get(ForgeConfigSpec.DoubleValue value) {
        try {
            return value.get();
        } catch (IllegalStateException notLoaded) {
            return 1.0;
        }
    }

    /** Width and height are separate, so the panel can be stretched on one axis only. */
    public static void setScale(double x, double y) {
        try {
            SCALE_X.set(Math.max(MIN_SCALE, Math.min(MAX_SCALE, x)));
            SCALE_Y.set(Math.max(MIN_SCALE, Math.min(MAX_SCALE, y)));
            SPEC.save();
        } catch (IllegalStateException notLoaded) {
            // Not loaded yet: the command answers anyway and the next change saves.
        }
    }

    public static boolean shown(String line) {
        try {
            return !HIDDEN.get().contains(line);
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static void setShown(String line, boolean shown) {
        try {
            List<String> hidden = new ArrayList<>(HIDDEN.get());
            hidden.remove(line);
            if (!shown) hidden.add(line);
            HIDDEN.set(hidden);
            SPEC.save();
        } catch (IllegalStateException notLoaded) {
            // Not loaded yet.
        }
    }

    /** Back to the defaults: full size, every line. */
    public static void reset() {
        try {
            SCALE_X.set(1.0);
            SCALE_Y.set(1.0);
            HIDDEN.set(List.of());
            SPEC.save();
        } catch (IllegalStateException notLoaded) {
            // Not loaded yet.
        }
    }
}
