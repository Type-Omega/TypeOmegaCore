package com.typeomega.core.mega.common.client;

import com.typeomega.lib.client.render.ShaderPackBridge;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * // EN: Thin megastructure facade over TypeOmega Lib's {@link ShaderPackBridge} (Oculus 1.8.0 deferred depth blit +
 * lens).
 * // PT: Fachada fina das megas sobre o {@link ShaderPackBridge} da TypeOmega Lib (defer + depth blit + lente no Oculus
 * 1.8.0).
 * // ZH: 巨构对 TypeOmega Lib {@link ShaderPackBridge} 的轻量封装（Oculus 1.8.0 延迟深度拷贝与引力透镜）。
 */
public final class MegaShaderPacks {

    private static boolean lensQueued;

    private MegaShaderPacks() {}

    public static boolean inUse() {
        return ShaderPackBridge.inUse();
    }

    public static boolean shadowPass() {
        return ShaderPackBridge.shadowPass();
    }

    static void defer(Runnable draw, @Nullable Matrix4f proj) {
        ShaderPackBridge.defer(draw);
        if (!lensQueued && proj != null) {
            lensQueued = true;
            Matrix4f projCopy = new Matrix4f(proj);
            ShaderPackBridge.deferPost(() -> {
                lensQueued = false;
                if (!MegaFxRenderer.hidden(8192)) {
                    MegaLens.apply(projCopy);
                }
            });
        }
    }
}
