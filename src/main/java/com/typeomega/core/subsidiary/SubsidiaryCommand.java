package com.typeomega.core.subsidiary;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.typeomega.core.TypeOmegaMod;

import java.util.Locale;

/**
 * {@code /typeomega subsidiary choose <normal|easy>} and {@code /typeomega subsidiary give <package>}, run by the
 * command rewards of the 0.0 quests (elevated), so the quest book does not need one quest per mode.
 */
public final class SubsidiaryCommand {

    private static final String KEY = "typeomega.subsidiary.";

    private SubsidiaryCommand() {}

    public static void registerLang() {
        TypeOmegaMod.REGISTRATE.addRawLang(KEY + "chosen",
                "Subsidiary mode: %s. It holds for your team in this world.");
        TypeOmegaMod.REGISTRATE.addRawLang(KEY + "already", "Your team already chose the %s mode in this world.");
        TypeOmegaMod.REGISTRATE.addRawLang(KEY + "mode.normal", "Normal");
        TypeOmegaMod.REGISTRATE.addRawLang(KEY + "mode.easy", "Easy");
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(TypeOmegaMod.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("subsidiary")
                        .then(Commands.literal("choose")
                                .then(Commands.argument("mode", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(new String[] { "normal",
                                                "easy" }, b))
                                        .executes(SubsidiaryCommand::choose)))
                        .then(Commands.literal("give")
                                .then(Commands.argument("package", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider
                                                .suggest(SubsidiaryPackages.names(), b))
                                        .executes(SubsidiaryCommand::give)))));
    }

    private static Component modeName(SubsidiaryData.Mode mode) {
        return Component.translatable(KEY + "mode." + mode.name().toLowerCase(Locale.ROOT));
    }

    private static int choose(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        String arg = StringArgumentType.getString(ctx, "mode");
        SubsidiaryData.Mode mode = "easy".equalsIgnoreCase(arg) ? SubsidiaryData.Mode.EASY : SubsidiaryData.Mode.NORMAL;
        SubsidiaryData data = SubsidiaryData.get(player.server);
        if (!data.choose(player.getUUID(), mode)) {
            player.sendSystemMessage(Component.translatable(KEY + "already", modeName(data.mode(player.getUUID()))));
            return 0;
        }
        player.sendSystemMessage(Component.translatable(KEY + "chosen", modeName(mode)));
        return 1;
    }

    private static int give(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        var mode = SubsidiaryData.get(player.server).mode(player.getUUID());
        var stacks = SubsidiaryPackages.stacks(StringArgumentType.getString(ctx, "package"), mode);
        for (var stack : stacks) {
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
        return stacks.size();
    }
}
