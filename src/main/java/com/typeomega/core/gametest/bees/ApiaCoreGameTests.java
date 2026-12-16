package com.typeomega.core.gametest.bees;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiController;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.bees.apia.ApiaCoreColony;
import com.typeomega.core.bees.apia.ApiaCoreColony.BeeKey;
import com.typeomega.core.bees.apia.ApiaCoreColony.Feed;
import com.typeomega.core.bees.apia.ApiaCoreItems;
import com.typeomega.core.bees.apia.ApiaCoreMachine;
import com.typeomega.core.bees.apia.ApiaCoreStructure;
import com.typeomega.core.bees.apia.BeeEcoGroups;
import com.typeomega.core.data.TypeOmegaBeeSpecies.BeeEcoGroup;

/**
 * Apia-Core (Fase B): the dome forms from its preview and not without its moss core; the colony costs O(unique
 * species), is deterministic, and biodiversity/symbiosis only ever add; the Fase B recipes exist.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class ApiaCoreGameTests {

    private ApiaCoreGameTests() {}

    private static IMultiController build(GameTestHelper h, Block remove) {
        var def = ApiaCoreStructure.APIA_CORE;
        var shape = def.getMatchingShapes().get(0).getBlocks();
        IMultiController controller = null;
        boolean removed = remove == null;
        for (int x = 0; x < shape.length; x++)
            for (int y = 0; y < shape[x].length; y++)
                for (int z = 0; z < shape[x][y].length; z++) {
                    var info = shape[x][y][z];
                    BlockPos pos = new BlockPos(x + 1, y + 1, z + 1);
                    var state = info == null ? Blocks.AIR.defaultBlockState() : info.getBlockState();
                    if (!removed && state.is(remove)) {
                        state = Blocks.AIR.defaultBlockState();
                        removed = true;
                    }
                    h.setBlock(pos, state);
                    if (info != null && info.getBlockState().is(def.getBlock()) &&
                            h.getBlockEntity(pos) instanceof IMachineBlockEntity be &&
                            be.getMetaMachine() instanceof IMultiController c)
                        controller = c;
                }
        return controller;
    }

    @GameTest(template = "qa_empty_24", batch = "apia_core", timeoutTicks = 60)
    public static void apiaCoreForms(GameTestHelper h) {
        var c = build(h, null);
        h.assertTrue(c != null && c.checkPattern(), "the Apia-Core dome must form from its preview");
        h.assertTrue(c instanceof ApiaCoreMachine, "the controller must be an ApiaCoreMachine");
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "apia_core", timeoutTicks = 60)
    public static void apiaCoreNeedsItsClosedCore(GameTestHelper h) {
        var c = build(h, Blocks.MOSS_BLOCK);
        h.assertTrue(c != null && !c.checkPattern(), "a dome with a hole in its moss core must not form");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "apia_core", timeoutTicks = 20)
    public static void colonyCostsUniqueSpecies(GameTestHelper h) {
        var colony = new ApiaCoreColony();
        colony.add(new BeeKey("copper", 1), 5000);
        colony.add(new BeeKey("copper", 1), 5000);
        colony.add(new BeeKey("iron", 1), 10000);
        h.assertTrue(colony.bees().size() == 2 && colony.size() == 20000,
                "20000 bees of 2 species must be 2 entries, got " + colony.bees().size());
        var cycle = colony.run(Feed.WATER);
        // EN: 10000 bees × 0.25 combs × 1.10 (2 species) = 2750 combs each, nothing left over.
        // PT: 10000 abelhas × 0,25 favo × 1,10 (2 espécies) = 2750 favos cada, sem sobra.
        // ZH: 10000 只蜜蜂 × 0.25 蜂巢 × 1.10（2 个物种）= 每种 2750 个蜂巢，无剩余。
        h.assertTrue(cycle.ready().size() == 2 && cycle.ready().get("comb:copper") == 2750,
                "expected 2750 copper combs, got " + cycle.ready());
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "apia_core", timeoutTicks = 20)
    public static void colonyIsDeterministic(GameTestHelper h) {
        var colony = new ApiaCoreColony();
        colony.add(new BeeKey("copper", 1), 1);
        int combs = 0;
        for (int i = 0; i < 8; i++) combs += colony.run(Feed.WATER).ready().getOrDefault("comb:copper", 0);
        h.assertTrue(combs == 2, "one bee must make exactly 2 combs in 8 cycles (80 s), got " + combs);
        var copy = new ApiaCoreColony();
        copy.load(colony.save());
        h.assertTrue(copy.save().equals(colony.save()), "the colony and its progress must survive a save");
        var mk3 = new ApiaCoreColony();
        mk3.add(new BeeKey("copper", 3), 4);
        var enzymatic = new Feed(1.5, 0.75, 1, 1, false);
        h.assertTrue(mk3.run(enzymatic).ready().get("comb:copper") == 3,
                "4 Mk III bees on enzymatic nutrient: 4 × 0.25 × 1.75 × 2 = 3.5, so 3 now");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "apia_core", timeoutTicks = 20)
    public static void biodiversityOnlyAdds(GameTestHelper h) {
        var colony = new ApiaCoreColony();
        colony.add(new BeeKey("copper", 1), 64);
        h.assertTrue(colony.biodiversityBonus() == 0, "a monoculture runs at 100 %");
        colony.add(new BeeKey("tin", 1), 1);
        h.assertTrue(Math.abs(colony.biodiversityBonus() - 0.10) < 1e-9, "2 species: +10 %");
        for (String s : new String[] { "iron", "lead", "nickel", "gold", "silver", "zinc", "aluminum" })
            colony.add(new BeeKey(s, 1), 1);
        h.assertTrue(Math.abs(colony.biodiversityBonus() - 0.40) < 1e-9 && !colony.symbiosis(),
                "9 metal species: capped at +40 %, no symbiosis");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "apia_core", timeoutTicks = 20)
    public static void symbiosisNeedsAllFourGroups(GameTestHelper h) {
        h.assertTrue(BeeEcoGroups.of("sticky_resin") == BeeEcoGroup.ORGANIC &&
                BeeEcoGroups.of("copper") == BeeEcoGroup.METAL &&
                BeeEcoGroups.of("diamond") == BeeEcoGroup.MINERAL &&
                BeeEcoGroups.of("oily") == BeeEcoGroup.FLUID_EXO, "eco groups of the reference species");
        var colony = new ApiaCoreColony();
        for (String s : new String[] { "sticky_resin", "copper", "diamond" }) colony.add(new BeeKey(s, 1), 1);
        h.assertTrue(!colony.symbiosis() && colony.nutrientDemand() == 75, "3 groups: no symbiosis");
        colony.add(new BeeKey("oily", 1), 1);
        h.assertTrue(colony.symbiosis() && Math.abs(colony.biodiversityBonus() - 0.35) < 1e-9,
                "4 groups: +20 % diversity +15 % symbiosis, got " + colony.biodiversityBonus());
        h.assertTrue(colony.nutrientDemand() == 85, "symbiosis saves 15 % nutrient: 100 → 85 mB");
        h.succeed();
    }

    private static GTRecipe recipe(GameTestHelper h, String path) {
        var r = h.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(x -> "typeomega".equals(x.getId().getNamespace()) && x.getId().getPath().endsWith("/" + path))
                .findFirst().orElse(null);
        h.assertTrue(r instanceof GTRecipe, "missing recipe " + path);
        return (GTRecipe) r;
    }

    private static long fluidIn(GTRecipe r, net.minecraft.world.level.material.Fluid fluid) {
        long n = 0;
        for (var c : r.getInputContents(FluidRecipeCapability.CAP))
            for (var s : FluidRecipeCapability.CAP.of(c.content).getStacks())
                if (s.getFluid().isSame(fluid)) n += s.getAmount();
        return n;
    }

    @GameTest(template = "qa_empty_5x5", batch = "apia_core", timeoutTicks = 20)
    public static void faseBRecipesExist(GameTestHelper h) {
        for (String path : new String[] { "bees/apia/enzymatic_nutrient", "bees/apia/regenerate_bioactive_bee_frame",
                "bees/apia/colony_data_stick", "bees/apia/apia_core" })
            recipe(h, path);
        h.assertTrue(ApiaCoreItems.BIOACTIVE_BEE_FRAME.asStack().getMaxStackSize() == 64 &&
                !ApiaCoreItems.BIOACTIVE_BEE_FRAME.asStack().isDamageableItem(),
                "frames stack to 64 with no durability bar");
        if (ModList.get().isLoaded("productivebees")) {
            recipe(h, "bees/apia/bioactive_bee_frame");
            var mk3 = recipe(h, "bees/apia/mk3_copper");
            h.assertTrue(fluidIn(mk3, ApiaCoreItems.APIARY_BIOSURFACTANT.getFluid()) == 500,
                    "Mk III takes 500 mB of biosurfactant");
            var base = recipe(h, "bees/comb_ore_copper");
            var assisted = recipe(h, "bees/apia/comb_ore_assisted_copper");
            h.assertTrue(assisted.recipeType == GTRecipeTypes.CHEMICAL_RECIPES ||
                    assisted.recipeType == GTRecipeTypes.LARGE_CHEMICAL_RECIPES,
                    "assisted leaching runs in the Chemical Reactor (Circuit 2), got " + assisted.recipeType);
            recipe(h, "bees/apia/apiary_biosurfactant");
            var acid = com.gregtechceu.gtceu.common.data.GTMaterials.HydrochloricAcid.getFluid();
            h.assertTrue(fluidIn(assisted, acid) <= fluidIn(base, acid) * 0.65 &&
                    fluidIn(assisted, acid) >= fluidIn(base, acid) * 0.60, "assisted leaching: 35-40 % less acid");
            h.assertTrue(assisted.duration == Math.round(base.duration * 0.75), "assisted leaching: 25 % faster");
        }
        if (net.minecraftforge.registries.ForgeRegistries.ITEMS
                .containsKey(TypeOmegaMod.id("royal_jelly")))
            recipe(h, "bees/apia/apiary_biosurfactant");
        h.succeed();
    }

    @GameTest(template = "qa_empty_24", batch = "apia_core", timeoutTicks = 60)
    public static void apiaCoreRunsFormedCycleWithHatches(GameTestHelper h) {
        if (!ModList.get().isLoaded("productivebees")) {
            h.succeed();
            return;
        }
        var c = build(h, null);
        h.assertTrue(c != null && c.checkPattern(), "dome must form");
        c.onStructureFormed();
        var dome = (ApiaCoreMachine) c;
        // Fill energy, water and 4 copper cages into the formed hatches/buses
        var energy = dome.getEnergyContainer();
        energy.changeEnergy(energy.getEnergyCapacity() - energy.getEnergyStored());
        for (var cap : dome.getCapabilitiesFlat(com.gregtechceu.gtceu.api.capability.recipe.IO.IN,
                FluidRecipeCapability.CAP)) {
            if (cap instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank tank) {
                tank.setFluidInTank(0, com.gregtechceu.gtceu.common.data.GTMaterials.Water.getFluid(4000));
                break;
            }
        }
        for (var cap : dome.getCapabilitiesFlat(com.gregtechceu.gtceu.api.capability.recipe.IO.IN,
                com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP)) {
            if (cap instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler bus) {
                bus.setStackInSlot(0, ApiaCoreMachine.cage("copper", 1, 4));
                break;
            }
        }
        dome.runCycle();
        h.assertTrue(dome.colony().size() == 4, "dome must absorb 4 copper bees, got " + dome.colony().size());
        int outCombs = 0;
        for (var cap : dome.getCapabilitiesFlat(com.gregtechceu.gtceu.api.capability.recipe.IO.OUT,
                com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability.CAP)) {
            if (cap instanceof com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler bus) {
                for (int i = 0; i < bus.getSlots(); i++) outCombs += bus.getStackInSlot(i).getCount();
            }
        }
        h.assertTrue(outCombs == 1, "4 copper bees for 1 cycle (0.25 each) must eject 1 comb, got " + outCombs);
        h.succeed();
    }
}
