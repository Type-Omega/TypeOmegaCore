package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.recipe.modifier.ModifierFunction;
import com.gregtechceu.gtceu.common.data.GTBlocks;

import net.minecraft.world.level.block.Blocks;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaRecipeTypes;
import com.typeomega.core.mega.TypeOmegaMegastructures;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/**
 * Apia-Core shape: a 13 × 11 × 13 dome. Titanium casing base (hatches go there), a closed moss core with no
 * flowers, and a shell of one tiered borosilicate glass whose tier caps the Energy Hatches.
 */
public final class ApiaCoreStructure {

    /** Same key as GTNA's {@code GTNAGlassTiers.KEY}; a literal so the class loads without GTNA. */
    public static final String GLASS_KEY = "gtna_glass_tier";
    public static final int SIZE = 13, HEIGHT = 11;

    private ApiaCoreStructure() {}

    /** Aisles front to back, rows bottom to top: C casing, @ controller, S soil, G glass, . anything. */
    static String[][] shape() {
        String[][] aisles = new String[SIZE][HEIGHT];
        for (int z = 0; z < SIZE; z++)
            for (int y = 0; y < HEIGHT; y++) {
                var row = new StringBuilder();
                for (int x = 0; x < SIZE; x++) row.append(cell(x, y, z));
                aisles[z][y] = row.toString();
            }
        // GTCEu convention (EBF): the controller sits in the last aisle.
        String row = aisles[SIZE - 1][1];
        aisles[SIZE - 1][1] = row.substring(0, SIZE / 2) + '@' + row.substring(SIZE / 2 + 1);
        return aisles;
    }

    private static boolean disc(int x, int z) {
        double dx = x - SIZE / 2, dz = z - SIZE / 2;
        return dx * dx + dz * dz <= 6.4 * 6.4;
    }

    private static boolean dome(int x, int y, int z) {
        if (y < 2 || y >= HEIGHT) return false;
        double dx = x - SIZE / 2, dz = z - SIZE / 2, dy = (y - 2) / 8.5;
        return (dx * dx + dz * dz) / (6.4 * 6.4) + dy * dy <= 1;
    }

    private static char cell(int x, int y, int z) {
        if (y == 0) return disc(x, z) ? 'C' : '.';
        if (y == 1) {
            if (!disc(x, z)) return '.';
            boolean edge = !disc(x - 1, z) || !disc(x + 1, z) || !disc(x, z - 1) || !disc(x, z + 1);
            return edge ? 'C' : 'S';
        }
        if (!dome(x, y, z)) return '.';
        boolean shell = !dome(x - 1, y, z) || !dome(x + 1, y, z) || !dome(x, y, z - 1) || !dome(x, y, z + 1) ||
                !dome(x, y + 1, z);
        return shell ? 'G' : '.';
    }

    private static TraceabilityPredicate glass() {
        // EN: The glass tier caps the Energy Hatches; without GTNA only laminated glass (EV) is accepted.
        // PT: O tier do vidro limita as Energy Hatches; sem GTNA só o vidro laminado (EV) é aceito.
        // ZH: 玻璃等级限制能源仓；未加载 GTNA 时仅接受夹层玻璃（EV）。
        return TypeOmegaMegastructures.gtna() ? com.raishxn.gtna.common.data.multiblock.GTNAGlassTiers.glass() :
                blocks(GTBlocks.CASING_LAMINATED_GLASS.get());
    }

    public static final MultiblockMachineDefinition APIA_CORE = TypeOmegaMod.REGISTRATE
            .multiblock("apia_core", ApiaCoreMachine::new)
            .langValue("Industrial Apiary Dome (Apia-Core)")
            .rotationState(RotationState.NON_Y_AXIS)
            .recipeType(TypeOmegaRecipeTypes.INDUSTRIAL_APIARY)
            // The colony runs on its own 200-tick cycle, never through the apiary recipes.
            .recipeModifier((machine, recipe) -> ModifierFunction.NULL)
            .appearanceBlock(GTBlocks.CASING_TITANIUM_STABLE)
            .pattern(def -> {
                var b = FactoryBlockPattern.start();
                for (String[] aisle : shape()) b.aisle(aisle);
                return b.where('@', Predicates.controller(blocks(def.getBlock())))
                        .where('C', blocks(GTBlocks.CASING_TITANIUM_STABLE.get()).setMinGlobalLimited(60)
                                .or(Predicates.autoAbilities(def.getRecipeTypes()))
                                .or(Predicates.autoAbilities(true, false, false))
                                .or(Predicates.abilities(PartAbility.COMPUTATION_DATA_RECEPTION)
                                        .setMaxGlobalLimited(1)))
                        .where('S', blocks(Blocks.MOSS_BLOCK))
                        .where('G', glass())
                        .where('.', Predicates.any())
                        .build();
            })
            .workableCasingModel(GTCEu.id("block/casings/solid/machine_casing_stable_titanium"),
                    GTCEu.id("block/multiblock/large_chemical_reactor"))
            .tooltipBuilder(com.typeomega.core.data.TypeOmegaTooltips.lazy("apia_core"))
            .register();

    public static void init() {
        ApiaCoreTooltips.register();
    }
}
