package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ReactionFurnace;
import com.typeomega.core.route.FamilyHulls;

/** Reaction Furnace, lead chamber and arc nitric oxide (D-547). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class ReactionFurnaceGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private ReactionFurnaceGameTests() {}

    @GameTest(template = TEMPLATE, batch = "reaction_furnace", timeoutTicks = 20)
    public static void lvReactionFurnaceRoastsPyrite(GameTestHelper h) {
        h.setBlock(POS, ReactionFurnace.MACHINES[GTValues.LV].getBlock());
        var furnace = (SimpleTieredMachine) ((MetaMachineBlockEntity) h.getBlockEntity(POS)).getMetaMachine();
        furnace.energyContainer.setEnergyStored(furnace.energyContainer.getEnergyCapacity());
        furnace.importItems.setStackInSlot(0, ChemicalHelper.get(TagPrefix.dust, GTMaterials.Pyrite));
        furnace.importFluids.setFluidInTank(0, GTMaterials.Oxygen.getFluid(3000));
        furnace.recipeLogic.findAndHandleRecipe();
        h.assertTrue(furnace.recipeLogic.getLastRecipe() != null, "pyrite and oxygen start a recipe at LV");
        furnace.recipeLogic.onRecipeFinish();
        var so2 = furnace.exportFluids.getFluidInTank(0);
        h.assertTrue(so2.isFluidEqual(GTMaterials.SulfurDioxide.getFluid(1)) && so2.getAmount() == 2000,
                "one pyrite gives 2000 mB of SO2, got " + so2.getAmount());
        h.assertTrue(furnace.exportItems.getStackInSlot(0).is(ChemicalHelper.get(TagPrefix.dust,
                GTMaterials.Hematite).getItem()), "and hematite");
        h.succeed();
    }

    /** Negative: no furnace below LV, the air route is slower, and the lead chamber loses NO. */
    @GameTest(template = TEMPLATE, batch = "reaction_furnace", timeoutTicks = 20)
    public static void reactionFurnaceRoutesCostWhatTheyShould(GameTestHelper h) {
        h.assertTrue(ReactionFurnace.MACHINES[GTValues.ULV] == null, "no ULV Reaction Furnace");
        h.assertTrue(FamilyHulls.machines(FamilyHulls.Family.THERMAL)
                .contains(ReactionFurnace.MACHINES[GTValues.LV]), "LV comes from the Thermal hull");
        var air = recipe(h, "reaction_furnace/pyrite_in_air");
        var oxygen = recipe(h, "reaction_furnace/pyrite_in_oxygen");
        h.assertTrue(air.duration == 3 * oxygen.duration, "air takes 3x the time of oxygen");
        var chamber = recipe(h, "chemical_reactor/lead_chamber_sulfuric_acid");
        long no = chamber.outputs.values().stream().flatMap(java.util.List::stream)
                .mapToLong(c -> c.content instanceof com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient f ?
                        f.getAmount() : 0)
                .filter(a -> a == 950).count();
        h.assertTrue(no == 1, "the lead chamber returns 950 mB of NO for 1000 of NO2");
        recipe(h, "arc_furnace/birkeland_eyde_nitric_oxide");
        h.succeed();
    }

    private static GTRecipe recipe(GameTestHelper h, String path) {
        var r = h.getLevel().getServer().getRecipeManager().byKey(TypeOmegaMod.id(path));
        h.assertTrue(r.isPresent(), path + " exists");
        return (GTRecipe) r.get();
    }
}
