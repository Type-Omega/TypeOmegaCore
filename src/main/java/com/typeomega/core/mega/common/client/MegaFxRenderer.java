package com.typeomega.core.mega.common.client;

import net.minecraft.client.renderer.ShaderInstance;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.typeomega.core.mega.common.MegaFxSource;
import com.typeomega.core.mega.common.client.MegaFx.Effect;
import com.typeomega.core.mega.common.client.blackhole.BlackHoleRenderer;
import com.typeomega.core.mega.nidavellir.NidavellirRegia;
import com.typeomega.core.mega.nidavellir.NidavellirVisualCycle;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Draws a megastructure's effects with the {@code typeomega:mega_fx} shader: opaque bodies first (photospheres, event
 * horizons, planets), then the additive light (coronas, bloom, prominences, jets, particles, fields, disks). Each
 * effect's strength, temperature and size can be changed by the machine ({@link MegaMachine#fxLevel} and friends).
 */
final class MegaFxRenderer {

    /** Places effects: the world matrix of a track (null: fixed) for a machine. */
    interface Placement {

        Matrix4f track(String track);

        /** Grid cells to the model origin (pivot), as a translation in grid space. */
        Vector3f pivot();

        /** Grid axes as a world matrix. */
        Matrix4f axes();
    }

    /** Dev aid ({@code /typeomega_fx_debug <mask>}): bits that hide effect passes, see {@link #hidden}. */
    static int debugMask;

    /** Dev aid ({@code /typeomega_fx_star <0|1>}): 0 draws the stars as before D-526, for comparison. */
    static int starStyle = 1;

    /** Dev aid ({@code /typeomega_fx_star <style> <kelvin>}): above 0, every star is drawn at this temperature. */
    static float starKelvin;

    /** True while drawing inside a screen's structure view: no lens there, it would bend the next world frame. */
    static boolean preview;

    private MegaFxRenderer() {}

    /**
     * Debug mask bits: 1 photosphere, 2 corona, 4 wide bloom, 8 prominences, 16 jets, 32 beams, 64 fields, 128 disks,
     * 256 holes, 512 planets, 1024 glows, 2048 streams, arcs, orbits and wells; 4096 the 3D model overlay,
     * 8192 the gravitational lens, 16384 every megastructure draw; 32768 logs each shown effect and GL errors.
     */
    static boolean hidden(int bit) {
        return (debugMask & bit) != 0;
    }

