package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.ProductiveBeesRecipeFilter;
import com.typeomega.core.data.TypeOmegaBeeMachines;
import com.typeomega.core.data.TypeOmegaBeeSpecies;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

/** Bees from LV (D-554): machines from LV to UV, every species loads in Productive Bees, acids follow the tier. */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class BeeMachineGameTests {

    private BeeMachineGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void apiaryStartsAtLv(GameTestHelper helper) {
        helper.assertTrue(TypeOmegaBeeMachines.INDUSTRIAL_APIARY[GTValues.ULV] == null &&
                TypeOmegaBeeMachines.MUTATION_CHAMBER[GTValues.ULV] == null, "no bee machine at ULV");
        for (int tier = GTValues.LV; tier <= GTValues.UV; tier++) {
            var machine = TypeOmegaBeeMachines.INDUSTRIAL_APIARY[tier];
            helper.assertTrue(machine != null && TypeOmegaBeeMachines.MUTATION_CHAMBER[tier] != null,
                    "missing bee machine at " + GTValues.VN[tier]);
            helper.assertTrue(machine.getRecipeTypes()[0] == TypeOmegaRecipeTypes.INDUSTRIAL_APIARY,
                    "apiary must use the industrial_apiary recipe type");
        }
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void beesOnlyComeFromTheTypeOmegaLine(GameTestHelper helper) {
        if (!ModList.get().isLoaded("productivebees")) {
            helper.succeed();
            return;
        }
        var recipes = helper.getLevel().getServer().getRecipeManager().getRecipes();
        long pb = recipes.stream().filter(r -> "productivebees".equals(r.getId().getNamespace())).count();
        helper.assertTrue(pb == 0, pb + " Productive Bees recipes are still loaded");
        for (String step : new String[] { "breed_clay", "breed_stone", "apiary_wild", "mutate_copper",
                "apiary_copper", "comb_dust_copper", "comb_ore_copper", "comb_fluid_oily", "comb_fluid_magmatic",
                "mutate_titanium", "comb_ore_titanium", "comb_ore_tungsten", "mutate_royal", "wax_to_oil",
                "wax_saponification", "honey_solution", "waxed_bee_frame", "regen_waxed_bee_frame",
                "upgrade_mk2_copper", "clone_copper", "clone_mk2_copper" })
            recipe(helper, step);
        // EN: Negatives: only roots breed from a wild bee; no ore means no reactor; reactor-only combs (GTNH).
        // PT: Negativos: só as raízes saem da abelha selvagem; sem minério não há reator; favos só de reator (GTNH).
        // ZH: 反例：只有根物种由野生蜜蜂培育；无矿石则无反应釜路线；仅反应釜的蜂巢（GTNH）。
        for (String absent : new String[] { "breed_copper", "breed_titanium", "comb_ore_steel",
                "comb_ore_stainless_steel", "comb_dust_gold", "comb_dust_nickel" })
            helper.assertTrue(recipes.stream().noneMatch(r -> r.getId().getPath().endsWith("bees/" + absent)),
                    "bees/" + absent + " must not exist");
        // EN: A recipe with more slots than its machine is registered but can never run.
        // PT: Uma receita com mais slots que a máquina é registrada, mas nunca roda.
        // ZH: 槽位多于机器上限的配方虽会注册，但永远无法运行。
        recipes.stream().filter(r -> r instanceof GTRecipe && "typeomega".equals(r.getId().getNamespace()) &&
                r.getId().getPath().contains("bees/")).map(r -> (GTRecipe) r).forEach(r -> {
                    for (RecipeCapability<?> cap : new RecipeCapability<?>[] { ItemRecipeCapability.CAP,
                            FluidRecipeCapability.CAP }) {
                        helper.assertTrue(r.getInputContents(cap).size() <= r.recipeType.getMaxInputs(cap) &&
                                r.getOutputContents(cap).size() <= r.recipeType.getMaxOutputs(cap),
                                r.getId() + " has more " + cap.name + " slots than its machine");
                    }
                });
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void everySpeciesLoadsInProductiveBees(GameTestHelper helper) throws Exception {
        if (!ModList.get().isLoaded("productivebees")) {
            helper.succeed();
            return;
        }
        // EN: Productive Bees is runtime-only, so its bee data is read by reflection; a failed condition hides a bee.
        // PT: O Productive Bees só existe em runtime, então os dados são lidos por reflexão; uma condição falha
        // esconde a abelha.
        // ZH: Productive Bees 仅在运行时存在，因此通过反射读取蜜蜂数据；条件不满足会隐藏蜜蜂。
        var listener = Class.forName("cy.jdkdigital.productivebees.setup.BeeReloadListener");
        Object instance = listener.getField("INSTANCE").get(null);
        var getData = listener.getMethod("getData", String.class);
        for (var s : TypeOmegaBeeSpecies.all()) {
            if (s.cross() == null) continue;
            helper.assertTrue(getData.invoke(instance, "productivebees:" + s.id()) != null,
                    "Productive Bees did not load species " + s.id());
            recipe(helper, "apiary_" + s.id());
        }
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void combAcidFollowsTier(GameTestHelper helper) {
        if (!ModList.get().isLoaded("productivebees")) {
            helper.succeed();
            return;
        }
        helper.assertTrue(uses(recipe(helper, "comb_ore_copper"), GTMaterials.HydrochloricAcid.getFluid(1)) &&
                gives(recipe(helper, "comb_ore_copper"), GTMaterials.DilutedHydrochloricAcid.getFluid(1)),
                "LV combs leach in HCl and return diluted HCl");
        helper.assertTrue(uses(recipe(helper, "comb_ore_gold"), GTMaterials.SulfuricAcid.getFluid(1)) &&
                gives(recipe(helper, "comb_ore_gold"), GTMaterials.DilutedSulfuricAcid.getFluid(1)),
                "MV combs leach in sulfuric acid and return the diluted acid");
        helper.assertTrue(uses(recipe(helper, "comb_ore_ruby"), GTMaterials.HydrofluoricAcid.getFluid(1)),
                "HV combs leach in hydrofluoric acid");
        helper.assertTrue(uses(recipe(helper, "comb_ore_titanium"), GTMaterials.Bacteria.getFluid(1)) &&
                gives(recipe(helper, "comb_ore_titanium"), GTMaterials.Bacteria.getFluid(1)),
                "EV combs are bioleached and most Bacteria comes back");
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void seedAnalyzerRetired(GameTestHelper helper) {
        helper.assertTrue(BuiltInRegistries.RECIPE_TYPE.getOptional(TypeOmegaMod.id("seed_analyzer")).isEmpty(),
                "typeomega:seed_analyzer recipe type was retired (D-535)");
        for (int tier = GTValues.LV; tier <= GTValues.HV; tier++) {
            String id = GTValues.VN[tier].toLowerCase(java.util.Locale.ROOT) + "_seed_analyzer";
            helper.assertTrue(GTRegistries.MACHINES.get(TypeOmegaMod.id(id)) == null,
                    id + " machine was retired (D-535)");
        }
        helper.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "bees", timeoutTicks = 20)
    public static void beeHivesHiddenInEmi(GameTestHelper helper) {
        for (String hidden : new String[] { "oak_wood_nest", "advanced_oak_beehive", "expansion_box_oak", "incubator",
                "bamboo_hive" }) {
            helper.assertTrue(ProductiveBeesRecipeFilter.hiddenInEmi(new ResourceLocation("productivebees", hidden)),
                    hidden + " should be hidden in EMI");
        }
        for (String kept : new String[] { "bee_cage", "honey_treat", "configurable_honeycomb",
                "upgrade_productivity" }) {
            helper.assertFalse(ProductiveBeesRecipeFilter.hiddenInEmi(new ResourceLocation("productivebees", kept)),
                    kept + " should stay in EMI");
        }
        helper.assertFalse(ProductiveBeesRecipeFilter.hiddenInEmi(new ResourceLocation("minecraft", "bee_nest")),
                "the vanilla nest is the LV entry and stays");
        helper.succeed();
    }

    private static boolean uses(GTRecipe recipe, FluidStack fluid) {
        return recipe.getInputContents(FluidRecipeCapability.CAP).stream()
                .anyMatch(c -> FluidRecipeCapability.CAP.of(c.getContent()).test(fluid));
    }

    private static boolean gives(GTRecipe recipe, FluidStack fluid) {
        return recipe.getOutputContents(FluidRecipeCapability.CAP).stream()
                .anyMatch(c -> FluidRecipeCapability.CAP.of(c.getContent()).test(fluid));
    }

    private static GTRecipe recipe(GameTestHelper helper, String step) {
        var found = helper.getLevel().getServer().getRecipeManager().getRecipes().stream()
                .filter(r -> r instanceof GTRecipe && "typeomega".equals(r.getId().getNamespace()) &&
                        r.getId().getPath().endsWith("bees/" + step))
                .findFirst();
        helper.assertTrue(found.isPresent(), "missing Type Omega bee recipe " + step);
        return (GTRecipe) found.get();
    }
}
