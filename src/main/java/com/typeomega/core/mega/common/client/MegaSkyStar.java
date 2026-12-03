package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.typeomega.core.mega.system.SkyStarNetwork;
import com.typeomega.core.mega.system.SkyStarNetwork.Sky;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.StarSystems;
import com.typeomega.core.mega.system.SystemSkyLayout;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import static com.typeomega.core.mega.common.client.MegaFxRenderer.draw;
import static com.typeomega.core.mega.common.client.MegaFxRenderer.mix;
import static com.typeomega.core.mega.common.client.MegaFxRenderer.set;

/**
 * The sky of a star system: fixed backdrop (Milky Way, seed-tinted nebula, star dust), pixelated planets and moons
 * with star-facing illumination, the system's own star (normal, lifted, suppressed, or black hole with disk), and
 * rare sky events (aurora, gaze-triggered constellations, shooting stars, quasars).
 */
public final class MegaSkyStar {

    /** Where the star hangs: high in the south-east, fixed (the systems have no day cycle). */
    // EN: In Minecraft, +X is East and +Z is South (-Z was North-East, so looking south-east missed the star).
    // PT: No Minecraft, +X é Leste e +Z é Sul (-Z ficava a Nordeste, então olhar para sudeste não mostrava a estrela).
    // ZH: 在 Minecraft 中 +X 为东、+Z 为南（此前 -Z 位于东北方，向东南看会找不到恒星）。
    private static final Vector3f DIR = new Vector3f(0.45f, 0.78f, 0.43f).normalize();
    private static final float DISTANCE = 120;

    private static boolean loggedFailure;
    private static final boolean STAR_AND_EVENTS = false;

    private MegaSkyStar() {}

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        var level = Minecraft.getInstance().level;
        if (level == null || !StarSystems.isSystem(level.dimension())) return;

        String dimId = level.dimension().location().toString();
        Sky sky = SkyStarNetwork.current;
        if (!dimId.equals(sky.dimension())) {
            sky = new Sky(dimId, Kind.NONE, 0, 0, 0, 0, 0, false, 0);
        }

        var opaque = MegaFxShaders.fx;
        var glow = MegaFxShaders.fxAdd;
        if (opaque == null || glow == null) return;
        float time = (float) ((net.minecraft.Util.getMillis() % 3_600_000L) / 1000.0);
        for (var sh : new net.minecraft.client.renderer.ShaderInstance[] { opaque, glow })
            sh.safeGetUniform("Time").set(time);

        var pose = new Matrix4f(event.getPoseStack().last().pose());
        var proj = new Matrix4f(event.getProjectionMatrix());
        var layout = SystemSkyLayout.forSystem(dimId, sky.seed(), sky.kind(), sky.visitedMask());

