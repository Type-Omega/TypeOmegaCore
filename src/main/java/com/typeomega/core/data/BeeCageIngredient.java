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
    private final int requiredGrade;

    public BeeCageIngredient(String entity, @Nullable String type, String name) {
        this(entity, type, name, 0);
    }

    public BeeCageIngredient(String entity, @Nullable String type, String name, int requiredGrade) {
        super(Stream.of(new ItemValue(shown(entity, type, name, requiredGrade))));
        this.entity = entity;
        this.type = type;
        this.name = name;
        this.requiredGrade = requiredGrade;
    }

    /** A caged configurable Productive Bees species, e.g. {@code productivebees:copper}. */
    public static BeeCageIngredient species(String type, String name) {
        return new BeeCageIngredient("productivebees:configurable_bee", type, name, 0);
    }

    /** A caged configurable species requiring an exact lineage grade (1..3). */
    public static BeeCageIngredient speciesWithGrade(String type, String name, int grade) {
        return new BeeCageIngredient("productivebees:configurable_bee", type, name, grade);
    }

    /** Lineage grade stored on a bee cage (1..3; absent or < 1 defaults to 1). */
    public static int gradeOf(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.hasTag()) return 1;
        int g = stack.getTag().getInt("grade");
        return Math.max(1, Math.min(3, g < 1 ? 1 : g));
    }

    /** Sets canonical {@code grade} (1..3) on a bee cage stack and returns it. */
    public static ItemStack withGrade(ItemStack stack, int grade) {
        int clamped = Math.max(1, Math.min(3, grade));
        stack.getOrCreateTag().putInt("grade", clamped);
        return stack;
    }

    public static void register() {
        CraftingHelper.register(TypeOmegaMod.id("bee_cage"), SERIALIZER);
    }

    /** The cage Productive Bees makes when it catches this bee. */
    public static ItemStack shown(String entity, @Nullable String type, String name) {
        return shown(entity, type, name, 0);
    }

    /** The cage Productive Bees makes when it catches this bee, optionally tagged with a lineage grade. */
    public static ItemStack shown(String entity, @Nullable String type, String name, int grade) {
        var item = ForgeRegistries.ITEMS.getValue(CAGE);
        var stack = new ItemStack(item == null ? Items.AIR : item);
        var tag = stack.getOrCreateTag();
        tag.putString("entity", entity);
        if (type != null) tag.putString("type", type);
        tag.putString("name", name);
        if (grade > 0) tag.putInt("grade", Math.max(1, Math.min(3, grade)));
        return stack;
    }

    @Override
    public boolean test(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !CAGE.equals(ForgeRegistries.ITEMS.getKey(stack.getItem())))
            return false;
        var tag = stack.getTag();
        if (tag == null || !entity.equals(tag.getString("entity")) ||
                (type != null && !type.equals(tag.getString("type")))) {
            return false;
        }
        return requiredGrade <= 0 || gradeOf(stack) == requiredGrade;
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
        if (requiredGrade > 0) json.addProperty("grade", requiredGrade);
        return json;
    }

    public static final class Serializer implements IIngredientSerializer<BeeCageIngredient> {

        @Override
        public BeeCageIngredient parse(FriendlyByteBuf buf) {
            String entity = buf.readUtf();
            String type = buf.readBoolean() ? buf.readUtf() : null;
            return new BeeCageIngredient(entity, type, buf.readUtf(), buf.readVarInt());
        }

        @Override
        public BeeCageIngredient parse(JsonObject json) {
            return new BeeCageIngredient(GsonHelper.getAsString(json, "entity"),
                    json.has("bee") ? GsonHelper.getAsString(json, "bee") : null,
                    GsonHelper.getAsString(json, "name"),
                    json.has("grade") ? GsonHelper.getAsInt(json, "grade") : 0);
        }

        @Override
        public void write(FriendlyByteBuf buf, BeeCageIngredient ingredient) {
            buf.writeUtf(ingredient.entity);
            buf.writeBoolean(ingredient.type != null);
            if (ingredient.type != null) buf.writeUtf(ingredient.type);
            buf.writeUtf(ingredient.name);
            buf.writeVarInt(ingredient.requiredGrade);
        }
    }
}
