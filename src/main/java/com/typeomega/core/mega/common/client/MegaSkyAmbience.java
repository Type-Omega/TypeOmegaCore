package com.typeomega.core.mega.common.client;

import net.minecraft.Util;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import com.mojang.blaze3d.vertex.VertexBuffer;
import com.typeomega.core.mega.system.SkyStarNetwork.Sky;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.SystemSkyLayout;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static com.typeomega.core.mega.common.client.MegaFxRenderer.draw;
import static com.typeomega.core.mega.common.client.MegaFxRenderer.set;

/**
 * Dynamic background events in star-system skies during {@code AFTER_SKY}: soft drifting nebulae, shooting stars, and
 * rare distant quasars with bipolar jets (PROPOSTA_CEU_VIVO_v01).
 */
public final class MegaSkyAmbience {

    private static final float DIST = 135f;

    private MegaSkyAmbience() {}

    /** Renders all background sky ambience layers while {@code glow} additive blend and depthMask(false) are active. */
    public static void drawAmbience(RenderLevelStageEvent event, Sky sky, SystemSkyLayout layout, float time,
                                    ShaderInstance glow) {
        if (!MegaRenderConfig.skyEventsEnabled()) return;
        float intensity = MegaRenderConfig.skyEventIntensity();
        if (intensity <= 0.01f) return;

        var basePose = event.getPoseStack().last().pose();
        var proj = new Matrix4f(event.getProjectionMatrix());
        long millis = Util.getMillis();

        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.blendFunc(
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
        drawNebulae(basePose, proj, layout, time, intensity, glow);
        drawShootingStars(basePose, proj, millis, intensity, glow);
        drawQuasar(basePose, proj, sky.kind(), millis, intensity, glow);
        VertexBuffer.unbind();
    }

    private static void drawNebulae(Matrix4f basePose, Matrix4f proj, SystemSkyLayout layout, float time,
                                    float intensity, ShaderInstance glow) {
        // EN: Slow drift (0.002 rad/s) keeps the backdrop alive without distracting from factory builds.
        // PT: Deriva lenta (0,002 rad/s) mantém o fundo vivo sem distrair da construção da fábrica.
        // ZH: 缓慢漂移（0.002 rad/s）让背景保持生机而不分散建造注意力。
        float drift = time * 0.002f;
        float[][] palette = new float[][] { layout.nebulaPrimary, layout.nebulaSecondary };
        for (int i = 0; i < 3; i++) {
            float az = drift + i * 2.094f;
            float el = 0.22f + 0.18f * (i % 2);
            float cx = (float) (Math.cos(az) * Math.cos(el)) * DIST;
            float cy = (float) Math.sin(el) * DIST;
            float cz = (float) (Math.sin(az) * Math.cos(el)) * DIST;
            var m = new Matrix4f(basePose).translate(cx, cy, cz);
            float size = (44f + i * 10f);
            float alpha = (0.11f + 0.03f * (i % 2)) * intensity;
            set(glow, 7, scaled(palette[0], alpha), scaled(palette[1], alpha * 0.6f),
                    new float[] { 0.45f, 0f, 2.5f, 0 }, new float[4], new float[] { size, 0f, 0f, 0 });
            draw(MegaFxMeshes.quad(), m, proj, glow);
        }
    }

    private static void drawShootingStars(Matrix4f basePose, Matrix4f proj, long millis, float intensity,
                                          ShaderInstance glow) {
        // EN: Deterministic 12 s time windows so meteors need no per-frame state or allocations.
        // PT: Janelas determinísticas de 12 s dispensam estado ou alocações por quadro para meteoros.
        // ZH: 采用 12 秒确定性时间窗，无需每帧分配或维护流星状态。
        long window = millis / 12_000L;
        float phase = (millis % 12_000L) / 1000f;
        float start = 1.5f + hash01(window * 31L) * 7.5f;
        float dur = 0.85f;
        if (phase < start || phase > start + dur) return;

        float u = (phase - start) / dur;
        float az = hash01(window * 17L + 3) * 6.283f;
        float el = 0.35f + hash01(window * 53L + 7) * 0.45f;
        var origin = new Vector3f((float) (Math.cos(az) * Math.cos(el)), (float) Math.sin(el),
                (float) (Math.sin(az) * Math.cos(el))).normalize();
        var tangent = new Vector3f(-origin.z, -0.35f, origin.x).normalize();

        int trail = 6;
        for (int k = 0; k < trail; k++) {
            float ku = Math.max(0f, u - k * 0.045f);
            var p = new Vector3f(origin).add(new Vector3f(tangent).mul((ku - 0.5f) * 0.48f)).normalize().mul(DIST);
            float fade = (1f - (float) k / trail) * (float) Math.sin(u * Math.PI) * intensity;
            float size = (1.6f - k * 0.2f);
            set(glow, 7, new float[] { 0.95f * fade, 0.97f * fade, 1.0f * fade, 1 },
                    new float[] { 0.55f * fade, 0.78f * fade, 1.0f * fade, 1 },
                    new float[] { 0.9f, 1 / 2.2f, 0, 0 }, new float[4], new float[] { size, 0.4f, 0.4f, 0 });
            draw(MegaFxMeshes.quad(), new Matrix4f(basePose).translate(p.x, p.y, p.z), proj, glow);
        }
    }

    private static void drawQuasar(Matrix4f basePose, Matrix4f proj, Kind kind, long millis, float intensity,
                                   ShaderInstance glow) {
        long periodMs = (kind == Kind.BLACK_HOLE || kind == Kind.NEUTRON_STAR) ? 75_000L : 120_000L;
        float activeS = 16.0f;
        long window = millis / periodMs;
        float sec = (millis % periodMs) / 1000f;
        if (sec > activeS) return;

        float env = (float) Math.sin((sec / activeS) * Math.PI) * intensity;
        float az = 2.6f + hash01(window * 97L) * 1.4f;
        float el = 0.28f + hash01(window * 131L) * 0.3f;
        var pos = new Vector3f((float) (Math.cos(az) * Math.cos(el)), (float) Math.sin(el),
                (float) (Math.sin(az) * Math.cos(el))).normalize().mul(DIST);
        var jetDir = new Vector3f(0.3f, 0.9f, -0.25f).normalize();

        set(glow, 7, new float[] { 0.75f * env, 0.88f * env, 1.0f * env, 1 },
                new float[] { 0.45f * env, 0.55f * env, 1.0f * env, 1 },
                new float[] { 0.85f, 1 / 3.0f, 4f, 0 }, new float[4], new float[] { 4.2f, 1.0f, 1.0f, 0 });
        draw(MegaFxMeshes.quad(), new Matrix4f(basePose).translate(pos.x, pos.y, pos.z), proj, glow);

        for (int sign : new int[] { -1, 1 }) {
            for (int k = 1; k <= 5; k++) {
                float d = k * 2.4f;
                float a = env * (1f - k * 0.16f) * 0.65f;
                var jp = new Vector3f(pos).add(new Vector3f(jetDir).mul(sign * d));
                set(glow, 7, new float[] { 0.55f * a, 0.78f * a, 1.0f * a, 1 },
                        new float[] { 0.3f * a, 0.45f * a, 0.95f * a, 1 },
                        new float[] { 0.65f, 1 / 2.2f, 0, 0 }, new float[4],
                        new float[] { 1.4f - k * 0.16f, 0.5f, 0.5f, 0 });
                draw(MegaFxMeshes.quad(), new Matrix4f(basePose).translate(jp.x, jp.y, jp.z), proj, glow);
            }
        }
    }

    private static float[][] nebulaPalette(Kind kind) {
        return switch (kind) {
            case BLACK_HOLE, NEUTRON_STAR, WHITE_DWARF -> new float[][] {
                    { 0.35f, 0.48f, 0.98f }, { 0.68f, 0.35f, 0.92f }
            };
            case RED_DWARF -> new float[][] {
                    { 0.96f, 0.36f, 0.22f }, { 0.85f, 0.54f, 0.24f }
            };
            default -> new float[][] {
                    { 0.34f, 0.72f, 0.96f }, { 0.92f, 0.76f, 0.44f }
            };
        };
    }

    private static float[] scaled(float[] rgb, float k) {
        return new float[] { rgb[0] * k, rgb[1] * k, rgb[2] * k, 1f };
    }

    private static float hash01(long seed) {
        long x = (seed ^ 0x5DEECE66DL) * 0xBF58476D1CE4E5B9L;
        x = (x ^ (x >>> 30)) * 0x94D049BB133111EBL;
        return ((x ^ (x >>> 31)) & 0xFFFFL) / 65535.0f;
    }
}
