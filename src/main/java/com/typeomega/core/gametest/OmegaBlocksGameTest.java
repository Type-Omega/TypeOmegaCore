package com.typeomega.core.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.blocks.OmegaBlocks;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OmegaBlocksGameTest {

    private static final List<Block> OMEGA_BLOCKS = List.of(
            OmegaBlocks.OMEGA_STELLAR_CASING.get(),
            OmegaBlocks.OMEGA_DARK_MATTER_CASING.get(),
            OmegaBlocks.OMEGA_HYPERGLASS.get(),
            OmegaBlocks.OMEGA_STELLAR_COIL.get(),
            OmegaBlocks.OMEGA_VOID_HULL.get(),
            OmegaBlocks.OMEGA_PHOTONIC_CASING.get(),
            OmegaBlocks.OMEGA_HYPER_ALLOY_CASING.get(),
            OmegaBlocks.OMEGA_MATRIOSHKA_COMPUTRONIUM.get(),
            OmegaBlocks.OMEGA_SUBSTATION_CASING.get(),
            OmegaBlocks.OMEGA_TOKAMAK_CRYO_CASING.get(),
            OmegaBlocks.OMEGA_MICROWAVE_DISH_CASING.get());

    private OmegaBlocksGameTest() {}

    @GameTest(template = "qa_empty_5x5", batch = "omega_blocks")
    public static void omegaBlocksExistHaveLangAndDrop(GameTestHelper helper) {
        Map<String, String> enUs = loadLang("en_us");
        Map<String, String> ptBr = loadLang("pt_br");
        Map<String, String> zhCn = loadLang("zh_cn");

        for (Block block : OMEGA_BLOCKS) {
            String id = BuiltInRegistries.BLOCK.getKey(block).toString();
            String key = block.getDescriptionId();
            if (!enUs.containsKey(key) || !ptBr.containsKey(key) || !zhCn.containsKey(key)) {
                helper.fail("Missing lang key " + key + " for " + id);
                return;
            }
            LootParams.Builder lootParams = new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN,
                            Vec3.atCenterOf(helper.absolutePos(new net.minecraft.core.BlockPos(0, 1, 0))))
                    .withParameter(LootContextParams.TOOL, new ItemStack(Items.NETHERITE_PICKAXE));
            List<ItemStack> drops = block.defaultBlockState().getDrops(lootParams);
            if (drops.stream().noneMatch(s -> s.is(block.asItem()))) {
                helper.fail("Block " + id + " did not drop itself");
                return;
            }
        }
        helper.succeed();
    }

    private static Map<String, String> loadLang(String lang) {
        String path = "/assets/" + TypeOmegaMod.MOD_ID + "/lang/" + lang + ".json";
        try (var stream = OmegaBlocksGameTest.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing lang file: " + path);
            }
            return new Gson().fromJson(
                    new InputStreamReader(stream, StandardCharsets.UTF_8),
                    new TypeToken<Map<String, String>>() {}.getType());
        } catch (Exception e) {
            throw new RuntimeException("Failed to load " + path, e);
        }
    }
}
