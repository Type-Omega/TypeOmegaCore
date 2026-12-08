package com.typeomega.core.mega.common.client;

import com.gregtechceu.gtceu.api.gui.factory.MachineUIFactory;
import com.gregtechceu.gtceu.api.machine.MetaMachine;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;

/**
 * Development aid for screenshots of a headless client: {@code /typeomega_dev_open <pos>} opens the screen of the
 * machine
 * at {@code pos} in the player's dimension, as a right click would; {@code /typeomega_dev_power <pos>} makes the player
 * the owner of the megastructure there and fills the player's Nexus network. Only outside production.
 */
public final class MegaDevCommand {

    private MegaDevCommand() {}

    public static void register(RegisterClientCommandsEvent event) {
        // EN: The effect mask is client-only and changes no game state, so players can use it to report render bugs.
        // PT: A máscara de efeitos é só do cliente e não muda o jogo, então jogadores podem usá-la para relatar bugs.
        // ZH: 效果掩码仅作用于客户端且不改变游戏状态，玩家可用它来报告渲染问题。
        event.getDispatcher().register(Commands.literal("typeomega_fx_debug").then(Commands
                .argument("mask", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0)).executes(ctx -> {
                    MegaFxRenderer.debugMask = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx,
                            "mask");
                    return 1;
                })));
        event.getDispatcher().register(Commands.literal("typeomega_fx_star").then(Commands
                .argument("style", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 1)).executes(ctx -> {
                    MegaFxRenderer.starStyle = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx,
                            "style");
                    return 1;
                }).then(Commands.argument("kelvin", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0))
                        .executes(ctx -> {
                            MegaFxRenderer.starStyle = com.mojang.brigadier.arguments.IntegerArgumentType
                                    .getInteger(ctx, "style");
                            MegaFxRenderer.starKelvin = com.mojang.brigadier.arguments.IntegerArgumentType
                                    .getInteger(ctx, "kelvin");
                            return 1;
                        }))));
        // EN: Outside dev only with -Dtypeomega.dev=true (the headless bench runs a production-like pack).
        // PT: Fora do dev só com -Dtypeomega.dev=true (a bancada headless roda um pack como o de produção).
        // ZH: 非开发环境仅在 -Dtypeomega.dev=true 时启用（无头测试台运行接近正式版的整合包）。
        // EN: Dev commands in the pack: -Dtypeomega.dev=true, or a config/typeomega-dev file (a running launcher keeps
        // the JVM flags it read, so a bench instance arms them with the file).
        // PT: Comandos de dev no pack: -Dtypeomega.dev=true, ou um arquivo config/typeomega-dev (um launcher aberto
        // mantém as flags da JVM que já leu, então a instância de bancada liga pelo arquivo).
        // ZH: 整合包中的开发命令：-Dtypeomega.dev=true，或 config/typeomega-dev 文件（已运行的启动器会沿用已读取的 JVM 参数，故测试实例用文件启用）。
        if (net.minecraftforge.fml.loading.FMLEnvironment.production && !Boolean.getBoolean("typeomega.dev") &&
                !java.nio.file.Files.exists(net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get()
                        .resolve("typeomega-dev")))
            return;
        SteamDevCommand.register(event);
        // /typeomega_dev_build <machine> <pos> <phases>: places a megastructure facing north and forms it.
        event.getDispatcher().register(Commands.literal("typeomega_dev_build")
                .then(Commands.argument("machine", net.minecraft.commands.arguments.ResourceLocationArgument.id())
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .then(Commands.argument("phases", com.mojang.brigadier.arguments.IntegerArgumentType
                                        .integer(1, 9)).executes(ctx -> {
                                            var mc = Minecraft.getInstance();
                                            var server = mc.getSingleplayerServer();
                                            if (server == null || mc.player == null) return 0;
                                            var id = net.minecraft.commands.arguments.ResourceLocationArgument
                                                    .getId(ctx, "machine");
                                            var pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                            int phases = com.mojang.brigadier.arguments.IntegerArgumentType
                                                    .getInteger(ctx, "phases");
                                            var dim = mc.player.level().dimension();
                                            server.execute(() -> build(server.getLevel(dim), id, pos, phases));
                                            return 1;
                                        })))));
        event.getDispatcher().register(Commands.literal("typeomega_dev_open")
                .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                    var mc = Minecraft.getInstance();
                    var server = mc.getSingleplayerServer();
                    if (server == null || mc.player == null) return 0;
                    var pos = BlockPosArgument.getBlockPos(ctx, "pos");
                    var uuid = mc.player.getUUID();
                    server.execute(() -> {
                        var player = server.getPlayerList().getPlayer(uuid);
                        var machine = player == null ? null : MetaMachine.getMachine(player.serverLevel(), pos);
                        if (machine != null) MachineUIFactory.INSTANCE.openUI(machine, player);
                    });
                    return 1;
                })));
        // /typeomega_dev_click <pos> <action>: runs a screen button's action on the server copy of the machine.
        event.getDispatcher().register(Commands.literal("typeomega_dev_click")
                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("action", com.mojang.brigadier.arguments.StringArgumentType.word())
                                .executes(ctx -> {
                                    var mc = Minecraft.getInstance();
                                    var server = mc.getSingleplayerServer();
                                    if (server == null || mc.player == null) return 0;
                                    var pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                    String action = com.mojang.brigadier.arguments.StringArgumentType
                                            .getString(ctx, "action");
                                    var dim = mc.player.level().dimension();
                                    // A server-side click: what the screen sends, read back on the server.
                                    var buf = new net.minecraft.network.FriendlyByteBuf(
                                            io.netty.buffer.Unpooled.buffer());
                                    new com.lowdragmc.lowdraglib.gui.util.ClickData().writeToBuf(buf);
                                    var click = com.lowdragmc.lowdraglib.gui.util.ClickData.readFromBuf(buf);
                                    server.execute(() -> {
                                        var level = server.getLevel(dim);
                                        if (level != null && MetaMachine.getMachine(level,
                                                pos) instanceof com.typeomega.core.mega.common.MegaMachine m)
                                            m.handleDisplayClick(action, click);
                                    });
                                    return 1;
                                }))));
        event.getDispatcher().register(Commands.literal("typeomega_dev_power")
                .then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                    var mc = Minecraft.getInstance();
                    var server = mc.getSingleplayerServer();
                    if (server == null || mc.player == null) return 0;
                    var pos = BlockPosArgument.getBlockPos(ctx, "pos");
                    var uuid = mc.player.getUUID();
                    server.execute(() -> {
                        var player = server.getPlayerList().getPlayer(uuid);
                        if (player == null) return;
                        var level = player.serverLevel();
                        if (MetaMachine.getMachine(level, pos) instanceof com.typeomega.core.mega.common.MegaMachine m)
                            m.setOwnerForTests(uuid);
                        var network = com.raishxn.gtna.common.data.NexusEnergyNetwork.get(level);
                        var big = com.typeomega.lib.data.Int128
                                .fromString("100000000000000000000000000000");
                        network.setMatrixStats(uuid, 750, 14, 1.0, big, true);
                        network.setMatrixDimension(uuid, level.dimension());
                        com.raishxn.gtna.api.capability.WirelessEnergyManager.addMaxCapacity(level, uuid, big);
                        com.raishxn.gtna.api.capability.WirelessEnergyManager.setEnergy(level, uuid,
                                com.typeomega.lib.data.Int128.fromString("1000000000000000000000000"));
                    });
                    return 1;
                })));
        event.getDispatcher().register(Commands.literal("typeomega_dev_fill")
                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("fluid", net.minecraft.commands.arguments.ResourceLocationArgument.id())
                                .then(Commands.argument("mb", com.mojang.brigadier.arguments.IntegerArgumentType
                                        .integer(1)).executes(ctx -> {
                                            var mc = Minecraft.getInstance();
                                            var server = mc.getSingleplayerServer();
                                            if (server == null || mc.player == null) return 0;
                                            var pos = BlockPosArgument.getBlockPos(ctx, "pos");
                                            var id = ctx.getArgument("fluid",
                                                    net.minecraft.resources.ResourceLocation.class);
                                            int mb = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx,
                                                    "mb");
                                            var dim = mc.player.level().dimension();
                                            server.execute(() -> {
                                                var level = server.getLevel(dim);
                                                var fluid = net.minecraftforge.registries.ForgeRegistries.FLUIDS
                                                        .getValue(id);
                                                if (level == null || fluid == null) return;
                                                if (MetaMachine.getMachine(level,
                                                        pos) instanceof com.typeomega.core.mega.common.MegaMachine m) {
                                                    long left = m.fillInputForTests(
                                                            new net.minecraftforge.fluids.FluidStack(fluid, mb));
                                                    com.typeomega.core.TypeOmegaMod.LOGGER.info(
                                                            "typeomega_dev_fill {} {} mB, {} did not fit", id, mb,
                                                            left);
                                                }
                                            });
                                            return 1;
                                        })))));
    }

    private static void build(net.minecraft.server.level.ServerLevel level, net.minecraft.resources.ResourceLocation id,
                              net.minecraft.core.BlockPos controller, int phases) {
        if (level == null || !(com.gregtechceu.gtceu.api.registry.GTRegistries.MACHINES
                .get(id) instanceof com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition def))
            return;
        var state = def.getBlock().defaultBlockState();
        var facing = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        if (state.hasProperty(facing)) state = state.setValue(facing, net.minecraft.core.Direction.NORTH);
        level.setBlock(controller, state, 3);
        if (!(MetaMachine.getMachine(level, controller) instanceof com.typeomega.core.mega.common.MegaMachine m) ||
                m.shape() == null) {
            buildPreviewShape(level, def, controller);
            return;
        }
        var shape = m.shape();
        int reach = Math.max(shape.nx, Math.max(shape.ny, shape.nz)) + 2;
        for (int cx = (controller.getX() - reach) >> 4; cx <= (controller.getX() + reach) >> 4; cx++)
            for (int cz = (controller.getZ() - reach) >> 4; cz <= (controller.getZ() + reach) >> 4; cz++)
                level.setChunkForced(cx, cz, true);
        for (int i = 0; i < shape.nz; i++)
            for (int j = 0; j < shape.ny; j++)
                for (int k = 0; k < shape.nx; k++) {
                    var part = shape.part(shape.letter(k, j, i));
                    if (part == null || part.phase() > phases) continue;
                    var at = shape.world(controller, net.minecraft.core.Direction.NORTH, k, j, i);
                    if (at.equals(controller)) continue;
                    level.setBlock(at, com.typeomega.core.mega.common.MegaCapture.block(part).defaultBlockState(),
                            2 | 16);
                }
        boolean formed = m.checkPatternWithLock();
        if (formed) m.onStructureFormed();
        com.typeomega.core.TypeOmegaMod.LOGGER.info("typeomega_dev_build {} at {}: formed={}", id, controller, formed);
    }

    /** Any other multiblock: its first GTCEu preview shape placed from {@code origin}, formed and opened. */
    private static void buildPreviewShape(net.minecraft.server.level.ServerLevel level,
                                          com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition def,
                                          net.minecraft.core.BlockPos at) {
        var origin = at;
        var shapes = def.getMatchingShapes();
        if (shapes.isEmpty()) {
            level.setBlock(origin, def.getBlock().defaultBlockState(), 3);
            var c = MetaMachine.getMachine(level, origin);
            if (c != null) for (var player : level.players()) MachineUIFactory.INSTANCE.openUI(c, player);
            com.typeomega.core.TypeOmegaMod.LOGGER.info("typeomega_dev_build {}: no preview shape, controller only",
                    def.getId());
            return;
        }
        var blocks = shapes.get(0).getBlocks();
        // The shape is shifted so its controller lands on the asked position.
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++)
                    if (blocks[x][y][z] != null && blocks[x][y][z].getBlockState().is(def.getBlock()))
                        origin = origin.offset(-x, -y, -z);
        net.minecraft.core.BlockPos controller = null;
        for (int x = 0; x < blocks.length; x++)
            for (int y = 0; y < blocks[x].length; y++)
                for (int z = 0; z < blocks[x][y].length; z++) {
                    var info = blocks[x][y][z];
                    if (info == null || info.getBlockState().isAir()) continue;
                    var pos = origin.offset(x, y, z);
                    var cp = new net.minecraft.world.level.ChunkPos(pos);
                    level.setChunkForced(cp.x, cp.z, true);
                    level.setBlock(pos, info.getBlockState(), 2 | 16);
                    if (info.getBlockState().is(def.getBlock())) controller = pos;
                }
        if (controller == null || !(MetaMachine.getMachine(level,
                controller) instanceof com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine c))
            return;
        boolean formed = c.checkPatternWithLock();
        if (formed) c.onStructureFormed();
        com.typeomega.core.TypeOmegaMod.LOGGER.info("typeomega_dev_build {} controller at {}: formed={}",
                def.getId(), controller, formed);
        for (var player : level.players()) MachineUIFactory.INSTANCE.openUI(c, player);
    }
}
