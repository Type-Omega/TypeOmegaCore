package com.typeomega.core.client.render.mesh;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.lib.client.render.LocalLightProbe;
import com.typeomega.lib.client.render.RenderStateGuard;
import com.typeomega.lib.client.render.ShaderPackBridge;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.function.Predicate;
import java.util.zip.GZIPInputStream;

/**
 * // EN: Keep meshes in authored coordinates. Each exported part shares one immutable GPU buffer across controllers.
 * // PT: Mantém as coordenadas originais. A malha de cada peça usa o mesmo buffer de GPU em todos os controladores.
 * // ZH: 保留原稿坐标；每个导出部件在所有控制器间共用一个不可变 GPU 缓冲区。
 */
public final class TypeZeroScene {

    private TypeZeroScene() {}

    private static final int STRIDE = 28, MAX_VERTICES = 600_000;
    private static final VertexFormat FORMAT = DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL;
    private static final Map<String, Scene> SCENES = new HashMap<>();
    private static final Map<BlockPos, LocalLightProbe> PROBES = new LinkedHashMap<>(16, .75F, true);
    private static final Matrix4f BLENDER_TO_NORTH = new Matrix4f().m00(-1).m11(0).m22(0).m12(1).m21(1);
    private static BufferBuilder staging;
    private static ShaderInstance shader;
    private static ClientLevel lastLevel;

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), TypeOmegaMod.id("tipo0_surface"), FORMAT),
                s -> {
                    for (Scene scene : SCENES.values()) scene.parts.forEach(Part::close);
                    SCENES.clear();
                    closeProbes();
                    lastLevel = null;
                    shader = s;
                });
    }

    private static void closeProbes() {
        PROBES.values().forEach(LocalLightProbe::close);
        PROBES.clear();
    }

    private record Scene(int cx, int cy, int cz, ResourceLocation base, ResourceLocation mask, List<Part> parts) {

        static Scene load(String id) {
            ResourceManager rm = Minecraft.getInstance().getResourceManager();
            ResourceLocation base = TypeOmegaMod.id("textures/obj/" + id + ".png");
            ResourceLocation mask = TypeOmegaMod.id("textures/obj/" + id + "_bloom.png");
            try (var reader = rm.openAsReader(TypeOmegaMod.id("models/obj/" + id + "/fx.json"))) {
                JsonObject fx = JsonParser.parseReader(reader).getAsJsonObject();
                if (!fx.get("id").getAsString().equals(TypeOmegaMod.MOD_ID + ":" + id) ||
                        fx.get("frames").getAsInt() != 121)
                    throw new IOException("unexpected scene id/frames");
                JsonArray ctrl = fx.getAsJsonArray("controller");
                List<Part> parts = new ArrayList<>();
                for (var e : fx.getAsJsonObject("parts").entrySet()) {
                    parts.add(new Part(id, e.getKey(), e.getValue().getAsJsonObject()));
                }
                return new Scene(ctrl.get(0).getAsInt(), ctrl.get(1).getAsInt(), ctrl.get(2).getAsInt(), base, mask,
                        parts);
            } catch (RuntimeException | IOException ex) {
                TypeOmegaMod.LOGGER.error("Cannot read Tipo 0 scene {}", id, ex);
                return new Scene(0, 0, 0, base, mask, List.of());
            }
        }
    }

    private static final class Part {

        final String name;
        final ResourceLocation resource;
        final int vertices, visibleFrom;
        final byte[] objDigest;
        final float[] translation, rotation;
        final boolean wrapsPulse;
        CompletableFuture<byte[]> loading;
        VertexBuffer gpu;
        boolean failed;

        Part(String id, String name, JsonObject data) {
            this.name = name;
            resource = TypeOmegaMod.id("models/tipo0/" + id + "/" + name + ".mesh.gz");
            vertices = Math.multiplyExact(data.get("triangles").getAsInt(), 3);
            if (vertices < 3 || vertices > MAX_VERTICES) throw new IllegalArgumentException("invalid vertex count");
            objDigest = HexFormat.of().parseHex(data.get("sha256").getAsString());
            visibleFrom = data.has("visibleFrom") ? data.get("visibleFrom").getAsInt() : 1;
            translation = readTrack(data.getAsJsonArray("translation"), 3);
            rotation = readTrack(data.getAsJsonArray("rotationZ"), 1);
            wrapsPulse = data.has("loop") && data.get("loop").getAsBoolean() && translation.length != 0;
        }

        private static float[] readTrack(JsonArray values, int width) {
            if (values == null) return new float[0];
            if (values.size() != 121) throw new IllegalArgumentException("incomplete motion track");
            float[] out = new float[values.size() * width];
            for (int i = 0; i < values.size(); i++) {
                for (int j = 0; j < width; j++) {
                    float f = width == 1 ? values.get(i).getAsFloat() :
                            values.get(i).getAsJsonArray().get(j).getAsFloat();
                    if (!Float.isFinite(f)) throw new IllegalArgumentException("nonfinite key");
                    out[i * width + j] = f;
                }
            }
            return out;
        }

        void transform(Matrix4f matrix, float frame) {
            int a = (int) frame - 1, b = Math.min(120, a + 1);
            float frac = frame - (a + 1);
            if (translation.length != 0) {
                int i = a * 3, j = b * 3;
                // EN: The projector restarts on frames 41/81/121: do not interpolate backwards to the emitter.
                // PT: O projetor reinicia nos quadros 41/81/121; não interpolar a volta ao emissor.
                // ZH: 投影器在第 41/81/121 帧重置，不能向发射点反向插值。
                float f = wrapsPulse && b % 40 == 0 ? 0 : frac;
                matrix.translate(mix(translation[i], translation[j], f), mix(translation[i + 1], translation[j + 1], f),
                        mix(translation[i + 2], translation[j + 2], f));
            }
            if (rotation.length != 0) matrix.rotateZ(mix(rotation[a], rotation[b], frac));
        }

        VertexBuffer buffer(ResourceManager rm) {
            if (gpu != null || failed) return gpu;
            if (loading == null) {
                loading = CompletableFuture.supplyAsync(() -> read(rm), Util.backgroundExecutor());
            } else if (loading.isDone()) {
                try {
                    byte[] raw = loading.join();
                    if (staging == null) staging = new BufferBuilder(65536);
                    if (FORMAT.getVertexSize() != STRIDE || ByteOrder.nativeOrder() != ByteOrder.LITTLE_ENDIAN)
                        throw new IllegalStateException("unexpected vertex format / byte order");
                    staging.begin(VertexFormat.Mode.TRIANGLES, FORMAT);
                    staging.putBulkData(ByteBuffer.wrap(raw));
                    gpu = new VertexBuffer(VertexBuffer.Usage.STATIC);
                    gpu.bind();
                    gpu.upload(staging.end());
                } catch (RuntimeException e) {
                    failed = true;
                    if (gpu != null) {
                        gpu.close();
                        gpu = null;
                    }
                    TypeOmegaMod.LOGGER.error("Cannot load Tipo 0 mesh {}", resource, e);
                } finally {
                    loading = null;
                    VertexBuffer.unbind();
                }
            }
            return gpu;
        }

        private byte[] read(ResourceManager rm) {
            try (var raw = rm.open(resource); var in = new DataInputStream(new GZIPInputStream(raw))) {
                if (in.readInt() != 0x545a4d31 || in.readInt() != vertices ||
                        !Arrays.equals(in.readNBytes(32), objDigest))
                    throw new IOException("manifest/mesh mismatch");
                byte[] bytes = new byte[vertices * STRIDE];
                in.readFully(bytes);
                if (in.read() != -1) throw new IOException("trailing mesh data");
                return bytes;
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        }

        void close() {
            if (loading != null) loading.cancel(false);
            if (gpu != null) gpu.close();
        }
    }

    private static float mix(float a, float b, float f) {
        return a + (b - a) * f;
    }

    /**
     * // EN: Receive the controller block corner before facing rotation; samples use authored frames [1,121].
     * // PT: Recebe o canto do bloco controlador antes de girar; os quadros de autoria são [1,121].
     * // ZH: 传入旋转前控制器方块的角点；采样采用原稿第 1 到 121 帧。
     */
    public static void draw(String id, PoseStack controllerOriginPose, Direction front, Level level, BlockPos pos,
                            float frame, boolean emissionEnabled, Predicate<String> visiblePart) {
        if (shader == null || ShaderPackBridge.shadowPass() || !Float.isFinite(frame)) return;
        Minecraft mc = Minecraft.getInstance();
        Scene scene = SCENES.computeIfAbsent(id, Scene::load);
        if (scene.parts.isEmpty()) return;
        final ShaderInstance program = shader;
        final float sample = Math.max(1, Math.min(121, frame));
        final Matrix4f pose = new Matrix4f(controllerOriginPose.last().pose());
        final Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        final ClientLevel world = level != null && level == mc.level ? mc.level : null;
        final BlockPos origin = pos.immutable();
        final boolean forWorld = world != null;

        Runnable pass = () -> {
            if (shader != program || (forWorld && mc.level != world)) return;
            float angle = switch (front) {
                case EAST -> -(float) Math.PI / 2;
                case SOUTH -> (float) Math.PI;
                case WEST -> (float) Math.PI / 2;
                default -> 0;
            };
            Matrix4f base = new Matrix4f().translation(.5f, .5f, .5f).rotateY(angle).mul(BLENDER_TO_NORTH)
                    .translate(-scene.cx, -scene.cy, -scene.cz);
            // EN: Include the entire launch (-11..+97 Y including the plume) inside the 128-block light probe.
            // PT: A sonda de 128 blocos deve cobrir a viagem inteira, incluindo a chama (Y -11..+97).
            // ZH: 128 格的光探针须覆盖完整升空过程（含尾焰，Y -11 到 +97）。
            BlockPos center = origin.relative(front.getOpposite(), -scene.cy).above(id.equals("cosmodrome") ? 42 : 12);
            try (var ignored = RenderStateGuard.capture()) {
                RenderSystem.enableDepthTest();
                RenderSystem.depthFunc(GL11.GL_LEQUAL);
                RenderSystem.depthMask(true);
                RenderSystem.disableBlend();
                RenderSystem.disableCull();
                RenderSystem.colorMask(true, true, true, true);
                if (lastLevel != mc.level) {
                    closeProbes();
                    lastLevel = mc.level;
                }
                int light = world != null ? probe(world, center) : -1;
                RenderSystem.setShaderTexture(0, scene.base);
                RenderSystem.setShaderTexture(1, scene.mask);
                if (light != -1) RenderSystem.setShaderTexture(2, light);
                else RenderSystem.setShaderTexture(2, scene.base);
                float p = mc.getFrameTime();
                float sky = world == null ? 1 : world.getSkyDarken(p) * ShaderPackBridge.skyExposure(world, p);
                program.safeGetUniform("Lighting").set(world == null ? 0f : 1f, sky, emissionEnabled ? 1f : 0f);
                program.safeGetUniform("ProbeOffset").set((float) (origin.getX() - center.getX()),
                        (float) (origin.getY() - center.getY()), (float) (origin.getZ() - center.getZ()));
                for (Part part : scene.parts) {
                    if (sample < part.visibleFrom || !visiblePart.test(part.name)) continue;
                    VertexBuffer vb = part.buffer(mc.getResourceManager());
                    if (vb == null) continue;
                    Matrix4f model = new Matrix4f(base);
                    part.transform(model, sample);
                    program.safeGetUniform("PartToWorld").set(model);
                    vb.bind();
                    vb.drawWithShader(new Matrix4f(pose).mul(model), projection, program);
                }
                VertexBuffer.unbind();
            }
        };
        if (forWorld && ShaderPackBridge.inUse()) ShaderPackBridge.defer(pass);
        else pass.run();
    }

    private static int probe(ClientLevel level, BlockPos center) {
        if (!PROBES.containsKey(center) && PROBES.size() >= 32) {
            var it = PROBES.values().iterator();
            it.next().close();
            it.remove();
        }
        return PROBES.computeIfAbsent(center, ignored -> new LocalLightProbe()).texture(level, center);
    }
}
