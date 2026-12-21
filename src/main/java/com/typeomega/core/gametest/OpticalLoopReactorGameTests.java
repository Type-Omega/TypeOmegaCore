package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.machines.GTMultiMachines;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.FluorineAndFuelMaterials;
import com.typeomega.core.machine.boost.KardashevBoostHatchMachine;
import com.typeomega.core.machine.boost.KardashevBoostHatches;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OpticalLoopReactorGameTests {

    private OpticalLoopReactorGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "optical_loop", timeoutTicks = 100)
    public static void formedLcrConservesBothStages(GameTestHelper h) {
        var level = h.getLevel();
        var def = GTMultiMachines.LARGE_CHEMICAL_REACTOR;
        var shape = def.getMatchingShapes().get(0).getBlocks();
        List<BlockPos> casings = new ArrayList<>();
        WorkableElectricMultiblockMachine reactor = null;
        ItemBusPartMachine input = null, output = null;
        FluidHatchPartMachine inputA = null, outputA = null;
        EnergyHatchPartMachine energy = null;
        for (int x = 0; x < shape.length; x++) {
            for (int y = 0; y < shape[x].length; y++) {
                for (int z = 0; z < shape[x][y].length; z++) {
                    var state = shape[x][y][z].getBlockState();
                    if (state.isAir()) continue;
                    var pos = new BlockPos(x + 1, y + 1, z + 1);
                    h.setBlock(pos, state);
                    var machine = MetaMachine.getMachine(level, h.absolutePos(pos));
                    if (machine instanceof WorkableElectricMultiblockMachine ctrl) reactor = ctrl;
                    if (machine instanceof ItemBusPartMachine bus) {
                        if (bus.getInventory().getHandlerIO() == IO.IN) input = bus;
                        else output = bus;
                    }
                    if (machine instanceof FluidHatchPartMachine hatch) {
                        if (hatch.tank.getHandlerIO() == IO.IN) inputA = hatch;
                        else outputA = hatch;
                    }
                    if (machine instanceof EnergyHatchPartMachine) {
                        h.setBlock(pos, GTMachines.ENERGY_INPUT_HATCH[GTValues.EV].getBlock());
                        energy = (EnergyHatchPartMachine) MetaMachine.getMachine(level, h.absolutePos(pos));
                    }
                    if (state.is(GTBlocks.CASING_PTFE_INERT.get())) casings.add(pos);
                }
            }
        }
        var boostPos = casings.get(0);
        h.setBlock(boostPos, KardashevBoostHatches.HATCHES[0].getBlock());
        var boost = (KardashevBoostHatchMachine) MetaMachine.getMachine(level, h.absolutePos(boostPos));
        h.setBlock(casings.get(1), GTMachines.FLUID_IMPORT_HATCH[GTValues.HV].getBlock());
        h.setBlock(casings.get(2), GTMachines.FLUID_EXPORT_HATCH[GTValues.HV].getBlock());
        var inputB = (FluidHatchPartMachine) MetaMachine.getMachine(level, h.absolutePos(casings.get(1)));
        var outputB = (FluidHatchPartMachine) MetaMachine.getMachine(level, h.absolutePos(casings.get(2)));
        h.assertTrue(reactor != null && reactor.checkPatternWithLock(), "LCR with amplifier and real ports must form");
        reactor.onStructureFormed();
        h.assertTrue(reactor.getParts().contains(boost) && boost.getControllers().contains(reactor), "real amplifier attached");
        h.assertTrue(input != null && output != null && energy != null && inputA != null && outputA != null,
                "required preview ports");
        var rm = level.getRecipeManager();
        String prefix = "typeomega:large_chemical_reactor/fluorine/";
        var first = (GTRecipe) rm.byKey(new ResourceLocation(prefix + "sif4_from_silica")).orElseThrow();
        var second = (GTRecipe) rm.byKey(new ResourceLocation(prefix + "optical_silica_loop")).orElseThrow();
        List<Integer> recovery = new ArrayList<>();
        for (int mask = 0; mask < 4; mask++) {
            var a = (mask & 2) == 0 ? first : boost.modifyRecipe(first);
            var b = (mask & 1) == 0 ? second : boost.modifyRecipe(second);
            var item = ((Ingredient) a.inputs.get(ItemRecipeCapability.CAP).get(0).content).getItems()[0].copy();
            item.setCount(2);
            input.getInventory().setStackInSlot(0, item);
            output.getInventory().setStackInSlot(0, ItemStack.EMPTY);
            inputA.tank.setFluidInTank(0, GTMaterials.HydrofluoricAcid.getFluid(8000));
            h.assertTrue(!RecipeHelper.matchTickRecipe(reactor, a).isSuccess(), "empty energy must reject a tick");
            long spent = doBatch(h, reactor, energy, a) + doBatch(h, reactor, energy, a);
            h.assertTrue(inputA.tank.getFluidInTank(0).isEmpty() && input.getInventory().getStackInSlot(0).isEmpty(),
                    "both initial charges consumed");
            var out1 = outputA.tank.getFluidInTank(0).copy();
            var out2 = outputB.tank.getFluidInTank(0).copy();
            inputA.tank.setFluidInTank(0, out1);
            inputB.tank.setFluidInTank(0, out2);
            int carrier = out1.getFluid() == FluorineAndFuelMaterials.SILICON_TETRAFLUORIDE.getFluid() ?
                    out1.getAmount() : out2.getAmount();
            var oneLoad = (FluidIngredient) b.inputs.get(FluidRecipeCapability.CAP).get(0).content;
            int batches = carrier / oneLoad.getAmount();
            h.assertTrue(batches >= 2 && batches <= 3, "two initial charges give two or three complete loads");
            for (var hatch : List.of(outputA, outputB)) {
                hatch.tank.setFluidInTank(0, GTMaterials.Water.getFluid(hatch.tank.getTankCapacity(0)));
            }
            h.assertFalse(RecipeHelper.matchRecipe(reactor, b).isSuccess(), "full outlets must reject the operation");
            for (var hatch : List.of(outputA, outputB))
                hatch.tank.setFluidInTank(0, net.minecraftforge.fluids.FluidStack.EMPTY);
            for (int i = 0; i < batches; i++) spent += doBatch(h, reactor, energy, b);
            int returned = outputA.tank.getFluidInTank(0).getAmount() + outputB.tank.getFluidInTank(0).getAmount();
            recovery.add(returned);
            h.assertTrue(inputA.tank.getFluidInTank(0).isEmpty() && inputB.tank.getFluidInTank(0).isEmpty(),
                    "no carrier or water left over");
            h.assertTrue(output.getInventory().getStackInSlot(0).getCount() == batches * ((mask & 1) == 0 ? 2 : 3),
                    "boost on the product stage still raises useful output");
            long eutA = (mask & 2) == 0 ? 480 : 828;
            long eutB = (mask & 1) == 0 ? 480 : 828;
            long expected = 2L * a.duration * eutA + (long) batches * b.duration * eutB;
            h.assertTrue(spent == expected,
                    "real hatch energy delta must match both charges and all returns");
            for (var hatch : List.of(outputA, outputB))
                hatch.tank.setFluidInTank(0, net.minecraftforge.fluids.FluidStack.EMPTY);
            energy.energyContainer.setEnergyStored(0);
        }
        h.assertTrue(recovery.equals(List.of(7600, 7600, 7600, 7600)), "formed LCR recovered " + recovery);
        h.succeed();
    }

    private static long doBatch(GameTestHelper h, WorkableElectricMultiblockMachine reactor, EnergyHatchPartMachine energy,
                                GTRecipe recipe) {
        long consumed = 0;
        h.assertTrue(RecipeHelper.matchRecipe(reactor, recipe).isSuccess(), "inputs/outputs must match " + recipe.id);
        h.assertTrue(RecipeHelper.handleRecipeIO(reactor, recipe, IO.IN, Map.of()).isSuccess(), "consume real input");
        for (int tick = 0; tick < recipe.duration; tick++) {
            energy.energyContainer.setEnergyStored(energy.energyContainer.getEnergyCapacity());
            long before = energy.energyContainer.getEnergyStored();
            h.assertTrue(RecipeHelper.handleTickRecipeIO(reactor, recipe, IO.IN, Map.of()).isSuccess(),
                    "energy drain failed at tick " + tick);
            consumed += before - energy.energyContainer.getEnergyStored();
        }
        h.assertTrue(RecipeHelper.handleRecipeIO(reactor, recipe, IO.OUT, Map.of()).isSuccess(), "deliver real output");
        return consumed;
    }
}
