package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.SystemSkyLayout;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import static com.typeomega.core.mega.common.client.MegaFxRenderer.draw;
import static com.typeomega.core.mega.common.client.MegaFxRenderer.set;

/**
 * EN: Fixed-buffer sky layers for space dimensions: Milky Way band, star dust, seed-tinted nebula, pixelated planets
 * with star-facing illumination, and rare aurora / gaze-triggered constellation lines.
 * PT: Camadas de céu em buffers fixos para dimensões espaciais: faixa da Via-Láctea, poeira estelar, nebulosa tingida
 * pela seed, planetas pixelados com face iluminada para a estrela, e eventos raros de aurora / constelações ao olhar.
 * ZH: 空间维度的固定缓冲天空层：银河带、星尘、种子着色星云、朝向恒星受光的像素行星，以及稀有极光与凝视触发的星座连线。
 */
final class MegaSkyBackdrop {

    private static final float DIST_BG = 140f;
    private static final float DIST_BODY = 128f;
    private static final boolean RINGS = false;

    private static long cachedSeed = Long.MIN_VALUE;
    private static VertexBuffer dustVbo, auroraVbo, constellationVbo;
    private static float constellationFade;
    private static long lastFrameMs;

    private MegaSkyBackdrop() {}

    static void drawBackground(Matrix4f pose, Matrix4f proj, SystemSkyLayout layout, ShaderInstance glow) {
        ensureBuffers(layout);
        var posColor = GameRenderer.getPositionColorShader();
        if (posColor != null) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
            drawVbo(dustVbo, pose, proj, posColor);
        }
        // Smooth procedural Milky Way band + seed-tinted nebula patches (always visible, even at minimum config).
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        float[] p = layout.nebulaPrimary;
        float[] s = layout.nebulaSecondary;
        Matrix4f mwModel = new Matrix4f(pose).rotateY(layout.milkyWayYaw).rotateX(layout.milkyWayTilt)
                .scale(DIST_BG + 2f);
        set(glow, 20, new float[] { 0.58f + 0.32f * p[0], 0.62f + 0.28f * p[1], 0.78f + 0.20f * p[2], 1f },
                new float[] { 0.35f + 0.35f * s[0], 0.38f + 0.32f * s[1], 0.60f + 0.30f * s[2], 1f },
                new float[] { 0.62f, 0.26f, 4.2f, (layout.seed & 0xFFFFL) * 0.01f }, null, null);
        draw(MegaFxMeshes.sphere(), mwModel, proj, glow);

