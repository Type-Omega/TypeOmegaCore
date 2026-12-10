package com.typeomega.core.miner;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.SimpleTieredMachine;
import com.gregtechceu.gtceu.common.data.GTRecipeModifiers;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.GTCraftingComponents;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaItems;
import com.typeomega.core.data.TypeOmegaRecipeTypes;

import java.util.Locale;
import java.util.function.Consumer;

/** Veins with purity and the Entangled Miner (D-310): machines, the card copy recipe and crafting recipes. */
public final class TypeOmegaMiners {

    public static final int FIRST_TIER = GTValues.LV, LAST_TIER = GTValues.IV;

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister
            .create(ForgeRegistries.RECIPE_SERIALIZERS, TypeOmegaMod.MOD_ID);
    public static final RegistryObject<RecipeSerializer<VeinCardCopyRecipe>> CARD_COPY = SERIALIZERS
            .register("vein_card_copy", () -> new SimpleCraftingRecipeSerializer<>(VeinCardCopyRecipe::new));

    public static MachineDefinition[] ENTANGLED_MINER;

    private TypeOmegaMiners() {}

    public static void registerSerializers(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    public static void init() {
        TypeOmegaRecipeTypes.ENTANGLED_MINER.addCustomRecipeLogic(EntangledMinerLogic.INSTANCE);
        ENTANGLED_MINER = new MachineDefinition[GTValues.TIER_COUNT];
        for (int tier : GTValues.tiersBetween(FIRST_TIER, LAST_TIER)) {
            String id = GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_entangled_miner";
            ENTANGLED_MINER[tier] = TypeOmegaMod.REGISTRATE
                    .machine(id, holder -> new EntangledMinerMachine(holder, tier))
                    .tier(tier)
                    .langValue("%s Entangled Miner %s".formatted(GTValues.VLVH[tier], GTValues.VLVT[tier]))
                    .editableUI(SimpleTieredMachine.EDITABLE_UI_CREATOR.apply(TypeOmegaMod.id("entangled_miner"),
                            TypeOmegaRecipeTypes.ENTANGLED_MINER))
                    .rotationState(RotationState.NON_Y_AXIS)
                    .recipeType(TypeOmegaRecipeTypes.ENTANGLED_MINER)
                    .recipeModifier(GTRecipeModifiers.OC_NON_PERFECT)
                    .workableTieredHullModel(GTCEu.id("block/machines/miner"))
                    .tooltips(Component.empty().append(com.typeomega.lib.tooltip.TooltipIcon.MECHANIC.glyph())
                            .append(Component.translatable("typeomega.machine.entangled_miner.tooltip.0")),
                            Component.empty().append(com.typeomega.lib.tooltip.TooltipIcon.LOCK.glyph())
                                    .append(Component.translatable("typeomega.machine.entangled_miner.tooltip.1",
                                            MinerClaims.MAX_PER_VEIN)),
                            Component.empty()
                                    .append(tier >= EntangledMinerLogic.CROSS_DIMENSION_TIER ?
                                            com.typeomega.lib.tooltip.TooltipIcon.WIRELESS.glyph() :
                                            com.typeomega.lib.tooltip.TooltipIcon.LOCK.glyph())
                                    .append(Component.translatable(tier >= EntangledMinerLogic.CROSS_DIMENSION_TIER ?
                                            "typeomega.machine.entangled_miner.tooltip.any_dimension" :
                                            "typeomega.machine.entangled_miner.tooltip.same_dimension")))
                    .tooltips(GTMachineUtils.workableTiered(tier, GTValues.V[tier], GTValues.V[tier] * 64L,
                            TypeOmegaRecipeTypes.ENTANGLED_MINER, 0, true))
                    .register();
            com.typeomega.lib.tooltip.TooltipBorders.register(TypeOmegaMod.id(id),
                    com.typeomega.lib.tooltip.TooltipTheme.forTier(tier));
        }
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        // EN: The card is LV electronics: a circuit, a sensor-like crystal and paper, cheap enough to make dozens.
        // PT: O cartão é eletrônica LV: circuito, cristal e papel, barato o bastante para fazer dezenas.
        // ZH: 卡片为 LV 电子元件：电路、晶体与纸，足够便宜可批量制作。
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("vein_card"),
                TypeOmegaItems.VEIN_CARD.asStack(2),
                "PCP", "PQP", "PPP",
                'P', Items.PAPER,
                'C', CustomTags.LV_CIRCUITS,
                'Q', Items.QUARTZ);
        fragmentRecipes(provider);
        for (int tier : GTValues.tiersBetween(FIRST_TIER, LAST_TIER)) {
            VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id(ENTANGLED_MINER[tier].getName()),
                    ENTANGLED_MINER[tier].asStack(), "SES", "CMC", "WPW",
                    'S', GTCraftingComponents.SENSOR.get(tier),
                    'E', GTCraftingComponents.EMITTER.get(tier),
                    'C', GTCraftingComponents.CIRCUIT.get(tier),
                    'M', GTCraftingComponents.HULL.get(tier),
                    'W', GTCraftingComponents.CABLE.get(tier),
                    'P', GTCraftingComponents.MOTOR.get(tier));
        }
    }

    /**
     * EN: World Fragments: the "visit" path of D-354, made from blocks of each dimension. Collectors: LV and EV hulls.
     * PT: Fragmentos de Mundo: o caminho "visitar" da D-354, feitos com blocos de cada dimensão. Coletores: cascos LV e
     * EV.
     * ZH: 世界碎片：D-354 的"探访"路线，用各维度的方块制作。采集器：LV 与 EV 机壳。
     */
    private static void fragmentRecipes(Consumer<FinishedRecipe> provider) {
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("world_fragment_overworld"),
                TypeOmegaItems.WORLD_FRAGMENT_OVERWORLD.asStack(), "GSG", "DCD", "GSG",
                'G', Items.GRASS_BLOCK, 'S', Items.STONE, 'D', Items.DEEPSLATE, 'C', CustomTags.LV_CIRCUITS);
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("world_fragment_nether"),
                TypeOmegaItems.WORLD_FRAGMENT_NETHER.asStack(), "NBN", "SCS", "NQN",
                'N', Items.NETHERRACK, 'B', Items.BASALT, 'S', Items.SOUL_SAND, 'Q', Items.QUARTZ,
                'C', CustomTags.MV_CIRCUITS);
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("world_fragment_end"),
                TypeOmegaItems.WORLD_FRAGMENT_END.asStack(), "EPE", "PCP", "EPE",
                'E', Items.END_STONE, 'P', Items.ENDER_PEARL, 'C', CustomTags.EV_CIRCUITS);
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("fragment_collector"),
                FragmentCollectors.FRAGMENT_COLLECTOR.asStack(), "SCS", "MHM", "WCW",
                'S', GTCraftingComponents.SENSOR.get(GTValues.LV), 'C', CustomTags.LV_CIRCUITS,
                'M', GTCraftingComponents.MOTOR.get(GTValues.LV), 'H', GTCraftingComponents.HULL.get(GTValues.LV),
                'W', GTCraftingComponents.CABLE.get(GTValues.LV));
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("large_fragment_collector"),
                FragmentCollectors.LARGE_FRAGMENT_COLLECTOR.asStack(), "SCS", "FHF", "WCW",
                'S', GTCraftingComponents.SENSOR.get(GTValues.EV), 'C', CustomTags.EV_CIRCUITS,
                'F', FragmentCollectors.FRAGMENT_COLLECTOR.asStack(),
                'H', GTCraftingComponents.HULL.get(GTValues.EV), 'W', GTCraftingComponents.CABLE.get(GTValues.EV));
    }
}
