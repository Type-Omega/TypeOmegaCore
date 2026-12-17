package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.recipe.GTRecipeSerializer;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;

import net.minecraft.core.registries.BuiltInRegistries;

import com.typeomega.core.TypeOmegaMod;

import static com.lowdragmc.lowdraglib.gui.texture.ProgressTexture.FillDirection.LEFT_TO_RIGHT;

public final class TypeOmegaRecipeTypes {

    /**
     * Industrial Apiary (D-259): a caged Productive Bees bee is a catalyst item, combs come out. The pack's
     * KubeJS adds the species; no bee entity ever exists in the world.
     */
    public static final GTRecipeType INDUSTRIAL_APIARY = register("industrial_apiary")
            .setMaxIOSize(2, 6, 1, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.CHEMICAL);

    /**
     * // EN: Reaction Furnace (D-547): solids and a gas at high heat with a gas out (roasting, thermal reduction).
     * // PT: Forno de Reação (D-547): sólidos e um gás em alta temperatura, com gás na saída (ustulação, redução).
     * // ZH: 反应炉（D-547）：固体与气体在高温下反应并产出气体（焙烧、热还原）。
     */
    public static final GTRecipeType REACTION_FURNACE = register("reaction_furnace")
            .setMaxIOSize(3, 3, 1, 1)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARC_FURNACE, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.FURNACE);

    /**
     * // EN: Orbital Bio-Synthesis (D-535): orbital polymers, resins and mutagens from Biomass and gases;
     * // EN: replaces the retired Seed Analyzer (Agronomica archived, D-392).
     * // PT: Biossíntese Orbital (D-535): polímeros, resinas e mutagênicos orbitais a partir de Biomassa e gases;
     * // PT: substitui o Seed Analyzer aposentado (Agronomica arquivada, D-392).
     * // ZH: 轨道生物合成（D-535）：由生物质与气体合成轨道聚合物、树脂与诱变剂；替代退役的种子分析仪（D-392）。
     */
    public static final GTRecipeType ORBITAL_BIO_SYNTHESIS = register("orbital_bio_synthesis",
            GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(3, 4, 2, 1)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.CHEMICAL);

    /**
     * // EN: Stellar Nucleosynthesis (D-535): corona-heat synthesis in the Stellar Hoop above 10^5 K.
     * // PT: Nucleossíntese Estelar (D-535): síntese pelo calor da coroa no Stellar Hoop acima de 10^5 K.
     * // ZH: 恒星核合成（D-535）：在日冕环 10^5 K 以上日冕热能中进行的核合成。
     */
    public static final GTRecipeType STELLAR_NUCLEOSYNTHESIS = register("stellar_nucleosynthesis",
            GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(2, 2, 3, 2)
            .setEUIO(IO.IN)
            .addDataInfo(data -> com.lowdragmc.lowdraglib.utils.LocalizationUtils.format("gtceu.recipe.temperature",
                    com.gregtechceu.gtceu.utils.FormattingUtil.formatTemperature(data.getInt("ebf_temp"))))
            .setProgressBar(GuiTextures.PROGRESS_BAR_FUSION, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.ARC);

    /**
     * // EN: Quantum Computation (D-535): thought-cycle matrices materialised by Precursor Science Nexus (phase 3+).
     * // PT: Computação Quântica (D-535): matrizes de ciclos de pensamento materializadas no Nexus Científico (fase
     * 3+).
     * // ZH: 量子计算（D-535）：先驱科学枢纽（第3阶段+）将思维周期矩阵实体化。
     */
    public static final GTRecipeType QUANTUM_COMPUTATION = register("quantum_computation", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(4, 1, 2, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.SCIENCE);

    /**
     * // EN: Causal Inversion (D-535): Birch World negative-duration syntheses booked as causal debt.
     * // PT: Inversão Causal (D-535): sínteses de duração negativa do Birch World lançadas em dívida causal.
     * // ZH: 因果反转（D-535）：桦木世界的负工时合成，EU 计入因果债务。
     */
    public static final GTRecipeType CAUSAL_INVERSION = register("causal_inversion", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(4, 2, 2, 1)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.SCIENCE);

    /**
     * // EN: Cryo-Fissile Reactor (EV-IV): stackable-cell nuclear fission + isotope breeding.
     * // PT: Reator Criofíssil (EV-IV): fissão nuclear com células empilháveis + irradiação de isótopos.
     * // ZH: 低温裂变反应堆（EV-IV）：可堆叠冷却单元核裂变与同位素增殖。
     */
    public static final GTRecipeType FISSION_CRYO = register("fission_cryo", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(3, 3, 1, 2)
            .setEUIO(IO.OUT)
            .setProgressBar(GuiTextures.PROGRESS_BAR_FUSION, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.TURBINE);

    /**
     * // EN: Negentropy Harvest (D-535): quasar lensing recipes displaying QSO's conversion into ordered matter.
     * // PT: Colheita de Negentropia (D-535): receitas do feixe de quasar que mostram a conversão no QSO.
     * // ZH: 负熵采集（D-535）：类星体湮灭炮光束将秩序物质凝结为结晶的配方。
     */
    public static final GTRecipeType NEGENTROPY_HARVEST = register("negentropy_harvest", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(1, 1, 2, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.ARC);

    /** Mutation Chamber (D-271): two caged parents (kept) turn a caged vanilla bee into a new species. */
    public static final GTRecipeType MUTATION_CHAMBER = register("mutation_chamber")
            .setMaxIOSize(5, 1, 2, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.SCIENCE);

    /** Entangled Miner (D-310): the recipe is built per operation from the Vein Card (custom logic). */
    public static final GTRecipeType ENTANGLED_MINER = register("entangled_miner")
            .setMaxIOSize(1, 4, 0, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.MINER);

    /**
     * Fragment Collectors (D-362, D-363): the recipe is built per cycle from the World Fragment (custom logic).
     */
    public static final GTRecipeType FRAGMENT_COLLECTOR = register("fragment_collector", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(2, 16, 0, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.MINER);

    /** Ore Processing Plant (D-366): raw ore to final dusts in one step. */
    public static final GTRecipeType ORE_PROCESSING_PLANT = register("ore_processing_plant", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(1, 3, 1, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_MACERATE, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.MACERATOR);

    /** Rocket Assembler (D-274): Ad Astra rocket parts and GT components become a rocket. */
    public static final GTRecipeType ROCKET_ASSEMBLY = register("rocket_assembly", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(9, 1, 1, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.ASSEMBLER);

    /** National Dispatch Center (D-390, D-419): programs the grid transponders of the team's wireless hatches. */
    public static final GTRecipeType GRID_DISPATCH = register("grid_dispatch", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(4, 1, 0, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.ELECTROLYZER);

    /** Cosmodrome (D-390, D-420): mission control launches probes and returns their survey data. */
    public static final GTRecipeType MISSION_CONTROL = register("mission_control", GTRecipeTypes.MULTIBLOCK)
            .setMaxIOSize(2, 1, 1, 0)
            .setEUIO(IO.IN)
            .setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.SCIENCE);

    /** HV Tokamak (D-379, D-390): D-T and D-He3 fusion, EU straight out of the dynamo hatches. */
    public static final GTRecipeType TOKAMAK_FUSION = register("tokamak_fusion", GTRecipeTypes.GENERATOR)
            .setMaxIOSize(1, 0, 3, 3)
            .setEUIO(IO.OUT)
            .setProgressBar(GuiTextures.PROGRESS_BAR_FUSION, LEFT_TO_RIGHT)
            .setSound(GTSoundEntries.ARC);

    static {
        // EN: Illustrated screen (D-435): the torus with the fuel placed in the drawing.
        // PT: Tela ilustrada (D-435): o toroide com o combustível posicionado no desenho.
        // ZH: 图解界面（D-435）：环形装置，燃料槽位画在插图中。
        TOKAMAK_FUSION.setRecipeUI(com.typeomega.core.mega.typezero.TokamakScreen.recipeUI(TOKAMAK_FUSION));
        com.typeomega.core.data.recipeui.CoreRecipeScreens.init();
    }

    private TypeOmegaRecipeTypes() {}

    public static void init() {}

    private static GTRecipeType register(String name) {
        return register(name, GTRecipeTypes.ELECTRIC);
    }

    private static GTRecipeType register(String name, String group) {
        GTRecipeType type = new GTRecipeType(TypeOmegaMod.id(name), group);
        GTRegistries.register(BuiltInRegistries.RECIPE_TYPE, type.registryName, type);
        GTRegistries.register(BuiltInRegistries.RECIPE_SERIALIZER, type.registryName, new GTRecipeSerializer());
        GTRegistries.RECIPE_TYPES.register(type.registryName, type);
        return type;
    }
}
