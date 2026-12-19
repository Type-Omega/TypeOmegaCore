package com.typeomega.core.mega.common.client;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Client rendering and audio configuration for megastructures (D-448). Defaults to drawing the 3D model overlay and
 * playing per-megastructure sounds when available.
 */
public final class MegaRenderConfig {

    public enum ConduitQuality {
        OFF,
        LOW,
        MEDIUM,
        HIGH
    }

    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue MODEL_OVERLAY;
    private static final ForgeConfigSpec.EnumValue<ConduitQuality> STRUCTURE_CONDUIT_QUALITY;
    private static final ForgeConfigSpec.IntValue STRUCTURE_CONDUIT_DISTANCE;
    private static final ForgeConfigSpec.BooleanValue MEGA_SOUNDS_ENABLED;
    private static final ForgeConfigSpec.DoubleValue MEGA_LOOP_VOLUME;
    private static final ForgeConfigSpec.BooleanValue SKY_EVENTS_ENABLED;
    private static final ForgeConfigSpec.DoubleValue SKY_EVENT_INTENSITY;
    private static final ForgeConfigSpec.BooleanValue TITLE_SCENE;
    private static final ForgeConfigSpec.ConfigValue<String> TITLE_MEGA;
    private static final ForgeConfigSpec.BooleanValue TITLE_LITE;

    static {
        var builder = new ForgeConfigSpec.Builder();
        MODEL_OVERLAY = builder
                .comment("Draw 3D models over formed megastructures (pilot: Yggdrasil Orchid). " +
                        "Disable to fall back to the block renderer.")
                .translation("typeomega.config.mega_model_overlay")
                .define("modelOverlay", true);
        MEGA_SOUNDS_ENABLED = builder
                .comment("Play procedural megastructure sounds (form, start, per-mega loop, stop, alert).")
                .translation("typeomega.config.mega_sounds_enabled")
                .define("megaSoundsEnabled", true);
        MEGA_LOOP_VOLUME = builder
                .comment("Volume multiplier for continuous megastructure working loops.")
                .translation("typeomega.config.mega_loop_volume")
                .defineInRange("megaLoopVolume", 0.35, 0.0, 1.0);
        SKY_EVENTS_ENABLED = builder
                .comment("Render dynamic sky events in star systems (auroras, constellations, drifting nebulae, " +
                        "shooting stars, quasars). Disable to keep only the fixed backdrop for low-end devices.")
                .translation("typeomega.config.sky_events_enabled")
                .define("skyEventsEnabled", true);
        SKY_EVENT_INTENSITY = builder
                .comment("Intensity multiplier for dynamic star-system sky events.")
                .translation("typeomega.config.sky_event_intensity")
                .defineInRange("skyEventIntensity", 1.0, 0.0, 1.5);
        TITLE_SCENE = builder
                .comment("Draw a live 3D megastructure scene behind the title screen menu.")
                .translation("typeomega.config.title_scene")
                .define("titleScene", true);
        TITLE_MEGA = builder
                .comment("Megastructure shown on the title screen (a folder under typeomega_mega/).")
                .translation("typeomega.config.title_mega")
                .define("titleMega", "matrioshka_brain");
        TITLE_LITE = builder
                .comment("Light title scene for low-end devices: no Dyson swarm and no planets.")
                .translation("typeomega.config.title_lite")
                .define("titleLite", false);
        STRUCTURE_CONDUIT_QUALITY = builder
                .comment("Quality of structure-bound 3D optical conduits and pulse ribbons (D-567).")
                .translation("typeomega.config.structure_conduit_quality")
                .defineEnum("structureConduitQuality", ConduitQuality.HIGH);
        STRUCTURE_CONDUIT_DISTANCE = builder
                .comment("Maximum render distance (blocks) for structure-bound 3D optical conduits.")
                .translation("typeomega.config.structure_conduit_distance")
                .defineInRange("structureConduitDistance", 320, 96, 384);
        SPEC = builder.build();
    }

    private MegaRenderConfig() {}

    /** Whether the 3D model overlay is enabled on the client; defaults to {@code true} before config load. */
    public static boolean modelOverlayEnabled() {
        try {
            return MODEL_OVERLAY.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    /** Whether megastructure sounds are enabled on the client; defaults to {@code true} before config load. */
    public static boolean megaSoundsEnabled() {
        try {
            return MEGA_SOUNDS_ENABLED.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    /** Continuous loop volume multiplier; defaults to {@code 0.35f} before config load. */
    public static float megaLoopVolume() {
        try {
            return MEGA_LOOP_VOLUME.get().floatValue();
        } catch (IllegalStateException notLoaded) {
            return 0.35f;
        }
    }

    /** Whether dynamic sky events are enabled in star systems; defaults to {@code true} before config load. */
    public static boolean skyEventsEnabled() {
        try {
            return SKY_EVENTS_ENABLED.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    /** Intensity multiplier for dynamic star-system sky events; defaults to {@code 1.0f} before config load. */
    public static float skyEventIntensity() {
        try {
            return SKY_EVENT_INTENSITY.get().floatValue();
        } catch (IllegalStateException notLoaded) {
            return 1.0f;
        }
    }

    public static boolean titleScene() {
        try {
            return TITLE_SCENE.get();
        } catch (IllegalStateException notLoaded) {
            return true;
        }
    }

    public static String titleMega() {
        try {
            return TITLE_MEGA.get();
        } catch (IllegalStateException notLoaded) {
            return "matrioshka_brain";
        }
    }

    public static boolean titleLite() {
        try {
            return TITLE_LITE.get();
        } catch (IllegalStateException notLoaded) {
            return false;
        }
    }

    public static ConduitQuality conduitQuality() {
        try {
            return STRUCTURE_CONDUIT_QUALITY.get();
        } catch (IllegalStateException notLoaded) {
            return ConduitQuality.HIGH;
        }
    }

    public static int conduitDistance() {
        try {
            return STRUCTURE_CONDUIT_DISTANCE.get();
        } catch (IllegalStateException notLoaded) {
            return 320;
        }
    }
}
