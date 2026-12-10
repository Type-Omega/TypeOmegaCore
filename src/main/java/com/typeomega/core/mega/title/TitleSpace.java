package com.typeomega.core.mega.title;

import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.TypeOmegaMod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The space around the title screen's megastructure, as in the approved web preview: nebula sky, 3D parallax starfield,
 * a Dyson swarm of block-sized collectors on inclined rings, a ringed gas giant with atmospheric limb glow and ring
 * shadow, and a rocky planet. Distances are in multiples of the megastructure's radius {@code r}; the star sits at the
 * origin.
 */
final class TitleSpace {

    private static final ResourceLocation NEBULA = TypeOmegaMod.id("textures/title/nebula.png");
    private static final ResourceLocation GAS_GIANT = TypeOmegaMod.id("textures/title/gas_giant.png");
    private static final ResourceLocation ROCKY = TypeOmegaMod.id("textures/title/rocky.png");
    private static final ResourceLocation RING = TypeOmegaMod.id("textures/title/ring.png");

    private static final int SWARM = 2400;
    private static final float[][] ORBITS = new float[SWARM][7];

    private static final int PARALLAX_STARS = 450;
    private static final float[][] STARS = new float[PARALLAX_STARS][8];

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
            o[6] = rnd(seed += 23); // material variant
        }

        for (int i = 0; i < PARALLAX_STARS; i++) {
            float u = rnd(seed += 29) * 2f - 1f;
            float phi = rnd(seed += 31) * 6.2832f;
            float s = (float) Math.sqrt(Math.max(0f, 1f - u * u));
            float dist = 10f + rnd(seed += 37) * 14f;
            float[] st = STARS[i];
            st[0] = s * (float) Math.cos(phi) * dist;
            st[1] = u * dist;
            st[2] = s * (float) Math.sin(phi) * dist;
            st[3] = 0.04f + rnd(seed += 41) * 0.07f; // size multiplier (in r)
            st[4] = rnd(seed += 43); // spectral bucket
            st[5] = rnd(seed += 47) * 6.2832f; // twinkle phase
            st[6] = 1.2f + rnd(seed += 53) * 2.2f; // twinkle speed
            st[7] = 0.55f + rnd(seed += 59) * 0.45f; // base alpha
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
        sphere(b, rotationOnly, new Vector3f(), 1000f, 64, 32);
        BufferUploader.drawWithShader(b.end());
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    /** 3D parallax starfield, Dyson swarm, planets, atmospheres, and shadow-receiving ring. */
    static void bodies(Matrix4f view, float r, double seconds, boolean lite) {
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableCull();
        if (!lite) {
            starfield(view, r, seconds);
            swarm(view, r, seconds);
        }
        if (lite) {
            RenderSystem.enableCull();
            return;
        }
        var giant = new Vector3f(-4.2f * r + (float) Math.sin(seconds * 0.01) * r * 0.3f, 1.9f * r, -9.0f * r);
        float giantRadius = 1.1f * r;
        planet(view, GAS_GIANT, giant, giantRadius, seconds * 0.05);
        atmosphere(view, giant, giantRadius, 1.0f, 0.72f, 0.38f, 0.42f);

        var rocky = new Vector3f(3.85f * r, -1.1f * r, -3.2f * r);
        float rockyRadius = 0.22f * r;
        planet(view, ROCKY, rocky, rockyRadius, seconds * 0.08);
        atmosphere(view, rocky, rockyRadius, 0.32f, 0.76f, 1.0f, 0.55f);

        ring(view, giant, giantRadius, 1.5f * r, 2.3f * r);
        RenderSystem.enableCull();
    }

    private static void starfield(Matrix4f view, float r, double seconds) {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

        // Camera right and up in world space from view matrix inverse-transpose/rows
        var right = new Vector3f(view.m00(), view.m10(), view.m20()).normalize();
        var up = new Vector3f(view.m01(), view.m11(), view.m21()).normalize();

        for (float[] st : STARS) {
            float sx = st[0] * r, sy = st[1] * r, sz = st[2] * r;
            float size = st[3] * r;
            float twinkle = 0.72f + 0.28f * (float) Math.sin(seconds * st[6] + st[5]);
            int alpha = Math.min(255, Math.max(0, (int) (255 * st[7] * twinkle)));

            int cr, cg, cb;
            if (st[4] < 0.28f) {
                cr = 180;
                cg = 216;
                cb = 255;
            } else if (st[4] < 0.62f) {
                cr = 238;
                cg = 245;
                cb = 255;
            } else if (st[4] < 0.85f) {
                cr = 255;
                cg = 240;
                cb = 205;
            } else {
                cr = 255;
                cg = 200;
                cb = 140;
            }

            float rx = right.x * size, ry = right.y * size, rz = right.z * size;
            float ux = up.x * size, uy = up.y * size, uz = up.z * size;
            b.vertex(view, sx - rx - ux, sy - ry - uy, sz - rz - uz).color(cr, cg, cb, alpha).endVertex();
            b.vertex(view, sx + rx - ux, sy + ry - uy, sz + rz - uz).color(cr, cg, cb, alpha).endVertex();
            b.vertex(view, sx + rx + ux, sy + ry + uy, sz + rz + uz).color(cr, cg, cb, alpha).endVertex();
            b.vertex(view, sx - rx + ux, sy - ry + uy, sz - rz + uz).color(cr, cg, cb, alpha).endVertex();
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void swarm(Matrix4f view, float r, double seconds) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        var p = new Vector3f();
        var toStar = new Vector3f();
        // Camera position in scene space: -transpose(R)*T
        var camPos = new Vector3f(
                -(view.m00() * view.m30() + view.m01() * view.m31() + view.m02() * view.m32()),
                -(view.m10() * view.m30() + view.m11() * view.m31() + view.m12() * view.m32()),
                -(view.m20() * view.m30() + view.m21() * view.m31() + view.m22() * view.m32()));
        var toCam = new Vector3f();
        var halfVec = new Vector3f();

        for (float[] o : ORBITS) {
            double a = o[3] + seconds * o[4];
            p.set((float) Math.cos(a) * o[0] * r, 0, (float) Math.sin(a) * o[0] * r);
            p.rotateX(o[1]).rotateY(o[2]);

            // Star-facing diffuse + subtle specular glint
            toStar.set(p).negate().normalize();
            toCam.set(camPos).sub(p).normalize();
            halfVec.set(toStar).add(toCam).normalize();
            float spec = (float) Math.pow(Math.max(0f, Math.abs(halfVec.y)), 14.0);
            float boost = 0.85f + 0.55f * spec;

            int baseR, baseG, baseB;
            if (o[6] < 0.35f) {
                baseR = 205;
                baseG = 175;
                baseB = 115; // gold collector
            } else if (o[6] < 0.70f) {
                baseR = 115;
                baseG = 175;
                baseB = 215; // cyan-solar collector
            } else {
                baseR = 155;
                baseG = 170;
                baseB = 200; // titanium-steel collector
            }

            cube(b, view, p, o[5], o[5] * 0.25f, (float) a, baseR, baseG, baseB, boost);
        }
        BufferUploader.drawWithShader(b.end());
    }

    private static void cube(BufferBuilder b, Matrix4f view, Vector3f c, float s, float t, float yaw,
                             int baseR, int baseG, int baseB, float boost) {
        float cs = (float) Math.cos(yaw) * s / 2, sn = (float) Math.sin(yaw) * s / 2, h = t / 2;
        float[][] v = new float[8][];
        for (int i = 0; i < 8; i++) {
            float x = (i & 1) == 0 ? -1 : 1, y = (i & 2) == 0 ? -h : h, z = (i & 4) == 0 ? -1 : 1;
            v[i] = new float[] { c.x + x * cs - z * sn, c.y + y, c.z + x * sn + z * cs };
        }
        int[][] faces = { { 0, 1, 3, 2 }, { 4, 6, 7, 5 }, { 0, 4, 5, 1 }, { 2, 3, 7, 6 }, { 0, 2, 6, 4 },
                { 1, 5, 7, 3 } };
        float[] shade = { 0.55f, 0.55f, 0.7f, 1.0f, 0.8f, 0.8f };
        for (int f = 0; f < 6; f++) {
            float k = shade[f] * boost;
            int rr = Math.min(255, (int) (baseR * k));
            int gg = Math.min(255, (int) (baseG * k));
            int bb = Math.min(255, (int) (baseB * k));
            for (int idx : faces[f]) b.vertex(view, v[idx][0], v[idx][1], v[idx][2]).color(rr, gg, bb, 255).endVertex();
        }
    }

    private static void planet(Matrix4f view, ResourceLocation tex, Vector3f at, float radius, double spin) {
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, tex);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        var model = new Matrix4f(view).translate(at).rotateY((float) spin);
        var toStar = new Vector3f(at).negate().normalize().rotateY((float) -spin);
        int lat = 48, lon = 96;
        for (int i = 0; i < lat; i++) {
            for (int j = 0; j < lon; j++) {
                int[][] q = { { i, j }, { i + 1, j }, { i + 1, j + 1 }, { i, j + 1 } };
                for (int[] c : q) {
                    double th = Math.PI * c[0] / lat, ph = 2 * Math.PI * c[1] / lon;
                    float x = (float) (Math.sin(th) * Math.cos(ph)), y = (float) Math.cos(th),
                            z = (float) (Math.sin(th) * Math.sin(ph));
                    float ndotl = x * toStar.x + y * toStar.y + z * toStar.z;
                    float lit = Math.max(0f, ndotl);
                    // EN: Warm starlight + soft terminator scatter + deep indigo night-side ambient.
                    // PT: Luz estelar quente + dispersão suave no terminador + ambiente índigo no lado noturno.
                    // ZH: 暖色星光 + 柔和晨昏线散射 + 背光面深靛蓝环境光。
                    float term = (float) Math.exp(-Math.pow((ndotl - 0.04f) / 0.14f, 2.0));
                    float cr = Math.min(1f, 0.04f + 1.06f * lit + 0.12f * term);
                    float cg = Math.min(1f, 0.05f + 0.98f * lit + 0.06f * term);
                    float cb = Math.min(1f, 0.10f + 0.88f * lit + 0.02f * term);
                    b.vertex(model, x * radius, y * radius, z * radius).uv((float) c[1] / lon, (float) c[0] / lat)
                            .color((int) (255 * cr), (int) (255 * cg), (int) (255 * cb), 255).endVertex();
                }
            }
        }
        BufferUploader.drawWithShader(b.end());
    }

    /** Additive Fresnel atmospheric limb glow around a planet. */
    private static void atmosphere(Matrix4f view, Vector3f at, float radius, float rCol, float gCol, float bCol,
                                   float intensity) {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        var model = new Matrix4f(view).translate(at);
        var toStar = new Vector3f(at).negate().normalize();
        // View-space center of the planet to compute accurate N·V rim
        var viewCenter = new Vector3f(at).mulPosition(view);
        var nView = new Vector3f();
        float atmoRadius = radius * 1.055f;
        int cr = (int) (255 * rCol), cg = (int) (255 * gCol), cb = (int) (255 * bCol);
        int lat = 36, lon = 72;
        for (int i = 0; i < lat; i++) {
            for (int j = 0; j < lon; j++) {
                int[][] q = { { i, j }, { i + 1, j }, { i + 1, j + 1 }, { i, j + 1 } };
                for (int[] c : q) {
                    double th = Math.PI * c[0] / lat, ph = 2 * Math.PI * c[1] / lon;
                    float x = (float) (Math.sin(th) * Math.cos(ph)), y = (float) Math.cos(th),
                            z = (float) (Math.sin(th) * Math.sin(ph));
                    nView.set(x, y, z).mulDirection(view).normalize();
                    var vDir = new Vector3f(viewCenter.x + nView.x * atmoRadius, viewCenter.y + nView.y * atmoRadius,
                            viewCenter.z + nView.z * atmoRadius).negate().normalize();
                    float ndotv = Math.abs(nView.dot(vDir));
                    float rim = (float) Math.pow(Math.max(0f, 1f - ndotv), 3.0);
                    float sun = 0.18f + 0.82f * Math.max(0f, x * toStar.x + y * toStar.y + z * toStar.z);
                    int alpha = Math.min(255, Math.max(0, (int) (255 * intensity * rim * sun)));
                    b.vertex(model, x * atmoRadius, y * atmoRadius, z * atmoRadius).color(cr, cg, cb, alpha)
                            .endVertex();
                }
            }
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static void ring(Matrix4f view, Vector3f at, float planetRadius, float r0, float r1) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, RING);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        var model = new Matrix4f(view).translate(at).rotateX(0.35f);
        var ringRot = new Matrix4f().translate(at).rotateX(0.35f);
        var starToPlanet = new Vector3f(at).normalize();
        var worldPt = new Vector3f();
        var fromPlanet = new Vector3f();

        int n = 144;
        for (int j = 0; j < n; j++) {
            double a0 = 2 * Math.PI * j / n, a1 = 2 * Math.PI * (j + 1) / n;
            float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);

            ringVertex(b, model, ringRot, at, starToPlanet, planetRadius, c0 * r0, s0 * r0, 0f, worldPt, fromPlanet);
            ringVertex(b, model, ringRot, at, starToPlanet, planetRadius, c0 * r1, s0 * r1, 1f, worldPt, fromPlanet);
            ringVertex(b, model, ringRot, at, starToPlanet, planetRadius, c1 * r1, s1 * r1, 1f, worldPt, fromPlanet);
            ringVertex(b, model, ringRot, at, starToPlanet, planetRadius, c1 * r0, s1 * r0, 0f, worldPt, fromPlanet);
        }
        BufferUploader.drawWithShader(b.end());
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void ringVertex(BufferBuilder b, Matrix4f model, Matrix4f ringRot, Vector3f planetCenter,
                                   Vector3f starToPlanet, float planetRadius, float lx, float lz, float u,
                                   Vector3f worldPt, Vector3f fromPlanet) {
        // EN: Analytical planet shadow cast onto the ring from the star at the origin.
        // PT: Sombra analítica do planeta projetada sobre o anel a partir da estrela na origem.
        // ZH: 从位于原点的恒星投射到行星环上的解析阴影。
        worldPt.set(lx, 0, lz).mulPosition(ringRot);
        fromPlanet.set(worldPt).sub(planetCenter);
        float along = fromPlanet.dot(starToPlanet);
        float shadow = 1.0f;
        if (along > 0f) {
            var rayDir = new Vector3f(worldPt).normalize();
            float proj = planetCenter.dot(rayDir);
            float perpSq = planetCenter.lengthSquared() - proj * proj;
            float perp = (float) Math.sqrt(Math.max(0f, perpSq));
            float inner = planetRadius * 0.94f;
            float outer = planetRadius * 1.06f;
            float t = Math.max(0f, Math.min(1f, (perp - inner) / Math.max(0.001f, outer - inner)));
            shadow = 0.10f + 0.90f * (t * t * (3f - 2f * t));
        }
        int rCol = (int) (255 * shadow);
        int gCol = (int) (245 * shadow);
        int bCol = (int) (228 * shadow);
        b.vertex(model, lx, 0, lz).uv(u, 0.5f).color(rCol, gCol, bCol, 255).endVertex();
    }

    /** UV sphere of quads (equirectangular texture). */
    private static void sphere(BufferBuilder b, Matrix4f m, Vector3f at, float radius, int lon, int lat) {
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
