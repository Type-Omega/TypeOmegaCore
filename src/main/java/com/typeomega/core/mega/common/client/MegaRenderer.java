package com.typeomega.core.mega.common.client;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaCapture;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Draws every megastructure's effects ({@link MegaFx}: stars, jets, fields, black holes; never blocks) and, while
 * one runs, the moving pieces it took out of the world, each moved by its track.
 */
public final class MegaRenderer {

    private static final Map<BlockPos, MegaMachine> QUEUE = new LinkedHashMap<>();
    private static final Map<Placement, Baked> BAKED = new HashMap<>();

    private record Placement(String name, BlockPos controller, Direction front) {}

    /** GPU meshes of one placement, built once. */
    private static final class Baked {

        final Vec3 pivot;
        final Matrix3f axes;
        final Map<MegaShape.Part, VertexBuffer> rings = new java.util.LinkedHashMap<>();

        Baked(Vec3 pivot, Matrix3f axes) {
            this.pivot = pivot;
            this.axes = axes;
        }

        void close() {
            rings.values().forEach(VertexBuffer::close);
        }
    }

    private MegaRenderer() {}

    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (MegaFxRenderer.hidden(16384)) {
            QUEUE.clear();
            return;
        }
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            if (MegaFxRenderer.hidden(8192) || MegaShaderPacks.inUse()) return;
            MegaLens.apply(new Matrix4f(event.getProjectionMatrix()));
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || QUEUE.isEmpty()) return;
        try {
            Vec3 cam = event.getCamera().getPosition();
            Matrix4f projection = new Matrix4f(event.getProjectionMatrix());
            double seconds = (net.minecraft.Util.getMillis() % 86_400_000L) / 1000.0;
            boolean packOn = MegaShaderPacks.inUse();
            for (var m : QUEUE.values()) {
                if (m.isInValid() || !m.isFormed() || m.getLevel() == null) continue;
                var shape = m.shape();
                var motion = MegaMotion.get(m.shapeName());
                if (shape == null || motion == null) continue;
                var placement = new Placement(m.shapeName(), m.getPos().immutable(), m.getFrontFacing());
                var baked = BAKED.get(placement);
                if (baked == null) {
                    // EN: Evict outside computeIfAbsent; clearing the map inside it threw
                    // ConcurrentModificationException.
                    // PT: Limpa fora do computeIfAbsent; limpar o mapa dentro dele lançava
                    // ConcurrentModificationException.
                    // ZH: 在 computeIfAbsent 之外清理；在其内部清空映射会抛出 ConcurrentModificationException。
                    if (BAKED.size() > 4) {
                        BAKED.values().forEach(Baked::close);
                        BAKED.clear();
                    }
                    baked = bake(shape, placement);
                    BAKED.put(placement, baked);
                }
                var fx = MegaFx.get(m.shapeName());
                var b = baked;
                Runnable drawFx;
                if (fx == null) drawFx = () -> {};
                else if (packOn) {
                    // EN: Under a shader pack the effects wait until the pack has written its picture; the pose is
                    // copied because the level keeps changing the stack.
                    // PT: Com shader pack os efeitos esperam o pack escrever a imagem; a pose é copiada porque o
                    // render do mundo continua mexendo na pilha.
                    // ZH: 使用光影包时，特效会等光影包输出画面后再绘制；位姿需复制，因为世界渲染会继续修改矩阵栈。
                    var snap = new PoseStack();
                    snap.last().pose().set(event.getPoseStack().last().pose());
                    snap.last().normal().set(event.getPoseStack().last().normal());
                    var place = placement(shape, b, motion, snap, cam, seconds);
                    var proj = new Matrix4f(projection);
                    drawFx = () -> MegaShaderPacks.defer(() -> MegaFxRenderer.draw(m, fx, place, proj, seconds));
                } else drawFx = () -> MegaFxRenderer.draw(m, fx,
                        placement(shape, b, motion, event.getPoseStack(), cam, seconds), projection, seconds);
                // EN: Draw the 3D overlay model when enabled and present; otherwise fall back to block rings.
                // PT: Desenha o modelo 3D por cima quando ligado e presente; senão cai no render de blocos.
                // ZH: 启用且存在模型时绘制 3D 叠加模型；否则回退到方块环渲染。
                if (!MegaRenderConfig.modelOverlayEnabled() || MegaFxRenderer.hidden(4096) ||
                        !MegaModelRenderer.draw(m, baked.pivot, baked.axes, motion, event.getPoseStack(), cam,
                                projection, event.getFrustum(), seconds, drawFx)) {
                    drawRings(m, baked, motion, event.getPoseStack(), cam, projection, seconds);
                    drawFx.run();
                }
            }
        } finally {
            QUEUE.clear();
        }
    }

    /** World matrix of a track: grid rotation turned into world axes, about the pivot, plus its shift. */
    private static Matrix4f model(PoseStack pose, Baked b, MegaMotion.Track track, Vec3 cam, double seconds) {
        var q = new Quaternionf();
        var shift = new Vector3f();
        track.at(seconds, q, shift);
        Matrix3f r = new Matrix3f(b.axes).mul(new Matrix3f().rotation(q)).mul(new Matrix3f(b.axes).transpose());
        shift.mul(b.axes);
        return new Matrix4f(pose.last().pose())
                .translate((float) (b.pivot.x - cam.x) + shift.x, (float) (b.pivot.y - cam.y) + shift.y,
                        (float) (b.pivot.z - cam.z) + shift.z)
                .mul(new Matrix4f().set(r));
    }

    private static void drawRings(MegaMachine m, Baked b, MegaMotion motion, PoseStack pose,
                                  Vec3 cam, Matrix4f projection, double seconds) {
        int phases = m.capturedPhases();
        if (phases == 0) return;
        var shader = GameRenderer.getRendertypeCutoutShader();
        if (shader == null) return;
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        for (var part : m.shape().parts.values()) {
            if (!part.moving() || part.phase() > phases) continue;
            var mesh = b.rings.computeIfAbsent(part, p -> ringMesh(m, b, p));
            var track = motion.tracks.get(part.track());
            if (mesh == null || track == null) continue;
            mesh.bind();
            mesh.drawWithShader(model(pose, b, track, cam, seconds), projection, shader);
        }
        VertexBuffer.unbind();
        Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
    }

    /** Effect placement of one machine this frame: tracks as world matrices, grid axes, pivot. */
    private static MegaFxRenderer.Placement placement(MegaShape shape, Baked b, MegaMotion motion, PoseStack pose,
                                                      Vec3 cam, double seconds) {
        var still = new Matrix4f(pose.last().pose()).translate((float) (b.pivot.x - cam.x),
                (float) (b.pivot.y - cam.y), (float) (b.pivot.z - cam.z));
        var axes = new Matrix4f().set(b.axes);
        var pivot = new Vector3f(shape.pivotX, shape.pivotY, shape.pivotZ);
        var cache = new HashMap<String, Matrix4f>();
        return new MegaFxRenderer.Placement() {

            @Override
            public Matrix4f track(String track) {
                var t = track == null ? null : motion.tracks.get(track);
                return t == null ? still : cache.computeIfAbsent(track, k -> model(pose, b, t, cam, seconds));
            }

            @Override
            public Vector3f pivot() {
                return pivot;
            }

            @Override
            public Matrix4f axes() {
                return axes;
            }
        };
    }

    // ------------------------------------------------------------------ baking

    private static Baked bake(MegaShape shape, Placement p) {
        float[] a = MegaShape.axes(p.front());
        var axes = new Matrix3f(a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]);
        var rel = new Vector3f(shape.pivotX - shape.ck, shape.pivotY - shape.cj, shape.pivotZ - shape.ci).mul(axes);
        var pivot = new Vec3(p.controller().getX() + 0.5 + rel.x, p.controller().getY() + 0.5 + rel.y,
                p.controller().getZ() + 0.5 + rel.z);
        return new Baked(pivot, axes);
    }

    /** A captured ring from its block models, positioned around the pivot. */
    private static VertexBuffer ringMesh(MegaMachine m, Baked b, MegaShape.Part part) {
        long[] positions = MegaCapture.positions(m.shapeName(), m.getPos(), m.getFrontFacing()).get(part);
        if (positions == null || positions.length == 0) return null;
        long t0 = System.nanoTime();
        var occupied = new LongOpenHashSet(positions);
        var state = MegaCapture.block(part).defaultBlockState();
        var level = m.getLevel();
        var dispatcher = Minecraft.getInstance().getBlockRenderer();
        // EN: Rings of Type Omega light-giving blocks (lamps, rim lights) keep glowing as they turn: the baked
        // EN: light is the world's at capture time, so those quads take full brightness.
        // PT: Anéis de blocos Type Omega que dão luz (lâmpadas, luzes de borda) seguem acesos girando: a luz
        // PT: gravada é a do mundo na captura, então esses quads usam brilho total.
        // ZH: 由 Type Omega 发光方块（灯、边缘灯）组成的环旋转时仍保持发光：烘焙光照是捕获时的世界光照，
        // ZH: 因此这些面片改用全亮度。
        boolean glows = state.getLightEmission() > 0 &&
                TypeOmegaMod.MOD_ID.equals(net.minecraftforge.registries.ForgeRegistries.BLOCKS
                        .getKey(state.getBlock()).getNamespace());
        var blockModel = dispatcher.getBlockModel(state);
        var random = RandomSource.create(42);
        var builder = new BufferBuilder(Math.min(positions.length * 4 * 4, 1 << 18) *
                DefaultVertexFormat.BLOCK.getVertexSize());
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
        var ps = new PoseStack();
        float[] shades = new float[6];
        for (Direction side : Direction.values()) shades[side.ordinal()] = level.getShade(side, true);
        for (long packed : positions) {
            var pos = BlockPos.of(packed);
            ps.pushPose();
            ps.translate(pos.getX() - b.pivot.x, pos.getY() - b.pivot.y, pos.getZ() - b.pivot.z);
            for (Direction side : Direction.values()) {
                if (occupied.contains(BlockPos.offset(packed, side))) continue;
                random.setSeed(42);
                float shade = shades[side.ordinal()];
                int light = glows ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(level, pos.relative(side));
                for (var quad : blockModel.getQuads(state, side, random, ModelData.EMPTY, null))
                    builder.putBulkData(ps.last(), quad, quad.isShade() ? shade : 1f, quad.isShade() ? shade : 1f,
                            quad.isShade() ? shade : 1f, light, OverlayTexture.NO_OVERLAY);
            }
            ps.popPose();
        }
        var mesh = new VertexBuffer(VertexBuffer.Usage.STATIC);
        mesh.bind();
        mesh.upload(builder.end());
        VertexBuffer.unbind();
        TypeOmegaMod.LOGGER.info("[Type Omega perf] {} {} mesh: {} blocks in {} ms", m.shapeName(), part.track(),
                positions.length,
                (System.nanoTime() - t0) / 1_000_000);
        return mesh;
    }

    // ------------------------------------------------------------------ dynamic render hook

    public static final class Render extends DynamicRender<MegaMachine, Render> {

        public static final Codec<Render> CODEC = Codec.unit(Render::new);
        public static final DynamicRenderType<MegaMachine, Render> TYPE = DynamicRenderManager
                .register(TypeOmegaMod.id("mega/render"), new DynamicRenderType<>(CODEC));

        @Override
        public DynamicRenderType<MegaMachine, Render> getType() {
            return TYPE;
        }

        @Override
        public boolean shouldRenderOffScreen(MegaMachine machine) {
            return true;
        }

        @Override
        public int getViewDistance() {
            return 512;
        }

        @Override
        public boolean shouldRender(MegaMachine machine, Vec3 cameraPos) {
            return machine.isFormed();
        }

        @Override
        public void render(MegaMachine machine, float partialTicks, PoseStack poseStack,
                           MultiBufferSource buffer, int light, int overlay) {
            // EN: Only machines of the world being played: a guide or preview scene (GuideME, EMI) has its own
            // level and redraws the controller every frame; queuing it drew the effects in the world and played
            // its sounds.
            // PT: Só máquinas do mundo em jogo: uma cena de guia ou prévia (GuideME, EMI) tem um level próprio e
            // redesenha o controlador a cada quadro; enfileirá-la desenhava os efeitos no mundo e tocava os sons.
            // ZH: 仅处理当前游玩世界中的机器：指南或预览场景（GuideME、EMI）有自己的 level 且每帧重绘控制器；
            // 将其加入队列会在世界中绘制特效并播放声音。
            if (machine.getLevel() != null && machine.getLevel() == Minecraft.getInstance().level &&
                    machine.isFormed()) {
                QUEUE.put(machine.getPos().immutable(), machine);
                MegaSoundClient.observe(machine);
            }
        }

        @Override
        public AABB getRenderBoundingBox(MegaMachine machine) {
            var shape = machine.shape();
            int reach = shape == null ? 64 : Math.max(shape.nx, Math.max(shape.ny, shape.nz)) + 64;
            return new AABB(machine.getPos()).inflate(reach);
        }
    }
}
