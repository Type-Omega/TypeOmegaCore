package com.typeomega.core.mega.title;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.client.event.ScreenEvent;

import com.typeomega.core.mega.common.MegaFxSource;
import com.typeomega.core.mega.common.MegaShape;
import com.typeomega.core.mega.common.client.MegaPreview;
import com.typeomega.core.mega.common.client.MegaRenderConfig;
import org.joml.Matrix4f;

/**
 * The live 3D title screen (approved preview "Tela inicial: Matrioshka"): the signature megastructure, fully built and
 * running, in a filled star system, drawn in place of the vanilla panorama. Drag turns the camera, the wheel zooms;
 * after 10 s without input it turns slowly on its own. The FancyMenu layout keeps the buttons on the left, so the
 * scene is shifted right.
 */
public final class TitleScene {

    // EN: How far right the scene's centre sits, in NDC (0.34 = 17% of the width), to leave the left for the menu.
    // PT: Quanto o centro da cena vai para a direita, em NDC (0,34 = 17% da largura), deixando a esquerda ao menu.
    // ZH: 场景中心在 NDC 中向右偏移的量（0.34 = 宽度的 17%），把左侧留给菜单。
    private static final float SHIFT_NDC = 0.34f;
    private static float yaw = 0.88f, pitch = 0.25f, zoom = 1f;
    private static long lastInput;

    private TitleScene() {}

    private record Stand(String shapeName) implements MegaFxSource {

        @Override
        public int phases() {
            return MegaShape.PHASES;
        }

        @Override
        public boolean isRunning() {
            return true;
        }

        @Override
        public float fxLevel(String effect) {
            return 1;
        }

        @Override
        public float fxTemperature(String effect) {
            return 0;
        }

        @Override
        public float fxScale(String effect) {
            return 1;
        }
    }

    public static boolean active() {
        return MegaRenderConfig.titleScene() && Minecraft.getInstance().screen instanceof TitleScreen;
    }

    /** Draws the whole scene over the window; called in place of the panorama. */
    public static void render() {
        var mc = Minecraft.getInstance();
        var window = mc.getWindow();
        float aspect = (float) window.getWidth() / Math.max(1, window.getHeight());
        String name = MegaRenderConfig.titleMega();
        MegaShape shape = MegaShape.present(name) ? MegaShape.get(name) : null;
        float r = shape == null ? 150f :
                (float) Math.sqrt(shape.nx * shape.nx + shape.ny * shape.ny + shape.nz * shape.nz) / 2f;
        double seconds = (net.minecraft.Util.getMillis() % 86_400_000L) / 1000.0;
        if (net.minecraft.Util.getMillis() - lastInput > 10_000) yaw += 0.0006f;

        var proj = new Matrix4f().translate(SHIFT_NDC, 0, 0)
                .perspective((float) Math.toRadians(35), aspect, 1f, r * 40f);
        float dist = r * 2.35f * zoom;
        var rotation = new Matrix4f().rotateX(pitch).rotateY(yaw);
        var view = new Matrix4f().translate(0, 0, -dist).mul(rotation);

        Matrix4f oldProj = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorting oldSort = RenderSystem.getVertexSorting();
        var mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.setIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(proj, VertexSorting.DISTANCE_TO_ORIGIN);
        try {
            RenderSystem.clearColor(0.02f, 0.03f, 0.05f, 1f);
            RenderSystem.clear(org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT | org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT,
                    Minecraft.ON_OSX);
            TitleSpace.sky(rotation);
            boolean lite = MegaRenderConfig.titleLite();
            TitleSpace.bodies(view, r, seconds, lite);
            if (shape != null) MegaPreview.renderStandalone(new Stand(name), view, proj, seconds);
        } finally {
            RenderSystem.setProjectionMatrix(oldProj, oldSort);
            mv.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.clear(org.lwjgl.opengl.GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }

    public static void onDrag(ScreenEvent.MouseDragged.Pre e) {
        if (!(e.getScreen() instanceof TitleScreen) || !MegaRenderConfig.titleScene()) return;
        yaw += (float) e.getDragX() * 0.01f;
        pitch = Math.max(-1.2f, Math.min(1.2f, pitch + (float) e.getDragY() * 0.01f));
        lastInput = net.minecraft.Util.getMillis();
    }

    public static void onScroll(ScreenEvent.MouseScrolled.Pre e) {
        if (!(e.getScreen() instanceof TitleScreen) || !MegaRenderConfig.titleScene()) return;
        zoom = Math.max(0.45f, Math.min(2.5f, zoom * (e.getScrollDelta() > 0 ? 0.9f : 1.1f)));
        lastInput = net.minecraft.Util.getMillis();
    }
}
