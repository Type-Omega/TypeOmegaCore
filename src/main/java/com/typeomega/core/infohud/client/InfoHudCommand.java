package com.typeomega.core.infohud.client;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.typeomega.core.infohud.InfoHudConfig;

/**
 * {@code /omegahud ...}, a client command: with no argument it opens the HUD editor (drag, resize, lines);
 * the subcommands set the size of the world info HUD and which lines it shows. Saved in
 * {@code typeomega-info-hud.toml}, so the choice stays from one session to the next.
 */
@OnlyIn(Dist.CLIENT)
public final class InfoHudCommand {

    private static final String KEY = "typeomega.info_hud.command.";

    private InfoHudCommand() {}

    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("omegahud")
                .executes(InfoHudCommand::edit)
                .then(Commands.literal("edit").executes(InfoHudCommand::edit))
                .then(Commands.literal("scale").then(Commands.argument("size", size())
                        .executes(c -> scale(c, DoubleArgumentType.getDouble(c, "size")))
                        .then(Commands.argument("height", size())
                                .executes(c -> scale(c, DoubleArgumentType.getDouble(c, "height"))))))
                .then(Commands.literal("show").then(line().executes(c -> show(c, true))))
                .then(Commands.literal("hide").then(line().executes(c -> show(c, false))))
                .then(Commands.literal("list").executes(InfoHudCommand::list))
                .then(Commands.literal("reset").executes(InfoHudCommand::reset)));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> line() {
        return Commands.argument("line", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(InfoHudConfig.LINES, b));
    }

    /** Opens the editor once the chat screen that ran the command has closed. */
    private static int edit(CommandContext<CommandSourceStack> ctx) {
        var mc = net.minecraft.client.Minecraft.getInstance();
        mc.tell(() -> mc.setScreen(new InfoHudEditorScreen()));
        return 1;
    }

    private static DoubleArgumentType size() {
        return DoubleArgumentType.doubleArg(InfoHudConfig.MIN_SCALE, InfoHudConfig.MAX_SCALE);
    }

    /** One number sets both axes; a second one sets the height alone. */
    private static int scale(CommandContext<CommandSourceStack> ctx, double height) {
        double width = DoubleArgumentType.getDouble(ctx, "size");
        InfoHudConfig.setScale(width, height);
        ctx.getSource().sendSuccess(() -> Component.translatable(KEY + "scale", width, height), false);
        return 1;
    }

    private static int show(CommandContext<CommandSourceStack> ctx, boolean shown) {
        String line = StringArgumentType.getString(ctx, "line");
        if (!InfoHudConfig.LINES.contains(line)) {
            ctx.getSource().sendFailure(Component.translatable(KEY + "unknown", line,
                    String.join(", ", InfoHudConfig.LINES)));
            return 0;
        }
        InfoHudConfig.setShown(line, shown);
        ctx.getSource().sendSuccess(() -> Component.translatable(KEY + (shown ? "shown" : "hidden"), line), false);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> ctx) {
        StringBuilder text = new StringBuilder();
        for (String line : InfoHudConfig.LINES) {
            if (!text.isEmpty()) text.append(", ");
            text.append(InfoHudConfig.shown(line) ? "§a" : "§c").append(line).append("§r");
        }
        ctx.getSource()
                .sendSuccess(() -> Component.translatable(KEY + "list", InfoHudConfig.scaleX(), InfoHudConfig.scaleY(),
                        Component.literal(text.toString())), false);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) {
        InfoHudConfig.reset();
        ctx.getSource().sendSuccess(() -> Component.translatable(KEY + "reset"), false);
        return 1;
    }
}
