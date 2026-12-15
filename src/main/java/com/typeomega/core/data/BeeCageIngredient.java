package com.typeomega.core.data;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.crafting.AbstractIngredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.IIngredientSerializer;
import net.minecraftforge.registries.ForgeRegistries;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.typeomega.core.TypeOmegaMod;
import org.jetbrains.annotations.Nullable;

import java.util.stream.Stream;

/**
 * A Productive Bees cage holding one species (D-554): matches any caught bee of the species, whatever else the cage
 * stores (health, name, hive), and shows the named cage so EMI tells the species apart.
 */
public class BeeCageIngredient extends AbstractIngredient {

    public static final ResourceLocation CAGE = new ResourceLocation("productivebees", "bee_cage");
    public static final Serializer SERIALIZER = new Serializer();

    private final String entity;
    @Nullable
    private final String type;
    private final String name;

    public BeeCageIngredient(String entity, @Nullable String type, String name) {
        super(Stream.of(new ItemValue(shown(entity, type, name))));
        this.entity = entity;
        this.type = type;
        this.name = name;
    }

    /** A caged configurable Productive Bees species, e.g. {@code productivebees:copper}. */
    public static BeeCageIngredient species(String type, String name) {
        return new BeeCageIngredient("productivebees:configurable_bee", type, name);
    }

    public static void register() {
        CraftingHelper.register(TypeOmegaMod.id("bee_cage"), SERIALIZER);
    }

    /** The cage Productive Bees makes when it catches this bee. */
    public static ItemStack shown(String entity, @Nullable String type, String name) {
        var item = ForgeRegistries.ITEMS.getValue(CAGE);
        var stack = new ItemStack(item == null ? Items.AIR : item);
        var tag = stack.getOrCreateTag();
        tag.putString("entity", entity);
        if (type != null) tag.putString("type", type);
        tag.putString("name", name);
        return stack;
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !CAGE.equals(ForgeRegistries.ITEMS.getKey(stack.getItem())))
            return false;
        var tag = stack.getTag();
        return tag != null && entity.equals(tag.getString("entity")) &&
                (type == null || type.equals(tag.getString("type")));
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IIngredientSerializer<? extends net.minecraft.world.item.crafting.Ingredient> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public JsonElement toJson() {
        var json = new JsonObject();
        json.addProperty("type", TypeOmegaMod.id("bee_cage").toString());
        json.addProperty("entity", entity);
        if (type != null) json.addProperty("bee", type);
        json.addProperty("name", name);
        return json;
    }

    public static final class Serializer implements IIngredientSerializer<BeeCageIngredient> {

        @Override
        public BeeCageIngredient parse(FriendlyByteBuf buf) {
            String entity = buf.readUtf();
            String type = buf.readBoolean() ? buf.readUtf() : null;
            return new BeeCageIngredient(entity, type, buf.readUtf());
        }

        @Override
        public BeeCageIngredient parse(JsonObject json) {
            return new BeeCageIngredient(GsonHelper.getAsString(json, "entity"),
                    json.has("bee") ? GsonHelper.getAsString(json, "bee") : null,
                    GsonHelper.getAsString(json, "name"));
        }

        @Override
        public void write(FriendlyByteBuf buf, BeeCageIngredient ingredient) {
            buf.writeUtf(ingredient.entity);
            buf.writeBoolean(ingredient.type != null);
            if (ingredient.type != null) buf.writeUtf(ingredient.type);
            buf.writeUtf(ingredient.name);
        }
    }
}
