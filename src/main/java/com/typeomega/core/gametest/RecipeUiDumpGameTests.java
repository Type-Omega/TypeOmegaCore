package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.ResourceTexture;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

/**
 * Writes the GTCEu recipe screen of every recipe type (the one EMI shows) to build/reports/site/recipe_ui.json: each
 * widget's place, size and textures, so the website draws recipes on the real layout of their type (D-482).
 */
@PrefixGameTestTemplate(false)
@GameTestHolder("typeomega")
public final class RecipeUiDumpGameTests {

    private RecipeUiDumpGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "site_dump", timeoutTicks = 20)
    public static void recipeUiDump(GameTestHelper h) throws Exception {
        JsonObject out = new JsonObject();
        for (GTRecipeType type : GTRegistries.RECIPE_TYPES) {
            try {
                WidgetGroup group = type.getRecipeUI().createEditableUITemplate(false, false).createDefault();
                JsonObject t = new JsonObject();
                t.addProperty("w", group.getSizeWidth());
                t.addProperty("h", group.getSizeHeight());
                JsonArray widgets = new JsonArray();
                walk(group, 0, 0, widgets);
                t.add("widgets", widgets);
                out.add(type.registryName.toString(), t);
            } catch (RuntimeException e) {
                h.getLevel().getServer().sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "[recipe ui] " + type.registryName + ": " + e));
            }
        }
        Path file = Path.of("..", "build", "reports", "site", "recipe_ui.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
        h.succeed();
    }

    private static void walk(Widget w, int ox, int oy, JsonArray out) {
        int x = ox + w.getSelfPositionX(), y = oy + w.getSelfPositionY();
        if (w instanceof WidgetGroup g) {
            for (Widget c : g.widgets) walk(c, x, y, out);
            return;
        }
        JsonObject o = new JsonObject();
        o.addProperty("cls", w.getClass().getSimpleName());
        o.addProperty("id", w.getId());
        o.addProperty("x", x);
        o.addProperty("y", y);
        o.addProperty("w", w.getSizeWidth());
        o.addProperty("h", w.getSizeHeight());
        for (Class<?> c = w.getClass(); c != null && c != Object.class; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields())
                if (IGuiTexture.class.isAssignableFrom(f.getType())) {
                    try {
                        f.setAccessible(true);
                        Object v = f.get(w);
                        if (v != null && !o.has(f.getName())) o.add(f.getName(), texture(v, 0));
                    } catch (ReflectiveOperationException | RuntimeException ignored) {}
                }
        out.add(o);
    }

    /** A texture as JSON: an image region, or the textures it is made of (groups, progress bars). */
    private static JsonElement texture(Object v, int depth) {
        if (v == null || depth > 4) return JsonNull.INSTANCE;
        JsonObject o = new JsonObject();
        o.addProperty("type", v.getClass().getSimpleName());
        if (v instanceof ResourceTexture r) {
            o.addProperty("img", r.imageLocation.toString());
            o.addProperty("u", r.offsetX);
            o.addProperty("v", r.offsetY);
            o.addProperty("uw", r.imageWidth);
            o.addProperty("vh", r.imageHeight);
            return o;
        }
        for (Class<?> c = v.getClass(); c != null && c != Object.class; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) {
                try {
                    f.setAccessible(true);
                    Object x = f.get(v);
                    if (x instanceof IGuiTexture) o.add(f.getName(), texture(x, depth + 1));
                    else if (x instanceof IGuiTexture[] arr) {
                        JsonArray a = new JsonArray();
                        for (IGuiTexture t : arr) a.add(texture(t, depth + 1));
                        o.add(f.getName(), a);
                    } else if (x instanceof Collection<?> col && !col.isEmpty() &&
                            col.iterator().next() instanceof IGuiTexture) {
                                JsonArray a = new JsonArray();
                                for (Object t : col) a.add(texture(t, depth + 1));
                                o.add(f.getName(), a);
                            } else
                        if (x instanceof Enum<?> e) o.addProperty(f.getName(), e.name());
                } catch (ReflectiveOperationException | RuntimeException ignored) {}
            }
        return o;
    }
}
