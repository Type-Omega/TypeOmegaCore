package com.typeomega.core.machine.fission;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.Direction;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.client.render.mesh.SculptedObjMesh;
import com.typeomega.lib.client.render.RenderStateGuard;
import com.typeomega.lib.client.render.ShaderPackBridge;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.io.IOException;

/**
 * // EN: GTL-Enhancedcore-style volumetric Cryo-Cherenkov renderer: raymarched 3D core, emitter billboards,
 * // EN: helical confinement streams, upper crown magnetic rings, and warped cryo-plasma sheaths.
 * // PT: Renderizador volumétrico Crio-Cherenkov no padrão GTL-Enhancedcore: núcleo raymarched 3D, emissores,
 * // PT: fluxos helicoidais de confinamento, anéis magnéticos superiores e mantos de plasma criogênico.
 * // ZH: GTL-Enhancedcore 风格体积低温切伦科夫渲染器：3D 光线步进核心、光学发射器、螺旋约束流、顶部磁环与低温等离子体鞘层。
 */
public final class CryoCherenkovShaderPass extends RenderType {

    @Nullable
    private static ShaderInstance shader;
    @Nullable
    private static ShaderInstance meshShader;

    private static final ResourceLocation OBJ_FUEL_CORE = TypeOmegaMod.id("models/obj/cryo_fuel_core.obj");
    private static final ResourceLocation OBJ_CRYOSTAT_COILS = TypeOmegaMod.id("models/obj/cryo_cryostat_coils.obj");
    private static final ResourceLocation OBJ_CROWN_OUTER = TypeOmegaMod.id("models/obj/cryo_crown_outer.obj");
    private static final ResourceLocation OBJ_CROWN_INNER = TypeOmegaMod.id("models/obj/cryo_crown_inner.obj");
    private static final ResourceLocation OBJ_CROWN_EMITTERS = TypeOmegaMod.id("models/obj/cryo_crown_emitters.obj");

