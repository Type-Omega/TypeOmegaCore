package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockState;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.common.data.GTMachines;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.raishxn.gtna.mixin.gtceu.BlockPatternAccessor;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.common.CreativeEnvironmentHatch;
import com.typeomega.core.mega.common.MegaShape;
import com.typeomega.core.mega.nidavellir.NidavellirMachine;
import com.typeomega.core.mega.nidavellir.NidavellirPhysics;
import com.typeomega.core.mega.nidavellir.NidavellirRegia;

@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class NidavellirRegiaGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    private static final int[] PORT_X = { 2, 4, 6, 8, 40, 42, 44, 46, 48 };

    private NidavellirRegiaGameTests() {}

    static void embeddedFace(GameTestHelper h, MegaShape s) {
        h.assertTrue(!s.hasMount() && s.ck == 104 && s.cj == 2 && s.ci == 218 && s.letter(s.ck, s.cj, s.ci) == '~',
                "R03 controller embedded in the original front wall");
        var hatch = s.part(MegaShape.Part.HATCH);
        h.assertTrue(hatch != null && !hatch.moving() && hatch.phase() == 1 &&
                "typeomega:forge_cobalt_plate".equals(hatch.block()), "K is the static F1 cobalt casing");
        for (int slot = -1; slot < PORT_X.length; slot++) {
            int x = s.ck + (slot < 0 ? 0 : PORT_X[slot]);
            h.assertTrue(s.letter(x, s.cj, s.ci) == (slot < 0 ? '~' : 'K'), "wrong face at column " + x);
            for (int dy : new int[] { -1, 1 }) {
                var neighbour = s.part(s.letter(x, s.cj + dy, s.ci));
                h.assertTrue(neighbour != null && neighbour.phase() == 1 && !neighbour.moving() &&
                        neighbour.letter() != 'K', "not embedded in static F1 at column " + x);
            }
            for (int depth = 1; depth <= 4; depth++)
                for (int dy = 0; dy < 2; dy++)
                    h.assertTrue(s.letter(x, s.cj + dy, s.ci + depth) == ' ',
                            "blocked cable/runway in front of column " + x);
        }
    }

    @GameTest(template = TEMPLATE, batch = "nidavellir_regia_data", timeoutTicks = 100)
    public static void regiaGridAndPortAccess(GameTestHelper h) {
        var s = MegaShape.get(TypeOmegaMegastructures.NIDAVELLIR);
        if (NidavellirRegia.present()) {
            h.assertTrue(s.nx == 257 && s.ny == 218 && s.nz == 247, "R03 bounding box");
            h.assertTrue(NidavellirRegia.LAST_PHASE == 4 &&
                    NidavellirPhysics.maxCompression(NidavellirRegia.LAST_PHASE) == 3, "R03 peaks at F4 / C3");
            embeddedFace(h, s);
            int low = h.getLevel().getMinBuildHeight() + s.cj;
            int high = h.getLevel().getMaxBuildHeight() - (s.ny - s.cj);
            h.assertTrue(low <= high, "R03 must fit an allowed vertical interval");
            for (var facing : Direction.Plane.HORIZONTAL) {
                var bottom = s.world(new BlockPos(0, low, 0), facing, 0, 0, 0);
                var top = s.world(new BlockPos(0, high, 0), facing, s.nx - 1, s.ny - 1, s.nz - 1);
                h.assertTrue(!h.getLevel().isOutsideBuildHeight(bottom) &&
                        h.getLevel().isOutsideBuildHeight(bottom.below()) && !h.getLevel().isOutsideBuildHeight(top) &&
                        h.getLevel().isOutsideBuildHeight(top.above()),
                        "inclusive controller build heights in facing " + facing);
            }
            var counts = new int[256];
            for (int i = 0; i < s.nz; i++)
                for (int j = 0; j < s.ny; j++)
                    for (int k = 0; k < s.nx; k++) counts[s.letter(k, j, i)]++;
            h.assertTrue(counts['~'] == 1 && counts['K'] == 9, "exactly one controller and nine ports");
            var phases = new int[MegaShape.PHASES + 1];
            phases[1] = counts['~'];
            for (int ch = 0; ch < counts.length; ch++) {
                if (counts[ch] == 0 || ch == '~' || ch == ' ') continue;
                var part = s.part((char) ch);
                h.assertTrue(part != null && !part.moving() && part.phase() >= 1 && part.phase() <= 4,
                        "unregistered, moving or out-of-phase physical cell: " + (char) ch);
                phases[part.phase()] += counts[ch];
            }
            h.assertTrue(phases[1] == 526286 && phases[2] == 340 && phases[3] == 340 && phases[4] == 340,
                    "R03 physical counts, including controller and hatch casings");
        } else TypeOmegaMod.LOGGER.warn("No local R03 payload: R03 grid test skipped");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "nidavellir_regia_probe", timeoutTicks = 200)
    public static void regiaCompiledPredicatesAndRotations(GameTestHelper h) {
        if (TypeOmegaMegastructures.NIDAVELLIR_DEF != null && NidavellirRegia.present()) Probe.run(h);
        else TypeOmegaMod.LOGGER.warn("No registered R03: R03 predicate test skipped");
        h.succeed();
    }

    private static final class Probe {

        static void run(GameTestHelper h) {
            var def = TypeOmegaMegastructures.NIDAVELLIR_DEF;
            var s = MegaShape.get(TypeOmegaMegastructures.NIDAVELLIR);
            var actual = def.getPatternFactory().get();
            var access = (BlockPatternAccessor) actual;
            var all = access.gtna$getBlockMatches();
            var center = access.gtna$getCenterOffset();
            h.assertTrue(center[0] == s.ck && center[1] == s.cj && center[4] == s.ci, "compiled controller origin");
            for (var facing : Direction.Plane.HORIZONTAL) {
                for (int dx : PORT_X) {
                    var expected = s.world(BlockPos.ZERO, facing, s.ck + dx, s.cj, s.ci);
                    h.assertTrue(
                            expected.equals(access.gtna$actualRelativeOffset(dx, 0, 0, facing, Direction.UP, false)) &&
                                    s.world(BlockPos.ZERO, facing, s.ck + dx, s.cj + 1, s.ci + 4)
                                            .equals(expected.above().relative(facing, 4)),
                            "port and its access rotate with " + facing);
                }
            }

            // EN: A bounded in-world witness reuses the actual compiled predicates and their shared global limits.
            // PT: A amostra no mundo usa os predicados compilados e os mesmos limites globais.
            // ZH: 小型世界测试复用已编译的真实谓词及其全局上限。
            var row = all[s.ci][s.cj];
            var cells = new TraceabilityPredicate[1][3][4];
            cells[0][0][0] = row[s.ck];
            cells[0][0][1] = all[s.ci][s.cj - 1][s.ck];
            for (int p = 0; p < PORT_X.length; p++) cells[0][(2 + p) / 4][(2 + p) % 4] = row[s.ck + PORT_X[p]];
            var late = MegaTestRig.firstCell(s, s.part('G'));
            cells[0][2][3] = all[late[2]][late[1]][late[0]];
            var witness = new BlockPattern(cells, actual.structureDir, new int[][] { { 1, 1 } },
                    new int[] { 0, 0, 0, 0, 0 });
            var origin = h.absolutePos(new BlockPos(1, 1, 2));
            var positions = new BlockPos[12];
            for (int idx = 0; idx < positions.length; idx++) {
                positions[idx] = origin.offset(idx % 4, idx / 4, 0);
                h.assertTrue(h.getLevel().getBlockState(positions[idx]).isAir(), "empty probe cell " + idx);
            }
            var state = new MultiblockState(h.getLevel(), origin);
            var casing = com.typeomega.core.mega.common.MegaPattern.block(s.controllerBlock());
            var env = CreativeEnvironmentHatch.DEFINITION.getBlock();
            Block[] blocks = { def.getBlock(), casing, GTMachines.FLUID_IMPORT_HATCH[GTValues.LuV].getBlock(),
                    GTMachines.ITEM_IMPORT_BUS[GTValues.LuV].getBlock(),
                    GTMachines.FLUID_IMPORT_HATCH[GTValues.LuV].getBlock(),
                    GTMachines.ITEM_IMPORT_BUS[GTValues.LuV].getBlock(),
                    GTMachines.ITEM_EXPORT_BUS[GTValues.LuV].getBlock(),
                    GTMachines.FLUID_EXPORT_HATCH[GTValues.LuV].getBlock(),
                    GTMachines.ITEM_EXPORT_BUS[GTValues.LuV].getBlock(),
                    GTMachines.FLUID_EXPORT_HATCH[GTValues.LuV].getBlock(), env, Blocks.AIR };
            try {
                for (int p = 0; p < blocks.length; p++) set(h, positions[p], blocks[p]);
                var machine = (NidavellirMachine) ((IMachineBlockEntity) h.getLevel().getBlockEntity(origin))
                        .getMetaMachine();
                machine.setCompression(4);
                h.assertTrue(machine.compression() == 3 && machine.maximumCompression() == 3, "R03 clamps C4 to C3");
                machine.setCompression(-1);
                h.assertTrue(machine.compression() == 0, "R03 clamps negative compression to C0");
                h.assertTrue(matches(witness, state, origin), "all nine ports work together, later phase may be air");
                set(h, positions[10], blocks[3]);
                h.assertTrue(!matches(witness, state, origin), "three item imports rejected");
                set(h, positions[10], env);
                set(h, positions[3], env);
                h.assertTrue(!matches(witness, state, origin), "two environment hatches rejected");
                for (int p = 2; p <= 10; p++) set(h, positions[p], casing);
                h.assertTrue(matches(witness, state, origin), "all caps accepted, environment hatch optional");
                set(h, positions[7], Blocks.AIR);
                h.assertTrue(!matches(witness, state, origin), "an open K port is not a casing");
                set(h, positions[7], casing);
                set(h, positions[1], Blocks.AIR);
                h.assertTrue(!matches(witness, state, origin), "a missing static F1 block is rejected");
            } finally {
                for (BlockPos pos : positions) set(h, pos, Blocks.AIR);
            }
        }

        private static boolean matches(BlockPattern witness, MultiblockState state, BlockPos origin) {
            return witness.checkPatternAt(state, origin, Direction.SOUTH, Direction.UP, false, false);
        }

        private static void set(GameTestHelper h, BlockPos pos, Block block) {
            h.getLevel().setBlock(pos, block.defaultBlockState(), 2 | 16);
        }
    }
}
