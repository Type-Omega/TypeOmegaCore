package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.capability.recipe.EURecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.RecipeCapability;
import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;
import com.gregtechceu.gtceu.api.recipe.content.Content;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.recipe.ingredient.SizedIngredient;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * EN: Extracts item/fluid choices, resolved tags, NBT, and reflection fallbacks for RecipeDumpGameTests.
 * PT: Extrai escolhas de item/fluido, tags resolvidas, NBT e fallbacks por reflexão para RecipeDumpGameTests.
 * ZH: 为 RecipeDumpGameTests 提取物品/流体选项、解析后的标签、NBT 以及反射回退输入输出。
 */
final class RecipeDumpIoExtractor {

    private static final int MAX_CHOICES = 256;

    private RecipeDumpIoExtractor() {}

    static Integer extractGtIo(Map<RecipeCapability<?>, List<Content>> map,
                               Map<RecipeCapability<?>, ChanceLogic> logics,
                               boolean perTick, JsonArray out, boolean detectCircuit) {
        Integer circuit = null;
        for (var entry : map.entrySet()) {
            RecipeCapability<?> cap = entry.getKey();
            if (cap == EURecipeCapability.CAP) continue;
            String logicName = logics.getOrDefault(cap, ChanceLogic.OR).toString();
            for (Content content : entry.getValue()) {
                if (cap == ItemRecipeCapability.CAP) {
                    Ingredient ing = ItemRecipeCapability.CAP.of(content.getContent());
                    int amount = ing instanceof SizedIngredient si ? si.getAmount() : 1;
                    Set<String> choices = collectItemChoices(ing);
                    if (detectCircuit && choices.size() == 1
                            && choices.contains("gtceu:programmed_circuit")) {
                        ItemStack[] stacks = ing.getItems();
                        if (stacks.length > 0 && GTItems.PROGRAMMED_CIRCUIT.isIn(stacks[0])) {
                            circuit = IntCircuitBehaviour.getCircuitConfiguration(stacks[0]);
                            continue;
                        }
                    }
                    if (!choices.isEmpty()) {
                        out.add(ioEntry("item", amount, content.chance, content.maxChance, content.tierChanceBoost,
                                logicName, perTick, content.chance == 0, choices,
                                collectTagsFromJson(ing::toJson), collectItemNbt(ing)));
                    }
                } else if (cap == FluidRecipeCapability.CAP) {
                    FluidIngredient fi = FluidRecipeCapability.CAP.of(content.getContent());
                    Set<String> choices = new LinkedHashSet<>();
                    for (FluidStack fs : fi.getStacks()) {
                        ResourceLocation key = ForgeRegistries.FLUIDS.getKey(fs.getFluid());
                        if (key != null) choices.add(key.toString());
                        if (choices.size() >= MAX_CHOICES) break;
                    }
                    if (!choices.isEmpty()) {
                        String nbt = fi.getNbt() != null ? fi.getNbt().toString() : null;
                        out.add(ioEntry("fluid", fi.getAmount(), content.chance, content.maxChance,
                                content.tierChanceBoost, logicName, perTick, content.chance == 0, choices,
                                collectTagsFromJson(fi::toJson), nbt));
                    }
                }
            }
        }
        return circuit;
    }

    static void addIngredientInput(Ingredient ing, int amount, JsonArray inputs) {
        if (ing == null || ing.isEmpty()) return;
        Set<String> choices = collectItemChoices(ing);
        if (choices.isEmpty()) return;
        inputs.add(ioEntry("item", amount, 10000, 10000, 0, "OR", false, false,
                choices, collectTagsFromJson(ing::toJson), collectItemNbt(ing)));
    }

    // EN: Extracts inputs/outputs for recipes that do not implement getIngredients()/getResultItem() (e.g. smithing, Ad Astra).
    // PT: Extrai entradas/saídas de receitas que não implementam getIngredients()/getResultItem() (ex.: smithing, Ad Astra).
    // ZH: 提取未实现 getIngredients()/getResultItem() 的配方的输入/输出（例如锻造台、Ad Astra）。
    static void extractFallbackRecipeIo(Recipe<?> r, JsonArray inputs, JsonArray outputs) {
        for (Field f : r.getClass().getDeclaredFields()) {
            try {
                f.setAccessible(true);
                Object val = f.get(r);
                if (val instanceof Ingredient ing) {
                    addIngredientInput(ing, 1, inputs);
                } else if (val instanceof List<?> list) {
                    for (Object elem : list) extractListElementInput(elem, inputs);
                }
            } catch (Exception ignored) {
                // Ignore inaccessible JDK/mod internals.
            }
        }
        if (inputs.isEmpty()) {
            invokeZeroArgIoMethod(r, "input", inputs, true);
            invokeZeroArgIoMethod(r, "ingredients", inputs, true);
        }
        if (outputs.isEmpty()) {
            invokeZeroArgIoMethod(r, "result", outputs, false);
        }
    }

