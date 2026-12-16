package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.steampipe.SteamPipeBlockEntity;
import com.typeomega.core.steampipe.SteamPipes;

/** The steam pipe moves steam between two drums at once, pulls it from a drum, and refuses other fluids. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class SteamPipeGameTests {

    private static final String TEMPLATE = "qa_empty_12";
    private static final BlockPos SOURCE = new BlockPos(2, 2, 5);
    private static final BlockPos TARGET = new BlockPos(6, 2, 5);

    private SteamPipeGameTests() {}

    /** Drum, three steam pipes, drum, along +X; returns the first pipe. */
    private static SteamPipeBlockEntity build(GameTestHelper h) {
        h.setBlock(SOURCE, GTMachines.STEEL_DRUM.getBlock());
        h.setBlock(TARGET, GTMachines.STEEL_DRUM.getBlock());
        for (int x = 3; x <= 5; x++) h.setBlock(new BlockPos(x, 2, 5), SteamPipes.STEAM_PIPE.get());
        for (int x = 3; x <= 5; x++) {
            var pipe = (SteamPipeBlockEntity) h.getBlockEntity(new BlockPos(x, 2, 5));
            pipe.setConnection(Direction.WEST, true, false);
            pipe.setConnection(Direction.EAST, true, false);
        }
        return (SteamPipeBlockEntity) h.getBlockEntity(new BlockPos(3, 2, 5));
    }

    private static IFluidHandler tank(GameTestHelper h, BlockPos pos) {
        return h.getBlockEntity(pos).getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.UP).orElse(null);
    }

    private static FluidStack steam(int amount) {
        return new FluidStack(GTMaterials.Steam.getFluid(), amount);
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void steamPipeDeliversSteamAtOnce(GameTestHelper h) {
        var pipe = build(h);
        h.runAfterDelay(2, () -> {
            var in = pipe.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.WEST).orElse(null);
            int moved = in.fill(steam(64_000), IFluidHandler.FluidAction.EXECUTE);
            h.assertTrue(moved == 64_000, "pipe accepted " + moved + " of 64000 steam");
            int got = tank(h, TARGET).getFluidInTank(0).getAmount();
            h.assertTrue(got == 64_000, "target drum got " + got + " steam");
            h.succeed();
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 60)
    public static void steamPipePullsFromDrum(GameTestHelper h) {
        build(h);
        tank(h, SOURCE).fill(steam(8_000), IFluidHandler.FluidAction.EXECUTE);
        h.succeedWhen(() -> {
            int got = tank(h, TARGET).getFluidInTank(0).getAmount();
            h.assertTrue(got == 8_000, "target drum has " + got + " steam");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 40)
    public static void steamPipeRefusesWater(GameTestHelper h) {
        var pipe = build(h);
        h.runAfterDelay(2, () -> {
            var in = pipe.getCapability(ForgeCapabilities.FLUID_HANDLER, Direction.WEST).orElse(null);
            int moved = in.fill(new FluidStack(Fluids.WATER, 1_000), IFluidHandler.FluidAction.EXECUTE);
            h.assertTrue(moved == 0, "pipe accepted " + moved + " water");
            h.assertTrue(tank(h, TARGET).getFluidInTank(0).isEmpty(), "water reached the target drum");
            h.succeed();
        });
    }
}
