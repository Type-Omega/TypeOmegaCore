package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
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
import com.typeomega.core.chem.ChemMaterials;
import com.typeomega.core.chem.ReactionFurnace;

/** Spent catalysts, their regeneration and the slow uncatalysed routes (D-547). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class CatalystCycleGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    private CatalystCycleGameTests() {}

    @GameTest(template = TEMPLATE, batch = "catalyst_cycle", timeoutTicks = 20)
    public static void lvReactionFurnaceRegeneratesCobaltCatalyst(GameTestHelper h) {
        h.setBlock(POS, ReactionFurnace.MACHINES[GTValues.LV].getBlock());
        var furnace = (SimpleTieredMachine) ((MetaMachineBlockEntity) h.getBlockEntity(POS)).getMetaMachine();
        furnace.energyContainer.setEnergyStored(furnace.energyContainer.getEnergyCapacity());
        furnace.importItems.setStackInSlot(0,
                ChemicalHelper.get(TagPrefix.dust, ChemMaterials.SPENT_COBALT_CATALYST));
        furnace.importFluids.setFluidInTank(0, GTMaterials.Oxygen.getFluid(1000));
        furnace.recipeLogic.findAndHandleRecipe();
        h.assertTrue(furnace.recipeLogic.getLastRecipe() != null, "spent cobalt catalyst regenerates at LV");
        h.succeed();
    }

    /** Negative: wear leaves a spent catalyst, regeneration never gives 100%, and no catalyst is slower. */
    @GameTest(template = TEMPLATE, batch = "catalyst_cycle", timeoutTicks = 20)
    public static void catalystsWearRegenerateAtNinetyAndAreMissedWithout(GameTestHelper h) {
        for (var path : new String[] { "chemical_reactor/ostwald_ammonia_oxidation",
                "large_chemical_reactor/ostwald_ammonia_oxidation_platinum", "chemical_reactor/claus_sulfur_recovery",
                "chemical_reactor/contact_sulfuric_acid" }) {
            h.assertTrue(itemOutputChances(recipe(h, path)).contains(100), path + " leaves a spent catalyst at 1%");
        }
        for (var name : new String[] { "cobalt", "alumina" }) {
            h.assertTrue(itemOutputChances(recipe(h, "reaction_furnace/regenerate_" + name + "_catalyst"))
                    .equals(java.util.List.of(9000)), name + " regenerates at 90%, not 100%");
        }
        for (var name : new String[] { "vanadium", "platinum" }) {
            h.assertTrue(itemOutputChances(recipe(h, "chemical_reactor/regenerate_" + name + "_catalyst"))
                    .equals(java.util.List.of(9000)), name + " regenerates at 90%, not 100%");
        }
        var contact = recipe(h, "chemical_reactor/contact_sulfuric_acid");
        var slow = recipe(h, "chemical_reactor/contact_sulfuric_acid_uncatalysed");
        h.assertTrue(slow.duration == 3 * contact.duration, "Contact without V2O5 takes 3x the time");
        long eut = slow.getInputEUt().getTotalEU();
        h.assertTrue(eut > contact.getInputEUt().getTotalEU() && eut <= GTValues.V[GTValues.MV],
                "Contact without V2O5 costs more EU/t but stays MV, got " + eut);
        recipe(h, "chemical_reactor/claus_sulfur_recovery_uncatalysed");
        h.succeed();
    }

    private static java.util.List<Integer> itemOutputChances(GTRecipe r) {
        return r.outputs.getOrDefault(ItemRecipeCapability.CAP, java.util.List.of()).stream()
                .filter(c -> c.chance < c.maxChance).map(c -> c.chance).toList();
    }

    private static GTRecipe recipe(GameTestHelper h, String path) {
        var r = h.getLevel().getServer().getRecipeManager().byKey(TypeOmegaMod.id(path));
        h.assertTrue(r.isPresent(), path + " exists");
        return (GTRecipe) r.get();
    }
}
