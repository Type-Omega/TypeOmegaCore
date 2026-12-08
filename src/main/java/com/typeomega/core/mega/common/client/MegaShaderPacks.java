package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Megastructure effects under an Oculus shader pack. The pack draws the level into its own buffers and writes the
 * final picture over the screen when the level ends, after the last Forge stage, so effects drawn during the level
 * vanished. While a pack is on, the effects are kept and drawn once the pack has written its picture.
 */
public final class MegaShaderPacks {

    private static final List<Runnable> DEFERRED = new ArrayList<>();
    private static Method getInstance, inUse;
    private static boolean looked;
    private static Method pipelineManager, pipeline, noTranslucents, textureId;
    private static Field renderTargets;
    private static boolean depthLooked;
    private static int readFbo;

    private MegaShaderPacks() {}

    /** True while an Oculus (Iris) shader pack is rendering; false without Oculus. */
    public static boolean inUse() {
        try {
            if (!looked) {
                looked = true;
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                getInstance = api.getMethod("getInstance");
                inUse = api.getMethod("isShaderPackInUse");
            }
            return inUse != null && (boolean) inUse.invoke(getInstance.invoke(null));
        } catch (ReflectiveOperationException | LinkageError e) {
            inUse = null;
            return false;
        }
    }

    /** True while Oculus draws the level from the sun for its shadow map; nothing of ours belongs in that pass. */
    public static boolean shadowPass() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            return (boolean) api.getMethod("isRenderingShadowPass").invoke(inst);
        } catch (ReflectiveOperationException | LinkageError e) {
            return false;
        }
    }

    /** Projection of the frame whose effects are deferred, for the lens drawn after them. */
    @org.jetbrains.annotations.Nullable
    private static org.joml.Matrix4f projection;

    static void defer(Runnable draw, org.joml.Matrix4f proj) {
        DEFERRED.add(draw);
        projection = proj;
    }

    /** Called right after the level has been drawn (and a shader pack has written its picture). */
    public static void drawDeferred() {
        if (DEFERRED.isEmpty()) return;
        try {
            var main = Minecraft.getInstance().getMainRenderTarget();
            copyPackDepth(main);
            main.bindWrite(false);
            for (var draw : DEFERRED) draw.run();
            // EN: The black holes' lens runs here under a pack: the holes were queued by the draws above, and the main
            // target now holds the pack's final picture and its depth, which the lens bends. At the end of the level
            // it would bend a picture the pack then paints over.
            // PT: Com shader pack a lente dos buracos negros roda aqui: os buracos entraram na fila nos desenhos acima,
            // e a tela principal já tem a imagem final do pack e a profundidade dele, que a lente entorta. No fim do
            // mundo ela entortaria uma imagem que o pack depois pinta por cima.
            // ZH: 使用光影包时，黑洞透镜在此执行：黑洞已在上面的绘制中入队，且主渲染目标此时保存光影包的最终画面及其深度，供透镜弯曲。
            // 若在世界渲染结束时执行，弯曲的画面随后会被光影包覆盖。
            if (projection != null && !MegaFxRenderer.hidden(8192)) MegaLens.apply(projection);
        } catch (RuntimeException e) {
            com.typeomega.core.TypeOmegaMod.LOGGER.warn("Deferred megastructure effects failed", e);
        } finally {
            DEFERRED.clear();
        }
    }

    // EN: After the pack's final pass the main depth buffer no longer holds the level, so the deferred effects passed
    // the depth test everywhere and a shield sphere covered the whole screen. Copy the pack's depth taken
    // before translucents (turning parts included, glass left out) into the main target first. Reflection on Oculus 1.8
    // internals; any miss
    // leaves the old behaviour.
    // PT: Depois do último passe do pack, o depth da tela principal não guarda mais o mundo, então os efeitos
    // atrasados passavam no teste de profundidade em todo lugar e a esfera de escudo cobria a tela. Copia antes o
    // depth do pack de antes dos translúcidos (com as peças que giram, sem o vidro). Reflexão no interno do Oculus 1.8;
    // se falhar, fica
    // como antes.
    // ZH: 光影包最终处理后主深度缓冲不再保存世界深度，延迟绘制的特效处处通过深度测试，护盾球体覆盖整个屏幕。先把光影包的
    // 半透明之前的深度（含旋转部件，不含玻璃）复制到主渲染目标。通过反射访问 Oculus 1.8 内部；失败时保持原有行为。
    private static void copyPackDepth(com.mojang.blaze3d.pipeline.RenderTarget main) {
        try {
            if (!depthLooked) {
                depthLooked = true;
                pipelineManager = Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager");
                pipeline = Class.forName("net.irisshaders.iris.pipeline.PipelineManager")
                        .getMethod("getPipelineNullable");
                renderTargets = Class.forName("net.irisshaders.iris.pipeline.IrisRenderingPipeline")
                        .getDeclaredField("renderTargets");
                renderTargets.setAccessible(true);
                noTranslucents = Class.forName("net.irisshaders.iris.targets.RenderTargets")
                        .getMethod("getDepthTextureNoTranslucents");
                textureId = Class.forName("net.irisshaders.iris.targets.DepthTexture").getMethod("getTextureId");
            }
            if (textureId == null) return;
            Object p = pipeline.invoke(pipelineManager.invoke(null));
            if (p == null || !renderTargets.getDeclaringClass().isInstance(p)) return;
            int depth = (int) textureId.invoke(noTranslucents.invoke(renderTargets.get(p)));
            if (readFbo == 0) readFbo = GL30.glGenFramebuffers();
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, readFbo);
            GL30.glFramebufferTexture2D(GL30.GL_READ_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, depth,
                    0);
            GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, main.frameBufferId);
            GL30.glBlitFramebuffer(0, 0, main.width, main.height, 0, 0, main.width, main.height,
                    GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, 0);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            textureId = null;
        }
    }
}
