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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.item.crafting.Ingredient;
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
        for (String type : new String[] { "chemical_reactor", "large_chemical_reactor" }) {
            String prefix = "typeomega:" + type + "/fluorine/";
            var start = (GTRecipe) rm.byKey(new ResourceLocation(prefix + "sif4_from_silica")).orElseThrow();
            var end = (GTRecipe) rm.byKey(new ResourceLocation(prefix + "optical_silica_loop")).orElseThrow();
            var fresh = (GTRecipe) rm.byKey(new ResourceLocation(prefix + "hf_from_fluorite")).orElseThrow();
            var hf = GTMaterials.HydrofluoricAcid.getFluid();
            var water = GTMaterials.Water.getFluid();
            var carrier = com.typeomega.core.chem.FluorineAndFuelMaterials.SILICON_TETRAFLUORIDE.getFluid();
            int[] returns = new int[4];
            for (int mask = 0; mask < 4; mask++) {
                var a = (mask & 2) != 0 ? KardashevBoostHatchMachine.applyBoost(start, 1.5) : start;
                var b = (mask & 1) != 0 ? KardashevBoostHatchMachine.applyBoost(end, 1.5) : end;
                int doses = 8000 / fluidAmount(a, true, hf);
                int carrierMb = doses * fluidAmount(a, false, carrier);
                int waterMb = doses * fluidAmount(a, false, water);
                int batches = Math.min(carrierMb / fluidAmount(b, true, carrier), waterMb / fluidAmount(b, true, water));
                returns[mask] = batches * fluidAmount(b, false, hf);
                h.assertTrue(carrierMb == batches * fluidAmount(b, true, carrier) &&
                        waterMb == batches * fluidAmount(b, true, water), "unaccounted intermediate in " + type);
                Ingredient product = (Ingredient) b.outputs.get(ItemRecipeCapability.CAP).get(0).content;
                h.assertTrue(product.getItems()[0].getCount() == ((mask & 1) == 0 ? 2 : 3), "product yield");
                var euContent = b.tickInputs.get(EURecipeCapability.CAP).get(0).content;
                long eu = euContent instanceof com.gregtechceu.gtceu.api.recipe.ingredient.EnergyStack es ?
                        es.voltage() : (Long) euContent;
                h.assertTrue(eu == ((mask & 1) == 0 ? 480 : Math.ceil(480 * 1.5 * 1.15)), "energy cost");
            }
            h.assertTrue(java.util.Arrays.equals(returns, new int[] { 7600, 7600, 7600, 7600 }),
                    type + ": 2 batches must return 7600 mB in each case; got " + java.util.Arrays.toString(returns));
            var untagged = fresh.copy();
            untagged.data = null;
            h.assertTrue(fluidAmount(KardashevBoostHatchMachine.applyBoost(untagged, 1.5), false, hf) == 3000,
                    "untagged third-party output remains a product");
            var sameStep = end.copy();
            sameStep.data = null;
            sameStep.inputs.put(FluidRecipeCapability.CAP, new java.util.ArrayList<>(start.inputs.get(FluidRecipeCapability.CAP)));
            h.assertTrue(fluidAmount(KardashevBoostHatchMachine.applyBoost(sameStep, 1.5), false, hf) == 3800,
                    "same-step recirculation stays fixed even without metadata");
            h.assertTrue(fluidAmount(KardashevBoostHatchMachine.applyBoost(fresh, 1.5), false, hf) == 3000,
                    "fresh material is a product, not recirculated fluid");
        }
        h.succeed();
    }

    private static int fluidAmount(GTRecipe recipe, boolean input, Fluid fluid) {
        return (input ? recipe.inputs : recipe.outputs).get(FluidRecipeCapability.CAP).stream()
                .map(c -> (FluidIngredient) c.content)
                .filter(i -> java.util.Arrays.stream(i.getStacks()).anyMatch(s -> s.getFluid() == fluid))
                .mapToInt(FluidIngredient::getAmount).sum();
    }
}