    static void draw(MegaFxSource m, MegaFx fx, Placement place, Matrix4f projection, double seconds) {
        boolean sculptedCore = StarLifterCoreRenderer.draw(m, place, projection, seconds);
        var opaque = MegaFxShaders.fx;
        var glow = MegaFxShaders.fxAdd;
        if (opaque == null || glow == null) return;
        var regiaCycle = m instanceof NidavellirVisualCycle.Source source ?
                source.regiaCycle(net.minecraft.client.Minecraft.getInstance().getFrameTime()) : null;
        float time = (float) (regiaCycle == null ? seconds % 3600.0 : regiaCycle.seconds());
        for (var sh : new ShaderInstance[] { opaque, glow }) sh.safeGetUniform("Time").set(time);
        // EN: Under a shader pack the glows are added to the pack's final, already tone-mapped picture, so at full
        // strength a shield around the camera washed the screen white. 0.3 brings them back to what they look
        // like without a pack.
        // PT: Com shader pack os brilhos somam na imagem final do pack, já com tonemap; com força total o escudo
        // em volta da câmera deixava a tela branca. 0,3 deixa parecido com o visual sem pack.
        // ZH: 使用光影包时，辉光叠加在光影包已完成色调映射的最终画面上；全强度下环绕镜头的护盾会让屏幕发白。0.3 使其接近无光影包时的效果。
        opaque.safeGetUniform("Gain").set(1.0f);
        glow.safeGetUniform("Gain").set(!preview && MegaShaderPacks.inUse() ? 0.3f : 1.0f);
        try (var guard = com.typeomega.lib.client.render.RenderStateGuard.capture()) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(org.lwjgl.opengl.GL11.GL_LEQUAL);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.disableCull();
            // EN: In a screen view the opaque bodies write alpha: without it the screen pasted the star's disc as
            // see-through and it came out black. Glows keep alpha untouched so they only add light.
            // PT: Na vista da tela os corpos opacos gravam alfa: sem isso a tela colava o disco da estrela como
            // transparente e ele saía preto. Os brilhos continuam sem gravar alfa, só somando luz.
            // ZH: 在界面视图中，不透明天体写入 alpha：否则界面会把恒星圆盘当作透明粘贴，显示为黑色。辉光仍不写入 alpha，只叠加光。
            if (preview) RenderSystem.colorMask(true, true, true, true);
            for (var e : fx.effects) {
                if ((!sculptedCore || e.type() != MegaFx.Type.STAR) && shown(m, e, regiaCycle)) {
                    bodies(m, e, place, projection, opaque, fx);
                }
            }
            if (preview) RenderSystem.colorMask(true, true, true, false);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            for (var e : fx.effects) {
                if ((!sculptedCore || e.type() != MegaFx.Type.STAR) && shown(m, e, regiaCycle)) {
                    light(m, e, place, projection, glow, fx, time);
                }
            }
            if (hidden(32768) && !preview) trace(m, fx, place, regiaCycle);
        } finally {
            VertexBuffer.unbind();
        }
    }

    private static long lastTrace;

    /** Debug bit 32768: logs, once a second, each shown effect's size, the camera distance to it and GL errors. */
    private static void trace(MegaFxSource m, MegaFx fx, Placement p, NidavellirVisualCycle.Sample regiaCycle) {
        long now = System.currentTimeMillis();
        if (now - lastTrace < 1000) return;
        lastTrace = now;
        int err, n = 0;
        StringBuilder gl = new StringBuilder();
        while ((err = org.lwjgl.opengl.GL11.glGetError()) != 0 && n++ < 8) gl.append(' ').append(err);
        var log = com.typeomega.core.TypeOmegaMod.LOGGER;
        log.info("[fx trace] {} glErrors:{}", m.shapeName(), gl.length() == 0 ? " none" : gl);
        for (var e : fx.effects) {
            if (!shown(m, e, regiaCycle)) continue;
            var c = at(p, e, e.a(), new float[3], 1, 1, 1);
            float d = new Vector3f(c.m30(), c.m31(), c.m32()).length();
            log.info("[fx trace]   {} {} r0={} scale={} level={} camDist={}", e.name(), e.type(), e.r0(),
                    m.fxScale(e.name()), m.fxLevel(e.name()), d);
        }
    }

    private static boolean shown(MegaFxSource m, Effect e) {
        return shown(m, e, null);
    }

    private static boolean shown(MegaFxSource m, Effect e, NidavellirVisualCycle.Sample regiaCycle) {
        if (regiaCycle != null && e.type() == MegaFx.Type.STREAM) {
            return regiaCycle.active() && e.phase() <= m.phases() &&
                    NidavellirRegia.streamVisible(e.name(), regiaCycle.frame());
        }
        if (e.phase() > Math.max(1, m.phases()) || e.active() && !m.isRunning()) return false;
        return m.fxLevel(e.name()) > 0;
    }

    // ------------------------------------------------------------------ placement

    /** Model matrix of an effect point in grid cells, turned so +Y follows {@code axis}, scaled by (sx, sy, sz). */
    static Matrix4f at(Placement p, Effect e, float[] point, float[] axis, float sx, float sy, float sz) {
        var pv = p.pivot();
        var mat = new Matrix4f(p.track(e.track())).mul(p.axes())
                .translate(point[0] - pv.x, point[1] - pv.y, point[2] - pv.z);
        var dir = new Vector3f(axis[0], axis[1], axis[2]);
        if (dir.lengthSquared() > 1e-8)
            mat.rotate(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), dir.normalize()));
        return mat.scale(sx, sy, sz);
    }

    /** 0 below {@code a}, 1 above {@code b}, smooth between. */
    static float smooth(float a, float b, float x) {
        float t = Math.max(0, Math.min(1, (x - a) / (b - a)));
        return t * t * (3 - 2 * t);
    }

    static float[] sub(float[] b, float[] a) {
        return new float[] { b[0] - a[0], b[1] - a[1], b[2] - a[2] };
    }

    static float len(float[] v) {
        return (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
    }

    // ------------------------------------------------------------------ passes

    private static void bodies(MegaFxSource m, Effect e, Placement p, Matrix4f proj, ShaderInstance sh,
                               MegaFx fx) {
        float level = m.fxLevel(e.name()), scale = m.fxScale(e.name());
        switch (e.type()) {
            case STAR -> {
                if (hidden(1)) return;
                // params[1]: surface heave in radii (0: a still sphere).
                float[] heave = { 0, 0, 0, e.params()[1] };
                if ("neutron".equals(e.shape())) {
                    set(sh, 14, e.colourA(), e.colourB(), new float[] { 1.2f * Math.min(level, 1.4f), 7, 0, 0 }, null,
                            heave);
                    draw(MegaFxMeshes.sphere(), at(p, e, e.a(), e.axis(), e.r0() * scale, e.r0() * scale,
                            e.r0() * scale), proj, sh);
                    return;
                }
                float t = temperature(m, e);
                // EN: D-526 stars: cool stars (below ~4,500 K) are pushed towards red, so an M dwarf reads red, not
                // yellow.
                // PT: Estrelas D-526: as frias (abaixo de ~4.500 K) puxam para o vermelho, para uma anã M parecer
                // vermelha e não amarela.
                // ZH: D-526 恒星：低温恒星（约 4500 K 以下）偏向红色，使 M 型矮星呈红色而非黄色。
                float tc = starStyle == 1 && t < 4500 ? t - (4500 - t) * 0.6f : t;
                float[] hot = vivid(MegaFx.blackbody(tc)), limb = vivid(MegaFx.blackbody(tc * 0.62));
                set(sh, starStyle == 1 ? 21 : 0, hot, limb,
                        new float[] { 1.3f * Math.min(level, 1.4f), 30, e.params()[2], e.params()[3] },
                        null, heave);
                draw(MegaFxMeshes.sphere(), at(p, e, e.a(), e.axis(), e.r0() * scale, e.r0() * scale,
                        e.r0() * scale), proj, sh);
            }
            case HOLE -> {
                float r = e.r0() * scale;
                var model = at(p, e, e.a(), e.axis(), r, r, r);
                // EN: The traced hole (light pass) draws its own shadow; the black sphere is the fallback.
                // PT: O buraco traçado (passe de luz) desenha a própria sombra; a esfera preta é o reserva.
                // ZH: 光线追踪黑洞（光照阶段）自行绘制阴影；黑色球体仅作后备。
                if (!BlackHoleRenderer.ready()) {
                    set(sh, 6, null, null, null, null, null);
                    draw(MegaFxMeshes.sphere(), model, proj, sh);
                }
                // EN: Lens: Einstein radius ~2.2 shadows here (it grows with the square root of the distance to the
                // light behind; the sky is far, so this is a look, not a measure).
                // PT: Lente: raio de Einstein ~2,2 sombras aqui (cresce com a raiz da distância até a luz de trás;
                // o céu está longe, então é aparência, não medida).
                // ZH: 透镜：此处爱因斯坦半径约为 2.2 个阴影半径（随到后方光源距离的平方根增长；天空很远，因此这是外观而非测量）。
                // EN: A hole whose disk is traced already bends its disk; the screen lens on top would bend it twice.
                // PT: Um buraco com disco traçado já entorta o disco; a lente de tela por cima entortaria duas vezes.
                // ZH: 已追踪吸积盘的黑洞自身已弯曲吸积盘；再叠加屏幕透镜会弯曲两次。
                boolean traced = BlackHoleRenderer.ready() && diskOf(fx, e) != null;
                if (!preview && !traced) MegaLens.add(model, r, r * 2.2f, r * 8f, Math.min(1f, level));
            }
            case PLANET -> {
                float r = e.r0() * scale;
                float[] light = sub(e.b(), e.a());
                float l = Math.max(1e-4f, len(light));
                set(sh, 10, e.colourA(), e.colourB(), new float[] { e.params()[0] * level, e.params()[1],
                        e.params()[2], e.params()[3] }, new float[] { light[0] / l, light[1] / l, light[2] / l, 0 },
                        null);
                draw(MegaFxMeshes.sphere(), at(p, e, e.a(), new float[3], r, r, r), proj, sh);
            }
            default -> {}
        }
    }

    private static void light(MegaFxSource m, Effect e, Placement p, Matrix4f proj, ShaderInstance sh, MegaFx fx,
                              float time) {
        float level = m.fxLevel(e.name()), scale = m.fxScale(e.name());
        float[] pr = e.params();
        switch (e.type()) {
            case STAR -> {
                float t = temperature(m, e), r = e.r0() * scale;
                float[] c = vivid(MegaFx.blackbody(starStyle == 1 && t < 4500 ? t - (4500 - t) * 0.6f : t));
                float corona = pr[0] > 0 ? pr[0] : 3.2f;
                if (starStyle == 1 && "neutron".equals(e.shape()) && !hidden(16))
                    outbursts(e, p, proj, sh, c, level, r, time);
                if (e.count() > 0 && !hidden(8)) {
                    // H-alpha red: prominences glow in the hydrogen line, not in the photosphere's colour.
                    set(sh, 2, new float[] { 1f, 0.28f, 0.22f, 1 }, new float[] { 0.9f, 0.35f, 0.3f, 1 },
                            new float[] { 0.75f * level, 5, 0.22f, pr[3] }, null, null);
                    draw(MegaFxMeshes.prominences(e.count(), (int) pr[3]), at(p, e, e.a(), e.axis(), r, r, r), proj,
                            sh);
                }
                // Corona with streamers, then a wide soft bloom.
                if (starStyle == 1 && !hidden(8)) surfaceFire(e, p, proj, sh, c, level, r);
                if (!hidden(2)) {
                    set(sh, 7, boost(c, 0.95f), new float[] { c[0], c[1] * 0.7f, c[2] * 0.5f, 1 },
                            new float[] { 0.6f * level, 1 / corona, 4.2f, 0.85f },
                            new float[] { 0, 0, 0, pr[3] }, new float[] { r * corona, r, r, 0 });
                    draw(MegaFxMeshes.quad(), at(p, e, e.a(), new float[3], 1, 1, 1), proj, sh);
                }
                if (!hidden(4)) {
                    set(sh, 7, boost(c, 0.32f), boost(c, 0.12f), new float[] { 0.3f * level, 1 / 8.5f, 5.5f, 0 },
                            new float[] { 0, 0, 0, 0 }, new float[] { r * 8.5f, r, r, 0 });
                    draw(MegaFxMeshes.quad(), at(p, e, e.a(), new float[3], 1, 1, 1), proj, sh);
                }
            }
            case JET -> {
                if (!hidden(16)) jet(e, p, proj, sh, level, scale);
            }
            case BEAM -> {
                if (hidden(32)) return;
                float[] d = sub(e.b(), e.a());
                float l = len(d), r = e.r0() * scale;
                set(sh, 9, e.colourA(), e.colourB(), new float[] { pr[0] * level, pr[1], pr[2], pr[3] }, null,
                        new float[] { r, e.r1() > 0 ? e.r1() * scale : r, 1, 0 });
                draw(MegaFxMeshes.tube(), at(p, e, e.a(), d, 1, l, 1), proj, sh);
                if (e.count() > 0) {
                    set(sh, 8, e.colourA(), e.colourB(), new float[] { 0.8f * level, 0, 0, 0 }, null,
                            new float[] { r * 0.8f, r * 0.8f, 0.35f, Math.max(0.4f, r * 0.35f) });
                    draw(MegaFxMeshes.particles(e.count()), at(p, e, e.a(), d, 1, l, 1), proj, sh);
                }
                for (float[] end : new float[][] { e.a(), e.b() }) {
                    set(sh, 7, e.colourA(), e.colourB(), new float[] { 0.7f * level, 0, 5, 0.3f }, new float[4],
                            new float[] { r * 4, 0, 0, 0 });
                    draw(MegaFxMeshes.quad(), at(p, e, end, new float[3], 1, 1, 1), proj, sh);
                }
            }
            case FIELD -> {
                if (hidden(64)) return;
                float r = e.r0() * scale;
                boolean torus = "torus".equals(e.shape());
                set(sh, 4, e.colourA(), e.colourB(), new float[] { pr[0] * level, pr[1], pr[2], pr[3] }, null,
                        new float[] { torus ? 1 : 0, 0, 0, 0 });
                var mesh = torus ? MegaFxMeshes.torus(Math.round(1000 * e.r1() / Math.max(1e-3f, e.r0()))) :
                        MegaFxMeshes.sphere();
                draw(mesh, at(p, e, e.a(), e.axis(), r, r, r), proj, sh);
            }
            case DISK -> {
                var owner = holeOf(fx, e);
                if (BlackHoleRenderer.ready() && owner != null && shown(m, owner) && !hidden(256)) return;
                float r = e.r1() * scale;
                set(sh, 5, e.colourA(), e.colourB(), new float[] { e.r0() / Math.max(1e-3f, e.r1()),
                        pr[0] * level, pr[1], pr[2] }, e.colourC(), null);
                draw(MegaFxMeshes.square(), at(p, e, e.a(), e.axis(), r, r, r), proj, sh);
            }
            case HOLE -> {
                if (hidden(256)) return;
                float r = e.r0() * scale;
                if (hole(m, e, p, proj, level, r, fx, time)) {
                    sh.apply();
                    return;
                }
                // Fallback without the traced shader: photon ring just outside the shadow, and a faint glow.
                set(sh, 7, e.colourA(), e.colourB(), new float[] { 0.8f * level, 1 / 3f, 9, 0 },
                        new float[] { 0, 0.36f, 0.025f, 0 }, new float[] { r * 3, r * 1.05f, 0, 0 });
                draw(MegaFxMeshes.quad(), at(p, e, e.a(), new float[3], 1, 1, 1), proj, sh);
                MegaFxCosmic.horizonLight(e, p, proj, sh, level, r);
            }
            case STREAM, ARCS, ORBIT, WELL -> {
                if (!hidden(2048)) MegaFxCosmic.effect(m, e, p, proj, sh, level, scale);
            }
            case PLANET -> {
                // Atmosphere rim.
                float r = e.r0() * scale;
                set(sh, 7, e.colourA(), e.colourB(), new float[] { 0.5f * level, 0.8f, 14, 0 }, new float[4],
                        new float[] { r * 1.25f, r * 0.2f, 0, 0 });
                draw(MegaFxMeshes.quad(), at(p, e, e.a(), new float[3], 1, 1, 1), proj, sh);
            }
            case GLOW -> {
                set(sh, 7, e.colourA(), e.colourB(), new float[] { pr[0] * level, pr[1], pr[2] > 0 ? pr[2] : 5,
                        pr[3] }, new float[4], new float[] { e.r0() * scale, e.r1(), 0, 0 });
                draw(MegaFxMeshes.quad(), at(p, e, e.a(), new float[3], 1, 1, 1), proj, sh);
            }
        }
    }

    /**
     * EN: Surface fire and flares of a star (D-526), after a study of Stellaris' stars: many short-lived flames over
     * the photosphere and a few large turning flares. Counts and sizes in star radii.
     * PT: Fogo de superfície e flares da estrela (D-526), após estudar as estrelas do Stellaris: muitas chamas curtas
     * sobre a fotosfera e poucos flares grandes girando. Quantidades e tamanhos em raios da estrela.
     * ZH: 恒星的表面火焰与耀斑（D-526），参考对 Stellaris 恒星的研究：光球层上大量短命火焰，以及少量缓慢旋转的大耀斑。数量与尺寸以恒星半径计。
     */
    private static void surfaceFire(Effect e, Placement p, Matrix4f proj, ShaderInstance sh, float[] c, float level,
                                    float r) {
        var model = at(p, e, e.a(), new float[3], 1, 1, 1);
        float[] deep = { c[0], c[1] * 0.55f, c[2] * 0.35f, 1 };
        float strength = "neutron".equals(e.shape()) ? 0.6f : 0.32f;
        // EN: Small stars (radius under ~12) get fewer, relatively larger flames: at 6 blocks the 2,400 flames of
        // a big star are a fine dust that reads as noise. One flame per 1/200 of the surface, 600 at least.
        // PT: Estrelas pequenas (raio abaixo de ~12) ganham menos chamas, proporcionalmente maiores: com 6 blocos as
        // 2.400 chamas de uma estrela grande viram um pó fino que parece ruído. Uma chama a cada 1/200 da superfície,
        // no mínimo 600.
        // ZH: 小恒星（半径约 12 以下）使用更少但相对更大的火焰：半径 6 格时，大恒星的 2400 团火焰会变成像噪点的细尘。
        // 每 1/200 表面一团火焰，至少 600 团。
        float small = Math.max(1f, Math.min(2.2f, 12f / Math.max(r, 1f)));
        int flames = Math.max(600, Math.min(2400, Math.round(r * r * 16)));
        set(sh, 23, mix(c, 0.35f), deep, new float[] { strength * level, 0, 4f, 2f }, null,
                new float[] { r * 1.01f, r * 0.06f * small, r * 0.18f * small, 0 });
        draw(MegaFxMeshes.particles(flames), model, proj, sh);
        set(sh, 24, mix(c, 0.5f), c, new float[] { 0.35f * level, 0, 10f, 2f }, null,
                new float[] { r * 0.95f, r * 0.6f, r * 1.5f, 0 });
        draw(MegaFxMeshes.particles(25), model, proj, sh);
    }

    /**
     * EN: Polar outbursts of a neutron star (D-526): a fast stream of puffs out of both poles along its axis.
     * PT: Jatos polares de uma estrela de nêutrons (D-526): um fluxo rápido de nuvens saindo dos dois polos pelo eixo.
     * ZH: 中子星的极区喷发（D-526）：沿其轴线从两极快速喷出的烟团流。
     */
    private static void outbursts(Effect e, Placement p, Matrix4f proj, ShaderInstance sh, float[] c, float level,
                                  float r, float time) {
        Matrix4f model;
        if (e.track() != null) {
            // EN: A pulsar spins about the vertical and its beams leave along the magnetic axis, tilted 25° from it,
            // sweeping a cone round the vertical once per PULSAR_PERIOD. The star's own track turns about a tilted
            // axis, which would swing the beams round a slanted cone instead.
            // PT: Um pulsar gira em torno da vertical e os feixes saem pelo eixo magnético, inclinado 25° dela,
            // varrendo um cone em volta da vertical a cada PULSAR_PERIOD. A trilha da própria estrela gira em torno de
            // um eixo inclinado, o que faria os feixes varrerem um cone torto.
            // ZH: 脉冲星绕竖直轴自转，射束沿与其成 25° 的磁轴射出，每个 PULSAR_PERIOD 绕竖直方向扫过一个圆锥。恒星自身的轨迹绕倾斜轴旋转，
            // 会使射束扫出倾斜的圆锥。
            var pv = p.pivot();
            model = new Matrix4f(p.track(null)).mul(p.axes())
                    .translate(e.a()[0] - pv.x, e.a()[1] - pv.y, e.a()[2] - pv.z)
                    .rotateY((float) (2 * Math.PI * (time % PULSAR_PERIOD) / PULSAR_PERIOD))
                    .rotateX((float) Math.toRadians(25));
        } else model = at(p, e, e.a(), e.axis(), 1, 1, 1);
        set(sh, 25, mix(c, 0.7f), c, new float[] { 0.45f * level, 0, 0.5f, 0 }, null,
                new float[] { r * 0.9f, r * 7f, r * 0.35f, r * 1.6f });
        draw(MegaFxMeshes.particles(320), model, proj, sh);
    }

    /** Seconds per turn of a pulsar's beams, as the Nidavellir's "pulsar" track turns. */
    private static final float PULSAR_PERIOD = 4f;

    /**
     * The traced black hole, with the disk of the same centre and track when there is one (that disk is then drawn
     * by the hole, not flat). False when the shader is not loaded.
     */
    private static boolean hole(MegaFxSource m, Effect e, Placement p, Matrix4f proj, float level, float r, MegaFx fx,
                                float time) {
        var disk = diskOf(fx, e);
        float diskScale = disk == null ? 0 : m.fxScale(disk.name());
        boolean diskOn = disk != null && shown(m, disk) && !hidden(128);
        float[] hot = disk != null ? disk.colourA() : e.colourA(), cool = disk != null ? disk.colourB() : e.colourB();
        var centre = at(p, e, e.a(), disk != null ? disk.axis() : e.axis(), 1, 1, 1);
        float spin = disk != null && disk.params()[2] > 0 ? disk.params()[2] : 1f;
        return BlackHoleRenderer.draw(MegaFxMeshes.sphere(), centre, proj, time, r,
                diskOn ? disk.r0() * diskScale : 0, diskOn ? disk.r1() * diskScale : 0, spin, Math.min(level, 1.4f),
                hot, cool);
    }

    @org.jetbrains.annotations.Nullable
    private static Effect diskOf(MegaFx fx, Effect hole) {
        for (var d : fx.effects) if (d.type() == MegaFx.Type.DISK && same(d, hole)) return d;
        return null;
    }

    @org.jetbrains.annotations.Nullable
    private static Effect holeOf(MegaFx fx, Effect disk) {
        for (var h : fx.effects) if (h.type() == MegaFx.Type.HOLE && same(h, disk)) return h;
        return null;
    }

    private static boolean same(Effect a, Effect b) {
        return java.util.Objects.equals(a.track(), b.track()) && len(sub(a.a(), b.a())) < 0.01f;
    }

    /**
     * A rocket or plasma jet: a wide sheath and a white-hot core (both with shock diamonds and turbulence), particles
     * streaming out and a glow at the nozzle. Params: brightness, diamonds, flow speed, turbulence.
     */
    private static void jet(Effect e, Placement p, Matrix4f proj, ShaderInstance sh, float level, float scale) {
        float[] d = sub(e.b(), e.a());
        float l = len(d), r0 = e.r0() * scale, r1 = e.r1() * scale;
        float[] pr = e.params();
        var model = at(p, e, e.a(), d, 1, l, 1);
        set(sh, 3, e.colourA(), e.colourB(), new float[] { 0.32f * pr[0] * level, pr[1], pr[2], pr[3] }, null,
                new float[] { r0, r1, 0.7f, 0 });
        draw(MegaFxMeshes.tube(), model, proj, sh);
        set(sh, 3, mix(e.colourA(), 0.5f), e.colourA(),
                new float[] { 0.6f * pr[0] * level, pr[1], pr[2] * 1.4f, 0.5f },
                null, new float[] { r0 * 0.38f, r1 * 0.16f, 0.6f, 0 });
        draw(MegaFxMeshes.tube(), model, proj, sh);
        if (e.count() > 0) {
            set(sh, 8, e.colourA(), e.colourB(), new float[] { 0.55f * level, 0, 0, 0 }, null,
                    new float[] { r0 * 0.7f, r1 * 0.85f, 0.22f, Math.max(0.6f, r0 * 0.14f) });
            draw(MegaFxMeshes.particles(e.count()), model, proj, sh);
        }
        set(sh, 7, mix(e.colourA(), 0.5f), e.colourA(), new float[] { 0.9f * level, 0.0f, 4.5f, 0.35f },
                new float[4], new float[] { r0 * 3.2f, 0, 0, 0 });
        draw(MegaFxMeshes.quad(), at(p, e, e.a(), new float[3], 1, 1, 1), proj, sh);
    }

    // ------------------------------------------------------------------ helpers

    private static float temperature(MegaFxSource m, Effect e) {
        if (starKelvin > 0 && "star".equals(e.name())) return starKelvin;
        float t = m.fxTemperature(e.name());
        return t > 0 ? t : e.temp();
    }

    /**
     * A black-body colour with its saturation raised: a real G star is nearly white, which hides the granulation and
     * the limb; this keeps the hue the temperature gives and makes it read.
     */
    private static float[] vivid(float[] c) {
        float grey = (c[0] + c[1] + c[2]) / 3;
        float[] v = new float[4];
        float max = 0;
        for (int i = 0; i < 3; i++) max = Math.max(max, v[i] = Math.max(0, grey + (c[i] - grey) * 2.2f));
        for (int i = 0; i < 3; i++) v[i] /= Math.max(max, 1e-3f);
        v[3] = 1;
        return v;
    }

    private static float[] boost(float[] c, float f) {
        return new float[] { c[0] * f, c[1] * f, c[2] * f, 1 };
    }

    /** Colour mixed towards white by {@code f}. */
    static float[] mix(float[] c, float f) {
        return new float[] { c[0] + (1 - c[0]) * f, c[1] + (1 - c[1]) * f, c[2] + (1 - c[2]) * f, 1 };
    }

    static void set(ShaderInstance sh, int mode, float[] a, float[] b, float[] params, float[] params2,
                    float[] shape) {
        sh.safeGetUniform("Mode").set((float) mode);
        if (a != null) sh.safeGetUniform("ColorA").set(a[0], a[1], a[2], a.length > 3 ? a[3] : 1);
        if (b != null) sh.safeGetUniform("ColorB").set(b[0], b[1], b[2], b.length > 3 ? b[3] : 1);
        float[] z = { 0, 0, 0, 0 };
        float[] p = params == null ? z : params, q = params2 == null ? z : params2, s = shape == null ? z : shape;
        sh.safeGetUniform("Params").set(p[0], p[1], p[2], p[3]);
        sh.safeGetUniform("Params2").set(q[0], q[1], q[2], q[3]);
        sh.safeGetUniform("Shape").set(s[0], s[1], s[2], s[3]);
    }

    static void draw(VertexBuffer mesh, Matrix4f model, Matrix4f proj, ShaderInstance sh) {
        mesh.bind();
        mesh.drawWithShader(model, proj, sh);
    }
}
