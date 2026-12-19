package com.typeomega.core.mega.common.client;

import net.minecraft.core.Direction;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.typeomega.core.mega.common.MegaShape;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.client.render.mesh.SculptedObjMesh;
import com.typeomega.core.mega.common.MegaFxSource;
import com.typeomega.core.mega.common.model.MegaExoskeletonData;
import com.typeomega.core.mega.lifter.StarLifterMachine;
import com.typeomega.lib.client.render.RenderStateGuard;
import com.typeomega.lib.client.render.ShaderPackBridge;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

import java.io.IOException;

final class StarLifterCoreRenderer extends RenderType {

    private static final int PORTS = 12;
    private static final int FLOW_STEPS = 24;
    private static final float[] ACCENT = { 0.18f, 0.89f, 1.0f };
    private static final ResourceLocation ARMATURE = TypeOmegaMod.id("models/obj/star_lifter_armature.obj");
    private static final ResourceLocation COLLECTOR = TypeOmegaMod.id("models/obj/star_lifter_collector.obj");
    private static final int[][] BOX_FACES = {
            { 0, 2, 6, 4 }, { 1, 5, 7, 3 }, { 0, 4, 5, 1 },
            { 2, 3, 7, 6 }, { 0, 1, 3, 2 }, { 4, 6, 7, 5 }
    };

    private static final VertexBuffer[] CIRCUITS = new VertexBuffer[MegaShape.PHASES];
    private static final float[] PLASMA = { 1.0f, .37f, .075f };
    private static ShaderInstance meshShader;
    private static ShaderInstance shader;

