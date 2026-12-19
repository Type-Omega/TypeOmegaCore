package com.typeomega.core.chronos;

import com.google.gson.JsonObject;

import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.typeomega.core.TypeOmegaMod;

/**
 * Shaped crafting recipe that carries {@code StoredTime} and {@code StoredEU} forward from any
 * input {@link ChronosBottleItem} to the upgraded result, clamped to the new tier's capacities.
 */
public class ChronosUpgradeRecipe extends ShapedRecipe {

    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister
            .create(ForgeRegistries.RECIPE_SERIALIZERS, TypeOmegaMod.MOD_ID);

    public static final RegistryObject<RecipeSerializer<ChronosUpgradeRecipe>> SERIALIZER = SERIALIZERS
            .register("chronos_upgrade", Serializer::new);

    public static void registerSerializers(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    public ChronosUpgradeRecipe(ShapedRecipe delegate) {
        super(delegate.getId(), delegate.getGroup(), delegate.category(),
                delegate.getWidth(), delegate.getHeight(), delegate.getIngredients(),
                delegate.getResultItem(RegistryAccess.EMPTY), delegate.showNotification());
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        ItemStack result = super.assemble(container, registryAccess);
        if (!(result.getItem() instanceof ChronosBottleItem targetBottle)) {
            return result;
        }
        long carriedTime = 0L;
        long carriedEu = 0L;
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack slot = container.getItem(i);
            if (slot.getItem() instanceof ChronosBottleItem) {
                carriedTime = Math.max(carriedTime, ChronosBottleItem.getStoredTime(slot));
                carriedEu = Math.max(carriedEu, ChronosBottleItem.getStoredEu(slot));
            }
        }
        ChronosTier targetTier = targetBottle.getTier();
        if (carriedTime > 0L) {
            ChronosBottleItem.setStoredTime(result, Math.min(carriedTime, targetTier.maxStoredTicks()));
        }
        if (carriedEu > 0L && targetTier.usesEnergy()) {
            ChronosBottleItem.setStoredEu(result, Math.min(carriedEu, targetTier.maxEnergy()));
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<ChronosUpgradeRecipe> {

        @Override
        public ChronosUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) {
            return new ChronosUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json));
        }

        @Override
        public ChronosUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
            ShapedRecipe delegate = RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buffer);
            return delegate == null ? null : new ChronosUpgradeRecipe(delegate);
        }

        @Override
        public void toNetwork(FriendlyByteBuf buffer, ChronosUpgradeRecipe recipe) {
            RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe);
        }
    }
}
