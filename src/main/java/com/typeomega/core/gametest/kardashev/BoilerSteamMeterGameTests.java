package com.typeomega.core.gametest.kardashev;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.steam.LargeBoilerMachine;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.raishxn.gtna.api.capability.SteamWirelessNetworkManager;
import com.raishxn.gtna.common.data.GTNAMachines;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.kardashev.KardashevData;
import com.typeomega.core.kardashev.KardashevLedger;

import java.util.UUID;

@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BoilerSteamMeterGameTests {

    private BoilerSteamMeterGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "boiler_meter", timeoutTicks = 100)
    public static void conventionalPulse(GameTestHelper h) {
        pulse(h, 0, false, false);
    }

    @GameTest(template = "qa_empty_5x5", batch = "boiler_meter", timeoutTicks = 100)
    public static void queuedWirelessPulse(GameTestHelper h) {
        pulse(h, 100, false, false);
    }

    @GameTest(template = "qa_empty_5x5", batch = "boiler_meter", timeoutTicks = 100)
    public static void mixedPulse(GameTestHelper h) {
        pulse(h, 50, false, false);
    }

    @GameTest(template = "qa_empty_5x5", batch = "boiler_meter", timeoutTicks = 100)
    public static void mixedTeams(GameTestHelper h) {
        pulse(h, 50, true, false);
    }

    @GameTest(template = "qa_empty_5x5", batch = "boiler_meter", timeoutTicks = 100)
    public static void fullOutputsKeepExistingGrossPolicy(GameTestHelper h) {
        pulse(h, 0, false, true);
    }

    private static void pulse(GameTestHelper h, int wirelessPercent, boolean separate, boolean full) {
        if (!ModList.get().isLoaded("gtna")) {
            h.succeed();
            return;
        }
        var level = h.getLevel();
        var shape = GTMultiMachines.LARGE_BOILER_BRONZE.getMatchingShapes().get(0).getBlocks();
        BlockPos controllerPos = null, conventionalPos = null, wirelessPos = null, waterPos = null;
        for (int x = 0; x < shape.length; x++) {
            for (int y = 0; y < shape[x].length; y++) {
                for (int z = 0; z < shape[x][y].length; z++) {
                    var block = shape[x][y][z];
                    if (block == null || block.getBlockState().isAir()) continue;
                    var pos = new BlockPos(x + 1, y + 1, z + 1);
                    h.setBlock(pos, block.getBlockState());
                    var machine = MetaMachine.getMachine(level, h.absolutePos(pos));
                    if (machine instanceof LargeBoilerMachine) controllerPos = pos;
                    if (machine instanceof FluidHatchPartMachine hatch) {
                        if (hatch.tank.getHandlerIO() == IO.IN) waterPos = pos;
                        if (hatch.tank.getHandlerIO() == IO.OUT) conventionalPos = pos;
                    }
                    if (wirelessPos == null && block.getBlockState().is(GTBlocks.CASING_BRONZE_BRICKS.get()))
                        wirelessPos = pos;
                }
            }
        }
        h.assertTrue(controllerPos != null && waterPos != null && wirelessPos != null && conventionalPos != null,
                "bronze boiler preview must supply controller, water, normal output and spare casing");
        h.setBlock(wirelessPos, GTNAMachines.WIRELESS_STEAM_OUTPUT_HATCH.getBlock());
        var boiler = (LargeBoilerMachine) MetaMachine.getMachine(level, h.absolutePos(controllerPos));
        var water = (FluidHatchPartMachine) MetaMachine.getMachine(level, h.absolutePos(waterPos));
        var normal = (FluidHatchPartMachine) MetaMachine.getMachine(level, h.absolutePos(conventionalPos));
        var wireless = (FluidHatchPartMachine) MetaMachine.getMachine(level, h.absolutePos(wirelessPos));
        var owner = UUID.randomUUID();
        var remote = separate ? UUID.randomUUID() : owner;
        boiler.setOwnerUUID(owner);
        normal.setOwnerUUID(owner);
        wireless.setOwnerUUID(remote);
        h.assertTrue(owner.equals(boiler.getOwnerUUID()) && remote.equals(wireless.getOwnerUUID()), "rig owners");
        h.assertTrue(boiler.checkPatternWithLock(), "mixed output boiler must form");
        boiler.onStructureFormed();
        int perWater = ConfigHolder.INSTANCE.machines.largeBoilers.steamPerWater;
        int temp = 400;
        int waterMb = temp * LargeBoilerMachine.TICKS_PER_STEAM_GENERATION / perWater;
        int total = waterMb * perWater;
        int queue = total * wirelessPercent / 100;
        int common = full ? 0 : total - queue;
        normal.tank.getStorages()[0].setCapacity(common);
        wireless.tank.getStorages()[0].setCapacity(queue);
        water.tank.setFluidInTank(0, new FluidStack(Fluids.WATER, waterMb));
        int delay = Math.toIntExact(Math.floorMod(-boiler.getOffsetTimer(), 5)) + 5;
        h.runAfterDelay(delay, () -> {
            h.assertTrue(boiler.getOffsetTimer() % 5 == 0, "rig must address an actual generation tick");
            try {
                // EN: Warm exactly one pulse without spending thousands of test ticks heating the fixture.
                // PT: Aquece um único pulso sem gastar milhares de ticks aquecendo a instalação de teste.
                // ZH: 只预热一个脉冲，以免测试装置花费数千刻升温。
                var temperature = LargeBoilerMachine.class.getDeclaredField("currentTemperature");
                var update = LargeBoilerMachine.class.getDeclaredMethod("updateCurrentTemperature");
                temperature.setAccessible(true);
                update.setAccessible(true);
                temperature.setInt(boiler, temp + 1);
                update.invoke(boiler);
                temperature.setInt(boiler, 0);
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("cannot produce one calibrated pulse", e);
            }
            h.assertTrue(water.tank.getFluidInTank(0).isEmpty(), "water consumed by boiler");
            h.assertTrue(normal.tank.getFluidInTank(0).getAmount() == common &&
                    wireless.tank.getFluidInTank(0).getAmount() == queue, "physical split before dispatch");
            if (wirelessPercent == 100) {
                wireless.setOwnerUUID(null);
                h.runAfterDelay(2, () -> {
                    h.assertTrue(wireless.tank.getFluidInTank(0).getAmount() == queue &&
                            SteamWirelessNetworkManager.getUserSteam(level, remote) == 0,
                            "disconnected queue retained, no network deposit");
                    h.assertTrue(Math.abs(generated(h, owner)) < 0.001, "do not credit the queue before dispatch");
                    wireless.setOwnerUUID(remote);
                });
            }
            h.runAfterDelay(25, () -> {
                long balance = SteamWirelessNetworkManager.getUserSteam(level, remote);
                h.assertTrue(wireless.tank.getFluidInTank(0).isEmpty() && balance == queue, "queue drained into network");
                double localEu = generated(h, owner);
                double remoteEu = separate ? generated(h, remote) : 0;
                h.assertTrue(Math.abs(localEu + remoteEu - total / 2.0) < 0.001,
                        "one " + total + " mB pulse at " + wirelessPercent + "% wireless: expected " + total / 2.0 +
                                " EU, observed " + localEu + " + " + remoteEu);
                if (separate) h.assertTrue(Math.abs(remoteEu - queue / 2.0) < 0.001, "queue owner's credit");
                if (queue > 0) {
                    h.assertTrue(SteamWirelessNetworkManager.consumeSteamFromGlobalMap(level, remote, queue),
                            "withdraw queued steam");
                    h.assertTrue(SteamWirelessNetworkManager.getUserSteam(level, remote) == 0 &&
                            Math.abs(KardashevLedger.pending(remote, false) - queue / 2.0) < 0.001,
                            "withdrawal empties balance and records spent EU");
                    h.assertTrue(Math.abs(generated(h, owner) - localEu) < 0.001 &&
                            (!separate || Math.abs(generated(h, remote) - remoteEu) < 0.001),
                            "withdrawal does not reduce total generated");
                }
                h.succeed();
            });
        });
    }

    private static double generated(GameTestHelper h, UUID owner) {
        var server = h.getLevel().getServer();
        var data = KardashevData.get(server);
        // EN: Include the open bucket without advancing the world.
        // PT: Inclui o balde aberto sem avançar o mundo.
        // ZH: 计入当前桶但不推进世界时间。
        long time = server.overworld().getGameTime() + KardashevData.BUCKET_TICKS;
        return data.averageEuPerTick(KardashevLedger.teamOf(owner), time) * KardashevData.WINDOW_TICKS +
                KardashevLedger.pending(owner);
    }
}