    static JsonObject ioEntry(String cap, int amount, int chance, int maxChance, int tierBoost,
                              String logic, boolean perTick, boolean notConsumable,
                              Set<String> choices, Set<String> tags, String nbt) {
        JsonObject o = new JsonObject();
        o.addProperty("cap", cap);
        o.addProperty("amount", amount);
        o.addProperty("chance", chance);
        o.addProperty("max_chance", maxChance);
        o.addProperty("tier_boost", tierBoost);
        o.addProperty("chance_logic", logic);
        o.addProperty("per_tick", perTick);
        o.addProperty("not_consumable", notConsumable);
        JsonArray arr = new JsonArray();
        choices.forEach(arr::add);
        o.add("choices", arr);
        if (tags != null && !tags.isEmpty()) {
            JsonArray tagArr = new JsonArray();
            tags.forEach(tagArr::add);
            o.add("tags", tagArr);
        }
        if (nbt != null && !nbt.isEmpty()) {
            o.addProperty("nbt", nbt);
        }
        return o;
    }

    private static Set<String> collectItemChoices(Ingredient ing) {
        Set<String> choices = new LinkedHashSet<>();
        for (ItemStack st : ing.getItems()) {
            if (st.isEmpty()) continue;
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(st.getItem());
            if (key != null) choices.add(key.toString());
            if (choices.size() >= MAX_CHOICES) break;
        }
        return choices;
    }

    private static String collectItemNbt(Ingredient ing) {
        for (ItemStack st : ing.getItems()) {
            if (!st.isEmpty() && st.hasTag() && st.getTag() != null) {
                return st.getTag().toString();
            }
        }
        return null;
    }

    @FunctionalInterface
    private interface JsonSupplier {
        JsonElement get();
    }

    private static Set<String> collectTagsFromJson(JsonSupplier supplier) {
        Set<String> tags = new LinkedHashSet<>();
        try {
            extractTagsFromJson(supplier.get(), tags);
        } catch (Exception ignored) {
            // Some custom Ingredient subclasses do not implement toJson().
        }
        return tags;
    }

    private static void extractTagsFromJson(JsonElement el, Set<String> tags) {
        if (el == null) return;
        if (el.isJsonObject()) {
            JsonObject obj = el.getAsJsonObject();
            if (obj.has("tag") && obj.get("tag").isJsonPrimitive()) {
                tags.add(obj.get("tag").getAsString());
            }
            for (var entry : obj.entrySet()) extractTagsFromJson(entry.getValue(), tags);
        } else if (el.isJsonArray()) {
            for (var child : el.getAsJsonArray()) extractTagsFromJson(child, tags);
        }
    }

    private static void extractListElementInput(Object elem, JsonArray inputs) {
        if (elem instanceof Ingredient ing) {
            addIngredientInput(ing, 1, inputs);
            return;
        }
        if (elem == null) return;
        try {
            Object ingObj = elem.getClass().getMethod("ingredient").invoke(elem);
            if (ingObj instanceof Ingredient ing) {
                int count = 1;
                try {
                    Object cntObj = elem.getClass().getMethod("count").invoke(elem);
                    if (cntObj instanceof Number n) count = n.intValue();
                } catch (Exception ignored) {}
                addIngredientInput(ing, count, inputs);
            }
        } catch (Exception ignored) {}
    }

    private static void invokeZeroArgIoMethod(Recipe<?> r, String methodName, JsonArray target, boolean isInput) {
        try {
            Object val = r.getClass().getMethod(methodName).invoke(r);
            if (val instanceof Ingredient ing && isInput) {
                addIngredientInput(ing, 1, target);
            } else if (val instanceof List<?> list && isInput) {
                for (Object elem : list) extractListElementInput(elem, target);
            } else if (val != null) {
                extractFluidHolderOrIngredient(val, target);
            }
        } catch (Exception ignored) {}
    }

    private static void extractFluidHolderOrIngredient(Object val, JsonArray target) {
        try {
            Object fluidsObj = val.getClass().getMethod("getFluids").invoke(val);
            if (fluidsObj instanceof List<?> fluids && !fluids.isEmpty()) {
                int amount = 1000;
                try {
                    Object amtObj = val.getClass().getMethod("getFluidAmount").invoke(val);
                    if (amtObj instanceof Number n) amount = n.intValue();
                } catch (Exception ignored) {}
                Set<String> choices = new LinkedHashSet<>();
                for (Object fh : fluids) addFluidChoice(fh, choices);
                if (!choices.isEmpty()) {
                    target.add(ioEntry("fluid", amount, 10000, 10000, 0, "OR", false, false, choices, Set.of(), null));
                }
                return;
            }
        } catch (Exception ignored) {}

        Set<String> choices = new LinkedHashSet<>();
        int amount = addFluidChoice(val, choices);
        if (!choices.isEmpty()) {
            target.add(ioEntry("fluid", amount, 10000, 10000, 0, "OR", false, false, choices, Set.of(), null));
        }
    }

    private static int addFluidChoice(Object fluidHolder, Set<String> choices) {
        if (fluidHolder == null) return 1000;
        try {
            Object fluidObj = fluidHolder.getClass().getMethod("getFluid").invoke(fluidHolder);
            if (fluidObj instanceof Fluid f) {
                ResourceLocation key = ForgeRegistries.FLUIDS.getKey(f);
                if (key != null) choices.add(key.toString());
            }
            Object amtObj = fluidHolder.getClass().getMethod("getFluidAmount").invoke(fluidHolder);
            if (amtObj instanceof Number n) return n.intValue();
        } catch (Exception ignored) {}
        return 1000;
    }
}
