package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;

import com.lowdragmc.lowdraglib.utils.BlockInfo;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import java.util.List;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/** Author's three co-located R03 grids, sharing all occupied positions and the same twelve service ports. */
public final class TokamakStructure {

    static final String STAGES = "typeomega:tokamak_r03_stage_mask";
    private static final String[] SUBSTITUTIONS = { "SCH", "BCT", "CXX", "CCX" };

    private TokamakStructure() {}

    private static Block material(char symbol) {
        return switch (symbol) {
            case 'B' -> GTBlocks.BRONZE_HULL.get();
            case 'C' -> GTBlocks.CASING_STAINLESS_CLEAN.get();
            case 'H' -> TypeZeroBlocks.NEUTRON_SHIELD_CASING.get();
            case 'L' -> TypeZeroBlocks.LITHIUM_BREEDING_BLANKET.get();
            case 'R' -> GTBlocks.CASING_STEEL_PIPE.get();
            case 'S' -> GTBlocks.CASING_STEEL_SOLID.get();
            case 'T' -> GTBlocks.CASING_TITANIUM_STABLE.get();
            case 'X' -> TypeZeroBlocks.TOKAMAK_MAGNET_COIL.get();
            default -> throw new IllegalArgumentException("Unknown R03 material " + symbol);
        };
    }

    private static TraceabilityPredicate stageRule(String substitution) {
        var choices = substitution.chars().mapToObj(c -> material((char) c)).toArray(Block[]::new);
        var candidates = java.util.Arrays.stream(choices).distinct()
                .map(b -> BlockInfo.fromBlockState(b.defaultBlockState())).toArray(BlockInfo[]::new);
        return new TraceabilityPredicate(cell -> {
            int mask = 0;
            var state = cell.getBlockState();
            for (int s = 0; s < 3; s++) if (state.is(choices[s])) mask |= 1 << s;
            var context = cell.getMatchContext();
            mask &= context.getOrDefault(STAGES, 7);
            if (mask == 0) return false;
            context.set(STAGES, mask);
            return true;
        }, () -> candidates);
    }

    static BlockPattern pattern(MultiblockMachineDefinition def) {
        var b = FactoryBlockPattern.start();
        for (var aisle : Tokamak.AISLES) b.aisle(aisle);
        for (char ch : "CHLRSTX".toCharArray()) b.where(ch, blocks(material(ch)));
        for (int i = 0; i < 4; i++) b.where((char) ('1' + i), stageRule(SUBSTITUTIONS[i]));
        var energy = Predicates.abilities(PartAbility.INPUT_ENERGY).setMinGlobalLimited(1).setMaxGlobalLimited(2);
        var service = blocks(material('H'))
                .or(blocks(GTMachines.ENERGY_OUTPUT_HATCH[GTValues.HV].getBlock()).setExactLimit(Tokamak.DYNAMOS))
                .or(energy).or(Predicates.autoAbilities(def.getRecipeTypes(), false, false, true, false, true, true))
                .or(Predicates.autoAbilities(true, false, false));
        for (char ch = 'a'; ch <= 'l'; ch++) b.where(ch, service);
        return b.where('K', Predicates.controller(blocks(def.getBlock())))
                .where('E', blocks(material('H')).or(energy)).where('.', Predicates.air()).where('_', Predicates.any())
                .build();
    }

    private static MachineDefinition port(char ch) {
        return switch (ch) {
            case 'a', 'b', 'c' -> GTMachines.FLUID_IMPORT_HATCH[GTValues.HV];
            case 'd' -> GTMachines.ITEM_IMPORT_BUS[GTValues.HV];
            case 'e' -> GTMachines.ENERGY_INPUT_HATCH[GTValues.HV];
            case 'f' -> GTMachines.MAINTENANCE_HATCH;
            case 'g', 'h', 'i', 'j' -> GTMachines.ENERGY_OUTPUT_HATCH[GTValues.HV];
            case 'k', 'l' -> GTMachines.FLUID_EXPORT_HATCH[GTValues.HV];
            default -> throw new IllegalArgumentException("Unknown R03 port " + ch);
        };
    }

    public static List<MultiblockShapeInfo> previews(MultiblockMachineDefinition def) {
        return List.of(preview(def, 1), preview(def, 2), preview(def, 3));
    }

    private static MultiblockShapeInfo preview(MultiblockMachineDefinition def, int stage) {
        var grid = new BlockInfo[41][28][47];
        var palette = new java.util.HashMap<Character, BlockInfo>();
        for (char ch : "._KESHCLRTX1234abcdefghijkl".toCharArray()) {
            if (ch == '.' || ch == '_') palette.put(ch, BlockInfo.EMPTY);
            else if (ch == 'K' || ch >= 'a' && ch <= 'l') {
                var machine = (IMachineBlock) (ch == 'K' ? def : port(ch)).getBlock();
                palette.put(ch, BlockInfo.fromBlockState(machine.self().defaultBlockState()
                        .setValue(machine.getRotationState().property, Direction.NORTH)));
            } else {
                char mat = ch == 'E' ? 'H' : ch >= '1' && ch <= '4' ? SUBSTITUTIONS[ch - '1'].charAt(stage - 1) : ch;
                palette.put(ch, BlockInfo.fromBlockState(material(mat).defaultBlockState()));
            }
        }
        for (int z = 0; z < 47; z++)
            for (int y = 0; y < 28; y++)
                for (int x = 0; x < 41; x++) grid[40 - x][y][46 - z] = palette.get(Tokamak.AISLES[z][y].charAt(x + 2));
        return new MultiblockShapeInfo(grid);
    }
}
