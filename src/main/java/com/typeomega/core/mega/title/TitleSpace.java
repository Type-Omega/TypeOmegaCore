package com.typeomega.core.mega.title;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;

import com.typeomega.core.TypeOmegaMod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The space around the title screen's megastructure, as in the approved web preview: nebula sky, a Dyson swarm of
 * block-sized collectors on inclined rings, a ringed gas giant and a rocky planet. Distances are in multiples of the
 * megastructure's radius {@code r}; the star sits at the origin.
 */
final class TitleSpace {

    private static final ResourceLocation NEBULA = TypeOmegaMod.id("textures/title/nebula.png");
    private static final ResourceLocation GAS_GIANT = TypeOmegaMod.id("textures/title/gas_giant.png");
    private static final ResourceLocation ROCKY = TypeOmegaMod.id("textures/title/rocky.png");
    private static final ResourceLocation RING = TypeOmegaMod.id("textures/title/ring.png");
    private static final int SWARM = 2400;
    private static final float[][] ORBITS = new float[SWARM][6];

    static {
        long seed = 1234567;
        for (int i = 0; i < SWARM; i++) {
            seed = seed * 16807 % 2147483647;
            int ring = (int) (seed % 5);
            float[] o = ORBITS[i];
            o[0] = 0.62f + ring * 0.07f + rnd(seed += 7) * 0.03f;
            o[1] = -0.6f + ring * 0.3f + (rnd(seed += 13) - 0.5f) * 0.05f;
            o[2] = ring * 1.1f;
            o[3] = rnd(seed += 17) * 6.2832f;
            o[4] = (0.05f + 0.02f * (4 - ring)) * (ring % 2 == 1 ? 1 : -1);
            o[5] = 0.5f + rnd(seed += 19) * 0.7f;
        }
    }

    private TitleSpace() {}

    private static float rnd(long s) {
        return (float) ((s * 16807 % 2147483647) & 0xFFFF) / 65535f;
    }

