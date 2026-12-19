package com.typeomega.core.client.render.conduit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * // EN: Data-driven 3D optical conduit paths in local structure coordinates (D-567 Wave 1). Pure Java, unit-testable.
 * // PT: Trilhas ópticas 3D orientadas a dados em coordenadas locais da estrutura (D-567 Onda 1). Java puro, testável.
 * // ZH: 数据驱动的结构局部坐标 3D 光导路径（D-567 第一波）。纯 Java，可单元测试。
 */
public final class StructureConduitData {

    public record Path(
                       List<float[]> points,
                       float width,
                       float[] color,
                       float delay,
                       float speed,
                       boolean activeOnly,
                       int phase) {}

    public final List<Path> arcs;
    public final List<Path> feeds;
    public final List<Path> channels;
    public final List<Path> waves;

    private static final Logger LOGGER = Logger.getLogger(StructureConduitData.class.getName());
    private static final Map<String, Optional<StructureConduitData>> CACHE = new ConcurrentHashMap<>();

    private StructureConduitData(List<Path> arcs, List<Path> feeds, List<Path> channels, List<Path> waves) {
        this.arcs = List.copyOf(arcs);
        this.feeds = List.copyOf(feeds);
        this.channels = List.copyOf(channels);
        this.waves = List.copyOf(waves);
    }

    @Nullable
    public static StructureConduitData get(String resourcePath) {
        if (resourcePath == null || resourcePath.isEmpty()) return null;
        return CACHE.computeIfAbsent(resourcePath, p -> {
            try (var in = StructureConduitData.class.getClassLoader().getResourceAsStream(p)) {
                return Optional.ofNullable(read(in));
            } catch (IOException | RuntimeException e) {
                LOGGER.log(Level.SEVERE, "Failed to load conduits from " + p, e);
                return Optional.empty();
            }
        }).orElse(null);
    }

    @Nullable
    public static StructureConduitData read(@Nullable InputStream raw) throws IOException {
        if (raw == null) return null;
        try (var reader = new InputStreamReader(raw, StandardCharsets.UTF_8)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            return new StructureConduitData(
                    readGroup(root.getAsJsonArray("arcs")),
                    readGroup(root.getAsJsonArray("feeds")),
                    readGroup(root.getAsJsonArray("channels")),
                    readGroup(root.getAsJsonArray("waves")));
        }
    }

    public static int stride(double distance) {
        return distance < 96.0 ? 1 : (distance < 192.0 ? 2 : 4);
    }

    public static float visibility(double distance, double maxDist) {
        if (distance >= maxDist) return 0.0f;
        double fadeStart = Math.max(0.0, maxDist - 40.0);
        if (distance <= fadeStart) return 1.0f;
        float t = (float) ((distance - fadeStart) / Math.max(1.0, maxDist - fadeStart));
        return 1.0f - (t * t * (3.0f - 2.0f * t));
    }

    private static List<Path> readGroup(@Nullable JsonArray array) throws IOException {
        if (array == null || array.isEmpty()) return List.of();
        var out = new ArrayList<Path>(array.size());
        for (var el : array) {
            var o = el.getAsJsonObject();
            var ptsArr = o.getAsJsonArray("points");
            if (ptsArr == null || ptsArr.size() < 2) {
                throw new IOException("Conduit path must have at least 2 points");
            }
            var pts = new ArrayList<float[]>(ptsArr.size());
            for (var pEl : ptsArr) {
                var p = pEl.getAsJsonArray();
                float x = p.get(0).getAsFloat();
                float y = p.get(1).getAsFloat();
                float z = p.get(2).getAsFloat();
                if (!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) {
                    throw new IOException("Non-finite conduit point");
                }
                pts.add(new float[] { x, y, z });
            }
            float width = o.has("width") ? o.get("width").getAsFloat() : 0.20f;
            if (!Float.isFinite(width) || width <= 0.0f) {
                throw new IOException("Invalid conduit width: " + width);
            }
            float[] color = { 0.22f, 0.78f, 1.0f, 0.90f };
            if (o.has("color")) {
                var c = o.getAsJsonArray("color");
                for (int i = 0; i < Math.min(4, c.size()); i++) {
                    color[i] = c.get(i).getAsFloat();
                }
            }
            float delay = o.has("delay") ? o.get("delay").getAsFloat() : 0.0f;
            float speed = o.has("speed") ? o.get("speed").getAsFloat() : 1.0f;
            boolean activeOnly = o.has("activeOnly") && o.get("activeOnly").getAsBoolean();
            int phase = o.has("phase") ? o.get("phase").getAsInt() : 1;
            out.add(new Path(List.copyOf(pts), width, color, delay, speed, activeOnly, phase));
        }
        return out;
    }
}