        // EN: Five seed-tinted nebula clouds along the band, bright enough to read as colour, not as haze.
        // PT: Cinco nuvens de nebulosa com a cor da seed ao longo da faixa, fortes o bastante para ler como cor.
        // ZH: 沿银河带分布五团按种子着色的星云，亮度足以呈现颜色而非薄雾。
        for (int i = 0; i < 5; i++) {
            Vector3f dir = milkyWayPoint(layout, i * 1.26f + 0.5f, ((i % 3) - 1) * 0.07f).mul(DIST_BG);
            var m = new Matrix4f(pose).translate(dir.x, dir.y, dir.z);
            float size = 40f + (i % 3) * 10f;
            float a = 0.36f + 0.08f * (i % 2);
            set(glow, 7, new float[] { p[0] * a, p[1] * a, p[2] * a, 1 },
                    new float[] { s[0] * a * 0.7f, s[1] * a * 0.7f, s[2] * a * 0.7f, 1 },
                    new float[] { 0.45f, 0f, 2.2f, 0 }, new float[4], new float[] { size, 0f, 0f, 0 });
            draw(MegaFxMeshes.quad(), m, proj, glow);
        }
        VertexBuffer.unbind();
    }

    static void drawBodies(Matrix4f pose, Matrix4f proj, SystemSkyLayout layout, Vector3f starDir, Kind kind,
                           ShaderInstance opaque, ShaderInstance glow) {
        if (layout.bodies.isEmpty()) return;
        float litBrightness = kind == Kind.NONE ? 0.28f : 1.0f;
        RenderSystem.disableBlend();
        for (var b : layout.bodies) {
            Vector3f dir = new Vector3f(b.dx(), b.dy(), b.dz()).normalize();
            Vector3f forward = new Vector3f(dir).negate();
            Vector3f worldUp = Math.abs(forward.y) > 0.96f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
            Vector3f right = new Vector3f(worldUp).cross(forward).normalize();
            Vector3f up = new Vector3f(forward).cross(right).normalize();

            // EN: Light direction in the planet quad's local basis so the lit hemisphere always faces the star.
            // PT: Direção da luz na base local do quad do planeta para o hemisfério iluminado sempre apontar à estrela.
            // ZH: 将光照方向转换至行星面片的局部坐标系，使受光面始终朝向恒星。
            Vector3f toStar = kind == Kind.NONE ? new Vector3f(0.2f, 0.5f, 0.8f).normalize() :
                    new Vector3f(starDir).sub(dir).normalize();
            float lx = toStar.dot(right);
            float ly = toStar.dot(up);
            float lz = toStar.dot(forward);

            float r = DIST_BODY * b.angularRadius();
            Matrix4f rot = new Matrix4f().set(
                    right.x, right.y, right.z, 0,
                    up.x, up.y, up.z, 0,
                    forward.x, forward.y, forward.z, 0,
                    0, 0, 0, 1);
            Matrix4f model = new Matrix4f(pose).translate(dir.x * DIST_BODY, dir.y * DIST_BODY, dir.z * DIST_BODY)
                    .mul(rot).scale(r);

            set(opaque, 18, rgba(b.primary()), rgba(b.secondary()),
                    new float[] { b.pixelRes(), b.style().ordinal(), litBrightness, b.bodySeed() },
                    new float[] { lx, ly, lz, 0 },
                    new float[] { b.accent()[0], b.accent()[1], b.accent()[2], 0 });
            draw(MegaFxMeshes.quad(), model, proj, opaque);
        }

        // EN: Rings use the opaque program (their shader already discards outside the band). Drawn with the additive
        // program they left the GL state broken in the full pack: the world and the hand vanished for the rest of the
        // frame in the star systems.
        // PT: Os anéis usam o programa opaco (o shader já descarta fora da faixa). Desenhados com o programa aditivo,
        // eles deixavam o estado do GL quebrado no pack completo: o mundo e a mão sumiam pelo resto do frame nos
        // sistemas estelares.
        // ZH: 光环使用不透明程序（其着色器已丢弃环带以外的部分）。用加法程序绘制时，会在完整整合包中破坏 GL 状态：
        // 在星系维度中，该帧其余部分（世界、手）全部消失。
        // EN: Rings stay off until their geometry is fixed: with any program they broke the rest of the frame in the
        // full pack (see the QA log of 2026-12-03).
        // PT: Os anéis ficam desligados até a geometria ser corrigida: com qualquer programa eles quebravam o resto do
        // frame no pack completo (ver o QA de 2026-12-03).
        // ZH: 在修复几何之前关闭光环：无论使用哪个程序，它们都会在完整整合包中破坏该帧其余部分（见 2026-12-03 QA）。
        if (!RINGS) {
            VertexBuffer.unbind();
            return;
        }
        for (var b : layout.bodies) {
            if (!b.hasRing()) continue;
            Vector3f dir = new Vector3f(b.dx(), b.dy(), b.dz()).normalize();
            Vector3f forward = new Vector3f(dir).negate();
            Vector3f worldUp = Math.abs(forward.y) > 0.96f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
            Vector3f right = new Vector3f(worldUp).cross(forward).normalize();
            Vector3f up = new Vector3f(forward).cross(right).normalize();
            float r = DIST_BODY * b.angularRadius() * 2.15f;
            Matrix4f rot = new Matrix4f().set(
                    right.x, right.y, right.z, 0,
                    up.x, up.y, up.z, 0,
                    forward.x, forward.y, forward.z, 0,
                    0, 0, 0, 1);
            Matrix4f model = new Matrix4f(pose).translate(dir.x * DIST_BODY, dir.y * DIST_BODY, dir.z * DIST_BODY)
                    .mul(rot).rotateZ(b.ringTilt()).scale(r, r * 0.38f, r);
            set(opaque, 19, rgba(b.ringColor()), rgba(b.primary()),
                    new float[] { b.pixelRes() * 1.4f, 0.46f, 0.98f, 0.85f * litBrightness }, null, null);
            draw(MegaFxMeshes.quad(), model, proj, opaque);
        }
        VertexBuffer.unbind();
    }

    static void drawEvents(Matrix4f pose, Matrix4f proj, SystemSkyLayout layout, Kind kind, float time,
                           float intensity) {
        var posColor = GameRenderer.getPositionColorShader();
        if (posColor == null) return;
        long now = System.currentTimeMillis();
        float dt = lastFrameMs == 0 ? 0.016f : Math.min(0.1f, (now - lastFrameMs) / 1000f);
        lastFrameMs = now;

        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

        // Aurora only near an active star or magnetar (neutron star).
        if (layout.hasAurora && auroraVbo != null && kind.shines()) {
            float pulse = (0.78f + 0.22f * (float) Math.sin(time * 0.85f)) * Math.min(1f, intensity);
            RenderSystem.setShaderColor(1f, 1f, 1f, pulse);
            // EN: The curtain sways slowly around the vertical axis so it reads as moving light.
            // PT: A cortina balança devagar em torno do eixo vertical, para parecer luz em movimento.
            // ZH: 极光帘绕竖直轴缓慢摆动，看起来像流动的光。
            drawVbo(auroraVbo, new Matrix4f(pose).rotateY(0.05f * (float) Math.sin(time * 0.11f)), proj, posColor);
        }

        // Constellations fade in when the player gazes near the constellation's sky direction.
        if (layout.hasConstellation && constellationVbo != null) {
            var cam = Minecraft.getInstance().gameRenderer.getMainCamera();
            Vector3f look = cam.getLookVector();
            Vector3f conDir = new Vector3f(layout.constellationDir[0], layout.constellationDir[1],
                    layout.constellationDir[2]).normalize();
            boolean gazing = look.dot(conDir) > 0.84f;
            constellationFade = Math.max(0f, Math.min(1f, constellationFade + (gazing ? dt * 1.4f : -dt * 1.8f)));
            if (constellationFade > 0.01f) {
                RenderSystem.setShaderColor(1f, 1f, 1f, constellationFade * Math.min(1f, intensity));
                drawVbo(constellationVbo, pose, proj, posColor);
            }
        }
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        VertexBuffer.unbind();
    }

    private static void drawVbo(VertexBuffer vbo, Matrix4f pose, Matrix4f proj, ShaderInstance shader) {
        if (vbo == null) return;
        vbo.bind();
        vbo.drawWithShader(pose, proj, shader);
    }

    private static void ensureBuffers(SystemSkyLayout layout) {
        if (cachedSeed == layout.seed && dustVbo != null) return;
        closeBuffers();
        cachedSeed = layout.seed;
        dustVbo = buildDust(layout);
        auroraVbo = layout.hasAurora ? buildAurora(layout) : null;
        constellationVbo = layout.hasConstellation ? buildConstellation(layout) : null;
    }

    private static void closeBuffers() {
        for (var v : new VertexBuffer[] { dustVbo, auroraVbo, constellationVbo }) {
            if (v != null) v.close();
        }
        dustVbo = auroraVbo = constellationVbo = null;
    }

    private static VertexBuffer buildDust(SystemSkyLayout layout) {
        int count = 900;
        var b = new BufferBuilder(count * 6 * 28);
        b.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        long s = layout.seed ^ 0x517CC1B727220A95L;
        for (int i = 0; i < count; i++) {
            s = mix(s);
            boolean inBand = i < 650;
            Vector3f dir;
            if (inBand) {
                float az = (s & 0xFFFFL) / 65535f * 6.2831853f;
                s = mix(s);
                float lat = (((s & 0xFFFFL) / 65535f) - 0.5f) * 0.48f;
                dir = milkyWayPoint(layout, az, lat);
            } else {
                float az = (s & 0xFFFFL) / 65535f * 6.2831853f;
                s = mix(s);
                float el = (((s & 0xFFFFL) / 65535f) * 2f - 1f) * 1.25f;
                dir = new Vector3f((float) (Math.cos(az) * Math.cos(el)), (float) Math.sin(el),
                        (float) (Math.sin(az) * Math.cos(el))).normalize();
            }
            s = mix(s);
            float sz = (0.14f + 0.28f * ((s & 0xFFL) / 255f));
            float al = (0.35f + 0.55f * (((s >> 8) & 0xFFL) / 255f));
            float tint = ((s >> 16) & 0xFFL) / 255f;
            float r = tint < 0.3f ? 1.0f : 0.78f + 0.22f * tint;
            float g = 0.84f + 0.14f * tint;
            float bl = tint > 0.7f ? 1.0f : 0.75f + 0.25f * tint;
            Vector3f p = new Vector3f(dir).mul(DIST_BG);
            Vector3f up = Math.abs(dir.y) > 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
            Vector3f right = new Vector3f(up).cross(dir).normalize().mul(sz);
            Vector3f ortho = new Vector3f(dir).cross(right).normalize().mul(sz);
            quadColor(b,
                    new Vector3f(p).sub(right).sub(ortho),
                    new Vector3f(p).add(right).sub(ortho),
                    new Vector3f(p).add(right).add(ortho),
                    new Vector3f(p).sub(right).add(ortho),
                    r, g, bl, al, al);
        }
        return upload(b);
    }

    private static VertexBuffer buildAurora(SystemSkyLayout layout) {
        int segs = 120;
        var b = new BufferBuilder(segs * 2 * 6 * 28);
        b.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        float[] c = layout.auroraColor;
        for (int i = 0; i < segs; i++) {
            float t0 = (float) i / segs;
            float t1 = (float) (i + 1) / segs;
            float a0 = 0.6f + t0 * 4.4f;
            float a1 = 0.6f + t1 * 4.4f;
            float w0 = 0.08f * (float) Math.sin(t0 * 18.0);
            float w1 = 0.08f * (float) Math.sin(t1 * 18.0);
            float ray0 = 0.45f + 0.55f * (float) Math.pow(0.5 + 0.5 * Math.sin(t0 * 64.0), 2.0);
            float ray1 = 0.45f + 0.55f * (float) Math.pow(0.5 + 0.5 * Math.sin(t1 * 64.0), 2.0);
            float env = (float) Math.sin(0.5 * (t0 + t1) * Math.PI);
            float peak = 0.75f * env * 0.5f * (ray0 + ray1);
            Vector3f b0 = sphere(a0 + w0, 0.20f + w0 * 0.3f).mul(DIST_BG - 4f);
            Vector3f b1 = sphere(a1 + w1, 0.20f + w1 * 0.3f).mul(DIST_BG - 4f);
            Vector3f m0 = sphere(a0 + w0 * 0.4f, 0.28f + w0 * 0.4f).mul(DIST_BG - 4f);
            Vector3f m1 = sphere(a1 + w1 * 0.4f, 0.28f + w1 * 0.4f).mul(DIST_BG - 4f);
            Vector3f u0 = sphere(a0 - w0 * 0.5f, 0.58f + w0 * 0.5f).mul(DIST_BG - 4f);
            Vector3f u1 = sphere(a1 - w1 * 0.5f, 0.58f + w1 * 0.5f).mul(DIST_BG - 4f);
            quadColor(b, b0, b1, m1, m0, c[0], c[1], c[2], 0.0f, peak);
            quadColor(b, m0, m1, u1, u0, c[0], c[1], c[2], peak, 0.0f);
        }
        return upload(b);
    }

    private static VertexBuffer buildConstellation(SystemSkyLayout layout) {
        var nodes = layout.constellationNodes;
        var edges = layout.constellationEdges;
        var b = new BufferBuilder((edges.length + nodes.length) * 6 * 28);
        b.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        Vector3f center = new Vector3f(layout.constellationDir[0], layout.constellationDir[1],
                layout.constellationDir[2]).normalize();
        Vector3f worldUp = Math.abs(center.y) > 0.95f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
        Vector3f right = new Vector3f(worldUp).cross(center).normalize();
        Vector3f up = new Vector3f(center).cross(right).normalize();

        Vector3f[] pts = new Vector3f[nodes.length];
        for (int i = 0; i < nodes.length; i++) {
            pts[i] = new Vector3f(center).add(new Vector3f(right).mul(nodes[i][0]))
                    .add(new Vector3f(up).mul(nodes[i][1])).normalize().mul(DIST_BG - 2f);
        }
        for (int[] e : edges) {
            Vector3f p0 = pts[e[0]], p1 = pts[e[1]];
            Vector3f dir = new Vector3f(p1).sub(p0);
            Vector3f side = new Vector3f(dir).cross(center).normalize().mul(0.28f);
            quadColor(b, new Vector3f(p0).sub(side), new Vector3f(p0).add(side),
                    new Vector3f(p1).add(side), new Vector3f(p1).sub(side), 0.35f, 1.0f, 0.55f, 0.72f, 0.72f);
        }
        for (Vector3f p : pts) {
            Vector3f rx = new Vector3f(right).mul(0.9f);
            Vector3f ry = new Vector3f(up).mul(0.9f);
            quadColor(b, new Vector3f(p).sub(rx).sub(ry), new Vector3f(p).add(rx).sub(ry),
                    new Vector3f(p).add(rx).add(ry), new Vector3f(p).sub(rx).add(ry),
                    0.75f, 1.0f, 0.82f, 0.95f, 0.95f);
        }
        return upload(b);
    }

    private static Vector3f milkyWayPoint(SystemSkyLayout layout, float az, float lat) {
        Vector3f v = sphere(az, lat);
        return v.rotate(new Quaternionf().rotateY(layout.milkyWayYaw).rotateX(layout.milkyWayTilt)).normalize();
    }

    private static Vector3f sphere(float az, float el) {
        float ce = (float) Math.cos(el);
        return new Vector3f((float) (Math.cos(az) * ce), (float) Math.sin(el), (float) (Math.sin(az) * ce));
    }

    private static void quadColor(BufferBuilder b, Vector3f v0, Vector3f v1, Vector3f v2, Vector3f v3,
                                  float r, float g, float bl, float a0, float a1) {
        b.vertex(v0.x, v0.y, v0.z).color(r, g, bl, a0).endVertex();
        b.vertex(v1.x, v1.y, v1.z).color(r, g, bl, a0).endVertex();
        b.vertex(v2.x, v2.y, v2.z).color(r, g, bl, a1).endVertex();
        b.vertex(v0.x, v0.y, v0.z).color(r, g, bl, a0).endVertex();
        b.vertex(v2.x, v2.y, v2.z).color(r, g, bl, a1).endVertex();
        b.vertex(v3.x, v3.y, v3.z).color(r, g, bl, a1).endVertex();
    }

    private static VertexBuffer upload(BufferBuilder b) {
        var vbo = new VertexBuffer(VertexBuffer.Usage.STATIC);
        vbo.bind();
        vbo.upload(b.end());
        VertexBuffer.unbind();
        return vbo;
    }

    private static float[] rgba(float[] rgb) {
        return new float[] { rgb[0], rgb[1], rgb[2], 1f };
    }

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }
}
