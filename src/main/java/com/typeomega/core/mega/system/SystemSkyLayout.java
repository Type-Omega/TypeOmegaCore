package com.typeomega.core.mega.system;

import com.typeomega.core.mega.system.StarPhysics.Kind;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * EN: Deterministic sky layout for a star system: nebula colours, Milky Way orientation, rare aurora and constellation
 * patterns, and pixelated planets/moons. Pure data so both the client sky renderer and server GameTests can read it.
 * PT: Arranjo determinístico do céu de um sistema estelar: cores de nebulosa, orientação da Via-Láctea, eventos raros
 * de aurora e constelações, e planetas/luas pixelados. Dados puros para cliente e GameTests lerem igualmente.
 * ZH: 恒星系天空的确定性布局：星云色彩、银河系倾角、稀有极光与星座连线以及像素化行星/卫星。纯数据结构，客户端渲染器与服务端 GameTest 共用。
 */
public final class SystemSkyLayout {

    public enum BodyStyle {
        GAS_GIANT,
        ROCKY,
        MOON,
        ICE
    }

    public record Body(float dx, float dy, float dz, float angularRadius, int pixelRes, BodyStyle style,
                       float[] primary, float[] secondary, float[] accent, boolean hasRing, float[] ringColor,
                       float ringTilt, float bodySeed) {

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof Body o)) return false;
            return Float.compare(dx, o.dx) == 0 && Float.compare(dy, o.dy) == 0 &&
                    Float.compare(dz, o.dz) == 0 && Float.compare(angularRadius, o.angularRadius) == 0 &&
                    pixelRes == o.pixelRes && style == o.style && hasRing == o.hasRing &&
                    Float.compare(ringTilt, o.ringTilt) == 0 && Float.compare(bodySeed, o.bodySeed) == 0 &&
                    Arrays.equals(primary, o.primary) && Arrays.equals(secondary, o.secondary) &&
                    Arrays.equals(accent, o.accent) && Arrays.equals(ringColor, o.ringColor);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(new int[] { Float.floatToIntBits(dx), Float.floatToIntBits(dy),
                    Float.floatToIntBits(dz), pixelRes, style.ordinal(), Arrays.hashCode(primary) });
        }
    }

    public final long seed;
    public final float[] nebulaPrimary;
    public final float[] nebulaSecondary;
    public final float milkyWayTilt;
    public final float milkyWayYaw;
    public final boolean hasAurora;
    public final float[] auroraColor;
    public final boolean hasConstellation;
    public final float[] constellationDir;
    public final float[][] constellationNodes;
    public final int[][] constellationEdges;
    public final List<Body> bodies;

    private SystemSkyLayout(long seed, float[] nebulaPrimary, float[] nebulaSecondary, float milkyWayTilt,
                            float milkyWayYaw, boolean hasAurora, float[] auroraColor, boolean hasConstellation,
                            float[] constellationDir, float[][] constellationNodes, int[][] constellationEdges,
                            List<Body> bodies) {
        this.seed = seed;
        this.nebulaPrimary = nebulaPrimary;
        this.nebulaSecondary = nebulaSecondary;
        this.milkyWayTilt = milkyWayTilt;
        this.milkyWayYaw = milkyWayYaw;
        this.hasAurora = hasAurora;
        this.auroraColor = auroraColor;
        this.hasConstellation = hasConstellation;
        this.constellationDir = constellationDir;
        this.constellationNodes = constellationNodes;
        this.constellationEdges = constellationEdges;
        this.bodies = List.copyOf(bodies);
    }

    public static long effectiveSeed(String dimension, long rawSeed) {
        if (rawSeed != 0L) return rawSeed;
        long h = 0x9E3779B97F4A7C15L;
        for (int i = 0; i < dimension.length(); i++) {
            h = mix64(h ^ dimension.charAt(i));
        }
        return h == 0L ? 0x4E45585553L : h;
    }

    public static SystemSkyLayout forSystem(String dimension, long rawSeed, Kind kind, int visitedMask) {
        long s = effectiveSeed(dimension, rawSeed);
        boolean isNexus = StarSystems.NEXUS.location().toString().equals(dimension);

        // EN: Nebula colours derived from the system seed (Nexus keeps a warm amber/indigo palette).
        // PT: Cores da nebulosa tiradas da seed do sistema (o Nexus mantém uma paleta âmbar/índigo quente).
        // ZH: 星云色彩由星系种子生成（连结星系保持温暖的琥珀/靛蓝配色）。
        float hueA = isNexus ? 0.08f : hash01(mix64(s ^ 0x1111111111111111L));
        float hueB = isNexus ? 0.62f : (hueA + 0.18f + 0.35f * hash01(mix64(s ^ 0x2222222222222222L))) % 1.0f;
        float[] nebA = hsvToRgb(hueA, 0.68f, 0.88f);
        float[] nebB = hsvToRgb(hueB, 0.62f, 0.78f);

        float tilt = 0.42f + 0.48f * hash01(mix64(s ^ 0x3333333333333333L));
        float yaw = 6.2831853f * hash01(mix64(s ^ 0x4444444444444444L));

        // Rare events: aurora (~28% of systems) and constellation (~35% of systems).
        boolean aurora = (mix64(s ^ 0xA0761D6478BD642FL) & 0xFFL) < 72L;
        float auroraHue = 0.36f + 0.14f * hash01(mix64(s ^ 0x5555555555555555L));
        float[] auroraCol = hsvToRgb(auroraHue, 0.82f, 0.95f);

        boolean constellation = (mix64(s ^ 0xE7037ED1A0B428DBL) & 0xFFL) < 90L;
        float conAz = 6.2831853f * hash01(mix64(s ^ 0x6666666666666666L));
        float conEl = 0.42f + 0.38f * hash01(mix64(s ^ 0x7777777777777777L));
        float[] conDir = unitFromSpherical(conAz, conEl);
        int nodeCount = 5 + (int) (Long.remainderUnsigned(mix64(s ^ 0x8888888888888888L), 3));
        float[][] nodes = new float[nodeCount][2];
        for (int i = 0; i < nodeCount; i++) {
            float nx = (hash01(mix64(s ^ (0x9000L + i * 31L))) - 0.5f) * 0.36f;
            float ny = (hash01(mix64(s ^ (0xA000L + i * 37L))) - 0.5f) * 0.28f;
            nodes[i] = new float[] { nx, ny };
        }
        int[][] edges = buildEdges(nodeCount, s);

        List<Body> bodies = isNexus ? nexusBodies(visitedMask) : proceduralBodies(s, kind);
        return new SystemSkyLayout(s, nebA, nebB, tilt, yaw, aurora, auroraCol, constellation, conDir, nodes, edges,
                bodies);
    }

    private static int[][] buildEdges(int count, long seed) {
        List<int[]> list = new ArrayList<>();
        for (int i = 1; i < count; i++) {
            int parent = (int) Long.remainderUnsigned(mix64(seed ^ (0xB000L + i * 17L)), i);
            list.add(new int[] { parent, i });
        }
        if (count >= 4) {
            int a = (int) Long.remainderUnsigned(mix64(seed ^ 0xC001L), count);
            int b = (a + 2) % count;
            list.add(new int[] { a, b });
        }
        return list.toArray(new int[0][]);
    }

    private static List<Body> nexusBodies(int visitedMask) {
        List<Body> out = new ArrayList<>();
        // EN: Fixed Nexus trio: ringed violet gas giant, terracotta super-earth, and a close cratered moon.
        // PT: Trio fixo do Nexus: gigante gasoso violeta com anéis, super-terra terracota e uma lua próxima com
        // crateras.
        // ZH: 连结星系固定三星组：带环紫罗兰气态巨行星、赤褐类地行星与近距离陨石坑卫星。
        float[] d1 = unitFromSpherical(2.35f, 0.38f);
        out.add(new Body(d1[0], d1[1], d1[2], 0.115f, 20, BodyStyle.GAS_GIANT,
                new float[] { 0.36f, 0.20f, 0.52f }, new float[] { 0.16f, 0.11f, 0.28f },
                new float[] { 0.98f, 0.68f, 0.28f }, true, new float[] { 0.22f, 0.85f, 0.88f }, 0.42f, 1.3f));

        float[] d2 = unitFromSpherical(1.88f, 0.52f);
        out.add(new Body(d2[0], d2[1], d2[2], 0.072f, 16, BodyStyle.ROCKY,
                new float[] { 0.82f, 0.33f, 0.18f }, new float[] { 0.48f, 0.16f, 0.10f },
                new float[] { 0.82f, 0.92f, 0.98f }, false, new float[3], 0f, 4.7f));

        float[] d3 = unitFromSpherical(2.58f, 0.46f);
        out.add(new Body(d3[0], d3[1], d3[2], 0.036f, 12, BodyStyle.MOON,
                new float[] { 0.72f, 0.76f, 0.80f }, new float[] { 0.34f, 0.37f, 0.42f },
                new float[] { 0.88f, 0.90f, 0.94f }, false, new float[3], 0f, 7.1f));

        // Visited Ad Astra planets (bits 0..4: Moon, Mars, Venus, Mercury, Glacio).
        if ((visitedMask & (1 << 0)) != 0) {
            float[] p = unitFromSpherical(4.10f, 0.34f);
            out.add(new Body(p[0], p[1], p[2], 0.048f, 14, BodyStyle.MOON,
                    new float[] { 0.82f, 0.82f, 0.85f }, new float[] { 0.46f, 0.47f, 0.50f },
                    new float[] { 0.94f, 0.94f, 0.96f }, false, new float[3], 0f, 11.2f));
        }
        if ((visitedMask & (1 << 1)) != 0) {
            float[] p = unitFromSpherical(4.85f, 0.42f);
            out.add(new Body(p[0], p[1], p[2], 0.056f, 16, BodyStyle.ROCKY,
                    new float[] { 0.85f, 0.35f, 0.20f }, new float[] { 0.48f, 0.18f, 0.11f },
                    new float[] { 0.92f, 0.94f, 0.98f }, false, new float[3], 0f, 13.5f));
        }
        if ((visitedMask & (1 << 2)) != 0) {
            float[] p = unitFromSpherical(5.45f, 0.29f);
            out.add(new Body(p[0], p[1], p[2], 0.062f, 16, BodyStyle.GAS_GIANT,
                    new float[] { 0.90f, 0.72f, 0.36f }, new float[] { 0.65f, 0.42f, 0.16f },
                    new float[] { 0.98f, 0.88f, 0.58f }, false, new float[3], 0f, 17.8f));
        }
        if ((visitedMask & (1 << 3)) != 0) {
            float[] p = unitFromSpherical(0.35f, 0.25f);
            out.add(new Body(p[0], p[1], p[2], 0.040f, 12, BodyStyle.MOON,
                    new float[] { 0.56f, 0.52f, 0.49f }, new float[] { 0.29f, 0.26f, 0.24f },
                    new float[] { 0.74f, 0.68f, 0.62f }, false, new float[3], 0f, 21.4f));
        }
        if ((visitedMask & (1 << 4)) != 0) {
            float[] p = unitFromSpherical(3.45f, 0.62f);
            out.add(new Body(p[0], p[1], p[2], 0.064f, 16, BodyStyle.ICE,
                    new float[] { 0.62f, 0.90f, 0.98f }, new float[] { 0.29f, 0.53f, 0.72f },
                    new float[] { 0.92f, 0.98f, 1.00f }, false, new float[3], 0f, 25.9f));
        }
        return out;
    }

    private static List<Body> proceduralBodies(long seed, Kind kind) {
        if (kind == Kind.NONE) return List.of();
        int count = 1 + (int) Long.remainderUnsigned(mix64(seed ^ 0x8EBC6AF09C88C6E3L), 3);
        List<Body> out = new ArrayList<>(count);
        float baseAz = 2.0f + 2.2f * hash01(mix64(seed ^ 0xD001L));
        BodyStyle[] styles = BodyStyle.values();
        for (int i = 0; i < count; i++) {
            long bs = mix64(seed ^ (0xE000L + i * 97L));
            float az = (baseAz + i * 1.45f + 0.4f * hash01(bs)) % 6.2831853f;
            float el = 0.24f + 0.48f * hash01(mix64(bs ^ 0x1234L));
            float[] dir = unitFromSpherical(az, el);
            BodyStyle style = styles[(int) Long.remainderUnsigned(mix64(bs ^ 0x5678L), styles.length)];
            float radius = switch (style) {
                case GAS_GIANT -> 0.088f + 0.036f * hash01(mix64(bs ^ 0x9ABCL));
                case MOON -> 0.032f + 0.016f * hash01(mix64(bs ^ 0x9ABCL));
                default -> 0.052f + 0.028f * hash01(mix64(bs ^ 0x9ABCL));
            };
            int res = style == BodyStyle.GAS_GIANT ? 20 : style == BodyStyle.MOON ? 12 : 16;
            float hue = hash01(mix64(bs ^ 0xDEF0L));
            float[] pri = hsvToRgb(hue, style == BodyStyle.MOON ? 0.16f : 0.65f, 0.85f);
            float[] sec = hsvToRgb((hue + 0.07f) % 1.0f, style == BodyStyle.MOON ? 0.18f : 0.72f, 0.44f);
            float[] acc = hsvToRgb((hue + 0.45f) % 1.0f, 0.55f, 0.95f);
            boolean ring = style == BodyStyle.GAS_GIANT && (mix64(bs ^ 0x777L) & 1L) == 0L;
            float[] ringCol = hsvToRgb((hue + 0.32f) % 1.0f, 0.55f, 0.90f);
            float ringTilt = 0.25f + 0.5f * hash01(mix64(bs ^ 0x333L));
            out.add(new Body(dir[0], dir[1], dir[2], radius, res, style, pri, sec, acc, ring, ringCol, ringTilt,
                    1.0f + (bs & 0xFFL) * 0.1f));
        }
        return out;
    }

    private static float[] unitFromSpherical(float az, float el) {
        float ce = (float) Math.cos(el);
        return new float[] { (float) (Math.cos(az) * ce), (float) Math.sin(el), (float) (Math.sin(az) * ce) };
    }

    private static float[] hsvToRgb(float h, float s, float v) {
        float hh = (h - (float) Math.floor(h)) * 6.0f;
        int i = (int) Math.floor(hh);
        float f = hh - i;
        float p = v * (1.0f - s);
        float q = v * (1.0f - s * f);
        float t = v * (1.0f - s * (1.0f - f));
        return switch (i % 6) {
            case 0 -> new float[] { v, t, p };
            case 1 -> new float[] { q, v, p };
            case 2 -> new float[] { p, v, t };
            case 3 -> new float[] { p, q, v };
            case 4 -> new float[] { t, p, v };
            default -> new float[] { v, p, q };
        };
    }

    private static long mix64(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    private static float hash01(long z) {
        return (z & 0xFFFFL) / 65535.0f;
    }
}
