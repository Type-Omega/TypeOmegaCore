package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.multiblock.CleanroomType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;

import net.minecraft.data.recipes.FinishedRecipe;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;
import com.typeomega.core.chem.FluorineAndFuelMaterials;

import java.util.function.Consumer;

import static com.typeomega.core.route.PhotonicCircuitItems.*;

/**
 * EN: Recipes for Exo-SMD components (32x yield) and the Photonic circuit family (EV-ZPM, Cleanroom).
 * PT: Receitas dos componentes Exo-SMD (rendimento 32x) e da família de circuitos Fotônicos (EV-ZPM, Cleanroom).
 * ZH: Exo-SMD 元件（32x 产出）与光子电路家族（EV-ZPM，超净间）配方。
 */
public final class PhotonicCircuitRecipes {

    private static final int EV = GTValues.VA[GTValues.EV];
    private static final int IV = GTValues.VA[GTValues.IV];
    private static final int LuV = GTValues.VA[GTValues.LuV];
    private static final int ZPM = GTValues.VA[GTValues.ZPM];

    private PhotonicCircuitRecipes() {}

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        exoSmd(provider);
        substratesAndCpu(provider);
        circuits(provider);
    }

    private static void exoSmd(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo_smd/capacitor"))
                .inputItems(TagPrefix.foil, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .inputItems(TagPrefix.foil, GTMaterials.Tantalum, 2)
                .inputFluids(GTMaterials.Polytetrafluoroethylene.getFluid(288))
                .outputItems(EXO_SMD_CAPACITOR.asStack(32))
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo_smd/resistor"))
                .inputItems(TagPrefix.dust, GTMaterials.Carbon, 2)
                .inputItems(TagPrefix.wireFine, ExoMetallurgyMaterials.RHENIUM_TUNGSTENSTEEL, 4)
                .inputFluids(GTMaterials.Polytetrafluoroethylene.getFluid(288))
                .outputItems(EXO_SMD_RESISTOR.asStack(32))
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo_smd/transistor"))
                .inputItems(TagPrefix.foil, ExoMetallurgyMaterials.SILICON_GERMANIUM, 2)
                .inputItems(TagPrefix.foil, GTMaterials.Palladium, 4)
                .inputFluids(GTMaterials.Epoxy.getFluid(288))
                .outputItems(EXO_SMD_TRANSISTOR.asStack(32))
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo_smd/diode"))
                .inputItems(TagPrefix.dust, ExoMetallurgyMaterials.GERMANIUM_DIOXIDE, 2)
                .inputItems(TagPrefix.wireFine, GTMaterials.Platinum, 4)
                .inputFluids(GTMaterials.Epoxy.getFluid(288))
                .outputItems(EXO_SMD_DIODE.asStack(32))
                .duration(160).EUt(EV).save(provider);

        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("exo_smd/inductor"))
                .inputItems(TagPrefix.rod, ExoMetallurgyMaterials.ZIRCALOY, 2)
                .inputItems(TagPrefix.wireFine, ExoMetallurgyMaterials.ALUMINIUM_SCANDIUM, 4)
                .inputFluids(GTMaterials.Polytetrafluoroethylene.getFluid(288))
                .outputItems(EXO_SMD_INDUCTOR.asStack(32))
                .duration(160).EUt(EV).save(provider);
    }

    private static void substratesAndCpu(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/board"))
                .inputItems(TagPrefix.plate, FluorineAndFuelMaterials.OPTICAL_SILICA, 1)
                .inputItems(TagPrefix.foil, ExoMetallurgyMaterials.SILICON_GERMANIUM, 4)
                .inputFluids(GTMaterials.Epoxy.getFluid(288))
                .outputItems(PHOTONIC_CIRCUIT_BOARD.asStack())
                .cleanroom(CleanroomType.CLEANROOM).duration(200).EUt(EV).save(provider);

        GTRecipeTypes.CHEMICAL_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/printed_board"))
                .inputItems(PHOTONIC_CIRCUIT_BOARD.asStack())
                .inputItems(TagPrefix.foil, GTMaterials.Palladium, 4)
                .inputFluids(GTMaterials.HydrofluoricAcid.getFluid(500))
                .outputItems(PHOTONIC_PRINTED_CIRCUIT_BOARD.asStack())
                .cleanroom(CleanroomType.CLEANROOM).duration(240).EUt(EV).save(provider);

        GTRecipeTypes.BLAST_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/sige_boule"))
                .inputItems(TagPrefix.dust, ExoMetallurgyMaterials.SILICON_GERMANIUM, 32)
                .inputItems(TagPrefix.dust, GTMaterials.Neodymium, 4)
                .inputFluids(GTMaterials.Argon.getFluid(2000))
                .outputItems(SIGE_OPTICAL_BOULE.asStack())
                .blastFurnaceTemp(3600).duration(1200).EUt(EV).save(provider);

        GTRecipeTypes.CUTTER_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/sige_wafer"))
                .inputItems(SIGE_OPTICAL_BOULE.asStack())
                .inputFluids(GTMaterials.Lubricant.getFluid(250))
                .outputItems(SIGE_OPTICAL_WAFER.asStack(32))
                .cleanroom(CleanroomType.CLEANROOM).duration(400).EUt(EV).save(provider);

        GTRecipeTypes.LASER_ENGRAVER_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/waveguide_cpu"))
                .inputItems(SIGE_OPTICAL_WAFER.asStack())
                .notConsumable(TagPrefix.lens, FluorineAndFuelMaterials.OPTICAL_SILICA)
                .outputItems(OPTICAL_WAVEGUIDE_CPU.asStack(8))
                .cleanroom(CleanroomType.CLEANROOM).duration(320).EUt(IV).save(provider);
    }

    private static void circuits(Consumer<FinishedRecipe> provider) {
        GTRecipeTypes.CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/processor"))
                .inputItems(PHOTONIC_PRINTED_CIRCUIT_BOARD.asStack())
                .inputItems(OPTICAL_WAVEGUIDE_CPU.asStack())
                .inputItems(EXO_SMD_RESISTOR.asStack(2))
                .inputItems(EXO_SMD_CAPACITOR.asStack(2))
                .inputItems(EXO_SMD_TRANSISTOR.asStack(2))
                .inputItems(TagPrefix.wireFine, ExoMetallurgyMaterials.RHENIUM_TUNGSTENSTEEL, 4)
                .outputItems(PHOTONIC_PROCESSOR.asStack(2))
                .cleanroom(CleanroomType.CLEANROOM).duration(200).EUt(EV).save(provider);

        GTRecipeTypes.CIRCUIT_ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/assembly"))
                .inputItems(PHOTONIC_PRINTED_CIRCUIT_BOARD.asStack())
                .inputItems(PHOTONIC_PROCESSOR.asStack(2))
                .inputItems(EXO_SMD_INDUCTOR.asStack(2))
                .inputItems(EXO_SMD_CAPACITOR.asStack(4))
                .inputItems(GTItems.RANDOM_ACCESS_MEMORY, 4)
                .inputItems(TagPrefix.wireFine, ExoMetallurgyMaterials.ALUMINIUM_SCANDIUM, 8)
                .outputItems(PHOTONIC_ASSEMBLY.asStack(2)).solderMultiplier(2)
                .cleanroom(CleanroomType.CLEANROOM).duration(300).EUt(IV).save(provider);

        GTRecipeTypes.ASSEMBLY_LINE_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/supercomputer"))
                .inputItems(PHOTONIC_PRINTED_CIRCUIT_BOARD.asStack())
                .inputItems(PHOTONIC_ASSEMBLY.asStack(2))
                .inputItems(EXO_SMD_DIODE.asStack(8))
                .inputItems(GTItems.NOR_MEMORY_CHIP, 16)
                .inputItems(GTItems.RANDOM_ACCESS_MEMORY, 32)
                .inputItems(TagPrefix.wireFine, ExoMetallurgyMaterials.SILICON_GERMANIUM, 16)
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(576))
                .outputItems(PHOTONIC_SUPERCOMPUTER.asStack())
                .scannerResearch(b -> b.researchStack(PHOTONIC_ASSEMBLY.asStack()).EUt(IV).duration(1200))
                .duration(400).EUt(LuV).save(provider);

        GTRecipeTypes.ASSEMBLY_LINE_RECIPES.recipeBuilder(TypeOmegaMod.id("photonic/mainframe"))
                .inputItems(TagPrefix.frameGt, ExoMetallurgyMaterials.ALUMINIUM_SCANDIUM, 2)
                .inputItems(PHOTONIC_SUPERCOMPUTER.asStack(2))
                .inputItems(EXO_SMD_INDUCTOR.asStack(16))
                .inputItems(EXO_SMD_CAPACITOR.asStack(32))
                .inputItems(EXO_SMD_TRANSISTOR.asStack(16))
                .inputItems(GTItems.RANDOM_ACCESS_MEMORY, 32)
                .inputItems(TagPrefix.wireFine, ExoMetallurgyMaterials.RHENIUM_TUNGSTENSTEEL, 32)
                .inputFluids(GTMaterials.SolderingAlloy.getFluid(1152))
                .outputItems(PHOTONIC_MAINFRAME.asStack())
                .scannerResearch(b -> b.researchStack(PHOTONIC_SUPERCOMPUTER.asStack()).EUt(LuV).duration(2400))
                .duration(600).EUt(ZPM).save(provider);
    }
}
