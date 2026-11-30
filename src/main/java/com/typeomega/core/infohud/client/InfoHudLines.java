package com.typeomega.core.infohud.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.typeomega.core.infohud.InfoHudText;
import com.typeomega.core.kardashev.KardashevUiText;
import com.typeomega.core.kardashev.hud.KardashevHudNet;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Builds the lines of the world info HUD from what the client already knows; nothing is asked of the server. */
@OnlyIn(Dist.CLIENT)
final class InfoHudLines {

    /** A line to draw; a header starts a section and gets a rule above it. */
    record Line(Component text, boolean header, String id) {

        Line(Component text, boolean header) {
            this(text, header, "");
        }
    }

    private static final DateTimeFormatter LOCAL = DateTimeFormatter.ofPattern("HH:mm");
    private static final int VALUE = 0x7FD8FF;

    private InfoHudLines() {}

    static List<Line> build() {
        Minecraft mc = Minecraft.getInstance();
        var level = mc.level;
        var player = mc.player;
        List<Line> lines = new ArrayList<>();
        if (level == null || player == null) return lines;

        header(lines, "section.player");
        add(lines, "player", "player", player.getGameProfile().getName(), mc.getFps());
        add(lines, "local_time", "local_time", LocalTime.now().format(LOCAL));
        add(lines, "playtime", "playtime", InfoHudText.duration(level.getGameTime()));

        long dayTime = level.getDayTime();
        header(lines, "section.world");
        double mspt = InfoHudTps.mspt();
        String tps = String.format(Locale.ROOT, "%.1f", InfoHudTps.tps());
        if (mspt >= 0) add(lines, "tps", "tps", tps, String.format(Locale.ROOT, "%.1f", mspt));
        else add(lines, "tps", "tps_only", tps);
        lines.add(new Line(InfoHudText.tr("day", v(InfoHudText.day(dayTime)), v(InfoHudText.clock(dayTime)),
                InfoHudText.tr(InfoHudText.phase(dayTime))), false, "day"));
        String weather = level.isThundering() ? "weather.thunder" :
                level.isRaining() ? "weather.rain" : "weather.clear";
        lines.add(new Line(InfoHudText.tr("weather", InfoHudText.tr(weather).withStyle(s -> s.withColor(VALUE))),
                false, "weather"));
        add(lines, "dimension", "dimension", level.dimension().location().toString(),
                level.getChunkSource().getLoadedChunksCount(), level.getEntityCount());

        BlockPos pos = player.blockPosition();
        var biome = level.getBiome(pos);
        Component biomeName = biome.unwrapKey()
                .map(k -> (Component) Component.translatable("biome." + k.location().getNamespace() + "." +
                        k.location().getPath()))
                .orElse(Component.literal("?"));
        lines.add(new Line(InfoHudText.tr("biome", biomeName.copy().withStyle(s -> s.withColor(VALUE)),
                v(String.format(Locale.ROOT, "%.2f", biome.value().getBaseTemperature()))), false, "biome"));

        header(lines, "section.location");
        lines.add(new Line(InfoHudText.tr("xyz", v(pos.getX()), v(pos.getY()), v(pos.getZ()),
                InfoHudText.tr("facing." + player.getDirection().getName())), false, "xyz"));
        ChunkPos chunk = new ChunkPos(pos);
        add(lines, "chunk", "chunk", chunk.x, chunk.z, pos.getX() & 15, pos.getZ() & 15);
        add(lines, "light", "light", level.getMaxLocalRawBrightness(pos), level.getBrightness(LightLayer.SKY, pos),
                level.getBrightness(LightLayer.BLOCK, pos));

        var kardashev = KardashevHudNet.latest;
        if (InfoHudMerge.kardashev() && kardashev != null) {
            header(lines, "section.kardashev");
            for (Component line : KardashevUiText.hud(kardashev)) lines.add(new Line(line, false, "kardashev"));
        }
        if (InfoHudMerge.wireless() && InfoHudGtna.hasNetwork()) {
            header(lines, "section.wireless");
            for (Component line : InfoHudGtna.wirelessLines()) lines.add(new Line(line, false, "wireless"));
        }
        return visible(lines);
    }

    /** Drops the lines the player hid ({@code /omegahud hide}) and the titles left with nothing under them. */
    private static List<Line> visible(List<Line> all) {
        List<Line> kept = new ArrayList<>();
        for (Line line : all)
            if (line.header() || com.typeomega.core.infohud.InfoHudConfig.shown(line.id())) kept.add(line);
        List<Line> out = new ArrayList<>();
        for (int i = 0; i < kept.size(); i++) {
            Line line = kept.get(i);
            if (line.header() && (i + 1 >= kept.size() || kept.get(i + 1).header())) continue;
            out.add(line);
        }
        return out;
    }

    private static void header(List<Line> lines, String key) {
        lines.add(new Line(InfoHudText.tr(key).withStyle(ChatFormatting.BOLD), true));
    }

    private static void add(List<Line> lines, String id, String key, Object... values) {
        Object[] args = new Object[values.length];
        for (int i = 0; i < values.length; i++) args[i] = v(values[i]);
        lines.add(new Line(InfoHudText.tr(key, args), false, id));
    }

    private static Component v(Object value) {
        return Component.literal(String.valueOf(value)).withStyle(s -> s.withColor(VALUE));
    }
}
