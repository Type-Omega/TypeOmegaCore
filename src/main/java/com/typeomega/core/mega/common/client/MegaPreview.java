package com.typeomega.core.mega.common.client;

import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The real effects of a megastructure (star, black hole, corona, jets) drawn inside the structure view of its screen,
 * with the same shader as in the world, in place of a flat picture.
 */
public final class MegaPreview {

    private MegaPreview() {}

    /** Draws {@code m}'s effects in the shown structure; {@code controller} is the one placed in that structure. */
    public static void render(MegaMachine m, Matrix4f modelView, Matrix4f projection,
                              @Nullable IMultiController controller) {
        var fx = MegaFx.get(m.shapeName());
        MegaShape shape = m.shape();
        if (fx == null || shape == null || controller == null) return;
        BlockPos at = controller.self().getPos();
        Direction front = controller.self().getFrontFacing();
        // EN: Same pivot as the world renderer (MegaRenderer.bake), from the controller placed in the shown
        // structure, so the effects sit where they sit in the world.
        // PT: Mesmo pivô do render do mundo (MegaRenderer.bake), a partir do controlador posto na estrutura
        // mostrada, para os efeitos ficarem onde ficam no mundo.
        // ZH: 与世界渲染器（MegaRenderer.bake）相同的枢轴，由所示结构中的控制器计算，使特效位置与世界中一致。
        float[] a = MegaShape.axes(front);
        var axes = new Matrix3f(a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]);
        var rel = new Vector3f(shape.pivotX - shape.ck, shape.pivotY - shape.cj, shape.pivotZ - shape.ci).mul(axes);
        var still = new Matrix4f(modelView).translate(at.getX() + 0.5f + rel.x, at.getY() + 0.5f + rel.y,
                at.getZ() + 0.5f + rel.z);
        var axes4 = new Matrix4f().set(axes);
        var pivot = new Vector3f(shape.pivotX, shape.pivotY, shape.pivotZ);
        var place = new MegaFxRenderer.Placement() {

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
        double seconds = (net.minecraft.Util.getMillis() % 86_400_000L) / 1000.0;
        MegaFxRenderer.preview = true;
        try {
            MegaFxRenderer.draw(m, fx, place, projection, seconds);
        } finally {
            MegaFxRenderer.preview = false;
        }
    }
}
