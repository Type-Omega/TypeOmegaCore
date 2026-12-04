package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;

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

    static void defer(Runnable draw) {
        DEFERRED.add(draw);
    }

    /** Called right after the level has been drawn (and a shader pack has written its picture). */
    public static void drawDeferred() {
        if (DEFERRED.isEmpty()) return;
        try {
            Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
            for (var draw : DEFERRED) draw.run();
        } catch (RuntimeException e) {
            com.typeomega.core.TypeOmegaMod.LOGGER.warn("Deferred megastructure effects failed", e);
        } finally {
            DEFERRED.clear();
        }
    }
}
