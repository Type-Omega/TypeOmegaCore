package com.typeomega.core.processing;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.block.IMachineBlock;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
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
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.config.ConfigHolder;

import com.lowdragmc.lowdraglib.utils.BlockInfo;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;

import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;

/** R01 layouts: a separate, authored block grid and outward-facing service layout for each factory. */
record PlusFactoryStructure(Map<String, String> facings, String[][] aisles) {

    static PlusFactoryStructure read(String id) {
        var path = "/data/typeomega/multiblock/plus/" + id + ".json";
        var stream = PlusFactoryStructure.class.getResourceAsStream(path);
        if (stream == null) throw new IllegalStateException("Missing Plus factory layout " + path);
        try (var in = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            return new Gson().fromJson(in, PlusFactoryStructure.class);
        } catch (IOException e) {
            throw new UncheckedIOException(path, e);
        }
    }

    private static Block material(char symbol) {
        return switch (symbol) {
            case 'A' -> GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get();
            case 'S' -> GTBlocks.CASING_STEEL_SOLID.get();
            case 'G' -> GTBlocks.CASING_STEEL_GEARBOX.get();
            case 'T' -> GTBlocks.CASING_STEEL_PIPE.get();
            case 'Y' -> GTBlocks.YELLOW_STRIPES_BLOCK_A.get();
            case 'V' -> GTBlocks.CASING_TEMPERED_GLASS.get();
            case 'Q' -> GTBlocks.CASING_GRATE.get();
            case 'M' -> GTBlocks.MACHINE_CASING_MV.get();
            case 'R' -> ChemicalHelper.getBlock(TagPrefix.frameGt, GTMaterials.Steel);
            case 'O' -> GTBlocks.LAMPS.get(DyeColor.CYAN).get();
            case 'K' -> GTBlocks.LAMPS.get(DyeColor.LIME).get();
            default -> throw new IllegalArgumentException("Unknown Plus factory material " + symbol);
        };
    }

    BlockPattern pattern(MultiblockMachineDefinition def, TraceabilityPredicate casing) {
        var p = FactoryBlockPattern.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.BACK);
        for (var aisle : aisles) p.aisle(aisle);
        // EN: All interchangeable seats contribute to ONE global minimum of 60 frostproof casings.
        // PT: Todos os assentos flexíveis contam para um só mínimo de 60 cascos resistentes ao frio.
        // ZH: 全部可替换仓位共用一个下限，至少保留 60 个防霜机壳。
        p.where('A', casing);
        for (String key : facings.keySet()) {
            if (!key.equals("@")) p.where(key.charAt(0), casing);
        }
        for (char s : "SGTYVQMROK".toCharArray()) p.where(s, blocks(material(s)));
        return p.where('@', Predicates.controller(blocks(def.getBlock())))
                .where('h', Predicates.air()).where('.', Predicates.any()).build();
    }

    private BlockInfo example(MultiblockMachineDefinition def, char s) {
        if (s == 'h' || s == '.') return BlockInfo.EMPTY;
        if (s == 'r' || (s == 'm' && !ConfigHolder.INSTANCE.machines.enableMaintenance))
            return BlockInfo.fromBlockState(material('A').defaultBlockState());
        String normal = facings.get(String.valueOf(s));
        if (normal == null) return BlockInfo.fromBlockState(material(s).defaultBlockState());
        MachineDefinition part = switch (s) {
            case '@' -> def;
            case 'i' -> GTMachines.ITEM_IMPORT_BUS[GTValues.MV];
            case 'o' -> GTMachines.ITEM_EXPORT_BUS[GTValues.MV];
            case 'f', 'q' -> GTMachines.FLUID_IMPORT_HATCH[GTValues.MV];
            case 'u' -> GTMachines.FLUID_EXPORT_HATCH[GTValues.MV];
            case 'e' -> GTMachines.ENERGY_INPUT_HATCH[GTValues.MV];
            case 'm' -> GTMachines.MAINTENANCE_HATCH;
            default -> throw new IllegalArgumentException("Unknown Plus factory port " + s);
        };
        var block = (IMachineBlock) part.getBlock();
        Direction dir = Direction.byName(normal);
        if (dir == null || !dir.getAxis().isHorizontal())
            throw new IllegalArgumentException("Invalid service face " + normal);
        return BlockInfo.fromBlockState(block.self().defaultBlockState()
                .setValue(block.getRotationState().property, dir));
    }

    MultiblockShapeInfo preview(MultiblockMachineDefinition def) {
        int width = aisles[0][0].length(), height = aisles[0].length, depth = aisles.length;
        var cells = new BlockInfo[width][height][depth];
        var palette = new HashMap<Character, BlockInfo>();
        for (int z = 0; z < depth; z++)
            for (int y = 0; y < height; y++)
                for (int x = 0; x < width; x++) {
                    // EN: Facing north, the observer's right is west, just as in the factory pattern.
                    // PT: Com a frente ao norte, a direita de quem olha é oeste, como no pattern.
                    // ZH: 主控朝北时，观察者右手侧为西，和正式结构方向一致。
                    char s = aisles[z][y].charAt(x);
                    cells[width - 1 - x][y][z] = palette.computeIfAbsent(s, c -> example(def, c));
                }
        return new MultiblockShapeInfo(cells);
    }
}
