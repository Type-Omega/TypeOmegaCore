package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Not a check: writes build/reports/site/site.json for the organisation website's wiki (D-482): every machine and item
 * of the organisation's mods with its name key, tier, recipe types and tooltip as text components (translation keys
 * and arguments), so the site renders them in English, Portuguese and Chinese.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class SiteDumpGameTests {

    static final Set<String> MODS = Set.of("typeomega", "gtna", "agronomica", "craftingchain", "ascopt");

    private SiteDumpGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "site_dump", timeoutTicks = 200)
    public static void siteDump(GameTestHelper h) throws Exception {
        JsonObject out = new JsonObject();
        JsonArray machines = new JsonArray();
        var machineItems = new java.util.HashSet<String>();
        for (var def : GTRegistries.MACHINES) {
            String ns = def.getId().getNamespace();
            if (!MODS.contains(ns)) continue;
            JsonObject m = new JsonObject();
            m.addProperty("id", def.getId().toString());
            m.addProperty("name", def.getDescriptionId());
            m.add("display", JsonParser.parseString(Component.Serializer.toJson(def.asStack().getHoverName())));
            m.addProperty("tier", def.getTier());
            m.addProperty("multiblock", def instanceof MultiblockMachineDefinition);
            JsonArray types = new JsonArray();
            for (var t : def.getRecipeTypes()) if (t != null) types.add(t.registryName.toString());
            m.add("recipe_types", types);
            ItemStack stack = def.asStack();
            machineItems.add(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            m.addProperty("item", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            m.add("tooltip", tooltip(stack, def.getTooltipBuilder()));
            machines.add(m);
        }
        out.add("machines", machines);
        JsonArray items = new JsonArray();
        for (var item : BuiltInRegistries.ITEM) {
            var key = BuiltInRegistries.ITEM.getKey(item);
            if (!MODS.contains(key.getNamespace()) || machineItems.contains(key.toString())) continue;
            ItemStack stack = new ItemStack(item);
            JsonObject o = new JsonObject();
            o.addProperty("id", key.toString());
            o.addProperty("name", stack.getDescriptionId());
            // The hover name carries the material of GT material items ("Block of %s" + Steel).
            o.add("display", JsonParser.parseString(Component.Serializer.toJson(stack.getHoverName())));
            o.addProperty("block", item instanceof net.minecraft.world.item.BlockItem);
            o.add("tooltip", tooltip(stack, null));
            items.add(o);
        }
        out.add("items", items);
        Path dir = Path.of("..", "build", "reports", "site");
        Files.createDirectories(dir);
        Files.writeString(dir.resolve("site.json"), out.toString(), StandardCharsets.UTF_8);
        h.succeed();
    }

    /** Tooltip lines as text components; a builder that needs the client (Shift, screen) just stops early. */
    private static JsonArray tooltip(ItemStack stack,
                                     java.util.function.BiConsumer<ItemStack, List<Component>> builder) {
        List<Component> lines = new ArrayList<>();
        try {
            stack.getItem().appendHoverText(stack, null, lines, TooltipFlag.Default.NORMAL);
        } catch (Throwable ignored) {}
        if (builder != null) try {
            builder.accept(stack, lines);
        } catch (Throwable ignored) {}
        JsonArray a = new JsonArray();
        for (var c : lines) a.add(JsonParser.parseString(Component.Serializer.toJson(c)));
        return a;
    }
}
