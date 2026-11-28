package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeCondition;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.recipe.condition.CleanroomCondition;
import com.gregtechceu.gtceu.common.recipe.condition.DimensionCondition;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import com.typeomega.core.TypeOmegaMod;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * EN: Exports the live RecipeManager, item/fluid catalog, and GT machines to build/reports/recipes/ for Omega-Balance.
 * PT: Exporta o RecipeManager ativo, catálogo de itens/fluidos e máquinas GT para build/reports/recipes/ (Omega-Balance).
 * ZH: 将运行时的 RecipeManager、物品/流体目录和 GT 机器导出到 build/reports/recipes/ 供 Omega-Balance 分析。
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class RecipeDumpGameTests {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    // EN: Recipe types without real item/fluid consumption (environmental, ammo, or in-world transforms).
    // PT: Tipos de receita sem consumo real de item/fluido (ambiental, munição ou transformação no mundo).
    // ZH: 没有实际物品/流体消耗的特殊配方类型（环境采集、弹药或世界内转化）。
    private static final Set<String> SPECIAL_RECIPE_TYPES = Set.of(
            "ae2:matter_cannon",
            "ae2:entropy",
            "gtceu:gas_collector",
            "gtceu:rock_breaker",
            "gtceu:air_scrubber",
            "gtna:slaughterhouse",
            "gtna:steam_void_ore"
    );

    private RecipeDumpGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "recipe_dump", timeoutTicks = 200)
    public static void exportRecipesForBalance(GameTestHelper h) throws IOException {
        Path dir = FMLPaths.GAMEDIR.get().resolve("..").resolve("build").resolve("reports").resolve("recipes")
                .normalize();
        Files.createDirectories(dir);

        writeMeta(dir.resolve("meta.json"));
        writeCatalog(dir.resolve("catalog.jsonl"));
        writeMachines(dir.resolve("machines.jsonl"));
        writeRecipes(h, dir.resolve("recipes.jsonl"));

        h.succeed();
    }

    // EN: Negative test: crafting, smithing, and GT recipes (except special environmental ones) must export inputs.
    // PT: Teste negativo: receitas de crafting, smithing e GT (exceto especiais ambientais) devem exportar entradas.
    // ZH: 反向测试：合成、锻造与 GT 配方（特殊环境配方除外）必须导出输入。
    @GameTest(template = "qa_empty_5x5", batch = "recipe_dump", timeoutTicks = 200)
    public static void verifyNoEmptyInputsOnCraftSmithingGt(GameTestHelper h) {
        var registry = h.getLevel().registryAccess();
        List<String> failures = new ArrayList<>();
        boolean sawFluixAxe = false;

        for (Recipe<?> recipe : h.getLevel().getRecipeManager().getRecipes()) {
            JsonObject obj = recipe instanceof GTRecipe gt
                    ? serializeGtRecipe(gt)
                    : serializeVanillaRecipe(recipe, registry);
            String id = obj.get("id").getAsString();
            String rt = obj.get("recipe_type").getAsString();
            String kind = obj.get("kind").getAsString();
            JsonArray inputs = obj.getAsJsonArray("inputs");

            if ("ae2:tools/fluix_axe".equals(id)) {
                sawFluixAxe = true;
                if (inputs.isEmpty()) {
                    failures.add(id + " (" + rt + ") exported with empty inputs");
                }
            }
            if ("special".equals(kind)) continue;

            boolean isCheckedType = "minecraft:crafting".equals(rt)
                    || "minecraft:smithing".equals(rt)
                    || (recipe instanceof GTRecipe);
            if (isCheckedType && inputs.isEmpty()) {
                failures.add(id + " (" + rt + ")");
            }
        }

        if (!sawFluixAxe) {
            h.fail("Expected recipe ae2:tools/fluix_axe to be present in RecipeManager");
            return;
        }
        if (!failures.isEmpty()) {
            int limit = Math.min(10, failures.size());
            h.fail(failures.size() + " crafting/smithing/GT recipes exported without inputs, e.g.: "
                    + String.join(", ", failures.subList(0, limit)));
            return;
        }
        h.succeed();
    }

    private static void writeMeta(Path path) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("schema_version", 1);
        root.addProperty("generated_at", Instant.now().toString());
        JsonObject versions = new JsonObject();
        for (String mod : List.of("typeomega", "gtna", "gtceu", "kubejs")) {
            ModList.get().getModContainerById(mod)
                    .ifPresent(c -> versions.addProperty(mod, c.getModInfo().getVersion().toString()));
        }
        root.add("versions", versions);
        JsonArray tiers = new JsonArray();
        for (int i = 0; i < GTValues.VN.length; i++) {
            JsonObject t = new JsonObject();
            t.addProperty("index", i);
            t.addProperty("name", GTValues.VN[i]);
            t.addProperty("voltage", GTValues.V[i]);
            t.addProperty("va", GTValues.VA[i]);
            tiers.add(t);
        }
        root.add("tiers", tiers);
        root.addProperty("chance_max", 10000);
        Files.writeString(path, PRETTY_GSON.toJson(root), StandardCharsets.UTF_8);
    }

    private static void writeCatalog(Path path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (var entry : ForgeRegistries.ITEMS.getEntries().stream()
                    .sorted(Comparator.comparing(e -> e.getKey().location().toString())).toList()) {
                Item item = entry.getValue();
                JsonObject obj = new JsonObject();
                obj.addProperty("kind", "item");
                obj.addProperty("id", entry.getKey().location().toString());
                obj.addProperty("burn_time_ticks", ForgeHooks.getBurnTime(new ItemStack(item), null));
                JsonArray tags = new JsonArray();
                item.builtInRegistryHolder().tags().map(k -> k.location().toString()).sorted().forEach(tags::add);
                obj.add("tags", tags);
                w.write(GSON.toJson(obj));
                w.newLine();
            }
            for (var entry : ForgeRegistries.FLUIDS.getEntries().stream()
                    .sorted(Comparator.comparing(e -> e.getKey().location().toString())).toList()) {
                Fluid fluid = entry.getValue();
                if (!fluid.isSource(fluid.defaultFluidState())) continue;
                JsonObject obj = new JsonObject();
                obj.addProperty("kind", "fluid");
                obj.addProperty("id", entry.getKey().location().toString());
                obj.addProperty("burn_time_ticks", 0);
                JsonArray tags = new JsonArray();
                fluid.builtInRegistryHolder().tags().map(k -> k.location().toString()).sorted().forEach(tags::add);
                obj.add("tags", tags);
                w.write(GSON.toJson(obj));
                w.newLine();
            }
        }
    }

    private static void writeMachines(Path path) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (var def : GTRegistries.MACHINES.values().stream()
                    .sorted(Comparator.comparing(d -> d.getId().toString())).toList()) {
                JsonObject obj = new JsonObject();
                obj.addProperty("machine_id", def.getId().toString());
                obj.addProperty("mod", def.getId().getNamespace());
                obj.addProperty("tier", def.getTier());
                JsonArray types = new JsonArray();
                if (def.getRecipeTypes() != null) {
                    for (var rt : def.getRecipeTypes()) {
                        if (rt != null) types.add(rt.registryName.toString());
                    }
                }
                obj.add("recipe_types", types);
                w.write(GSON.toJson(obj));
                w.newLine();
            }
            for (Material mat : GTCEuAPI.materialManager.getRegisteredMaterials()) {
                if (!mat.hasProperty(PropertyKey.BLAST)) continue;
                JsonObject obj = new JsonObject();
                obj.addProperty("material_blast", mat.getResourceLocation().toString());
                obj.addProperty("blast_temp", mat.getBlastTemperature());
                w.write(GSON.toJson(obj));
                w.newLine();
            }
        }
    }

    private static void writeRecipes(GameTestHelper h, Path path) throws IOException {
        var registry = h.getLevel().registryAccess();
        List<Recipe<?>> recipes = h.getLevel().getRecipeManager().getRecipes().stream()
                .sorted(Comparator.comparing(r -> r.getId().toString()))
                .toList();
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Recipe<?> recipe : recipes) {
                JsonObject obj = recipe instanceof GTRecipe gt
                        ? serializeGtRecipe(gt)
                        : serializeVanillaRecipe(recipe, registry);
                w.write(GSON.toJson(obj));
                w.newLine();
            }
        }
    }

    private static JsonObject serializeGtRecipe(GTRecipe gt) {
        JsonObject obj = new JsonObject();
        obj.addProperty("id", gt.getId().toString());
        obj.addProperty("namespace", gt.getId().getNamespace());
        String recipeType = gt.recipeType.registryName.toString();
        obj.addProperty("recipe_type", recipeType);
        obj.addProperty("category", gt.recipeCategory.registryKey.toString());
        obj.addProperty("is_gt", true);
        obj.addProperty("kind", SPECIAL_RECIPE_TYPES.contains(recipeType) ? "special" : "normal");
        obj.addProperty("duration_ticks", gt.duration);
        obj.addProperty("eut_input", gt.getInputEUt().getTotalEU());
        obj.addProperty("eut_output", gt.getOutputEUt().getTotalEU());
        obj.addProperty("pre_oc_tier", RecipeHelper.getPreOCRecipeEuTier(gt));

        JsonArray inputs = new JsonArray();
        Integer circuit = RecipeDumpIoExtractor.extractGtIo(gt.inputs, gt.inputChanceLogics, false, inputs, true);
        RecipeDumpIoExtractor.extractGtIo(gt.tickInputs, gt.tickInputChanceLogics, true, inputs, false);
        if (circuit != null) obj.addProperty("circuit", circuit);

        JsonArray outputs = new JsonArray();
        RecipeDumpIoExtractor.extractGtIo(gt.outputs, gt.outputChanceLogics, false, outputs, false);
        RecipeDumpIoExtractor.extractGtIo(gt.tickOutputs, gt.tickOutputChanceLogics, true, outputs, false);

        obj.add("inputs", inputs);
        obj.add("outputs", outputs);

        JsonArray conds = new JsonArray();
        for (RecipeCondition<?> c : gt.conditions) {
            JsonObject cj = new JsonObject();
            cj.addProperty("type", c.getType().toString());
            if (c instanceof CleanroomCondition cc) {
                cj.addProperty("cleanroom", cc.getCleanroom().getName());
            } else if (c instanceof DimensionCondition dc) {
                cj.addProperty("dimension", dc.getDimension().toString());
            }
            conds.add(cj);
        }
        obj.add("conditions", conds);

        JsonObject data = new JsonObject();
        if (gt.data.contains("ebf_temp")) data.addProperty("ebf_temp", gt.data.getInt("ebf_temp"));
        if (gt.data.contains("eu_to_start")) data.addProperty("eu_to_start", gt.data.getLong("eu_to_start"));
        obj.add("data", data);
        return obj;
    }

    private static JsonObject serializeVanillaRecipe(Recipe<?> r, net.minecraft.core.RegistryAccess registry) {
        JsonObject obj = new JsonObject();
        obj.addProperty("id", r.getId().toString());
        obj.addProperty("namespace", r.getId().getNamespace());
        ResourceLocation typeKey = ForgeRegistries.RECIPE_TYPES.getKey(r.getType());
        String recipeType = typeKey != null ? typeKey.toString() : r.getType().toString();
        obj.addProperty("recipe_type", recipeType);
        obj.addProperty("is_gt", false);
        boolean isSpecial = r instanceof CustomRecipe || SPECIAL_RECIPE_TYPES.contains(recipeType);
        obj.addProperty("kind", isSpecial ? "special" : "normal");
        obj.addProperty("duration_ticks", 0);
        obj.addProperty("eut_input", 0L);
        obj.addProperty("eut_output", 0L);
        obj.addProperty("pre_oc_tier", 0);

        JsonArray inputs = new JsonArray();
        for (Ingredient ing : r.getIngredients()) {
            RecipeDumpIoExtractor.addIngredientInput(ing, 1, inputs);
        }

        JsonArray outputs = new JsonArray();
        ItemStack result = r.getResultItem(registry);
        if (!result.isEmpty()) {
            ResourceLocation outKey = ForgeRegistries.ITEMS.getKey(result.getItem());
            if (outKey != null) {
                String nbt = result.hasTag() && result.getTag() != null ? result.getTag().toString() : null;
                outputs.add(RecipeDumpIoExtractor.ioEntry("item", result.getCount(), 10000, 10000, 0,
                        "OR", false, false, Set.of(outKey.toString()), Set.of(), nbt));
            }
        }

        if (!isSpecial && inputs.isEmpty()) {
            RecipeDumpIoExtractor.extractFallbackRecipeIo(r, inputs, outputs);
        }

        obj.add("inputs", inputs);
        obj.add("outputs", outputs);
        obj.add("conditions", new JsonArray());
        obj.add("data", new JsonObject());
        return obj;
    }
}
