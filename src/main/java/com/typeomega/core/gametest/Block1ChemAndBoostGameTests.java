package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.machine.boost.KardashevBoostHatchMachine;

/**
 * EN: Block 1 verification: Ad Astra cleanup, Fluorine/Optical Silica 5% loss loop, Omega Fuels, and Kardashev Yield
 * Amplifier mass conservation.
 * PT: Verificação do Bloco 1: limpeza do Ad Astra, loop de Flúor/Sílica Óptica com perda de 5%, Combustíveis Ômega e
 * conservação de massa no Amplificador de Rendimento Kardashev.
 * ZH: 第一阶段验证：Ad Astra 清理、氟/光学二氧化硅 5% 损耗循环、欧米茄燃料及卡尔达肖夫增产仓质量守恒。
 */
@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Block1ChemAndBoostGameTests {

    @GameTest(template = "qa_empty_5x5", batch = "block1")
    public static void adAstraExtraCleanup(GameTestHelper h) {
        for (String id : new String[] { "solar_panel", "water_pump", "nasa_workbench", "steel_cable" }) {
            h.assertTrue(h.getLevel().getRecipeManager().byKey(new ResourceLocation("ad_astra", id)).isEmpty(),
                    "ad_astra:" + id + " must be dropped");
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "block1")
    public static void fluorineLoopAndFuelsPresent(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        for (String id : new String[] {
                "typeomega:chemical_reactor/fluorine/hf_from_fluorite",
                "typeomega:chemical_reactor/fluorine/sif4_from_silica",
                "typeomega:chemical_reactor/fluorine/optical_silica_loop",
                "typeomega:chemical_reactor/fuel/omega_cbd",
                "typeomega:chemical_reactor/fuel/omega_hog",
                "typeomega:chemical_reactor/fuel/hypergolic_iv"
        }) {
            h.assertTrue(rm.byKey(new ResourceLocation(id)).isPresent(), id + " must exist");
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "block1")
    public static void kardashevBoostMassConservation(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        GTRecipe loopRecipe = (GTRecipe) rm
                .byKey(new ResourceLocation("typeomega:chemical_reactor/fluorine/optical_silica_loop")).orElseThrow();
        // Add HF to inputs to simulate a closed-loop recipe where HF is both input and output
        GTRecipe sim = loopRecipe.copy();
        var fluidInputs = new java.util.ArrayList<>(sim.inputs.get(FluidRecipeCapability.CAP));
        fluidInputs.add(new com.gregtechceu.gtceu.api.recipe.content.Content(
                FluidIngredient.of(new FluidStack(GTMaterials.HydrofluoricAcid.getFluid(), 4000)), 10000, 10000, 0));
        sim.inputs.put(FluidRecipeCapability.CAP, fluidInputs);

        GTRecipe boosted = KardashevBoostHatchMachine.applyBoost(sim, 1.5);
        var euContent = boosted.tickInputs.get(EURecipeCapability.CAP).get(0).content;
        long eu = euContent instanceof com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack es ? es.voltage() :
                (Long) euContent;
        h.assertTrue(eu == Math.ceil(480 * 1.5 * 1.15), "EU/t must scale by 1.5 * 1.15, got " + eu);

        var itemOut = (net.minecraft.world.item.crafting.Ingredient) boosted.outputs.get(ItemRecipeCapability.CAP)
                .get(0).content;
        h.assertTrue(itemOut.getItems()[0].getCount() == 3,
                "Optical Silica output (2) must scale to 3 at 1.5x, got " + itemOut.getItems()[0].getCount());

        var hfOut = (FluidIngredient) boosted.outputs.get(FluidRecipeCapability.CAP).get(0).content;
        h.assertTrue(hfOut.getAmount() == 3800,
                "Loop HF output must stay 3800 mB (<=99% mass conservation), got " + hfOut.getAmount());
        h.succeed();
    }
}
