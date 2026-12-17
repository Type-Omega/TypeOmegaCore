package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;
import com.typeomega.core.machine.boost.KardashevBoostHatchMachine;

/**
 * EN: Block 2 verification: planetary exo-metallurgy, molten-salt PGE, polymer/DMAc loop, and Astralium/Aetherium.
 * PT: Verificação do Bloco 2: exo-metalurgia planetária, PGE sal fundido, loop polímero/DMAc e Astralium/Aetherium.
 * ZH: 第二阶段验证：行星外冶金、熔盐 PGE、聚合物/DMAc 循环及星辰金/手性以太。
 */
@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Block2ExoChemGameTests {

    @GameTest(template = "qa_empty_5x5", batch = "block2")
    public static void exoMaterialsAndRecipesPresent(GameTestHelper h) {
        h.assertTrue(ExoMetallurgyMaterials.ASTRALIUM != null, "Astralium must be registered");
        h.assertTrue(ExoMetallurgyMaterials.AETHERIUM_QUIRAL != null, "Aetherium Quiral must be registered");
        var rm = h.getLevel().getRecipeManager();
        for (String id : new String[] {
                "typeomega:chemical_reactor/exo/tbp_zircon_separation",
                "typeomega:electric_blast_furnace/exo/zircaloy_ebf",
                "typeomega:reaction_furnace/exo/martian_molybdenite_roast",
                "typeomega:electric_blast_furnace/exo/silicon_germanium_ebf",
                "typeomega:electric_blast_furnace/pge/molten_salt_chlorination",
                "typeomega:chemical_reactor/pge/tbp_pt_pd_extraction",
                "typeomega:chemical_reactor/polymer/epoxy_glycerol",
                "typeomega:chemical_reactor/polymer/pbi_dmac_loop",
                "typeomega:chemical_reactor/exo/astralium_synthesis",
                "typeomega:chemical_reactor/exo/aetherium_quiral_synthesis"
        }) {
            h.assertTrue(rm.byKey(new ResourceLocation(id)).isPresent(), id + " must exist");
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "block2")
    public static void pbiDmacLoopMassConservation(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        GTRecipe pbi = (GTRecipe) rm.byKey(new ResourceLocation("typeomega:chemical_reactor/polymer/pbi_dmac_loop"))
                .orElseThrow();
        GTRecipe boosted = KardashevBoostHatchMachine.applyBoost(pbi, 1.5);

        // PBI (index 0) scales 1000 -> 1500 mB; DMAc (index 1) stays 950 mB
        var pbiOut = (FluidIngredient) boosted.outputs.get(FluidRecipeCapability.CAP).get(0).content;
        var dmacOut = (FluidIngredient) boosted.outputs.get(FluidRecipeCapability.CAP).get(1).content;
        h.assertTrue(pbiOut.getAmount() == 1500, "PBI must scale to 1500 mB, got " + pbiOut.getAmount());
        h.assertTrue(dmacOut.getAmount() == 950, "DMAc loop must stay 950 mB, got " + dmacOut.getAmount());

        // Spent Pt-Re catalyst must NOT scale
        var spentCat = (net.minecraft.world.item.crafting.Ingredient) boosted.outputs.get(ItemRecipeCapability.CAP)
                .get(0).content;
        h.assertTrue(spentCat.getItems()[0].getCount() == 1, "Spent catalyst must stay 1");
        h.succeed();
    }
}
