package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import com.typeomega.core.mega.common.MegaHidden;
import com.typeomega.core.mega.common.MegaInstallations;
import com.typeomega.core.mega.common.MegaMachine;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Client side of {@link MegaHidden} (D-481): follows each machine's synced capture, hides the moving pieces' block
 * models where they stand and redraws only the chunk sections that hold them.
 */
public final class MegaHiddenClient {

    private static final ModelProperty<Boolean> HIDDEN = new ModelProperty<>();
    private static final ModelData HIDDEN_DATA = ModelData.builder().with(HIDDEN, true).build();
    private static final Map<MegaMachine, Integer> SEEN = new WeakHashMap<>();

    private MegaHiddenClient() {}

    /** Wraps the models of every block a moving piece uses, so a hidden position draws no quads. */
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        var models = event.getModels();
        for (var block : MegaHidden.movingBlocks())
            for (var state : block.getStateDefinition().getPossibleStates()) {
                var id = BlockModelShaper.stateToModelLocation(state);
                var model = models.get(id);
                if (model != null && !(model instanceof Wrapped)) models.put(id, new Wrapped(model));
            }
    }

    /** Called every frame: picks up capture changes from the server and redraws the sections they touch. */
    public static void sync() {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        for (var m : MegaInstallations.all()) {
            if (m.getLevel() != mc.level) continue;
            int phases = m.capturedPhases();
            Integer last = SEEN.get(m);
            if (last != null && last == phases || last == null && phases == 0) continue;
            SEEN.put(m, phases);
            long[] changed = MegaHidden.set(m, phases);
            var sections = new LongOpenHashSet();
            for (long p : changed) sections.add(SectionPos.asLong(BlockPos.of(p)));
            com.typeomega.core.TypeOmegaMod.LOGGER.info("[mega hidden] {} at {}: phases {}, {} positions, {} sections",
                    m.shapeName(), m.getPos(), phases, changed.length, sections.size());
            var it = sections.iterator();
            while (it.hasNext()) {
                long s = it.nextLong();
                mc.levelRenderer.setSectionDirty(SectionPos.x(s), SectionPos.y(s), SectionPos.z(s));
            }
        }
    }

    private static final class Wrapped extends BakedModelWrapper<BakedModel> {

        Wrapped(BakedModel model) {
            super(model);
        }

        @Override
        public ModelData getModelData(BlockAndTintGetter world, BlockPos pos, BlockState state, ModelData data) {
            var level = Minecraft.getInstance().level;
            if (level != null && MegaHidden.hidden(level, pos)) return HIDDEN_DATA;
            return super.getModelData(world, pos, state, data);
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                        ModelData data, @Nullable RenderType renderType) {
            if (Boolean.TRUE.equals(data.get(HIDDEN))) return List.of();
            return super.getQuads(state, side, rand, data, renderType);
        }
    }
}
