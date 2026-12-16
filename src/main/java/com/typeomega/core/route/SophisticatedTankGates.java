package com.typeomega.core.route;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.stack.MaterialEntry;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.VanillaRecipeHelper;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import com.typeomega.core.TypeOmegaMod;

import java.util.List;
import java.util.function.Consumer;

/**
 * D-561: Sophisticated Storage tanks cost steam-age plates instead of loose ingots and stone.
 * EN: Still cheap in the steam age (bronze, then copper/iron/gold/diamond plates), but no longer free.
 * PT: Continuam baratos no vapor (bronze, depois placas de cobre/ferro/ouro/diamante), mas deixam de ser de graça.
 * ZH: 在蒸汽时代仍然便宜（青铜，然后是铜/铁/金/钻石板），但不再几乎免费。
 */
public final class SophisticatedTankGates {

    /** Recipes replaced here, checked by the GameTest. */
    public static final List<String> REPLACED = List.of("tank", "copper_tank", "iron_tank",
            "iron_tank_from_copper_tank", "gold_tank", "diamond_tank");

    private SophisticatedTankGates() {}

    static boolean active() {
        return ModList.get().isLoaded("sophisticatedstorage");
    }

    public static void removeRecipes(Consumer<ResourceLocation> consumer) {
        if (active()) REPLACED.forEach(id -> consumer.accept(new ResourceLocation("sophisticatedstorage", id)));
    }

    public static void addRecipes(Consumer<FinishedRecipe> provider) {
        if (!active()) return;
        VanillaRecipeHelper.addShapedRecipe(provider, TypeOmegaMod.id("sophisticated/tank"), stack("tank"),
                "PGP", "G G", "PGP",
                'P', new MaterialEntry(TagPrefix.plate, GTMaterials.Bronze), 'G', Tags.Items.GLASS);
        upgrade(provider, "copper_tank", "tank", GTMaterials.Copper);
        upgrade(provider, "iron_tank", "tank", GTMaterials.Iron);
        upgrade(provider, "gold_tank", "iron_tank", GTMaterials.Gold);
        upgrade(provider, "diamond_tank", "gold_tank", GTMaterials.Diamond);
        VanillaRecipeHelper.addShapedRecipe(provider, TypeOmegaMod.id("sophisticated/iron_tank_from_copper_tank"),
                stack("iron_tank"), " P ", "PTP", " P ",
                'P', new MaterialEntry(TagPrefix.plate, GTMaterials.Iron), 'T', stack("copper_tank"));
    }

    private static void upgrade(Consumer<FinishedRecipe> provider, String out, String from, Material plate) {
        VanillaRecipeHelper.addShapedRecipe(provider, TypeOmegaMod.id("sophisticated/" + out), stack(out),
                "PPP", "PTP", "PPP",
                'P', new MaterialEntry(TagPrefix.plate, plate), 'T', stack(from));
    }

    private static ItemStack stack(String id) {
        return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("sophisticatedstorage", id)));
    }
}
