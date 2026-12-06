package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Writes the first preview of some multiblocks to build/multiblock_shapes.json, for the isometric quest images
 * (modpack/tools/iso_render.py). Only runs in the development GameTest server.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class ShapeDumpGameTests {

    private static final List<String> MACHINES = List.of("gtceu:large_chemical_reactor",
            "gtceu:electric_blast_furnace", "gtceu:vacuum_freezer", "gtceu:distillation_tower", "gtceu:cracker",
            "gtceu:steel_large_boiler", "gtceu:large_steam_turbine", "typeomega:rocket_assembler", "gtceu:coke_oven",
            "gtna:greenhouse", "typeomega:national_dispatch_center", "typeomega:cosmodrome",
            "typeomega:tokamak_hv");

    private ShapeDumpGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "shape_dump", timeoutTicks = 20)
    public static void dumpMultiblockShapes(GameTestHelper h) throws Exception {
        JsonObject out = new JsonObject();
        // EN: -Ptypeomega.shapeDump=a:b,c:d adds machines to study (e.g. GTNA references) without editing the list.
        // PT: -Ptypeomega.shapeDump=a:b,c:d acrescenta máquinas para estudo (ex.: referências do GTNA) sem editar a
        // lista.
        // ZH: -Ptypeomega.shapeDump=a:b,c:d 可追加要研究的机器（如 GTNA 参考），无需修改列表。
        var ids = new java.util.LinkedHashSet<>(MACHINES);
        for (String extra : System.getProperty("typeomega.shapeDump", "").split(",")) {
            extra = extra.trim();
            if (extra.isBlank()) continue;
            // "@namespace" adds every multiblock of that mod (the website's wiki, D-482).
            if (extra.startsWith("@")) {
                String ns = extra.substring(1);
                for (var def : GTRegistries.MACHINES)
                    if (def instanceof MultiblockMachineDefinition && def.getId().getNamespace().equals(ns))
                        ids.add(def.getId().toString());
            } else ids.add(extra);
        }
        // EN: -Ptypeomega.shapeDumpBatch=k/n handles only slice k of n (1-based): all of @gtna at once ran out of
        // memory, because every matching shape stays cached. tools/dump_shapes.sh runs the slices one server each.
        // PT: -Ptypeomega.shapeDumpBatch=k/n trata só a fatia k de n (a partir de 1): o @gtna inteiro de uma vez
        // estourava a memória, porque toda forma calculada fica em cache. tools/dump_shapes.sh roda uma fatia por
        // servidor.
        // ZH: -Ptypeomega.shapeDumpBatch=k/n 只处理第 k 份（从 1 开始）：一次处理整个 @gtna 会内存溢出，因为所有匹配形状都被缓存。
        // tools/dump_shapes.sh 每个服务器运行一份。
        String[] batch = System.getProperty("typeomega.shapeDumpBatch", "1/1").split("/");
        int slice = Integer.parseInt(batch[0].trim()) - 1, slices = Integer.parseInt(batch[1].trim());
        Path dir = Path.of("..", "build", "multiblock_shapes");
        Files.createDirectories(dir);
        int index = -1;
        for (String id : ids) {
            if (++index % slices != slice) continue;
            if (!(GTRegistries.MACHINES.get(
                    new net.minecraft.resources.ResourceLocation(id)) instanceof MultiblockMachineDefinition multi))
                continue;
            var shapes = multi.getMatchingShapes();
            if (shapes.isEmpty()) continue;
            var blocks = shapes.get(0).getBlocks();
            // Megastructures have their own grids (typeomega_mega); skip shapes too big for a page.
            if ((long) blocks.length * blocks[0].length * blocks[0][0].length > 400_000) continue;
            JsonArray list = new JsonArray();
            for (int x = 0; x < blocks.length; x++)
                for (int y = 0; y < blocks[x].length; y++)
                    for (int z = 0; z < blocks[x][y].length; z++) {
                        var info = blocks[x][y][z];
                        if (info == null || info.getBlockState().isAir()) continue;
                        var state = info.getBlockState();
                        JsonArray entry = new JsonArray();
                        entry.add(x);
                        entry.add(y);
                        entry.add(z);
                        entry.add(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
                        entry.add(state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ?
                                state.getValue(BlockStateProperties.HORIZONTAL_FACING).getName() :
                                state.hasProperty(BlockStateProperties.FACING) ?
                                        state.getValue(BlockStateProperties.FACING).getName() : "");
                        list.add(entry);
                    }
            Files.writeString(dir.resolve(id.replace(':', '@') + ".json"), list.toString(), StandardCharsets.UTF_8);
        }
        try (var files = Files.list(dir)) {
            for (Path f : (Iterable<Path>) files.sorted()::iterator) {
                String name = f.getFileName().toString();
                out.add(name.substring(0, name.length() - 5).replace('@', ':'),
                        com.google.gson.JsonParser.parseString(Files.readString(f)));
            }
        }
        Files.writeString(Path.of("..", "build", "multiblock_shapes.json"), out.toString(), StandardCharsets.UTF_8);
        h.succeed();
    }
}
