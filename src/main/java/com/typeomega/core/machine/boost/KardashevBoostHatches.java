package com.typeomega.core.machine.boost;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.ChatFormatting;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.chem.ExoMetallurgyMaterials;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * EN: Registers the 6 Kardashev Yield Amplifier hatches (Type 0 to Type Omega) and their recipes.
 * PT: Registra as 6 hatches do Amplificador de Rendimento Kardashev (Tipo 0 a Tipo Ômega) e suas receitas.
 * ZH: 注册 6 种卡尔达肖夫增产仓（0 型至 Ω 型）及其配方。
 */
public final class KardashevBoostHatches {

    public static final MachineDefinition[] HATCHES = new MachineDefinition[6];

    private static final String[] IDS = {
            "kardashev_boost_t0",
            "kardashev_boost_t1",
            "kardashev_boost_t2",
            "kardashev_boost_t3",
            "kardashev_boost_t4",
            "kardashev_boost_t_omega"
    };

    private static final String[] NAMES = {
            "Kardashev Yield Amplifier (Type 0)",
            "Kardashev Yield Amplifier (Type I)",
            "Kardashev Yield Amplifier (Type II)",
            "Kardashev Yield Amplifier (Type III)",
            "Kardashev Yield Amplifier (Type IV)",
            "Kardashev Yield Amplifier (Type Ω)"
    };

    private static final int[] TIERS = {
            GTValues.HV, GTValues.LuV, GTValues.ZPM, GTValues.UEV, GTValues.OpV, GTValues.MAX
    };

    private static final double[] MULTIPLIERS = { 1.5, 2.0, 3.0, 4.0, 6.0, 8.0 };

    private static final String[] OVERLAYS = {
            "block/overlay/machine/overlay_kardashev_boost_t0",
            "block/overlay/machine/overlay_kardashev_boost_t1",
            "block/overlay/machine/overlay_kardashev_boost_t2",
            "block/overlay/machine/overlay_kardashev_boost_t3",
            "block/overlay/machine/overlay_kardashev_boost_t4",
            "block/overlay/machine/overlay_kardashev_boost_t_omega"
    };

    private KardashevBoostHatches() {}

    public static void init() {
        for (int i = 0; i < 6; i++) {
            final int era = i;
            final int tier = TIERS[i];
            final double mult = MULTIPLIERS[i];
            String tierName = GTValues.VN[tier].toLowerCase(Locale.ROOT);
            ResourceLocation hullSide = GTCEu.id("block/casings/voltage/" + tierName + "/side");
            ResourceLocation hullTop = GTCEu.id("block/casings/voltage/" + tierName + "/top");
            ResourceLocation hullBottom = GTCEu.id("block/casings/voltage/" + tierName + "/bottom");
            ResourceLocation overlay = TypeOmegaMod.id(OVERLAYS[i]);

            HATCHES[i] = TypeOmegaMod.REGISTRATE
                    .machine(IDS[i], holder -> new KardashevBoostHatchMachine(holder, era, tier, mult))
                    .langValue(NAMES[i])
                    .tier(tier)
                    .rotationState(RotationState.ALL)
                    .abilities(PartAbility.EXPORT_ITEMS, PartAbility.EXPORT_FLUIDS)
                    .model((ctx, prov, builder) -> {
                        var model = prov.models()
                                .withExistingParent("block/machines/" + IDS[era],
                                        GTCEu.id("block/machine/template/part/hatch_machine"))
                                .texture("overlay", overlay)
                                .texture("side", hullSide)
                                .texture("top", hullTop)
                                .texture("bottom", hullBottom)
                                .texture("particle", hullSide);
                        builder.partialState().setModel(model);
                    })
                    .tooltips(
                            Component.translatable("typeomega.kardashev_boost.tooltip.main")
                                    .withStyle(ChatFormatting.AQUA),
                            Component.translatable("typeomega.kardashev_boost.tooltip.mult",
                                    String.format(Locale.ROOT, "%.1fx", mult),
                                    String.format(Locale.ROOT, "%.2fx", mult * 1.15))
                                    .withStyle(ChatFormatting.GREEN),
                            Component.translatable("typeomega.kardashev_boost.tooltip.conservation")
                                    .withStyle(ChatFormatting.YELLOW),
                            Component.translatable("typeomega.kardashev_boost.tooltip.limit")
                                    .withStyle(ChatFormatting.GRAY))
                    .register();
            com.typeomega.lib.tooltip.TooltipBorders.register(TypeOmegaMod.id(IDS[i]),
                    com.typeomega.lib.tooltip.TooltipTheme.forTier(tier));
        }
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        // Type 0 (HV): late Type 0 gate (Zircaloy + Re-Tungstensteel + HV Field Gen + IV circuits)
        GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id("kardashev_boost_t0"))
                .inputItems(GTMachines.ITEM_EXPORT_BUS[GTValues.HV].asStack())
                .inputItems(GTMachines.FLUID_EXPORT_HATCH[GTValues.HV].asStack())
                .inputItems(TagPrefix.plateDouble, ExoMetallurgyMaterials.ZIRCALOY, 4)
                .inputItems(TagPrefix.plate, ExoMetallurgyMaterials.RHENIUM_TUNGSTENSTEEL, 2)
                .inputItems(GTItems.FIELD_GENERATOR_HV.asStack(2))
                .inputItems(GTItems.EMITTER_HV.asStack(2))
                .inputItems(CustomTags.IV_CIRCUITS, 2)
                .inputFluids(GTMaterials.Polytetrafluoroethylene.getFluid(576))
                .outputItems(HATCHES[0].asStack())
                .duration(400).EUt(GTValues.VA[GTValues.HV]).save(provider);

        // Type I -> Type Omega: progressive assembler gates
        int[] eutTiers = { GTValues.LuV, GTValues.ZPM, GTValues.UEV, GTValues.OpV, GTValues.MAX };
        for (int i = 1; i < 6; i++) {
            int tier = TIERS[i];
            var plateMat = i == 1 ? ExoMetallurgyMaterials.ASTRALIUM : GTMaterials.Neutronium;
            var builder = GTRecipeTypes.ASSEMBLER_RECIPES.recipeBuilder(TypeOmegaMod.id(IDS[i]))
                    .inputItems(HATCHES[i - 1].asStack())
                    .inputItems(GTMachines.HULL[tier].asStack())
                    .inputItems(TagPrefix.plateDouble, plateMat, 4 * i)
                    .inputItems(CustomTags.ZPM_CIRCUITS, 4 * i);
            if (i == 1) {
                builder.inputItems(TagPrefix.dustSmall, GTMaterials.Polonium, 2);
            }
            builder.inputFluids(GTMaterials.Polybenzimidazole.getFluid(576 * i))
                    .outputItems(HATCHES[i].asStack())
                    .duration(600 * i).EUt(GTValues.VA[eutTiers[i - 1]]).save(provider);
        }
    }
}
