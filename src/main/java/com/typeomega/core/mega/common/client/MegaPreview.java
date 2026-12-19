package com.typeomega.core.mega.common.client;

import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;

import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.mojang.blaze3d.systems.RenderSystem;
import com.typeomega.core.client.render.conduit.StructureConduitData;
import com.typeomega.core.client.render.conduit.StructureConduitRenderer;
import com.typeomega.core.mega.common.MegaFxSource;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * The real effects of a megastructure (star, black hole, corona, jets) drawn inside the structure view of its screen,
 * with the same shader as in the world, in place of a flat picture.
 */
public final class MegaPreview {

    private static final java.util.Map<String, Matrix3f> ORIENT = new java.util.HashMap<>();

    private MegaPreview() {}

    /**
     * EN: Grid axes of the shape as the shown structure lays it out. The preview's block array is not always in the
     * controller's facing (axes can be swapped or mirrored), which put the star outside its hull; so every horizontal
     * facing, mirrored or not, is tried and the one whose cells land on the shown blocks wins.
     * PT: Eixos da grade como a estrutura mostrada a dispõe. O array de blocos da prévia nem sempre segue a direção
     * do controlador (eixos trocados ou espelhados), o que punha a estrela fora do casco; por isso cada direção
     * horizontal, espelhada ou não, é testada e vence a que cai sobre os blocos mostrados.
     * ZH: 所示结构中网格的坐标轴。预览的方块数组并不总是按控制器朝向排列（轴可能交换或镜像），导致恒星出现在外壳之外；因此尝试每个水平朝向（含镜像），以网格单元落在所示方块上最多者为准。
     */
    private static Matrix3f orient(MegaShape shape, @Nullable net.minecraft.world.level.Level level, BlockPos c,
                                   Direction fallback) {
        Direction bestFront = fallback;
        boolean bestMirror = false;
        int best = -1;
        if (level != null) {
            int step = Math.max(1, (int) Math.cbrt((double) shape.nx * shape.ny * shape.nz / 6000.0));
            for (Direction f : Direction.Plane.HORIZONTAL) {
                for (boolean mirror : new boolean[] { false, true }) {
                    Direction left = f.getCounterClockWise();
                    int lx = mirror ? -left.getStepX() : left.getStepX(),
                            lz = mirror ? -left.getStepZ() : left.getStepZ();
                    int score = 0;
                    for (int i = 0; i < shape.nz; i += step)
                        for (int j = 0; j < shape.ny; j += step)
                            for (int k = 0; k < shape.nx; k += step) {
                                if (shape.part(shape.letter(k, j, i)) == null) continue;
                                int dk = k - shape.ck, dj = j - shape.cj, di = i - shape.ci;
                                var pos = c.offset(lx * dk + f.getStepX() * di, dj, lz * dk + f.getStepZ() * di);
                                if (!level.getBlockState(pos).isAir()) score++;
                            }
                    if (score > best) {
                        best = score;
                        bestFront = f;
                        bestMirror = mirror;
                    }
                }
            }
        }
        com.typeomega.core.TypeOmegaMod.LOGGER.info("[mega preview] {} laid out facing {} mirrored={} (score {})",
                shape.name, bestFront, bestMirror, best);
        Direction left = bestFront.getCounterClockWise();
        float sgn = bestMirror ? -1 : 1;
        float[] a = { sgn * left.getStepX(), 0, bestFront.getStepX(), 0, 1, 0, sgn * left.getStepZ(), 0,
                bestFront.getStepZ() };
        return new Matrix3f(a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]);
    }

    private static MegaFxRenderer.Placement stillPlacement(Matrix4f still, Matrix4f axes4, Vector3f pivot) {
        return new MegaFxRenderer.Placement() {

            @Override
            public Matrix4f track(String track) {
                return still;
            }

            @Override
            public Vector3f pivot() {
                return pivot;
            }

            @Override
            public Matrix4f axes() {
                return axes4;
            }
        };
    }

    private static void drawFxAndConduits(MegaFxSource src, Matrix4f still, Matrix4f axes4, Vector3f pivot,
                                          Matrix4f projection, double seconds, double distance) {
        var fx = MegaFx.get(src.shapeName());
        var conduits = StructureConduitData.get("typeomega_mega/" + src.shapeName() + "/conduits.json");
        if (fx == null && conduits == null) return;
        var place = stillPlacement(still, axes4, pivot);
        RenderSystem.colorMask(true, true, true, false);
        MegaFxRenderer.preview = true;
        try {
            if (fx != null) MegaFxRenderer.draw(src, fx, place, projection, seconds);
            if (conduits != null) {
                StructureConduitRenderer.draw(conduits, new Matrix4f(still).mul(axes4), projection, seconds,
                        distance, Math.max(1, src.phases()), true, 0.85f, true);
            }
        } finally {
            MegaFxRenderer.preview = false;
            RenderSystem.colorMask(true, true, true, true);
        }
    }

    /** Draws {@code m}'s effects in the shown structure; {@code controller} is the one placed in that structure. */
    public static void render(MegaMachine m, Matrix4f modelView, Matrix4f projection,
                              @Nullable IMultiController controller) {
        MegaShape shape = m.shape();
        if (shape == null || controller == null) return;
        BlockPos at = controller.self().getPos();
        Direction front = controller.self().getFrontFacing();
        // EN: Same pivot as the world renderer (MegaRenderer.bake), from the controller placed in the shown
        // structure, so the effects sit where they sit in the world.
        // PT: Mesmo pivô do render do mundo (MegaRenderer.bake), a partir do controlador posto na estrutura
        // mostrada, para os efeitos ficarem onde ficam no mundo.
        // ZH: 与世界渲染器（MegaRenderer.bake）相同的枢轴，由所示结构中的控制器计算，使特效位置与世界中一致。
        var axes = ORIENT.computeIfAbsent(m.shapeName(),
                k -> orient(shape, controller.self().getLevel(), at, front));
        var rel = new Vector3f(shape.pivotX - shape.ck, shape.pivotY - shape.cj, shape.pivotZ - shape.ci).mul(axes);
        var still = new Matrix4f(modelView).translate(at.getX() + 0.5f + rel.x, at.getY() + 0.5f + rel.y,
                at.getZ() + 0.5f + rel.z);
        var axes4 = new Matrix4f().set(axes);
        var pivot = new Vector3f(shape.pivotX, shape.pivotY, shape.pivotZ);
        double seconds = (net.minecraft.Util.getMillis() % 86_400_000L) / 1000.0;
        // EN: A clean depth (glClear honours the write mask, which screens can leave off) and no world fog (the
        // view's camera sits 512 blocks away, past the world's fog).
        // PT: Profundidade limpa (o glClear respeita a máscara de escrita, que telas podem deixar desligada) e sem a
        // névoa do mundo (a câmera da vista fica a 512 blocos, além da névoa do mundo).
        // ZH: 清理深度（glClear 遵循写入掩码，而界面可能将其关闭），且不使用世界雾效（视图相机位于 512 格外，超出世界雾范围）。
        float fogStart = RenderSystem.getShaderFogStart();
        RenderSystem.depthMask(true);
        RenderSystem.clearDepth(1.0);
        RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, net.minecraft.client.Minecraft.ON_OSX);
        FogRenderer.setupNoFog();
        try {
            MegaRenderer.drawStructure(m, still, axes, projection, seconds);
            MegaExoskeletonRenderer.draw(m, still, axes, MegaMotion.get(m.shapeName()), projection, seconds, 0.0,
                    1.0f, true);
            drawFxAndConduits(m, still, axes4, pivot, projection, seconds, 0.0);
        } finally {
            RenderSystem.setShaderFogStart(fogStart);
        }
    }

    /**
     * Draws a megastructure with no machine behind it (the title screen): the structure and its real effects, grid
     * axes as stored, pivot at the origin of {@code modelView}.
     */
    public static void renderStandalone(MegaFxSource src, Matrix4f modelView,
                                        Matrix4f projection, double seconds) {
        MegaShape shape = MegaShape.get(src.shapeName());
        if (shape == null) return;
        var axes = new Matrix3f();
        var still = new Matrix4f(modelView);
        var axes4 = new Matrix4f();
        var pivot = new Vector3f(shape.pivotX, shape.pivotY, shape.pivotZ);
        RenderSystem.depthMask(true);
        FogRenderer.setupNoFog();
        MegaRenderer.drawStructure(src, still, axes, projection, seconds);
        MegaExoskeletonRenderer.draw(src, still, axes, MegaMotion.get(src.shapeName()), projection, seconds, 0.0, 1.0f,
                true);
        drawFxAndConduits(src, still, axes4, pivot, projection, seconds, 0.0);
    }

    /**
     * // EN: Draws exoskeleton, analytical effects, and optical conduits inside EMI/LDLib WorldSceneRenderer previews.
     * // PT: Desenha exoesqueleto, efeitos analíticos e conduítes ópticos dentro das prévias WorldSceneRenderer do
     * EMI/LDLib.
     * // ZH: 在 EMI/LDLib WorldSceneRenderer 预览中绘制外骨骼、解析特效与光导丝带。
     */
    public static void renderInWorldScene(MegaMachine m, Matrix4f modelView, Matrix4f projection, Vector3f eyePos) {
        MegaShape shape = m.shape();
        if (shape == null || !m.isFormed()) return;
        BlockPos at = m.getPos();
        float[] a = MegaShape.axes(m.getFrontFacing());
        var axes = new Matrix3f(a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]);
        var rel = new Vector3f(shape.pivotX - shape.ck, shape.pivotY - shape.cj, shape.pivotZ - shape.ci).mul(axes);
        float px = at.getX() + 0.5f + rel.x;
        float py = at.getY() + 0.5f + rel.y;
        float pz = at.getZ() + 0.5f + rel.z;
        var still = new Matrix4f(modelView).translate(px, py, pz);
        var axes4 = new Matrix4f().set(axes);
        var pivot = new Vector3f(shape.pivotX, shape.pivotY, shape.pivotZ);
        double dist = eyePos.distance(px, py, pz);
        double seconds = (net.minecraft.Util.getMillis() % 86_400_000L) / 1000.0;

        float fogStart = RenderSystem.getShaderFogStart();
        FogRenderer.setupNoFog();
        try {
            MegaExoskeletonRenderer.draw(m, still, axes, MegaMotion.get(m.shapeName()), projection, seconds, dist,
                    1.0f, true);
            drawFxAndConduits(m, still, axes4, pivot, projection, seconds, dist);
        } finally {
            RenderSystem.setShaderFogStart(fogStart);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static void registerHook() {
        com.typeomega.lib.client.render.StructurePreviewHook.registerMatcher(
                c -> c instanceof MegaMachine,
                (c, mv, proj, eye, pt) -> renderInWorldScene((MegaMachine) c, mv, proj, eye));
    }

    /** True when the screen view draws the structure from its own meshes (a shape with a grid to mesh). */
    public static boolean drawsStructure(MegaMachine m) {
        return m.shape() != null;
    }
}
