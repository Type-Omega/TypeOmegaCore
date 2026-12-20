package com.typeomega.core.processing.client;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRender;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderManager;
import com.gregtechceu.gtceu.client.renderer.machine.DynamicRenderType;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.client.MegaRenderConfig;
import com.typeomega.lib.client.render.ShaderPackBridge;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * R01 hardware and operating surfaces. The grade remains real even with all overlays disabled.
 * Meshes use the world entity render path so depth, shadow-pack composition and fog stay in the scene.
 */
@Mod.EventBusSubscriber(modid = TypeOmegaMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PlusWorkshopRenderer extends DynamicRender<WorkableElectricMultiblockMachine, PlusWorkshopRenderer> {

    public static final DynamicRenderType<WorkableElectricMultiblockMachine, PlusWorkshopRenderer> TYPE = DynamicRenderManager
            .register(TypeOmegaMod.id("plus_workshop/render"), new DynamicRenderType<>(
                    Codec.unit(PlusWorkshopRenderer::new)));

    private static final Map<WorkableElectricMultiblockMachine, State> STATES = new WeakHashMap<>();
    private static final float TAU = (float) (2 * Math.PI);
    private static final float DRUM_LENGTH = (float) Math.hypot(11, 3.03);
    private static final int[] HAMMER_FRAMES = { 1, 12, 28, 43, 50, 67, 82, 97 };
    private static final float[] HAMMER_DROP = { 0, 0, .10f, .48f, .48f, .12f, 0, 0 };

    @SubscribeEvent
    public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) manager -> {
            WorkshopMeshes.CACHE.clear();
            STATES.clear();
        });
    }

    @Override
    public DynamicRenderType<WorkableElectricMultiblockMachine, PlusWorkshopRenderer> getType() {
        return TYPE;
    }

    @Override
    public int getViewDistance() {
        return 64;
    }

    @Override
    public AABB getRenderBoundingBox(WorkableElectricMultiblockMachine machine) {
        return switch (machine.getDefinition().getId().getPath()) {
            case "processing_plus" -> bounds(machine, 15, 11, 11, 12, 1, 0);
            case "assembling_plus" -> bounds(machine, 15, 8, 9, 11, 2, 0);
            case "separating_plus" -> bounds(machine, 17, 11, 9, 2, 2, 0);
            case "mixing_plus" -> bounds(machine, 16, 10, 9, 1, 1, 1);
            default -> new AABB(machine.getPos());
        };
    }

    private static AABB bounds(WorkableElectricMultiblockMachine machine, int w, int h, int d, int cx, int cy, int cz) {
        Direction f = machine.getFrontFacing();
        double x0 = cx + .5 - w, x1 = cx + .5, z0 = -cz - .5, z1 = d - cz - .5;
        double a = -f.getStepZ(), b = -f.getStepX(), c = f.getStepX();
        return new AABB(.5 + a * x0 + b * z0, -cy, .5 + c * x0 + a * z0, .5 + a * x1 + b * z1, h - cy,
                .5 + c * x1 + a * z1)
                .move(machine.getPos());
    }

    @Override
    public void render(WorkableElectricMultiblockMachine machine, float partial, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
        // The quality setting disables process illustrations, not the authored solid hardware.
        var world = machine.getLevel();
        if (world == null || !machine.isFormed() || !MegaRenderConfig.modelOverlayEnabled()) {
            STATES.remove(machine);
            return;
        }
        if (ShaderPackBridge.shadowPass()) return;
        String id = machine.getDefinition().getId().getPath();
        var asset = WorkshopMeshes.get(id);
        if (asset.parts.isEmpty()) return;
        State state = STATES.computeIfAbsent(machine, k -> new State());
        boolean running = machine.getRecipeLogic().isWorking();
        boolean fx = running && MegaRenderConfig.conduitQuality() != MegaRenderConfig.ConduitQuality.OFF;
        var recipe = machine.getRecipeLogic().getLastRecipe();
        state.update(world.getGameTime() + (double) partial, running, recipe);
        float phase = (float) ((state.clock % 100) / 100);
        float shortPhase = (float) ((state.clock % 80) / 80);
        Direction front = machine.getFrontFacing();
        float angle = switch (front) {
            case EAST -> -90;
            case SOUTH -> 180;
            case WEST -> 90;
            default -> 0;
        };
        state.light.update(world, machine.getPos(), front, packedLight);
        var out = buffers.getBuffer(asset.layer);
        poseStack.pushPose();
        try {
            poseStack.translate(.5, .5, .5);
            poseStack.mulPose(Axis.YP.rotationDegrees(angle));
            for (var entry : asset.parts.entrySet()) {
                String part = entry.getKey();
                if ((part.equals("gauge") && !fx) || (part.equals("bath") && !(fx && state.wet)) ||
                        (part.equals("grain") && !(fx && state.mineral)))
                    continue;
                Matrix4f movement = new Matrix4f();
                float dx = 0, dy = 0, dz = 0;
                var track = asset.translations.get(part);
                if (track != null) {
                    float f = phase * 120;
                    int a = (int) f, b = Math.min(120, a + 1);
                    float t = f - a;
                    dx = state.weight * lerp(track[3 * a], track[3 * b], t);
                    dy = state.weight * lerp(track[3 * a + 1], track[3 * b + 1], t);
                    dz = state.weight * lerp(track[3 * a + 2], track[3 * b + 2], t);
                } else if (part.equals("hammer")) dy = -state.weight * hammer(shortPhase * 96 + 1);
                poseStack.pushPose();
                try {
                    if (dx != 0 || dy != 0 || dz != 0) {
                        poseStack.translate(dx, dy, dz);
                        movement.translate(dx, dy, dz);
                    } else if (part.equals("drum")) {
                        // From the approved A=(3,4.5,7.55), B=(14,4.5,4.52), authored Blender coordinates.
                        rotate(poseStack, movement, -.5f, 5.05f, 4f, new Quaternionf().rotationAxis(
                                TAU * phase, -11f / DRUM_LENGTH, -3.03f / DRUM_LENGTH, 0));
                    } else if (part.equals("impeller")) {
                        rotate(poseStack, movement, -3f, 0, 2f, Axis.YP.rotation(TAU * shortPhase));
                    }
                    entry.getValue().draw(poseStack.last(), movement, out, state.light, packedOverlay,
                            part.equals("gauge"));
                } finally {
                    poseStack.popPose();
                }
            }
        } finally {
            poseStack.popPose();
        }
    }

    private static void rotate(PoseStack pose, Matrix4f matrix, float x, float y, float z, Quaternionf q) {
        pose.translate(x, y, z);
        pose.mulPose(q);
        pose.translate(-x, -y, -z);
        matrix.translate(x, y, z).rotate(q).translate(-x, -y, -z);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float hammer(float f) {
        for (int i = 1; i < HAMMER_FRAMES.length; i++) {
            if (f <= HAMMER_FRAMES[i]) {
                float t = (f - HAMMER_FRAMES[i - 1]) / (HAMMER_FRAMES[i] - HAMMER_FRAMES[i - 1]);
                return lerp(HAMMER_DROP[i - 1], HAMMER_DROP[i], t * t * (3 - 2 * t));
            }
        }
        return 0;
    }

    private static final class State {

        final WorkshopLight light = new WorkshopLight();
        GTRecipe last;
        double prev = Double.NaN, clock;
        float weight;
        boolean wet, mineral;

        void update(double now, boolean running, GTRecipe recipe) {
            double dt = Double.isNaN(prev) ? 0 : Math.max(0, now - prev);
            if (running) clock = (clock + dt) % 400;
            prev = now;
            weight = running ? Math.min(1, weight + (float) dt / 6) : Math.max(0, weight - (float) dt / 6);
            if (last == recipe) return;
            last = recipe;
            wet = recipe != null && (!recipe.getInputContents(FluidRecipeCapability.CAP).isEmpty() ||
                    !recipe.getOutputContents(FluidRecipeCapability.CAP).isEmpty() ||
                    !recipe.tickInputs.getOrDefault(FluidRecipeCapability.CAP, java.util.List.of()).isEmpty() ||
                    !recipe.tickOutputs.getOrDefault(FluidRecipeCapability.CAP, java.util.List.of()).isEmpty());
            mineral = false;
            if (recipe == null || recipe.recipeType != GTRecipeTypes.SIFTER_RECIPES || wet) return;
            for (var content : recipe.getInputContents(ItemRecipeCapability.CAP)) {
                for (var stack : ItemRecipeCapability.CAP.of(content.content).getItems()) {
                    var prefix = ChemicalHelper.getPrefix(stack.getItem());
                    if (stack.is(Items.GRAVEL) || prefix == TagPrefix.crushedPurified || prefix == TagPrefix.crushed) {
                        mineral = true;
                        return;
                    }
                }
            }
        }
    }
}
