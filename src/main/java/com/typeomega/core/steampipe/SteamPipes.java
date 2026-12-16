package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.item.PipeBlockItem;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.models.GTModels;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.level.block.Blocks;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import com.typeomega.core.TypeOmegaMod;

import java.util.function.Consumer;

/** Registration of the steam pipe (D-558). */
public final class SteamPipes {

    static final String TIP_ONLY_STEAM = "tooltip.typeomega.steam_pipe.only_steam";
    static final String TIP_UNLIMITED = "tooltip.typeomega.steam_pipe.unlimited";
    static final String TIP_PULL = "tooltip.typeomega.steam_pipe.pull";

    public static final BlockEntry<SteamPipeBlock> STEAM_PIPE = TypeOmegaMod.REGISTRATE
            .block("steam_pipe", SteamPipeBlock::new)
            .initialProperties(() -> Blocks.IRON_BLOCK)
            .properties(p -> p.dynamicShape().noOcclusion().forceSolidOn())
            .lang("Steam Pipe")
            .gtBlockstate(GTModels::createPipeBlockModel)
            .defaultLoot()
            .tag(CustomTags.MINEABLE_WITH_WRENCH)
            .addLayer(() -> RenderType::cutoutMipped)
            .item(PipeBlockItem::new)
            .model(NonNullBiConsumer.noop())
            .build()
            .register();

    public static final BlockEntityEntry<SteamPipeBlockEntity> BLOCK_ENTITY = TypeOmegaMod.REGISTRATE
            .blockEntity("steam_pipe", SteamPipeBlockEntity::new)
            .validBlocks(STEAM_PIPE)
            .register();

    private SteamPipes() {}

    public static void init() {
        TypeOmegaMod.REGISTRATE.addRawLang(TIP_ONLY_STEAM, "Only carries steam");
        TypeOmegaMod.REGISTRATE.addRawLang(TIP_UNLIMITED, "Transfer rate: unlimited");
        TypeOmegaMod.REGISTRATE.addRawLang(TIP_PULL, "Pulls steam from machines that do not output it");
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        VanillaRecipeHelper.addShapedRecipe(provider, true, TypeOmegaMod.id("steam_pipe"), STEAM_PIPE.asStack(),
                "ZFZ", "FPF", "ZFZ",
                'F', new MaterialEntry(TagPrefix.foil, GTMaterials.Lead),
                'P', new MaterialEntry(TagPrefix.pipeNormalFluid, GTMaterials.Steel),
                'Z', new MaterialEntry(TagPrefix.foil, GTMaterials.Zinc));
    }
}
