package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.typeomega.core.mega.system.SkyStarNetwork;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static com.typeomega.core.mega.common.client.MegaFxRenderer.draw;
import static com.typeomega.core.mega.common.client.MegaFxRenderer.mix;
import static com.typeomega.core.mega.common.client.MegaFxRenderer.set;

/**
 * The sun in the sky of a star system: the system's own star with the photosphere shader, coloured by its temperature
 * and sized by its radius; a white dwarf or neutron star as a hot point, a black hole as a shadow with its photon ring.
 * The Ad Astra sky of these dimensions keeps its stars but no sun texture.
 */
public final class MegaSkyStar {

    /** Where the star hangs: high in the south-east, fixed (the systems have no day cycle). */
    // EN: In Minecraft, +X is East and +Z is South (-Z was North-East, so looking south-east missed the star).
    // PT: No Minecraft, +X é Leste e +Z é Sul (-Z ficava a Nordeste, então olhar para sudeste não mostrava a estrela).
    // ZH: 在 Minecraft 中 +X 为东、+Z 为南（此前 -Z 位于东北方，向东南看会找不到恒星）。
    private static final Vector3f DIR = new Vector3f(0.45f, 0.78f, 0.43f).normalize();
    private static final float DISTANCE = 120;

    private MegaSkyStar() {}

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        var sky = SkyStarNetwork.current;
        var level = Minecraft.getInstance().level;
        if (sky.kind() == Kind.NONE || level == null ||
                !level.dimension().location().toString().equals(sky.dimension()))
            return;
        var opaque = MegaFxShaders.fx;
        var glow = MegaFxShaders.fxAdd;
        if (opaque == null || glow == null) return;
        float time = (float) ((net.minecraft.Util.getMillis() % 3_600_000L) / 1000.0);
        for (var sh : new net.minecraft.client.renderer.ShaderInstance[] { opaque, glow })
            sh.safeGetUniform("Time").set(time);
        // EN: Angular radius 0.05 rad (about ten Suns as seen from Earth) times the drawn scale, so a red dwarf
        // still reads and a blue giant fills a good part of the sky.
        // PT: Raio angular de 0,05 rad (umas dez vezes o Sol visto da Terra) vezes a escala desenhada, para a anã
        // vermelha ainda aparecer e a gigante azul tomar boa parte do céu.
        // ZH: 角半径 0.05 弧度（约为地球所见太阳的十倍）乘以绘制比例，使红矮星仍可见，蓝巨星占据大片天空。
        float r = DISTANCE * 0.05f * Math.max(0.3f, sky.scale());
        var model = new Matrix4f(event.getPoseStack().last().pose())
                .translate(DIR.x * DISTANCE, DIR.y * DISTANCE, DIR.z * DISTANCE);
        var proj = new Matrix4f(event.getProjectionMatrix());
        try {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            var body = new Matrix4f(model).scale(r);
            boolean hole = sky.kind() == Kind.BLACK_HOLE;
            float[] hot = hole ? new float[] { 1, 0.78f, 0.45f, 1 } : MegaFx.blackbody(sky.temperature());
            if (hole) {
                set(opaque, 6, null, null, null, null, null);
                draw(MegaFxMeshes.sphere(), body, proj, opaque);
            } else if (sky.kind() == Kind.NEUTRON_STAR) {
                set(opaque, 14, new float[] { 0.75f, 0.85f, 1, 1 }, new float[] { 0.35f, 0.5f, 1, 1 },
                        new float[] { 1.2f, 7, 0, 0 }, null, null);
                draw(MegaFxMeshes.sphere(), body, proj, opaque);
            } else {
                set(opaque, 0, hot, MegaFx.blackbody(sky.temperature() * 0.62f), new float[] { 1.3f, 30, 0, 0 },
                        null, null);
                draw(MegaFxMeshes.sphere(), body, proj, opaque);
            }
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            float pulse = MegaRenderConfig.skyEventsEnabled() ? starPulse(sky.kind(), time) : 1.0f;
            if (hole) {
                set(glow, 11, mix(hot, 0.6f * pulse), new float[] { 1, 0.5f, 0.2f, 1 },
                        new float[] { 0.9f * pulse, 0, 0, 0 }, null, null);
                draw(MegaFxMeshes.sphere(), new Matrix4f(model).scale(r * 1.04f), proj, glow);
                // Halo seen nearly face-on from the planet: a full ring of lensed disk light.
                float size = r * 2.6f;
                set(glow, 12, scale(hot, pulse), new float[] { 0.9f * pulse, 0.4f * pulse, 0.7f * pulse, 1 },
                        new float[] { 0.8f * pulse, r * 1.04f / size, 0, 0 },
                        new float[] { 0, 1, 0.2f, 0 }, new float[] { size, 0, 0, 0 });
                draw(MegaFxMeshes.quad(), model, proj, glow);
            } else {
                // Corona with streamers, then the wide bloom (as the in-world stars).
                set(glow, 7, scale(hot, pulse), new float[] { hot[0] * pulse, hot[1] * 0.7f * pulse,
                        hot[2] * 0.5f * pulse, 1 },
                        new float[] { 0.6f * pulse, 1 / 3.2f, 4.2f, 0.85f }, new float[4],
                        new float[] { r * 3.2f * (0.92f + 0.08f * pulse), r, r, 0 });
                draw(MegaFxMeshes.quad(), model, proj, glow);
                set(glow, 7, scale(hot, 0.32f * pulse), scale(hot, 0.12f * pulse),
                        new float[] { 0.3f * pulse, 1 / 8.5f, 5.5f, 0 },
                        new float[4], new float[] { r * 8.5f, r, r, 0 });
                draw(MegaFxMeshes.quad(), model, proj, glow);
            }
            MegaSkyAmbience.drawAmbience(event, sky, time, glow);
        } finally {
            VertexBuffer.unbind();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
        }
    }

    /** Star-type pulse modulation for the corona/halo (PROPOSTA_CEU_VIVO_v01). */
    private static float starPulse(Kind kind, float time) {
        return switch (kind) {
            // EN: Neutron star / pulsar beams sweep at 1.8 Hz.
            // PT: Estrela de nêutrons / pulsar pulsa em 1,8 Hz.
            // ZH: 中子星/脉冲星以 1.8 Hz 周期闪烁。
            case NEUTRON_STAR -> 0.72f + 0.58f * (float) Math.pow(0.5 + 0.5 * Math.sin(time * Math.PI * 3.6), 4.0);
            case BLACK_HOLE -> 1.0f + 0.14f * (float) (Math.sin(time * 3.1) * Math.cos(time * 1.7));
            case RED_DWARF -> 1.0f + 0.45f * (float) Math.pow(Math.max(0.0, Math.sin(time * Math.PI / 12.0)), 10.0);
            default -> 1.0f + 0.08f * (float) Math.sin(time * 0.7);
        };
    }

    private static float[] scale(float[] c, float f) {
        return new float[] { c[0] * f, c[1] * f, c[2] * f, 1 };
    }
}
