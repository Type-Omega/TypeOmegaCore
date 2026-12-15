package com.typeomega.core.infohud;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import com.typeomega.core.TypeOmegaMod;

import java.util.Locale;

/**
 * Texts and the time arithmetic of the world info HUD. English is declared here (datagen writes en_us); pt_br and
 * zh_cn are in the lang files. The arithmetic is plain so a GameTest can check it on the server.
 */
public final class InfoHudText {

    static final String PREFIX = "typeomega.info_hud.";
    /** Ticks in a Minecraft day; day time 0 is 06:00. */
    public static final long DAY_TICKS = 24_000L;

    private InfoHudText() {}

    public static void registerLang() {
        en("name", "World Info");
        en("section.player", "Player");
        en("section.world", "World");
        en("section.location", "Location");
        en("section.kardashev", "Kardashev Scale");
        en("section.wireless", "Wireless Energy");
        en("tps", "TPS %s  MSPT %s");
        en("tps_only", "TPS %s");
        en("player", "%s  FPS %s");
        en("local_time", "Local time %s");
        en("playtime", "Time in this world %s");
        en("day", "Day %s  %s  %s");
        en("phase.sunrise", "Sunrise");
        en("phase.day", "Daytime");
        en("phase.sunset", "Sunset");
        en("phase.night", "Night");
        en("weather", "Weather %s");
        en("weather.clear", "Clear");
        en("weather.rain", "Rain");
        en("weather.thunder", "Thunderstorm");
        en("dimension", "%s  Chunks %s  Entities %s");
        en("biome", "Biome %s  Base temp. %s");
        en("xyz", "XYZ %s / %s / %s  %s");
        en("chunk", "Chunk %s, %s  Offset %s, %s");
        en("light", "Light %s  Sky %s  Block %s");
        en("facing.north", "North");
        en("facing.south", "South");
        en("facing.east", "East");
        en("facing.west", "West");
        en("command.scale", "HUD size set to %s wide, %s tall.");
        en("command.shown", "The HUD shows the %s line again.");
        en("command.hidden", "The HUD hides the %s line.");
        en("command.unknown", "No HUD line called %s. Lines: %s.");
        en("command.list", "HUD size %s wide, %s tall. Lines (green shown, red hidden): %s");
        en("command.reset", "HUD back to full size with every line.");
        en("editor.title", "World Info HUD Editor");
        en("editor.hint",
                "Drag to move, drag the corner to stretch (%s wide, %s tall; Shift keeps the shape). Buttons show or hide each line.");
        en("editor.reset", "Reset size and lines");
        en("line.player", "Player");
        en("line.local_time", "Local time");
        en("line.playtime", "Playtime");
        en("line.tps", "TPS");
        en("line.day", "Day");
        en("line.weather", "Weather");
        en("line.dimension", "Dimension");
        en("line.biome", "Biome");
        en("line.xyz", "Coordinates");
        en("line.chunk", "Chunk");
        en("line.light", "Light");
        en("line.kardashev", "Kardashev");
        en("line.wireless", "Wireless energy");
    }

    private static void en(String key, String english) {
        TypeOmegaMod.REGISTRATE.addRawLang(PREFIX + key, english);
    }

    public static MutableComponent tr(String key, Object... args) {
        return Component.translatable(PREFIX + key, args);
    }

    /** Day number as the player counts it: the first day is day 1. */
    public static long day(long dayTime) {
        return Math.floorDiv(dayTime, DAY_TICKS) + 1;
    }

    /** Clock of the world, "HH:MM"; day time 0 is 06:00 and 18000 is midnight. */
    public static String clock(long dayTime) {
        long ticks = Math.floorMod(dayTime + 6_000L, DAY_TICKS);
        long minutes = ticks * 1440L / DAY_TICKS;
        return String.format(Locale.ROOT, "%02d:%02d", minutes / 60, minutes % 60);
    }

    /** Phase key: sunrise 23000-24000, day 0-12000, sunset 12000-13000, night 13000-23000. */
    public static String phase(long dayTime) {
        long t = Math.floorMod(dayTime, DAY_TICKS);
        if (t >= 23_000L) return "phase.sunrise";
        if (t < 12_000L) return "phase.day";
        if (t < 13_000L) return "phase.sunset";
        return "phase.night";
    }

    /** Ticks the world has run, as "12h 05m": the play time of a single player world. */
    public static String duration(long ticks) {
        long minutes = Math.max(0L, ticks) / 1_200L;
        return String.format(Locale.ROOT, "%dh %02dm", minutes / 60, minutes % 60);
    }
}
