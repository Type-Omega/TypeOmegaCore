package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.route.NetherGate;

/** Overworld quartzite/certus and zinc/antimony veins, and the Nether closed until Mars (D-453). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class OverworldVeinGameTests {

    private OverworldVeinGameTests() {}

    private static void assertOverworldVein(GameTestHelper h, String id,
                                            com.gregtechceu.gtceu.api.data.chemical.material.Material... mats) {
        var vein = GTRegistries.ORE_VEINS.get(TypeOmegaMod.id(id));
        h.assertTrue(vein != null, id + " is registered");
        var materials = vein.veinGenerator().getAllMaterials();
        for (var m : mats) h.assertTrue(materials.contains(m), id + " has " + m + ": " + materials);
        var plains = h.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
                .getHolderOrThrow(Biomes.PLAINS);
        h.assertTrue(vein.biomes().get().contains(plains), id + " generates in Overworld biomes");
    }

    @GameTest(template = "qa_empty_5x5", batch = "veins", timeoutTicks = 20)
    public static void certusVeinInTheOverworld(GameTestHelper h) {
        assertOverworldVein(h, "certus_quartz_vein_ow", GTMaterials.Quartzite, GTMaterials.CertusQuartz);
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "veins", timeoutTicks = 20)
    public static void zincAntimonyVeinInTheOverworld(GameTestHelper h) {
        assertOverworldVein(h, "sphalerite_stibnite_vein_ow", GTMaterials.Sphalerite, GTMaterials.Stibnite);
        h.succeed();
    }

    /** Negative first: a fresh player cannot use the Nether; landing on the Moon does not open it, Mars does. */
    @GameTest(template = "qa_empty_5x5", batch = "veins", timeoutTicks = 20)
    public static void netherOpensOnlyAfterMars(GameTestHelper h) {
        var player = h.makeMockPlayer();
        h.assertFalse(NetherGate.opened(player), "the Nether is closed for a new player");
        var moon = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                new net.minecraft.resources.ResourceLocation("ad_astra", "moon"));
        NetherGate.onChangedDimension(new PlayerEvent.PlayerChangedDimensionEvent(player, Level.OVERWORLD, moon));
        h.assertFalse(NetherGate.opened(player), "the Moon is still Type 0");
        var mars = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                new net.minecraft.resources.ResourceLocation("ad_astra", "mars"));
        NetherGate.onChangedDimension(new PlayerEvent.PlayerChangedDimensionEvent(player, moon, mars));
        h.assertTrue(NetherGate.opened(player), "landing on Mars opens Type I and the Nether");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "veins", timeoutTicks = 20)
    public static void netherTimeByImplantTier(GameTestHelper h) {
        h.assertTrue(NetherGate.limitSeconds(0) == 0, "no implant set: the Nether is off limits");
        h.assertTrue(NetherGate.limitSeconds(1) == 30 * 60, "tier 1 set: 30 minutes");
        h.assertTrue(NetherGate.limitSeconds(2) < 0 && NetherGate.limitSeconds(4) < 0, "tier 2 and up: no limit");
        var player = h.makeMockPlayer();
        NetherGate.second(player, true, 1);
        NetherGate.second(player, true, 1);
        h.assertTrue(NetherGate.heat(player) == 2, "heat builds up in the Nether: " + NetherGate.heat(player));
        NetherGate.second(player, false, 1);
        h.assertTrue(NetherGate.heat(player) == 1, "heat drains outside at the same rate");
        NetherGate.second(player, true, 2);
        h.assertTrue(NetherGate.heat(player) == 1, "a tier 2 set builds no heat");
        player.getPersistentData().putInt(NetherGate.HEAT, NetherGate.TIER_ONE_SECONDS);
        h.assertTrue(NetherGate.second(player, true, 1) == 0, "past the limit the heat burns");
        h.assertTrue(NetherGate.second(player, true, 0) == 0, "a set of tier 0 burns at once");
        h.succeed();
    }

    /** D-545: every vein, GTCEu's included, is 50-58 blocks and 0.5 dense. */
    @GameTest(template = "qa_empty_5x5", batch = "veins", timeoutTicks = 20)
    public static void allVeinsAreScaledUp(GameTestHelper h) {
        int n = 0;
        for (var vein : GTRegistries.ORE_VEINS) {
            var id = GTRegistries.ORE_VEINS.getKey(vein);
            h.assertTrue(vein.clusterSize().getMinValue() == 50 && vein.clusterSize().getMaxValue() == 58,
                    id + " cluster is 50-58: " + vein.clusterSize());
            h.assertTrue(vein.density() == 0.5f, id + " density is 0.5: " + vein.density());
            n++;
        }
        h.assertTrue(n > 20, "GTCEu veins are present too: " + n);
        h.succeed();
    }
}
