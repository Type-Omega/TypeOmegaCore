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
            "typeomega:chemical_reactor/tungsten_scheelite_leaching",
            "typeomega:chemical_reactor/tungsten_wolframite_leaching",
            "typeomega:chemical_reactor/tungsten_ammonium_paratungstate",
            "typeomega:electric_blast_furnace/tungsten_trioxide_calcination",
            "typeomega:electric_blast_furnace/tungsten_hydrogen_reduction",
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
    public static void tungstenAptRouteProducesTungstenAndRemovesElectrolysis(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        var removed = new ResourceLocation("gtceu:electrolyzer/tungstic_acid_electrolysis");
        h.assertTrue(manager.byKey(removed).isEmpty(), "removed recipe still present: " + removed);

        var reductionId = TypeOmegaMod.id("electric_blast_furnace/tungsten_hydrogen_reduction");
        var recipe = manager.byKey(reductionId).orElse(null);
        h.assertTrue(recipe instanceof GTRecipe, "missing APT tungsten reduction recipe: " + reductionId);

        var tungstenDust = ChemicalHelper.get(TagPrefix.dust, GTMaterials.Tungsten);
        boolean outputsTungsten = ((GTRecipe) recipe).getOutputContents(ItemRecipeCapability.CAP).stream()
                .map(c -> (Ingredient) c.getContent())
                .anyMatch(ing -> ing.test(tungstenDust));
        h.assertTrue(outputsTungsten, "APT reduction recipe does not output tungsten dust");
        h.succeed();
    }
}