    private static final RenderType MESH_PASS = create("typeomega_cryo_mesh",
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL, VertexFormat.Mode.TRIANGLES, 131072, false, false,
            CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> meshShader))
                    .setTransparencyState(NO_TRANSPARENCY)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(CULL)
                    .setWriteMaskState(COLOR_DEPTH_WRITE)
                    .createCompositeState(false));

    private static final TransparencyStateShard SCATTERING = new TransparencyStateShard("cryo_scattering", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    private static final RenderType FIELD = create("typeomega_cryo_field",
            DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 262144, false, false,
            CompositeState.builder()
                    .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader))
                    .setTransparencyState(SCATTERING)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .setCullState(NO_CULL)
                    .setWriteMaskState(COLOR_WRITE)
                    .createCompositeState(false));

    private static final float[] VOLUME_HALF_SIZE = { 2.35F, 6.2F, 2.35F };
    private static final int[][] VOLUME_FACES = {
            { 0, 2, 6, 4 }, { 1, 5, 7, 3 }, { 0, 4, 5, 1 },
            { 2, 3, 7, 6 }, { 0, 1, 3, 2 }, { 4, 6, 7, 5 }
    };

    private static final Vector3f P = new Vector3f();
    private static final Vector3f Q = new Vector3f();
    private static final Vector3f SIDE = new Vector3f();
    private static final Vector3f VERTICAL = new Vector3f(0, 1, 0);

    private static final double[] CIRCLE_COS = new double[65];
    private static final double[] CIRCLE_SIN = new double[65];

    static {
        for (int k = 0; k <= 64; k++) {
            double a = k * Math.PI / 32.0;
            CIRCLE_COS[k] = Math.cos(a);
            CIRCLE_SIN[k] = Math.sin(a);
        }
    }

    private CryoCherenkovShaderPass() {
        super("typeomega_cryo_unused", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 256,
                false, false, () -> {}, () -> {});
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                TypeOmegaMod.id("cryo_cherenkov"), DefaultVertexFormat.POSITION_COLOR_TEX), s -> shader = s);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                TypeOmegaMod.id("cryo_mesh"), DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), s -> meshShader = s);
    }

    public static void render(CryoFissileReactorMachine machine, float partialTicks, PoseStack poseStack) {
        if (shader == null || ShaderPackBridge.shadowPass()) return;
        Direction front = machine.getFrontFacing();
        double backX = -front.getStepX() * 6.0 + 0.5;
        double backZ = -front.getStepZ() * 6.0 + 0.5;

        poseStack.pushPose();
        poseStack.translate(backX, 8.5, backZ);
        Matrix4f fieldView = new Matrix4f(poseStack.last().pose());
        poseStack.popPose();
        if (Math.abs(fieldView.determinant()) < 1e-7F) return;

        float seconds = (Util.getMillis() % 600_000L) * 0.001F;
        float visibility = machine.isActive() ? 1.0F : 0.48F;
        float load = Math.max(0.25F, Math.min(1.0F, (machine.getCoreTemp() - 300.0F) / 900.0F));
        boolean active = machine.isActive();
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        boolean inWorld = machine.getLevel() == Minecraft.getInstance().level;
        if (inWorld && ShaderPackBridge.inUse()) {
            ShaderPackBridge.defer(() -> drawNow(fieldView, projection, seconds, visibility, active, load));
        } else {
            drawNow(fieldView, projection, seconds, visibility, active, load);
        }
    }

    private static void drawNow(Matrix4f fieldView, Matrix4f projection, float seconds, float visibility,
                                boolean active, float load) {
        Matrix4f inverse = new Matrix4f(fieldView).invert();
        Vector3f eye = inverse.transformPosition(new Vector3f());
        Vector3f right = inverse.transformDirection(new Vector3f(1, 0, 0)).normalize();
        Vector3f up = inverse.transformDirection(new Vector3f(0, 1, 0)).normalize();
        boolean ortho = Math.abs(projection.m33()) > 0.5F;

        try (var guard = RenderStateGuard.capture()) {
            // Pass 1: Opaque Sculpted .obj Meshes with Depth Write
            if (meshShader != null) {
                meshShader.safeGetUniform("FieldViewMat").set(fieldView);
                meshShader.safeGetUniform("PhaseTime").set(seconds);
                meshShader.safeGetUniform("ThermalLoad").set(load);
                meshShader.safeGetUniform("Active").set(active ? 1.0F : 0.35F);

                Matrix4f identity = new Matrix4f();
                Matrix3f normalMat = new Matrix3f(fieldView).invert().transpose();
                meshShader.safeGetUniform("NormalMat").set(normalMat);
                SculptedObjMesh.get(OBJ_FUEL_CORE).draw(identity, new Matrix3f(), MESH_PASS);
                SculptedObjMesh.get(OBJ_CRYOSTAT_COILS).draw(identity, new Matrix3f(), MESH_PASS);

                Matrix4f crownBase = new Matrix4f().translate(0.0F, 11.5F, 0.0F);
                SculptedObjMesh.get(OBJ_CROWN_EMITTERS).draw(crownBase, new Matrix3f(), MESH_PASS);

                Matrix4f outerMat = new Matrix4f(crownBase).rotateY(seconds * 0.35F);
                SculptedObjMesh.get(OBJ_CROWN_OUTER).draw(outerMat, new Matrix3f(outerMat).invert().transpose(), MESH_PASS);

                Matrix4f innerMat = new Matrix4f(crownBase)
                        .rotateY(-seconds * 0.55F)
                        .rotateX((float) Math.sin(seconds * 0.6F) * 0.16F)
                        .rotateZ((float) Math.cos(seconds * 0.5F) * 0.12F);
                SculptedObjMesh.get(OBJ_CROWN_INNER).draw(innerMat, new Matrix3f(innerMat).invert().transpose(), MESH_PASS);
            }

            // Pass 2: Premultiplied Volumetric Cherenkov Shader (Kind 0..3)
            shader.safeGetUniform("FieldViewMat").set(fieldView);
            shader.safeGetUniform("InverseFieldViewMat").set(inverse);
            shader.safeGetUniform("LocalEye").set(eye);
            shader.safeGetUniform("PhaseTime").set(seconds);
            shader.safeGetUniform("Visibility").set(visibility);
            shader.safeGetUniform("ThermalLoad").set(load);

            FIELD.setupRenderState();
            try {
                // Kind 0: Volumetric Raymarched Cherenkov Core
                shader.safeGetUniform("Kind").set(0);
                BufferBuilder buf = begin();
                volumeExitFaces(buf, eye, ortho);
                BufferUploader.drawWithShader(buf.end());

                // Kind 1: Optical Glow Emitter Billboards
                shader.safeGetUniform("Kind").set(1);
                buf = begin();
                for (int sx = -1; sx <= 1; sx += 2) {
                    for (int sz = -1; sz <= 1; sz += 2) {
                        for (int sy = -1; sy <= 1; sy += 2) {
                            P.set(sx * 2.6F, sy * 5.2F, sz * 2.6F);
                            billboard(buf, P, right, up, 0.95F, 0.14F, 0.68F, 1.0F, 0.30F);
                            billboard(buf, P, right, up, 0.38F, 0.72F, 0.98F, 1.0F, 0.85F);
                        }
                    }
                }
                for (float cy : new float[] { -4.0F, 0.0F, 4.0F }) {
                    P.set(0.0F, cy, 0.0F);
                    billboard(buf, P, right, up, 1.25F, 0.18F, 0.74F, 1.0F, 0.25F);
                }
                P.set(0.0F, 11.5F, 0.0F);
                billboard(buf, P, right, up, 1.45F, 0.36F, 0.82F, 1.0F, 0.35F);
                billboard(buf, P, right, up, 0.55F, 0.82F, 0.96F, 1.0F, 0.90F);
                BufferUploader.drawWithShader(buf.end());

                // Kind 2: Camera-Aligned Volumetric Energy Ribbons
                shader.safeGetUniform("Kind").set(2);
                buf = begin();
                // 4 counter-rotating helical Cherenkov confinement streams
                for (int s = 0; s < 4; s++) {
                    double baseAng = s * Math.PI * 0.5;
                    double dir = (s % 2 == 0) ? 1.0 : -1.0;
                    int segs = 48;
                    for (int j = 0; j < segs; j++) {
                        double t0 = j / (double) segs;
                        double t1 = (j + 1) / (double) segs;
                        helixPoint(baseAng, dir, t0, seconds, P);
                        helixPoint(baseAng, dir, t1, seconds, Q);
                        float w = 0.16F + 0.05F * (float) Math.sin(t0 * Math.PI);
                        ribbon(buf, P, Q, eye, w, 0.16F, 0.72F, 1.0F, 0.42F, (float) (t0 * 14.0 - seconds * 3.5));
                    }
                }
                // Upper crown magnetic containment rings (y = +11.5)
                for (int ring = 0; ring < 2; ring++) {
                    float r = ring == 0 ? 3.25F : 4.35F;
                    double rot = seconds * (ring == 0 ? 0.25 : -0.18);
                    for (int arc = 0; arc < 4; arc++) {
                        double startA = arc * Math.PI * 0.5 + rot;
                        for (int j = 0; j < 20; j++) {
                            double a0 = startA + j * 0.055;
                            double a1 = startA + (j + 1) * 0.055;
                            P.set((float) (r * Math.cos(a0)), 11.5F, (float) (r * Math.sin(a0)));
                            Q.set((float) (r * Math.cos(a1)), 11.5F, (float) (r * Math.sin(a1)));
                            ribbon(buf, P, Q, eye, 0.18F, 0.24F, 0.78F, 1.0F, 0.46F, (float) (j * 0.4 - seconds * 4.0));
                        }
                    }
                }
                // 8 radial cryo-flux filaments from crown ports into the central vertical beam
                for (int port = 0; port < 8; port++) {
                    double angle = port * Math.PI * 0.25;
                    double ca = Math.cos(angle);
                    double sa = Math.sin(angle);
                    for (int j = 0; j < 18; j++) {
                        double t0 = j / 18.0;
                        double t1 = (j + 1) / 18.0;
                        crownBeamPoint(ca, sa, t0, port, seconds, P);
                        crownBeamPoint(ca, sa, t1, port, seconds, Q);
                        ribbon(buf, P, Q, eye, 0.14F, 0.28F, 0.80F, 1.0F, 0.34F, (float) (t0 * 12.0 - seconds * 5.0));
                    }
                }
                // Central vertical Cherenkov beam through the crown
                for (int j = 0; j < 16; j++) {
                    float y0 = 6.5F + (j / 16.0F) * 6.5F;
                    float y1 = 6.5F + ((j + 1) / 16.0F) * 6.5F;
                    P.set(0.0F, y0, 0.0F);
                    Q.set(0.0F, y1, 0.0F);
                    ribbon(buf, P, Q, eye, 0.32F, 0.45F, 0.88F, 1.0F, 0.38F, (float) (j * 0.5 - seconds * 6.0));
                }
                // 3 rising Cherenkov wavefront rings when active
                if (active) {
                    for (int wave = 0; wave < 3; wave++) {
                        double phase = (seconds * 0.35 + wave / 3.0) % 1.0;
                        float wy = -5.2F + (float) (phase * 11.2);
                        float wr = 1.65F + (float) Math.sin(phase * Math.PI) * 0.45F;
                        float wa = (float) Math.sin(phase * Math.PI) * 0.32F;
                        for (int j = 0; j < 32; j++) {
                            double a0 = j * Math.PI / 16.0;
                            double a1 = (j + 1) * Math.PI / 16.0;
                            P.set((float) (wr * Math.cos(a0)), wy, (float) (wr * Math.sin(a0)));
                            Q.set((float) (wr * Math.cos(a1)), wy, (float) (wr * Math.sin(a1)));
                            ribbon(buf, P, Q, eye, 0.14F, 0.38F, 0.86F, 1.0F, wa, 0.0F);
                        }
                    }
                }
                BufferUploader.drawWithShader(buf.end());

                // Kind 3: Shader-Warped Translucent Cryo-Plasma Sheaths
                shader.safeGetUniform("Kind").set(3);
                buf = begin();
                // Core containment sheath (y in [-5.2, +6.2])
                drawSheath(buf, -5.2F, 6.2F, 1.55F, 1.55F, 20, 32);
                // Upper crown cryo-vapor plume (y in [+10.0, +13.4])
                drawSheath(buf, 10.0F, 13.4F, 0.85F, 2.35F, 12, 24);
                BufferUploader.drawWithShader(buf.end());
            } finally {
                FIELD.clearRenderState();
            }
        }
    }

    private static BufferBuilder begin() {
        BufferBuilder buf = Tesselator.getInstance().getBuilder();
        buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR_TEX);
        return buf;
    }

    private static void volumeExitFaces(BufferBuilder buf, Vector3f eye, boolean ortho) {
        for (int face = 0; face < VOLUME_FACES.length; face++) {
            int axis = face >> 1;
            int sign = (face & 1) == 0 ? -1 : 1;
            float eyeCoord = axis == 0 ? eye.x : (axis == 1 ? eye.y : eye.z);
            if (!ortho && sign * (eyeCoord - sign * VOLUME_HALF_SIZE[axis]) >= 0.0F) {
                continue;
            }
            for (int corner : VOLUME_FACES[face]) {
                float x = ((corner & 1) == 0 ? -1 : 1) * VOLUME_HALF_SIZE[0];
                float y = ((corner & 2) == 0 ? -1 : 1) * VOLUME_HALF_SIZE[1];
                float z = ((corner & 4) == 0 ? -1 : 1) * VOLUME_HALF_SIZE[2];
                buf.vertex(x, y, z).color(1.0F, 1.0F, 1.0F, 1.0F).uv(0.0F, 0.0F).endVertex();
            }
        }
    }

    private static void billboard(BufferBuilder buf, Vector3f center, Vector3f right, Vector3f up,
                                  float radius, float r, float g, float b, float a) {
        for (int i = 0; i < 4; i++) {
            float u = (i == 0 || i == 3) ? -1.0F : 1.0F;
            float v = (i < 2) ? -1.0F : 1.0F;
            buf.vertex(
                    center.x + (right.x * u + up.x * v) * radius,
                    center.y + (right.y * u + up.y * v) * radius,
                    center.z + (right.z * u + up.z * v) * radius)
                    .color(r, g, b, a)
                    .uv(u, v)
                    .endVertex();
        }
    }

    private static void ribbon(BufferBuilder buf, Vector3f p, Vector3f q, Vector3f eye, float halfWidth,
                               float r, float g, float b, float a, float phaseU) {
        SIDE.set(q).sub(p);
        Vector3f view = new Vector3f(eye).sub(p);
        SIDE.cross(view);
        if (SIDE.lengthSquared() < 1e-6F) {
            SIDE.set(VERTICAL);
        } else {
            SIDE.normalize();
        }
        SIDE.mul(halfWidth);

        buf.vertex(p.x - SIDE.x, p.y - SIDE.y, p.z - SIDE.z).color(r, g, b, a).uv(phaseU, -1.0F).endVertex();
        buf.vertex(q.x - SIDE.x, q.y - SIDE.y, q.z - SIDE.z).color(r, g, b, a).uv(phaseU + 1.0F, -1.0F).endVertex();
        buf.vertex(q.x + SIDE.x, q.y + SIDE.y, q.z + SIDE.z).color(r, g, b, a).uv(phaseU + 1.0F, 1.0F).endVertex();
        buf.vertex(p.x + SIDE.x, p.y + SIDE.y, p.z + SIDE.z).color(r, g, b, a).uv(phaseU, 1.0F).endVertex();
    }

    private static void helixPoint(double baseAng, double dir, double t, float seconds, Vector3f out) {
        double a = baseAng + dir * (t * Math.PI * 3.0 - seconds * 0.9);
        float r = 1.68F + 0.15F * (float) Math.sin(t * Math.PI * 2.0 + seconds);
        float y = -5.4F + (float) (t * 11.6);
        out.set((float) (r * Math.cos(a)), y, (float) (r * Math.sin(a)));
    }

    private static void crownBeamPoint(double ca, double sa, double t, int port, float seconds, Vector3f out) {
        double r = 5.4 * (1.0 - t);
        float y = 11.5F + (float) (Math.sin(t * Math.PI) * 0.65 * Math.sin(seconds * 2.0 + port));
        out.set((float) (r * ca), y, (float) (r * sa));
    }

    private static void drawSheath(BufferBuilder buf, float yMin, float yMax, float rMin, float rMax,
                                   int ySteps, int radialSteps) {
        for (int j = 0; j < ySteps; j++) {
            double t0 = j / (double) ySteps;
            double t1 = (j + 1) / (double) ySteps;
            float y0 = yMin + (float) (t0 * (yMax - yMin));
            float y1 = yMin + (float) (t1 * (yMax - yMin));
            float rad0 = rMin + (float) (t0 * (rMax - rMin));
            float rad1 = rMin + (float) (t1 * (rMax - rMin));
            for (int k = 0; k < radialSteps; k++) {
                int k0 = (k * 64) / radialSteps;
                int k1 = ((k + 1) * 64) / radialSteps;
                double c0 = CIRCLE_COS[k0], s0 = CIRCLE_SIN[k0];
                double c1 = CIRCLE_COS[k1], s1 = CIRCLE_SIN[k1];
                float u0 = k / (float) radialSteps;
                float u1 = (k + 1) / (float) radialSteps;

                buf.vertex((float) (rad0 * c0), y0, (float) (rad0 * s0)).color(1.0F, 1.0F, 1.0F, 1.0F).uv(u0, (float) t0).endVertex();
                buf.vertex((float) (rad1 * c0), y1, (float) (rad1 * s0)).color(1.0F, 1.0F, 1.0F, 1.0F).uv(u0, (float) t1).endVertex();
                buf.vertex((float) (rad1 * c1), y1, (float) (rad1 * s1)).color(1.0F, 1.0F, 1.0F, 1.0F).uv(u1, (float) t1).endVertex();
                buf.vertex((float) (rad0 * c1), y0, (float) (rad0 * s1)).color(1.0F, 1.0F, 1.0F, 1.0F).uv(u1, (float) t0).endVertex();
            }
        }
    }
}
