package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ChemRouteRemovals;

import java.util.List;

/** The competing direct syntheses are gone (D-294) and the Type Omega lines that replace them are loaded. */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class ChemRouteGameTests {

    private static final List<String> KEPT = List.of(
            "typeomega:chemical_reactor/contact_sulfuric_acid", "typeomega:chemical_reactor/haber_bosch_ammonia",
            "typeomega:chemical_reactor/ostwald_absorption", "typeomega:electrolyzer/chlor_alkali",
            "typeomega:centrifuge/cell_liquor_separation", "typeomega:coke_oven/quicklime",
            "typeomega:coke_oven/soda_ash",
            "typeomega:chemical_reactor/kroll_magnesium_reduction", "typeomega:chemical_reactor/siemens_deposition",
            "typeomega:electric_blast_furnace/czochralski/silicon_boule",
            "typeomega:electric_blast_furnace/hall_heroult_aluminium",
            "typeomega:chemical_reactor/ethanol_to_ethylene", "typeomega:coke_oven/wood_retort_logs",
            "typeomega:mixer/aod_gas",
            "typeomega:electric_blast_furnace/stainless_steel_slow",
            "typeomega:electric_blast_furnace/stainless_steel_aod",
            // by-products and the cracking route stay
            "gtceu:electrolyzer/decomposition_electrolyzing_hydrochloric_acid",
            "gtceu:electrolyzer/decomposition_electrolyzing_silicon_dioxide",
            "gtceu:pyrolyse_oven/coal_to_coke_creosote", "gtceu:pyrolyse_oven/log_to_charcoal_byproducts");

    private ChemRouteGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "chem_routes", timeoutTicks = 20)
    public static void competingRoutesAreRemovedAndOursRemain(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        var present = ChemRouteRemovals.ids().stream().filter(id -> manager.byKey(id).isPresent()).toList();
        var missing = KEPT.stream().map(ResourceLocation::new).filter(id -> manager.byKey(id).isEmpty()).toList();
        h.assertTrue(present.isEmpty(), "competing routes still loaded: " + present);
        h.assertTrue(missing.isEmpty(), "Type Omega lines or kept by-products missing: " + missing);
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "chem_routes", timeoutTicks = 20)
    public static void stainlessAodFasterThanGaslessAndOldBlastRemoved(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        var removed = new ResourceLocation("gtceu:electric_blast_furnace/blast_stainless_steel");
        h.assertTrue(manager.byKey(removed).isEmpty(), "old gasless stainless blast still present: " + removed);

        var slow = manager.byKey(TypeOmegaMod.id("electric_blast_furnace/stainless_steel_slow")).orElse(null);
        var aod = manager.byKey(TypeOmegaMod.id("electric_blast_furnace/stainless_steel_aod")).orElse(null);
        h.assertTrue(slow instanceof GTRecipe, "missing slow stainless recipe");
        h.assertTrue(aod instanceof GTRecipe, "missing AOD stainless recipe");
        h.assertTrue(((GTRecipe) slow).duration == 2200, "expected slow duration 2200");
        h.assertTrue(((GTRecipe) aod).duration == 550, "expected AOD duration 550");

        var ingot = ChemicalHelper.get(TagPrefix.ingot, GTMaterials.StainlessSteel);
        boolean makesIngot = ((GTRecipe) aod).getOutputContents(ItemRecipeCapability.CAP).stream()
                .map(c -> (Ingredient) c.getContent())
                .anyMatch(ing -> ing.test(ingot));
        h.assertTrue(makesIngot, "AOD recipe does not output stainless steel ingot");
        h.succeed();
    }
}
