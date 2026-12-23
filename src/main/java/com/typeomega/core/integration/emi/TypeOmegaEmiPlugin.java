package com.typeomega.core.integration.emi;

import net.minecraft.world.inventory.Slot;

import com.typeomega.core.station.CraftingStationMenu;
import com.typeomega.core.station.TypeOmegaStation;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.stack.EmiStack;

import java.util.ArrayList;
import java.util.List;

/**
 * EMI: the Crafting Station fills recipes from the player and from the containers next to it; Productive Bees'
 * hives and nests are hidden.
 */
@EmiEntrypoint
public class TypeOmegaEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        registry.addWorkstation(VanillaEmiRecipeCategories.CRAFTING, EmiStack.of(TypeOmegaStation.BLOCK.get()));
        registry.addRecipeHandler(TypeOmegaStation.MENU.get(), new StationHandler());
        registry.removeEmiStacks(stack -> stack.getKey() instanceof net.minecraft.world.item.Item &&
                com.typeomega.core.data.rocket.AdAstraTagUnifier.hiddenInEmi(stack.getId()));
        bees(registry);
        for (var entry : com.typeomega.core.mega.common.MegaDefinition.WORKSTATIONS.entrySet()) {
            var stack = EmiStack.of(entry.getKey().asStack());
            for (var type : entry.getValue().get()) {
                for (var category : type.getCategories()) {
                    registry.addWorkstation(
                            com.gregtechceu.gtceu.integration.emi.recipe.GTRecipeEMICategory.machineCategory(category),
                            stack);
                }
            }
        }
    }

    // EN: Bees live caged in the GT apiary (D-554): Productive Bees' own categories (incubation, breeding...), its
    // bee entries and its hive blocks are hidden, and each species gets its own caged-bee entry, told apart by type.
    // PT: As abelhas vivem engaioladas no apiário GT (D-554): as categorias do Productive Bees (incubação,
    // cruzamento...), as entradas de abelha e as colmeias ficam escondidas, e cada espécie ganha uma gaiola própria,
    // separada pelo tipo.
    // ZH: 蜜蜂关在 GT 蜂箱中（D-554）：隐藏 Productive Bees 自带的类别（孵化、繁殖……）、蜜蜂条目和蜂箱方块，
    // 每个物种拥有按类型区分的独立蜂笼条目。
    private static void bees(EmiRegistry registry) {
        var cage = net.minecraftforge.registries.ForgeRegistries.ITEMS
                .getValue(com.typeomega.core.data.BeeCageIngredient.CAGE);
        if (cage == null || cage == net.minecraft.world.item.Items.AIR) return;
        registry.removeRecipes(recipe -> recipe.getCategory() != null &&
                "productivebees".equals(recipe.getCategory().getId().getNamespace()) ||
                recipe.getCategory() != null && recipe.getCategory().getId().getPath().contains("productivebees"));
        registry.removeEmiStacks(stack -> {
            var id = stack.getId();
            if (id == null || !"productivebees".equals(id.getNamespace()) && !id.getPath().contains("productivebees"))
                return false;
            if (!(stack.getKey() instanceof net.minecraft.world.item.Item)) return true;
            return com.typeomega.core.data.ProductiveBeesRecipeFilter.hiddenInEmi(id);
        });
        registry.setDefaultComparison(cage, dev.emi.emi.api.stack.Comparison.compareData(stack -> {
            var tag = stack.getNbt();
            return tag == null ? "" : tag.getString("entity") + "/" + tag.getString("type");
        }));
        var previous = EmiStack.of(cage);
        for (var stack : com.typeomega.core.data.TypeOmegaBeeRecipes.cagedBees()) {
            var emi = EmiStack.of(stack);
            registry.addEmiStackAfter(emi, previous);
            previous = emi;
        }
    }

    /** The station's recipe handler; also used by the client self-test to press "+" the same way EMI does. */
    public static class StationHandler implements StandardRecipeHandler<CraftingStationMenu> {

        @Override
        public List<Slot> getInputSources(CraftingStationMenu menu) {
            List<Slot> sources = new ArrayList<>(menu.slots.subList(10, 46));
            sources.addAll(menu.slots.subList(menu.firstSideSlot(), menu.slots.size()));
            return sources;
        }

        @Override
        public List<Slot> getCraftingSlots(CraftingStationMenu menu) {
            return menu.slots.subList(1, 10);
        }

        @Override
        public Slot getOutputSlot(CraftingStationMenu menu) {
            return menu.slots.get(0);
        }

        @Override
        public boolean supportsRecipe(EmiRecipe recipe) {
            return recipe.getCategory() == VanillaEmiRecipeCategories.CRAFTING && recipe.supportsRecipeTree();
        }
    }
}
