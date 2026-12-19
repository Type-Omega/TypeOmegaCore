package com.typeomega.core.mega.common.client;

import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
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
import com.typeomega.core.client.render.conduit.StructureConduitData;
import com.typeomega.core.client.render.conduit.StructureConduitRenderer;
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
        if (MegaFxRenderer.hidden(16384)) return;
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
            if (MegaFxRenderer.hidden(8192) || MegaShaderPacks.inUse()) return;
            MegaLens.apply(new Matrix4f(event.getProjectionMatrix()));
            return;
        }
        // EN: Effects go before translucent blocks, so glass and water drawn later blend over them instead of hiding
        // them through the depth they write. The turning parts stay after translucents without a shader pack (before
        // them the chunk shader still held another section's offset and they vanished); under a pack they go before,
        // so they are in the depth the pack keeps from before translucents.
        // PT: Os efeitos vão antes dos blocos translúcidos, para vidro e água desenhados depois misturarem por cima em
        // vez de escondê-los pelo depth que gravam. Sem shader pack as peças que giram ficam depois dos translúcidos
        // (antes deles o shader de chunk ainda guardava o offset de outra seção e elas sumiam); com pack vão antes,
        // para entrarem no depth que o pack guarda de antes dos translúcidos.
        // ZH: 特效在半透明方块之前绘制，使之后绘制的玻璃和水混合在其上，而不是通过写入的深度遮住它们。无光影包时旋转部件仍在
        // 半透明之后绘制（在此之前区块着色器仍保存着其他区段的偏移，部件会消失）；有光影包时放在之前，以进入光影包保存的半透明前深度。
        var stage = event.getStage();
        boolean cutout = stage == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS;
        if (!cutout && stage != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        boolean packOn = MegaShaderPacks.inUse();
        boolean ringsNow = packOn == cutout, fxNow = cutout;
        // EN: Oculus draws the level a second time from the sun for shadows; effects queued there were drawn again
        // with the sun's camera, a ghost copy near the bottom of the screen.
        // PT: O Oculus desenha o mundo de novo a partir do sol para as sombras; efeitos guardados nessa passada eram
        // desenhados outra vez com a câmera do sol, uma cópia fantasma perto da parte de baixo da tela.
        // ZH: Oculus 会从太阳视角再次绘制世界以生成阴影；在该通道中排队的特效会以太阳相机再绘制一次，在屏幕底部附近出现重影。
        if (MegaShaderPacks.shadowPass()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        MegaHiddenClient.sync();
        {
            Vec3 cam = event.getCamera().getPosition();
            Matrix4f projection = new Matrix4f(event.getProjectionMatrix());
            double seconds = (net.minecraft.Util.getMillis() % 86_400_000L) / 1000.0;
            for (var m : com.typeomega.core.mega.common.MegaInstallations.all()) {
                if (!m.isFormed() || m.getLevel() != level) continue;
                var shape = m.shape();
                var motion = MegaMotion.get(m.shapeName());
                if (shape == null || motion == null) continue;
                if (cutout) MegaSoundClient.observe(m);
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
                // EN: Culled by the whole megastructure (every part can turn anywhere about the pivot, so the sphere
                // through the farthest grid corner), never by the controller block: looking up or aside from the
                // controller hid the star and the rings.
                // PT: Recorte pela megaestrutura inteira (toda peça pode girar em qualquer direção em volta do pivô,
                // então a esfera até o canto mais distante da grade), nunca pelo bloco do controlador: olhar para
                // cima ou para o lado do controlador escondia a estrela e os anéis.
                // ZH: 按整个巨构剔除（各部件可绕枢轴任意旋转，因此取到网格最远角的球体），而不是按控制器方块：
                // 从控制器处向上或侧看时，恒星和环会消失。
                if (!event.getFrustum().isVisible(reach(shape, baked.pivot))) continue;
                var fx = MegaFx.get(m.shapeName());
                var conduits = StructureConduitData.get(MegaShape.dir(m.shapeName()) + "conduits.json");
                var exo = com.typeomega.core.mega.common.model.MegaExoskeletonData.get(m.shapeName());
                var b = baked;
                Runnable drawFx;
                if (fx == null && conduits == null && exo == null) drawFx = () -> {};
                else if (packOn) {
                    var snap = new PoseStack();
                    snap.last().pose().set(event.getPoseStack().last().pose());
                    snap.last().normal().set(event.getPoseStack().last().normal());
                    var place = placement(shape, b, motion, snap, cam, seconds);
                    var proj = new Matrix4f(projection);
                    var conduitView = new Matrix4f(snap.last().pose())
                            .translate((float) (b.pivot.x - cam.x), (float) (b.pivot.y - cam.y),
                                    (float) (b.pivot.z - cam.z))
                            .mul(new Matrix4f().set(b.axes));
                    double dist = b.pivot.distanceTo(cam);
                    float exposure = com.typeomega.lib.client.render.ShaderPackBridge.skyExposure(
                            (net.minecraft.client.multiplayer.ClientLevel) level, event.getPartialTick());
                    drawFx = () -> MegaShaderPacks.defer(() -> {
                        MegaExoskeletonRenderer.draw(m, b.pivot, b.axes, motion, snap, cam, proj,
                                event.getFrustum(), seconds, exposure);
                        if (fx != null) MegaFxRenderer.draw(m, fx, place, proj, seconds);
                        if (conduits != null) StructureConduitRenderer.draw(conduits, conduitView, proj, seconds, dist,
                                m.phases(), m.isRunning(), m.isRunning() ? 1.0f : 0.35f, false);
                    }, proj);
                } else {
                    var conduitView = new Matrix4f(event.getPoseStack().last().pose())
                            .translate((float) (b.pivot.x - cam.x), (float) (b.pivot.y - cam.y),
                                    (float) (b.pivot.z - cam.z))
                            .mul(new Matrix4f().set(b.axes));
                    double dist = b.pivot.distanceTo(cam);
                    drawFx = () -> {
                        MegaExoskeletonRenderer.draw(m, b.pivot, b.axes, motion, event.getPoseStack(), cam,
                                projection, event.getFrustum(), seconds, 1.0f);
                        if (fx != null) MegaFxRenderer.draw(m, fx,
                                placement(shape, b, motion, event.getPoseStack(), cam, seconds), projection, seconds);
                        if (conduits != null) StructureConduitRenderer.draw(conduits, conduitView, projection, seconds,
                                dist, m.phases(), m.isRunning(), m.isRunning() ? 1.0f : 0.35f, false);
                    };
                }
                // EN: D-481: no 3D model over the structure any more; the turning parts are the structure's own blocks.
                // PT: D-481: sem modelo 3D por cima da estrutura; as peças que giram são os próprios blocos dela.
                // ZH: D-481：结构上方不再叠加 3D 模型；旋转部件就是结构本身的方块。
                {
                    if (ringsNow) drawRings(m, baked, motion, event.getPoseStack(), cam, projection, seconds);
                    if (fxNow) drawFx.run();
                }
            }
        }
    }

    /** Box of the sphere about the pivot that holds every block of the shape, plus room for the effects. */
    private static AABB reach(MegaShape shape, Vec3 pivot) {
        double dx = Math.max(shape.pivotX, shape.nx - shape.pivotX),
                dy = Math.max(shape.pivotY, shape.ny - shape.pivotY),
                dz = Math.max(shape.pivotZ, shape.nz - shape.pivotZ);
        double r = Math.sqrt(dx * dx + dy * dy + dz * dz) + 32;
        return new AABB(pivot.x - r, pivot.y - r, pivot.z - r, pivot.x + r, pivot.y + r, pivot.z + r);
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
            var mesh = partMesh(m.shapeName(), m.shape(), part, false);
            var track = motion.tracks.get(part.track());
            if (mesh == null || track == null) continue;
            if (shader.CHUNK_OFFSET != null) shader.CHUNK_OFFSET.set(0f, 0f, 0f);
            mesh.bind();
            mesh.drawWithShader(gridModel(pose, b, track, cam, seconds), projection, shader);
        }
        VertexBuffer.unbind();
        Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
    }

    /**
     * Every built part of {@code m} (fixed and moving) from the grid meshes, for a screen view: {@code pivotView} puts
     * the pivot in view space, {@code axes} turns grid axes into the view's block axes.
     */
    public static void drawStructure(com.typeomega.core.mega.common.MegaFxSource m, Matrix4f pivotView,
                                     Matrix3f axes, Matrix4f projection, double seconds) {
        var shape = com.typeomega.core.mega.common.MegaShape.get(m.shapeName());
        var motion = MegaMotion.get(m.shapeName());
        var shader = GameRenderer.getRendertypeCutoutShader();
        if (shape == null || shader == null) return;
        int phases = Math.max(1, m.phases());
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
        Minecraft.getInstance().gameRenderer.lightTexture().turnOnLightLayer();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        // The screen projection flips Y, which flips the winding: back-face culling would drop the near faces.
        RenderSystem.disableCull();
        var base = new Matrix4f(pivotView).mul(new Matrix4f().set(axes));
        var q = new Quaternionf();
        var shift = new Vector3f();
        for (var part : shape.parts.values()) {
            if (part.phase() > phases) continue;
            var mesh = partMesh(m.shapeName(), shape, part, true);
            if (mesh == null) continue;
            // EN: Chunk shaders add ChunkOffset, which still holds the last world section drawn.
            // PT: Shaders de chunk somam ChunkOffset, que ainda guarda a última seção do mundo desenhada.
            // ZH: 区块着色器会加上 ChunkOffset，其中仍保留着上一个绘制的世界区段。
            if (shader.CHUNK_OFFSET != null) shader.CHUNK_OFFSET.set(0f, 0f, 0f);
            var model = new Matrix4f(base);
            var track = part.moving() && motion != null ? motion.tracks.get(part.track()) : null;
            if (track != null) {
                track.at(seconds, q, shift);
                model.translate(shift).rotate(q);
            }
            mesh.bind();
            mesh.drawWithShader(model, projection, shader);
        }
        VertexBuffer.unbind();
        RenderSystem.enableCull();
        Minecraft.getInstance().gameRenderer.lightTexture().turnOffLightLayer();
    }

    /** Grid-space mesh matrix: pivot, grid axes, then the track's turn and shift in grid space. */
    private static Matrix4f gridModel(PoseStack pose, Baked b, MegaMotion.Track track, Vec3 cam, double seconds) {
        var q = new Quaternionf();
        var shift = new Vector3f();
        track.at(seconds, q, shift);
        return new Matrix4f(pose.last().pose())
                .translate((float) (b.pivot.x - cam.x), (float) (b.pivot.y - cam.y), (float) (b.pivot.z - cam.z))
                .mul(new Matrix4f().set(b.axes)).translate(shift).rotate(q);
    }

    private record MeshKey(String shape, char letter, boolean bright) {}

    private static final Map<MeshKey, VertexBuffer> PART_MESHES = new HashMap<>();

    /** Drops every part mesh (resource reload: the block models changed). */
    public static void clearMeshes() {
        PART_MESHES.values().forEach(VertexBuffer::close);
        PART_MESHES.clear();
        MegaExoskeletonRenderer.closeAll();
        StarLifterCoreRenderer.clearCircuits();
    }

    /**
     * EN: A moving part built once per megastructure type from its grid, around the pivot, in grid axes: no world
     * position and no world light, so every placement, the machine screen and the guide share it (D-481).
     * PT: Uma peça móvel montada uma vez por tipo de mega a partir da grade, em volta do pivô, nos eixos da grade:
     * sem posição nem luz do mundo, então toda colocação, a tela da máquina e o guia a compartilham (D-481).
     * ZH: 每种巨构的运动部件按网格围绕枢轴、在网格坐标轴中构建一次：不含世界位置和世界光照，因此所有放置、机器界面
     * 和指南共用同一网格（D-481）。
     */
    public static VertexBuffer partMesh(String name, MegaShape shape, MegaShape.Part part, boolean bright) {
        var key = new MeshKey(name, part.letter(), bright);
        var cached = PART_MESHES.get(key);
        if (cached != null || PART_MESHES.containsKey(key)) return cached;
        long t0 = System.nanoTime();
        var cells = new LongOpenHashSet();
        for (int i = 0; i < shape.nz; i++)
            for (int j = 0; j < shape.ny; j++)
                for (int k = 0; k < shape.nx; k++)
                    if (shape.letter(k, j, i) == part.letter()) cells.add(BlockPos.asLong(k, j, i));
        VertexBuffer mesh = null;
        if (!cells.isEmpty()) {
            var state = MegaCapture.block(part).defaultBlockState();
            boolean glows = state.getLightEmission() > 0 || "light".equals(part.kind());
            // Screens show the structure fully lit (bright); the world mesh takes the sky's light, day or night.
            int light = glows || bright ? LightTexture.FULL_BRIGHT : LightTexture.pack(0, 15);
            var blockModel = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
            var random = RandomSource.create(42);
            var builder = new BufferBuilder(Math.min(cells.size() * 4 * 4, 1 << 18) *
                    DefaultVertexFormat.BLOCK.getVertexSize());
            builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.BLOCK);
            var ps = new PoseStack();
            var iter = cells.iterator();
            while (iter.hasNext()) {
                long packed = iter.nextLong();
                ps.pushPose();
                ps.translate(BlockPos.getX(packed) - shape.pivotX - 0.5f, BlockPos.getY(packed) - shape.pivotY - 0.5f,
                        BlockPos.getZ(packed) - shape.pivotZ - 0.5f);
                for (Direction side : Direction.values()) {
                    if (cells.contains(BlockPos.offset(packed, side))) continue;
                    random.setSeed(42);
                    float shade = side == Direction.UP ? 1f : side == Direction.DOWN ? 0.5f :
                            side.getAxis() == Direction.Axis.Z ? 0.8f : 0.6f;
                    for (var quad : blockModel.getQuads(state, side, random, ModelData.EMPTY, null)) {
                        float f = quad.isShade() ? shade : 1f;
                        // EN: Tinted quads take the block's colour (GTCEu frames are painted with their material):
                        // without it the Assembly Yard's tritanium frames came out white.
                        // PT: Quads tingidos usam a cor do bloco (frames do GTCEu são pintados pelo material): sem isso
                        // os frames de tritânio do Assembly Yard saíam brancos.
                        // ZH: 带染色的面片使用方块颜色（GTCEu 框架按材料着色）：否则 Assembly Yard 的氚框架会显示为白色。
                        float r = f, g = f, bl = f;
                        if (quad.isTinted()) {
                            int c = Minecraft.getInstance().getBlockColors().getColor(state, null, null,
                                    quad.getTintIndex());
                            if (c != -1) {
                                r *= ((c >> 16) & 255) / 255f;
                                g *= ((c >> 8) & 255) / 255f;
                                bl *= (c & 255) / 255f;
                            }
                        }
                        builder.putBulkData(ps.last(), quad, r, g, bl, light, OverlayTexture.NO_OVERLAY);
                    }
                }
                ps.popPose();
            }
            mesh = new VertexBuffer(VertexBuffer.Usage.STATIC);
            mesh.bind();
            mesh.upload(builder.end());
            VertexBuffer.unbind();
            TypeOmegaMod.LOGGER.info("[Type Omega perf] {} part {} mesh: {} blocks in {} ms", name, part.letter(),
                    cells.size(), (System.nanoTime() - t0) / 1_000_000);
        }
        PART_MESHES.put(key, mesh);
        return mesh;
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
            // Drawn from MegaInstallations in onRenderLevelStage (D-481).
        }

        @Override
        public AABB getRenderBoundingBox(MegaMachine machine) {
            var shape = machine.shape();
            int reach = shape == null ? 64 : Math.max(shape.nx, Math.max(shape.ny, shape.nz)) + 64;
            return new AABB(machine.getPos()).inflate(reach);
        }
    }
}