    private static final RenderType MESH = create("typeomega_star_lifter_mesh", DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
            VertexFormat.Mode.TRIANGLES, 131072, false, false, CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> meshShader))
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(CULL)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false));

    private static final TransparencyStateShard SCATTERING = new TransparencyStateShard("star_lifter_scattering", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    private static final RenderType VOLUME = create("typeomega_star_lifter_volume", DefaultVertexFormat.POSITION_COLOR_TEX,
            VertexFormat.Mode.QUADS, 32768, false, false, CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
                    .setTransparencyState(SCATTERING)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private StarLifterCoreRenderer() {
        super("typeomega_star_lifter_unused", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 256,
                false, false, () -> {}, () -> {});
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), TypeOmegaMod.id("star_lifter_mesh"),
                DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), loaded -> meshShader = loaded);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), TypeOmegaMod.id("star_lifter_vol"),
                DefaultVertexFormat.POSITION_COLOR_TEX), loaded -> shader = loaded);
    }

    static boolean draw(MegaFxSource source, MegaFxRenderer.Placement place, Matrix4f projection, double seconds) {
        if (!StarLifterMachine.SHAPE.equals(source.shapeName())) return false;
        // EN: The TOM2 refit uses its own grid-aligned streams and photosphere from fx.json.
        // PT: A revisão TOM2 usa os fluxos e a fotosfera de fx.json, alinhados à sua grade.
        // ZH: TOM2 改造版使用 fx.json 中与方块网格对齐的流线和光球。
        if (MegaExoskeletonData.get(source.shapeName()) != null) return false;
        if (shader == null || meshShader == null || ShaderPackBridge.shadowPass()) return false;
        // EN: The placement supplies the shape's pivot and its oriented grid; world calls are already deferred by MegaRenderer.
        // PT: O posicionamento fornece o pivô da forma e a grade orientada; MegaRenderer já adia as chamadas do mundo.
        // ZH: 布局提供结构枢轴及其网格朝向；世界内的调用已由 MegaRenderer 延后执行。
        var view = new Matrix4f(place.track(null)).mul(place.axes());
        var inverse = new Matrix4f(view).invert();
        var eye = inverse.transformPosition(new Vector3f());
        if (!eye.isFinite()) return false;
        boolean ortho = Math.abs(projection.m33()) > 0.5f;
        var facing = inverse.transformDirection(new Vector3f(0, 0, -1)).normalize();
        var right = inverse.transformDirection(new Vector3f(1, 0, 0)).normalize();
        var up = inverse.transformDirection(new Vector3f(0, 1, 0)).normalize();
        float time = (float) (seconds % (Math.PI * 2000.0));
        // EN: Bound the photosphere inside the moving current belt, which starts at radius 23.13.
        // PT: Limita a fotosfera por dentro do cinturão móvel, que começa no raio 23,13.
        // ZH: 将光球限制在半径 23.13 格处开始的移动电流带内。
        float radius = Math.min(20.0f, 18.0f * source.fxScale("star"));
        float temperature = MegaFxRenderer.starKelvin > 0 ? MegaFxRenderer.starKelvin : source.fxTemperature("star");
        float load = MegaFxRenderer.preview ? 1.0f : Math.min(1.0f, source.fxLevel("lift_n"));
        boolean collectors = MegaFxRenderer.preview || source.phases() >= 3;
        var local = new Matrix4f[] { new Matrix4f().rotateY(time * .18f),
                new Matrix4f().rotateX((float) Math.PI).rotateY(time * .18f) };
        var previousProjection = new Matrix4f(RenderSystem.getProjectionMatrix());
        var previousSorting = RenderSystem.getVertexSorting();
        try (var guard = RenderStateGuard.capture()) {
            RenderSystem.setProjectionMatrix(projection, previousSorting);
            if (MegaFxRenderer.preview) RenderSystem.colorMask(true, true, true, true);
            // EN: Grid reflections reverse OBJ winding in mirror previews and some world orientations.
            // PT: O espelhamento da grade inverte o winding do OBJ nas prévias espelhadas e em certas orientações no mundo.
            // ZH: 网格镜像会在镜像预览和某些世界朝向中反转 OBJ 的绕序。
            float screenWinding = projection.m00() * projection.m11() - projection.m10() * projection.m01();
            GL11.glCullFace(view.determinant3x3() * screenWinding < 0 ? GL11.GL_FRONT : GL11.GL_BACK);
            meshShader.safeGetUniform("FieldViewMat").set(view);
            meshShader.safeGetUniform("NormalMat").set(new Matrix3f(view).invert().transpose());
            meshShader.safeGetUniform("StarView").set(view.m30(), view.m31(), view.m32());
            meshShader.safeGetUniform("Time").set(time);
            meshShader.safeGetUniform("Load").set(load);
            meshShader.safeGetUniform("Accent").set(ACCENT[0], ACCENT[1], ACCENT[2]);
            if (collectors && !MegaFxRenderer.hidden(4096)) {
                // EN: The outer hoop and crossed ribs stay fixed to the phase-three frame.
                // PT: O aro e os arcos cruzados ficam presos à estrutura da terceira fase.
                // ZH: 外环与交叉肋固定在第三阶段的框架上。
                SculptedObjMesh.get(ARMATURE).draw(new Matrix4f(), new Matrix3f(), MESH);
                for (var transform : local) {
                    SculptedObjMesh.get(COLLECTOR).draw(transform, new Matrix3f(transform), MESH);
                }
            }

            shader.safeGetUniform("FieldViewMat").set(view);
            shader.safeGetUniform("InverseFieldViewMat").set(inverse);
            shader.safeGetUniform("LocalEye").set(eye);
            shader.safeGetUniform("Time").set(time);
            shader.safeGetUniform("Load").set(load);
            shader.safeGetUniform("StarRadius").set(radius);
            shader.safeGetUniform("Temperature").set(temperature > 0 ? temperature : 5800.0f);
            VOLUME.setupRenderState();
            try {
                if (!MegaFxRenderer.hidden(1)) drawVolume(0, eye, facing, ortho);
                if (!MegaFxRenderer.hidden(2)) drawVolume(3, eye, facing, ortho);
                int phase = MegaFxRenderer.preview ? MegaShape.PHASES : source.phases();
                if (phase >= 2 && !MegaFxRenderer.hidden(64)) {
                    float current = MegaFxRenderer.preview ? 1 : Math.min(1, source.fxLevel("current_field"));
                    shader.safeGetUniform("Load").set(current);
                    drawEquator();
                    if (current > 0 && !MegaFxRenderer.hidden(32)) {
                        drawStreams(local, eye, facing, ortho, time, radius, true);
                    }
                    shader.safeGetUniform("Load").set(load);
                }
                if (collectors && load > 0 && !MegaFxRenderer.hidden(32)) {
                    drawStreams(local, eye, facing, ortho, time, radius, false);
                }
                if (collectors && load > 0 && !MegaFxRenderer.hidden(2048)) drawParticles(local, right, up, time);
                if (!MegaFxRenderer.hidden(4096)) drawCircuits(phase, view, projection);
            } finally {
                VOLUME.clearRenderState();
            }
        } finally {
            RenderSystem.setProjectionMatrix(previousProjection, previousSorting);
        }
        return true;
    }

    private static void drawEquator() {
        shader.safeGetUniform("Kind").set(4);
        var buffer = begin();
        for (int sign = -1; sign <= 1; sign += 2) {
            float[] color = sign > 0 ? ACCENT : PLASMA;
            for (int j = 0; j < 144; j++) {
                for (int k = 0; k < 4; k++) {
                    float u = (j + (k == 1 || k == 2 ? 1 : 0)) / 144f;
                    float v = k < 2 ? -1 : 1;
                    double angle = u * Math.PI * 2;
                    float r = 25.3f + v * .82f;
                    buffer.vertex(r * Math.cos(angle), sign * (1.42f + v * .66f), r * Math.sin(angle))
                            .color(color[0], color[1], color[2], 1f).uv(sign * u, v).endVertex();
                }
            }
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    static void clearCircuits() {
        for (int i = 0; i < CIRCUITS.length; i++) {
            if (CIRCUITS[i] != null) CIRCUITS[i].close();
            CIRCUITS[i] = null;
        }
    }

    private static void drawCircuits(int phase, Matrix4f view, Matrix4f projection) {
        var shape = MegaShape.get(StarLifterMachine.SHAPE);
        if (shape == null) return;
        shader.safeGetUniform("Kind").set(5);
        try {
            for (int i = 0; i < Math.min(phase, CIRCUITS.length); i++) {
                if (CIRCUITS[i] == null) CIRCUITS[i] = bakeCircuits(shape, i + 1);
                CIRCUITS[i].bind();
                CIRCUITS[i].drawWithShader(view, projection, shader);
            }
        } finally {
            VertexBuffer.unbind();
        }
    }

    // EN: Trace only exposed static faces. The moving belt has separate plasma rails.
    // PT: Traça só faces estáticas expostas. O cinturão móvel tem trilhos de plasma próprios.
    // ZH: 仅沿外露的静态表面布线，移动带使用独立的等离子轨道。
    private static VertexBuffer bakeCircuits(MegaShape shape, int phase) {
        var buffer = new BufferBuilder(262144);
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        Direction[] directions = { Direction.WEST, Direction.EAST, Direction.DOWN, Direction.UP,
                Direction.NORTH, Direction.SOUTH };
        for (int z = 0; z < shape.nz; z++) {
            for (int y = 0; y < shape.ny; y++) {
                for (int x = 0; x < shape.nx; x++) {
                    var part = shape.part(shape.letter(x, y, z));
                    if (part == null || part.moving() || part.phase() != phase || part.letter() == MegaShape.Part.HATCH) {
                        continue;
                    }
                    float[] color = "body".equals(part.kind()) ? ACCENT : PLASMA;
                    for (int face = 0; face < directions.length; face++) {
                        var dir = directions[face];
                        int dx = x + dir.getStepX(), dy = y + dir.getStepY(), dz = z + dir.getStepZ();
                        if (dx >= 0 && dx < shape.nx && dy >= 0 && dy < shape.ny && dz >= 0 && dz < shape.nz &&
                                shape.letter(dx, dy, dz) != ' ') continue;
                        for (int j = 0; j < 4; j++) {
                            int corner = BOX_FACES[face][j];
                            buffer.vertex(x - shape.pivotX + ((corner & 1) == 0 ? -.5 : .5) + dir.getStepX() * .012,
                                    y - shape.pivotY + ((corner & 2) == 0 ? -.5 : .5) + dir.getStepY() * .012,
                                    z - shape.pivotZ + ((corner & 4) == 0 ? -.5 : .5) + dir.getStepZ() * .012)
                                    .color(color[0], color[1], color[2], 1f)
                                    .uv(j == 1 || j == 2 ? 1 : 0, j < 2 ? 0 : 1).endVertex();
                        }
                    }
                }
            }
        }
        var mesh = new VertexBuffer(VertexBuffer.Usage.STATIC);
        mesh.bind();
        mesh.upload(buffer.end());
        return mesh;
    }

    private static void drawVolume(int kind, Vector3f eye, Vector3f facing, boolean ortho) {
        float extent = 23.0f;
        shader.safeGetUniform("Kind").set(kind);
        var buffer = begin();
        // EN: Emit the exit faces once per ray, including when the camera is inside the proxy.
        // PT: Emite as faces de saída uma vez por raio, inclusive quando a câmera está dentro do proxy.
        // ZH: 每条光线只绘制出口面，摄影机位于代理体内时也适用。
        for (int i = 0; i < BOX_FACES.length; i++) {
            int axis = i / 2;
            int sign = i % 2 == 0 ? -1 : 1;
            if (ortho ? sign * facing.get(axis) <= 0 : sign * eye.get(axis) >= extent) continue;
            for (int corner : BOX_FACES[i]) {
                buffer.vertex((corner & 1) == 0 ? -extent : extent, (corner & 2) == 0 ? -extent : extent,
                        (corner & 4) == 0 ? -extent : extent).color(255, 255, 255, 255).uv(0, 0).endVertex();
            }
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    private static void drawStreams(Matrix4f[] local, Vector3f eye, Vector3f facing, boolean ortho, float time,
                                    float radius, boolean equator) {
        shader.safeGetUniform("Kind").set(2);
        var buffer = begin();
        var tangent = new Vector3f();
        var ray = new Vector3f();
        var side = new Vector3f();
        var previous = new Vector3f();
        var previousSide = new Vector3f();
        var current = new Vector3f();
        var next = new Vector3f();
        for (int i = 0; i < local.length; i++) {
            float[] color = equator && i == 1 ? PLASMA : ACCENT;
            for (int port = 0; port < PORTS; port++) {
                double angle = port * Math.PI / 6.0;
                for (int j = 0; j <= FLOW_STEPS; j++) {
                    float t = j / (float) FLOW_STEPS;
                    streamPoint(equator, radius, angle, time, t, current).mulPosition(local[i]);
                    streamPoint(equator, radius, angle, time, t + 0.001f, next).mulPosition(local[i]);
                    tangent.set(next).sub(current);
                    if (ortho) ray.set(facing).negate();
                    else ray.set(eye).sub(current);
                    tangent.cross(ray, side);
                    if (side.lengthSquared() < 1e-8f) side.set(0, 1, 0).mulDirection(local[i]);
                    side.normalize(0.16f + 0.19f * (float) Math.sin(t * Math.PI));
                    if (j > 0) {
                        float u = (j - 1) / (float) FLOW_STEPS;
                        vertex(buffer, previous, previousSide, -1, color, 0.82f, u, -1);
                        vertex(buffer, current, side, -1, color, 0.82f, t, -1);
                        vertex(buffer, current, side, 1, color, 0.82f, t, 1);
                        vertex(buffer, previous, previousSide, 1, color, 0.82f, u, 1);
                    }
                    previous.set(current);
                    previousSide.set(side);
                }
            }
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    private static void drawParticles(Matrix4f[] local, Vector3f right, Vector3f up, float time) {
        shader.safeGetUniform("Kind").set(1);
        var buffer = begin();
        var point = new Vector3f();
        var side = new Vector3f();
        for (int i = 0; i < local.length; i++) {
            for (int j = 0; j < 72; j++) {
                boolean port = j < PORTS;
                int seed = j * 67 + 13;
                double angle = port ? j * Math.PI / 6.0 : seed * 2.39996323 + time * 0.028;
                float radius = port ? 10.5f : 4.0f + (seed % 19) * .37f;
                float y = port ? 27.4f : 18.0f + (seed % 17) * .52f;
                float size = port ? 0.97f : 0.15f + (seed % 5) * 0.068f;
                float alpha = port ? 0.93f : 0.49f;
                point.set(radius * (float) Math.cos(angle), y, radius * (float) Math.sin(angle)).mulPosition(local[i]);
                for (int corner = 0; corner < 4; corner++) {
                    float u = corner == 0 || corner == 3 ? -1 : 1;
                    float v = corner < 2 ? -1 : 1;
                    side.set(right).mul(u).fma(v, up);
                    vertex(buffer, point, side, size, ACCENT, alpha, u, v);
                }
            }
        }
        BufferUploader.drawWithShader(buffer.end());
    }

    private static Vector3f streamPoint(boolean equator, float radius, double angle, float time, float t, Vector3f out) {
        float bow = (float) Math.sin(Math.PI * t);
        if (equator) {
            double a = angle + 0.88 * t + bow * .14;
            float r = radius * .96f * (1 - t) + 25.3f * t;
            return out.set(r * (float) Math.cos(a), 1.42f + bow * 1.9f, r * (float) Math.sin(a));
        }
        float start = radius * .9f;
        float r = radius * .39f * (1 - t) + 10.5f * t - 3.5f * bow;
        double a = angle + bow * (0.68 + 0.15 * Math.sin(time * 0.8 + angle));
        return out.set(r * (float) Math.cos(a), start + (27.4f - start) * t, r * (float) Math.sin(a));
    }

    private static BufferBuilder begin() {
        var buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        return buffer;
    }

    private static void vertex(BufferBuilder buffer, Vector3f point, Vector3f side, float scale,
                               float[] color, float alpha, float u, float v) {
        buffer.vertex(point.x + side.x * scale, point.y + side.y * scale, point.z + side.z * scale)
                .color(color[0], color[1], color[2], alpha).uv(u, v).endVertex();
    }
}