        try {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();

            // 1. Background always rendered (Milky Way, star dust, seed nebula), even at minimum config or Kind.NONE.
            MegaSkyBackdrop.drawBackground(pose, proj, layout, glow);

            // 2. Pixelated planets and moons (lit hemisphere facing DIR), skipped in disintegrated stellar slots.
            MegaSkyBackdrop.drawBodies(pose, proj, layout, DIR, sky.kind(), opaque, glow);

            // EN: Star and sky events stay off in the full pack until their conflict is found: drawing them made the
            // rest of the frame vanish (world, hand) with Embeddium/Oculus present; background and bodies are safe.
            // PT: Estrela e eventos ficam desligados no pack completo até o conflito ser achado: desenhá-los fazia o
            // resto do frame sumir (mundo, mão) com Embeddium/Oculus presentes; fundo e corpos são seguros.
            // ZH: 在找到冲突原因之前，完整整合包中关闭恒星与天空事件：存在 Embeddium/Oculus 时绘制它们会使该帧其余部分（世界、手）
            // 消失；背景与天体是安全的。
            if (!STAR_AND_EVENTS) return;
            // 3. The system's star (if present).
            if (sky.kind() != Kind.NONE) {
                drawStar(pose, proj, sky, time, opaque, glow);
            }

            // 4. Optional sky events (minimum config keeps only the fixed background + bodies + star).
            if (MegaRenderConfig.skyEventsEnabled()) {
                float intensity = MegaRenderConfig.skyEventIntensity();
                if (intensity > 0.01f) {
                    MegaSkyBackdrop.drawEvents(pose, proj, layout, sky.kind(), time, intensity);
                    MegaSkyAmbience.drawAmbience(event, sky, layout, time, glow);
                }
            }
        } catch (RuntimeException e) {
            // EN: A failure here must not take the rest of the frame with it (world, hand); log it once and go on.
            // PT: Uma falha aqui não pode levar o resto do frame junto (mundo, mão); registra uma vez e segue.
            // ZH: 此处出错不能连带丢失整帧其余内容（世界、手）；只记录一次并继续。
            if (!loggedFailure) {
                loggedFailure = true;
                com.typeomega.core.TypeOmegaMod.LOGGER.error("Star-system sky failed to draw", e);
            }
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableCull();
        }
    }

    private static void drawStar(Matrix4f pose, Matrix4f proj, Sky sky, float time,
                                 net.minecraft.client.renderer.ShaderInstance opaque,
                                 net.minecraft.client.renderer.ShaderInstance glow) {
        // EN: Angular radius 0.05 rad (about ten Suns as seen from Earth) times the drawn scale, so a red dwarf
        // still reads and a blue giant fills a good part of the sky.
        // PT: Raio angular de 0,05 rad (umas dez vezes o Sol visto da Terra) vezes a escala desenhada, para a anã
        // vermelha ainda aparecer e a gigante azul tomar boa parte do céu.
        // ZH: 角半径 0.05 弧度（约为地球所见太阳的十倍）乘以绘制比例，使红矮星仍可见，蓝巨星占据大片天空。
        float r = DISTANCE * 0.05f * Math.max(0.3f, sky.scale());
        var model = new Matrix4f(pose).translate(DIR.x * DISTANCE, DIR.y * DISTANCE, DIR.z * DISTANCE);

        RenderSystem.disableBlend();
        // EN: Without depth the back half of the sphere drew over the front and showed as a second, offset disc;
        // culling keeps only the near hemisphere.
        // PT: Sem profundidade, a metade de trás da esfera era desenhada por cima da frente e aparecia como um segundo
        // disco deslocado; o descarte de faces deixa só o hemisfério da frente.
        // ZH: 没有深度测试时，球体背面会画在正面之上，显示为偏移的第二个圆盘；开启面剔除后只保留朝向镜头的半球。
        RenderSystem.enableCull();
        var body = new Matrix4f(model).scale(r);
        boolean hole = sky.kind() == Kind.BLACK_HOLE;
        float sup = sky.suppression();
        float liftDim = sky.lifted() ? 0.68f : 1.0f;

        float[] hot = hole ? new float[] { 1, 0.78f, 0.45f, 1 } : MegaFx.blackbody(sky.temperature());
        if (!hole && sup > 0.01f) {
            // EN: Suppressed stars cool and redden as fusion is choked.
            // PT: Estrelas suprimidas esfriam e avermelham conforme a fusão é contida.
            // ZH: 被抑制的恒星因聚变受阻而变冷发红。
            hot = new float[] {
                    hot[0] * (1f - 0.1f * sup) + 0.98f * 0.1f * sup,
                    hot[1] * (1f - 0.65f * sup),
                    hot[2] * (1f - 0.85f * sup),
                    1f
            };
        }

        if (hole) {
            set(opaque, 6, null, null, null, null, null);
            draw(MegaFxMeshes.sphere(), body, proj, opaque);
        } else if (sky.kind() == Kind.NEUTRON_STAR) {
            set(opaque, 14, new float[] { 0.75f, 0.85f, 1, 1 }, new float[] { 0.35f, 0.5f, 1, 1 },
                    new float[] { 1.2f * liftDim, 7, 0, 0 }, null, null);
            draw(MegaFxMeshes.sphere(), body, proj, opaque);
        } else {
            float[] limb = sup > 0.01f ? new float[] { 0.85f, 0.14f, 0.06f, 1 } :
                    MegaFx.blackbody(sky.temperature() * 0.62f);
            set(opaque, 0, hot, limb, new float[] { 1.3f * liftDim, 30, 0, 0 }, null, null);
            draw(MegaFxMeshes.sphere(), body, proj, opaque);
        }

        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        float pulse = starPulse(sky.kind(), sup, time) * liftDim;
        if (hole) {
            set(glow, 11, mix(hot, 0.6f * pulse), new float[] { 1, 0.5f, 0.2f, 1 },
                    new float[] { 0.9f * pulse, 0, 0, 0 }, null, null);
            draw(MegaFxMeshes.sphere(), new Matrix4f(model).scale(r * 1.04f), proj, glow);
            float size = r * 2.6f;
            set(glow, 12, scale(hot, pulse), new float[] { 0.9f * pulse, 0.4f * pulse, 0.7f * pulse, 1 },
                    new float[] { 0.8f * pulse, r * 1.04f / size, 0, 0 },
                    new float[] { 0, 1, 0.2f, 0 }, new float[] { size, 0, 0, 0 });
            draw(MegaFxMeshes.quad(), model, proj, glow);
        } else {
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
    }

    /** Star-type and suppression pulse modulation for the corona/halo. */
    private static float starPulse(Kind kind, float suppression, float time) {
        float base = switch (kind) {
            // EN: Neutron star / pulsar beams sweep at 1.8 Hz.
            // PT: Estrela de nêutrons / pulsar pulsa em 1,8 Hz.
            // ZH: 中子星/脉冲星以 1.8 Hz 周期闪烁。
            case NEUTRON_STAR -> 0.72f + 0.58f * (float) Math.pow(0.5 + 0.5 * Math.sin(time * Math.PI * 3.6), 4.0);
            case BLACK_HOLE -> 1.0f + 0.14f * (float) (Math.sin(time * 3.1) * Math.cos(time * 1.7));
            case RED_DWARF -> 1.0f + 0.45f * (float) Math.pow(Math.max(0.0, Math.sin(time * Math.PI / 12.0)), 10.0);
            default -> 1.0f + 0.08f * (float) Math.sin(time * 0.7);
        };
        if (suppression > 0.01f) {
            float beat = 0.65f + 0.65f * (float) Math.pow(0.5 + 0.5 * Math.sin(time * 4.2), 2.0);
            return base * (1f - suppression * 0.4f) + beat * suppression * 0.5f;
        }
        return base;
    }

    private static float[] scale(float[] c, float f) {
        return new float[] { c[0] * f, c[1] * f, c[2] * f, 1 };
    }
}
