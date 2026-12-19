package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.function.Consumer;

import static com.typeomega.core.machine.fission.NuclearItems.*;

/**
 * EN: Cryo-Fissile Reactor recipes: coolant cells, fuel rods, breeder targets, fission/breeding, and PUREX TBP loop.
 * PT: Receitas do Reator Criofíssil: células refrigerantes, varetas, alvos de irradiação, fissão e PUREX com TBP.
 * ZH: 低温裂变反应堆配方：冷却单元、燃料棒、增殖靶件、裂变/增殖及 PUREX TBP 循环。
 */
public final class CryoFissileRecipes {

    private static final int EV = GTValues.VA[GTValues.EV];
    private static final int IV = GTValues.VA[GTValues.IV];

    private CryoFissileRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("cryo_fissile_reactor"))
                .inputItems(GTBlocks.CASING_TITANIUM_STABLE.asStack(4))
                .inputItems(TagPrefix.plateDouble, ExoMetallurgyMaterials.ZIRCALOY, 8)
                .inputItems(GTItems.FIELD_GENERATOR_EV.asStack(2))
                .inputItems(CustomTags.EV_CIRCUITS, 4)
                .inputFluids(GTMaterials.Polytetrafluoroethylene.getFluid(1152))
                .outputItems(CryoFissileReactor.CRYO_FISSILE_REACTOR.asStack())
                .duration(600).EUt(EV).save(provider);

        coolantCells(provider);
        fuelRodsAndTargets(provider);
        fissionAndPurex(provider);
    }

    private static void coolantCells(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/nak_coolant_cell"))
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .inputFluids(GTMaterials.SodiumPotassium.getFluid(1000))
                .outputItems(NAK_COOLANT_CELL.asStack())
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.VACUUM_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/cool_nak_cell"))
                .inputItems(HEATED_NAK_COOLANT_CELL.asStack())
                .outputItems(NAK_COOLANT_CELL.asStack())
                .duration(100).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/helium4_coolant_cell"))
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .inputFluids(GTMaterials.Helium.getFluid(1000))
                .outputItems(HELIUM4_COOLANT_CELL.asStack())
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.VACUUM_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/cool_helium4_cell"))
                .inputItems(HEATED_HELIUM4_COOLANT_CELL.asStack())
                .outputItems(HELIUM4_COOLANT_CELL.asStack())
                .duration(120).EUt(EV).save(provider);
    }

    private static void fuelRodsAndTargets(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/u235_fuel_rod"))
                .inputItems(TagPrefix.dust, GTMaterials.Uranium235, 2)
                .inputItems(TagPrefix.rod, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .outputItems(U235_FUEL_ROD.asStack())
                .duration(200).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/th232_fuel_rod"))
                .inputItems(TagPrefix.dust, GTMaterials.Thorium, 4)
                .inputItems(TagPrefix.rod, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .outputItems(TH232_FUEL_ROD.asStack())
                .duration(200).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/mox_fuel_rod"))
                .inputItems(TagPrefix.dust, GTMaterials.Plutonium239, 1)
                .inputItems(TagPrefix.dust, GTMaterials.Uranium238, 3)
                .inputItems(TagPrefix.rod, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .outputItems(MOX_FUEL_ROD.asStack())
                .duration(240).EUt(IV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/lithium6_target"))
                .inputItems(TagPrefix.dust, GTMaterials.Lithium, 4)
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .inputItems(TagPrefix.foil, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Boron, 2)
                .inputFluids(GTMaterials.Argon.getFluid(250))
                .outputItems(LITHIUM6_TARGET.asStack())
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/bismuth_target"))
                .inputItems(TagPrefix.dust, GTMaterials.Bismuth, 4)
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .inputItems(TagPrefix.foil, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .inputItems(TagPrefix.dust, GTMaterials.Graphite, 2)
                .inputFluids(GTMaterials.Argon.getFluid(250))
                .outputItems(BISMUTH_TARGET.asStack())
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/plutonium_target"))
                .inputItems(TagPrefix.dust, GTMaterials.Plutonium239, 2)
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.HAFNIUM_CARBIDE, 2)
                .inputItems(TagPrefix.foil, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .inputFluids(GTMaterials.Argon.getFluid(500))
                .outputItems(PLUTONIUM_TARGET.asStack())
                .duration(200).EUt(IV).save(provider);
    }

    private static void fissionAndPurex(Consumer<FinishedRecipe> provider) {
        TypeOmegaRecipeTypes.FISSION_CRYO.recipeBuilder(TypeOmegaMod.id("nuclear/fission_u235"))
                .inputItems(U235_FUEL_ROD.asStack())
                .inputItems(NAK_COOLANT_CELL.asStack(2))
                .outputItems(DEPLETED_FUEL_ROD.asStack())
                .outputItems(HEATED_NAK_COOLANT_CELL.asStack(2))
                .duration(600).EUt(-16384).save(provider);

        TypeOmegaRecipeTypes.FISSION_CRYO.recipeBuilder(TypeOmegaMod.id("nuclear/fission_th232"))
                .inputItems(TH232_FUEL_ROD.asStack())
                .inputItems(NAK_COOLANT_CELL.asStack(2))
                .outputItems(DEPLETED_FUEL_ROD.asStack())
                .outputItems(HEATED_NAK_COOLANT_CELL.asStack(2))
                .duration(800).EUt(-16384).save(provider);

        TypeOmegaRecipeTypes.FISSION_CRYO.recipeBuilder(TypeOmegaMod.id("nuclear/breed_tritium_he3"))
                .inputItems(U235_FUEL_ROD.asStack())
                .inputItems(LITHIUM6_TARGET.asStack())
                .inputItems(HELIUM4_COOLANT_CELL.asStack(2))
                .outputItems(DEPLETED_FUEL_ROD.asStack())
                .outputItems(HEATED_HELIUM4_COOLANT_CELL.asStack(2))
                .outputFluids(GTMaterials.Tritium.getFluid(1000), GTMaterials.Helium3.getFluid(500))
                .duration(600).EUt(-32768).save(provider);

        TypeOmegaRecipeTypes.FISSION_CRYO.recipeBuilder(TypeOmegaMod.id("nuclear/breed_polonium"))
                .inputItems(U235_FUEL_ROD.asStack())
                .inputItems(BISMUTH_TARGET.asStack())
                .inputItems(HELIUM4_COOLANT_CELL.asStack(2))
                .outputItems(DEPLETED_FUEL_ROD.asStack())
                .outputItems(HEATED_HELIUM4_COOLANT_CELL.asStack(2))
                .outputItems(TagPrefix.dustSmall, GTMaterials.Polonium, 1)
                .duration(600).EUt(-32768).save(provider);

        TypeOmegaRecipeTypes.FISSION_CRYO.recipeBuilder(TypeOmegaMod.id("nuclear/fission_mox_iv"))
                .inputItems(MOX_FUEL_ROD.asStack())
                .inputItems(PLUTONIUM_TARGET.asStack())
                .inputItems(HELIUM4_COOLANT_CELL.asStack(4))
                .outputItems(DEPLETED_FUEL_ROD.asStack())
                .outputItems(HEATED_HELIUM4_COOLANT_CELL.asStack(4))
                .outputItems(TagPrefix.dustSmall, GTMaterials.Americium, 1)
                .duration(800).EUt(-65536).save(provider);

        // EN: PUREX reprocessing with 5% fixed TBP loss (1000 -> 950 mB).
        // PT: Reprocessamento PUREX com perda fixa de 5% no TBP (1000 -> 950 mB).
        // ZH: PUREX 后处理，TBP 固定损耗 5%（1000 -> 950 mB）。
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("nuclear/purex_reprocessing"))
                .inputItems(DEPLETED_FUEL_ROD.asStack(2))
                .inputFluids(GTMaterials.NitricAcid.getFluid(2000), ExoMetallurgyMaterials.TBP_SOLVENT.getFluid(1000))
                .outputItems(TagPrefix.dust, GTMaterials.Plutonium239, 1)
                .outputItems(TagPrefix.dust, GTMaterials.Uranium238, 2)
                .outputItems(TagPrefix.dust, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .outputFluids(ExoMetallurgyMaterials.TBP_SOLVENT.getFluid(950))
                .duration(300).EUt(EV).save(provider);
    }
}
