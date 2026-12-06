package com.typeomega.core.mega.blocks;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GlassBlock;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.typeomega.core.TypeOmegaMod;

/**
 * Omega casings and glasses for Stellaris-ported megastructures and Type 0 support structures.
 * Textures live under {@code textures/block/casing/} and {@code textures/block/glass/}.
 */
public final class OmegaBlocks {

    // Stellaris-ported megastructure casings & glasses
    public static final BlockEntry<Block> OMEGA_STELLAR_CASING = casing("omega_stellar_casing",
            "Omega Stellar Casing");
    public static final BlockEntry<Block> OMEGA_DARK_MATTER_CASING = glowingCasing("omega_dark_matter_casing",
            "Omega Dark Matter Casing", 10);
    public static final BlockEntry<GlassBlock> OMEGA_HYPERGLASS = glass("omega_hyperglass",
            "Omega Hyperglass");
    public static final BlockEntry<Block> OMEGA_STELLAR_COIL = glowingCasing("omega_stellar_coil",
            "Omega Stellar Coil", 12);
    public static final BlockEntry<Block> OMEGA_VOID_HULL = casing("omega_void_hull",
            "Omega Void Hull");
    public static final BlockEntry<Block> OMEGA_PHOTONIC_CASING = glowingCasing("omega_photonic_casing",
            "Omega Photonic Casing", 11);
    public static final BlockEntry<Block> OMEGA_HYPER_ALLOY_CASING = casing("omega_hyper_alloy_casing",
            "Omega Hyper-Alloy Casing");
    public static final BlockEntry<Block> OMEGA_MATRIOSHKA_COMPUTRONIUM = glowingCasing(
            "omega_matrioshka_computronium", "Omega Matrioshka Computronium", 10);

    // Type 0 support casings
    public static final BlockEntry<Block> OMEGA_SUBSTATION_CASING = casing("omega_substation_casing",
            "Omega Substation Casing");
    public static final BlockEntry<Block> OMEGA_TOKAMAK_CRYO_CASING = casing("omega_tokamak_cryo_casing",
            "Omega Tokamak Cryo Casing");
    public static final BlockEntry<Block> OMEGA_MICROWAVE_DISH_CASING = casing("omega_microwave_dish_casing",
            "Omega Microwave Dish Casing");

    private OmegaBlocks() {}

    private static BlockEntry<Block> casing(String id, String name) {
        return TypeOmegaMod.REGISTRATE.block(id, Block::new)
                .lang(name)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false))
                .addLayer(() -> RenderType::solid)
                .exBlockstate(GTModels.cubeAllModel(TypeOmegaMod.id("block/casing/" + id)))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .item(BlockItem::new)
                .build()
                .register();
    }

    private static BlockEntry<Block> glowingCasing(String id, String name, int light) {
        ResourceLocation base = TypeOmegaMod.id("block/casing/" + id);
        ResourceLocation bloom = TypeOmegaMod.id("block/casing/" + id + "_bloom");
        return TypeOmegaMod.REGISTRATE.block(id, Block::new)
                .lang(name)
                .initialProperties(() -> Blocks.IRON_BLOCK)
                .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false).lightLevel(s -> light))
                .addLayer(() -> RenderType::cutoutMipped)
                .blockstate((ctx, prov) -> prov.simpleBlock(ctx.get(), prov.models()
                        .withExistingParent(ctx.getName(), GTCEu.id("block/cube_2_layer/all"))
                        .texture("bot_all", base).texture("top_all", bloom)))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .item(BlockItem::new)
                .model((ctx, prov) -> prov.withExistingParent(ctx.getName(), prov.modLoc("block/" + ctx.getName())))
                .build()
                .register();
    }

    private static BlockEntry<GlassBlock> glass(String id, String name) {
        return TypeOmegaMod.REGISTRATE.block(id, GlassBlock::new)
                .lang(name)
                .initialProperties(() -> Blocks.GLASS)
                .properties(p -> p.isValidSpawn((state, level, pos, ent) -> false).noOcclusion())
                .addLayer(() -> RenderType::translucent)
                .exBlockstate(GTModels.cubeAllModel(TypeOmegaMod.id("block/glass/" + id)))
                .tag(CustomTags.MINEABLE_WITH_CONFIG_VALID_PICKAXE_WRENCH)
                .item(BlockItem::new)
                .build()
                .register();
    }

    public static void init() {}
}