    /** Nebula sky around the camera: only the view's rotation, drawn first with no depth. */
    static void sky(Matrix4f rotationOnly) {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, NEBULA);
        RenderSystem.disableCull();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        sphere(b, rotationOnly, new Vector3f(), 1000f, 48, 24, false);
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    /** Swarm, planets and ring, in the scene's view (star at the origin). */
    static void bodies(Matrix4f view, float r, double seconds, boolean lite) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        if (!lite) swarm(view, r, seconds);
        if (lite) return;
        var giant = new Vector3f(-4.2f * r + (float) Math.sin(seconds * 0.01) * r * 0.3f, 1.9f * r, -9.0f * r);
        planet(view, GAS_GIANT, giant, 1.1f * r, seconds * 0.05);
        planet(view, ROCKY, new Vector3f(3.85f * r, -1.1f * r, -3.2f * r), 0.22f * r, seconds * 0.08);
        ring(view, giant, 1.5f * r, 2.3f * r);
        RenderSystem.enableCull();
    }

    private static void swarm(Matrix4f view, float r, double seconds) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        var p = new Vector3f();
        for (float[] o : ORBITS) {
            double a = o[3] + seconds * o[4];
            p.set((float) Math.cos(a) * o[0] * r, 0, (float) Math.sin(a) * o[0] * r);
            p.rotateX(o[1]).rotateY(o[2]);
            cube(b, view, p, o[5], o[5] * 0.25f, (float) a);
        }
        BufferUploader.drawWithShader(b.end());
    }

    private static void cube(BufferBuilder b, Matrix4f view, Vector3f c, float s, float t, float yaw) {
        float cs = (float) Math.cos(yaw) * s / 2, sn = (float) Math.sin(yaw) * s / 2, h = t / 2;
        float[][] v = new float[8][];
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? -1 : 1, y = (i & 2) == 0 ? -h : h, z = (i & 4) == 0 ? -1 : 1;
            v[i] = new float[] { c.x + x * cs - z * sn, c.y + y, c.z + x * sn + z * cs };
        }
        int[][] faces = { { 0, 1, 3, 2 }, { 4, 6, 7, 5 }, { 0, 4, 5, 1 }, { 2, 3, 7, 6 }, { 0, 2, 6, 4 }, { 1, 5, 7, 3 } };
        float[] shade = { 0.55f, 0.55f, 0.7f, 1.0f, 0.8f, 0.8f };
        for (int f = 0; f < 6; f++) {
            int g = (int) (150 * shade[f]), rr = (int) (130 * shade[f]), bb = (int) (190 * shade[f]);
            for (int k : faces[f]) b.vertex(view, v[k][0], v[k][1], v[k][2]).color(rr, g, bb, 255).endVertex();
        }
    }

    private static void planet(Matrix4f view, ResourceLocation tex, Vector3f at, float radius, double spin) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, tex);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        var model = new Matrix4f(view).translate(at).rotateY((float) spin);
        var toStar = new Vector3f(at).negate().normalize().rotateY((float) -spin);
        int lat = 32, lon = 64;
        for (int i = 0; i < lat; i++) {
            for (int j = 0; j < lon; j++) {
                int[][] q = { { i, j }, { i + 1, j }, { i + 1, j + 1 }, { i, j + 1 } };
                for (int[] c : q) {
                    double th = Math.PI * c[0] / lat, ph = 2 * Math.PI * c[1] / lon;
                    float x = (float) (Math.sin(th) * Math.cos(ph)), y = (float) Math.cos(th),
                            z = (float) (Math.sin(th) * Math.sin(ph));
                    float lit = Math.max(0, x * toStar.x + y * toStar.y + z * toStar.z);
                    int l = (int) (255 * Math.min(1, 0.06f + 1.05f * lit));
                    b.vertex(model, x * radius, y * radius, z * radius).uv((float) c[1] / lon, (float) c[0] / lat)
                            .color(l, l, l, 255).endVertex();
                }
            }
        }
        BufferUploader.drawWithShader(b.end());
    }

    private static void ring(Matrix4f view, Vector3f at, float r0, float r1) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, RING);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        var model = new Matrix4f(view).translate(at).rotateX(0.35f);
        int n = 96;
        for (int j = 0; j < n; j++) {
            double a0 = 2 * Math.PI * j / n, a1 = 2 * Math.PI * (j + 1) / n;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0), c1 = (float) Math.cos(a1),
                    s1 = (float) Math.sin(a1);
            b.vertex(model, c0 * r0, 0, s0 * r0).uv(0, 0.5f).color(255, 255, 255, 255).endVertex();
            b.vertex(model, c0 * r1, 0, s0 * r1).uv(1, 0.5f).color(255, 255, 255, 255).endVertex();
            b.vertex(model, c1 * r1, 0, s1 * r1).uv(1, 0.5f).color(255, 255, 255, 255).endVertex();
            b.vertex(model, c1 * r0, 0, s1 * r0).uv(0, 0.5f).color(255, 255, 255, 255).endVertex();
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    /** UV sphere of quads (equirectangular texture); {@code inside} keeps the winding readable from the centre. */
    private static void sphere(BufferBuilder b, Matrix4f m, Vector3f at, float radius, int lon, int lat,
                               boolean inside) {
        for (int i = 0; i < lat; i++) {
            for (int j = 0; j < lon; j++) {
                int[][] q = { { i, j }, { i + 1, j }, { i + 1, j + 1 }, { i, j + 1 } };
                for (int[] c : q) {
                    double th = Math.PI * c[0] / lat, ph = 2 * Math.PI * c[1] / lon;
                    float x = (float) (Math.sin(th) * Math.cos(ph)), y = (float) Math.cos(th),
                            z = (float) (Math.sin(th) * Math.sin(ph));
                    b.vertex(m, at.x + x * radius, at.y + y * radius, at.z + z * radius)
                            .uv((float) c[1] / lon, (float) c[0] / lat).endVertex();
                }
            }
        }
    }
}
