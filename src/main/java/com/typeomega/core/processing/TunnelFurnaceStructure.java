package com.typeomega.core.processing;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.pattern.BlockPattern;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.pattern.TraceabilityPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;

import com.lowdragmc.lowdraglib.utils.BlockInfo;

import net.minecraft.core.Direction;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/** A / D-572: x right as seen by a player, y up, z from the control face into the furnace. */
final class TunnelFurnaceStructure {

    private TunnelFurnaceStructure() {}

    // EN: Front to rear, bottom to top, viewer's left to right. Only h (behind the glass) must stay empty.
    // PT: Frente a fundo, piso ao teto, esquerda à direita de quem olha. Só h (atrás do vidro) exige ar.
    // ZH: 从前向后、从下向上，横行按观察者的左到右排列。只有玻璃后的 h 位必须留空。
    private static final String[][] AISLES = {
            { ".................", ".......A@A.......", ".......AAA.......", ".................", ".................",
                    ".................", "................." },
            { "AAAAAA.AAA.AAAAAA", ".AAAAAAAAAAAAAAA.", "..A....AAA....A..", "..A...........A..", "..A...........A..",
                    ".................", "................." },
            { "AAAAAA.AAA.AAAAAA", ".AEEEEEEEEEEEEEA.", "iEEEAEEEAEEEAEEEo", "EEEKAVVVAVVVAKEEE", "AAKEAVVVAVVVAEKAA",
                    "...AAEEEAEEEAA...", ".....AAAAAAA....." },
            { "AAAAAA.AAA.AAAAAA", ".AEEEEEEEEEEEEEA.", "EEEEEEEEEEEEEEEEE", "EEEK.hhh.hhh.KEEE", "AAKEEhhh.hhhEEKAA",
                    ".K.EEEEEEEEEEE.K.", ".....EEEEEEE....." },
            { "AAAAAA.AAA.AAAAAA", ".AEEEEEEEEEEEEEA.", "EEEEEEEEEEEEEEEEE", "EEEK.........KEEE", "AAKEE.......EEKAA",
                    ".K.EEEEEEEEEEE.K.", ".....EEEEEEE....." },
            { "AAAAAA.AAA.AAAAAA", ".AEEEEEEEEEEEEEA.", "EEEEAEEEAEEEAEEEE", "EEEKAKKKAKKKAKEEE", "AAKEAKKKAKKKAEKAA",
                    "...AAEEEAEEEAA...", ".....AAAAAAA....." },
            { "AAAAAA.AAA.AAAAAA", ".AAAAAAAAAAAAAAA.", "..A...........A..", "..A...........A..", "..A...........A..",
                    ".................", "................." },
            { ".................", "..e.....m.....p..", ".................", ".................", ".................",
                    ".................", "................." },
    };

    static BlockPattern pattern(MultiblockMachineDefinition def, TraceabilityPredicate casing) {
        var pattern = FactoryBlockPattern.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.BACK);
        for (var aisle : AISLES) pattern.aisle(aisle);
        for (char seat : "Aioemp".toCharArray()) pattern.where(seat, casing);
        return pattern.where('@', Predicates.controller(blocks(def.getBlock())))
                .where('E', blocks(GTBlocks.CASING_PRIMITIVE_BRICKS.get()))
                .where('K', blocks(GTBlocks.CASING_COKE_BRICKS.get()))
                .where('V', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                .where('h', Predicates.air())
                .where('.', Predicates.any())
                .build();
    }

    /** The JEI page shows a usable LV configuration, not arbitrary hatches picked from global predicates. */
    static MultiblockShapeInfo preview(MultiblockMachineDefinition def) {
        var steel = BlockInfo.fromBlockState(GTBlocks.CASING_STEEL_SOLID.getDefaultState());
        var brick = BlockInfo.fromBlockState(GTBlocks.CASING_PRIMITIVE_BRICKS.getDefaultState());
        var coke = BlockInfo.fromBlockState(GTBlocks.CASING_COKE_BRICKS.getDefaultState());
        var glass = BlockInfo.fromBlockState(GTBlocks.CASING_TEMPERED_GLASS.getDefaultState());
        int w = AISLES[0][0].length(), h = AISLES[0].length, d = AISLES.length;
        var result = new BlockInfo[w][h][d];
        for (int z = 0; z < d; z++)
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++)
                    result[w - 1 - x][y][z] = switch (AISLES[z][y].charAt(x)) {
                        case '@' -> machine(def, Direction.NORTH);
                        case 'i' -> machine(GTMachines.ITEM_IMPORT_BUS[GTValues.LV], Direction.EAST);
                        case 'o' -> machine(GTMachines.ITEM_EXPORT_BUS[GTValues.LV], Direction.WEST);
                        case 'e' -> machine(GTMachines.ENERGY_INPUT_HATCH[GTValues.LV], Direction.SOUTH);
                        case 'm' -> machine(GTMachines.MAINTENANCE_HATCH, Direction.SOUTH);
                        case 'A', 'p' -> steel;
                        case 'E' -> brick;
                        case 'K' -> coke;
                        case 'V' -> glass;
                        case '.', 'h' -> BlockInfo.EMPTY;
                        default -> throw new IllegalStateException("Unknown tunnel furnace cell");
                    };
        return new MultiblockShapeInfo(result);
    }

    private static BlockInfo machine(MachineDefinition def, Direction facing) {
        var block = (IMachineBlock) def.getBlock();
        return BlockInfo
                .fromBlockState(block.self().defaultBlockState().setValue(block.getRotationState().property, facing));
    }
}
