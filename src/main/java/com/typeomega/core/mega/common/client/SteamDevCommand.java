package com.typeomega.core.mega.common.client;

import com.gregtechceu.gtceu.api.capability.recipe.FluidRecipeCapability;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.capability.recipe.ItemRecipeCapability;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableFluidTank;
import com.gregtechceu.gtceu.api.machine.trait.NotifiableItemStackHandler;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;

import java.util.Map;
import java.util.function.Consumer;

/**
 * Bench aid for GTNA's steam multiblocks (registered with {@link MegaDevCommand}, same dev gate):
 * {@code /typeomega_dev_steam_steel <pos> <radius>} swaps the bronze casings around a controller for steel and
 * re-forms it; {@code /typeomega_dev_steam_click <pos> <action>} presses a screen button on the server copy;
 * {@code /typeomega_dev_steam_fill <pos> <mb>} fills its steam hatch; {@code /typeomega_dev_steam_insert <pos> <item>
 * <count>} puts items in the first empty input slot.
 */
public final class SteamDevCommand {

    private SteamDevCommand() {}

    public static void register(RegisterClientCommandsEvent event) {
        var d = event.getDispatcher();
        d.register(
                Commands.literal("typeomega_dev_steam_steel").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 16)).executes(ctx -> {
                            int r = IntegerArgumentType.getInteger(ctx, "radius");
                            return onServer(BlockPosArgument.getBlockPos(ctx, "pos"),
                                    (level, pos) -> steel(level, pos, r));
                        }))));
        d.register(
                Commands.literal("typeomega_dev_steam_click").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("action", StringArgumentType.word()).executes(ctx -> {
                            String action = StringArgumentType.getString(ctx, "action");
                            var buf = new net.minecraft.network.FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
                            new com.lowdragmc.lowdraglib.gui.util.ClickData().writeToBuf(buf);
                            var click = com.lowdragmc.lowdraglib.gui.util.ClickData.readFromBuf(buf);
                            return onServer(BlockPosArgument.getBlockPos(ctx, "pos"), (level, pos) -> {
                                if (MetaMachine.getMachine(level,
                                        pos) instanceof com.raishxn.gtna.common.machine.multiMachineBase.SteamMultiMachineBase m)
                                    m.handleDisplayClick(action, click);
                            });
                        }))));
        d.register(
                Commands.literal("typeomega_dev_steam_fill").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("mb", IntegerArgumentType.integer(1)).executes(ctx -> {
                            int mb = IntegerArgumentType.getInteger(ctx, "mb");
                            return onServer(BlockPosArgument.getBlockPos(ctx, "pos"),
                                    (level, pos) -> forEachPart(level, pos,
                                            part -> {
                                                for (var list : part.getRecipeHandlers())
                                                    for (var h : list.getCapability(FluidRecipeCapability.CAP))
                                                        if (h instanceof NotifiableFluidTank tank &&
                                                                tank.getHandlerIO() == IO.IN)
                                                            tank.setFluidInTank(0, GTMaterials.Steam.getFluid(mb));
                                            }));
                        }))));
        d.register(Commands.literal("typeomega_dev_steam_insert")
                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("item", ResourceLocationArgument.id())
                                .then(Commands.argument("count", IntegerArgumentType.integer(1, 64)).executes(ctx -> {
                                    ResourceLocation id = ctx.getArgument("item", ResourceLocation.class);
                                    int count = IntegerArgumentType.getInteger(ctx, "count");
                                    var item = ForgeRegistries.ITEMS.getValue(id);
                                    return onServer(BlockPosArgument.getBlockPos(ctx, "pos"), (level, pos) -> {
                                        boolean[] done = { false };
                                        forEachPart(level, pos, part -> {
                                            for (var list : part.getRecipeHandlers())
                                                for (var h : list.getCapability(ItemRecipeCapability.CAP))
                                                    if (h instanceof NotifiableItemStackHandler inv &&
                                                            inv.getHandlerIO() == IO.IN) {
                                                                for (int i = 0; i < inv.getSlots() && !done[0]; i++) {
                                                                    if (!inv.getStackInSlot(i).isEmpty()) continue;
                                                                    inv.setStackInSlot(i, new ItemStack(item, count));
                                                                    done[0] = true;
                                                                }
                                                            }
                                        });
                                    });
                                })))));
    }

    private interface ServerAction {

        void run(ServerLevel level, BlockPos pos);
    }

    private static int onServer(BlockPos pos, ServerAction action) {
        var mc = Minecraft.getInstance();
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return 0;
        var dim = mc.player.level().dimension();
        server.execute(() -> {
            var level = server.getLevel(dim);
            if (level != null) action.run(level, pos);
        });
        return 1;
    }

    private static void forEachPart(ServerLevel level, BlockPos pos,
                                    Consumer<com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart> each) {
        if (MetaMachine.getMachine(level, pos) instanceof MultiblockControllerMachine c) c.getParts().forEach(each);
    }

    private static void steel(ServerLevel level, BlockPos controller, int r) {
        Map<Block, Block> steelOf = Map.of(
                GTBlocks.CASING_BRONZE_BRICKS.get(), GTBlocks.CASING_STEEL_SOLID.get(),
                GTBlocks.CASING_BRONZE_GEARBOX.get(), GTBlocks.CASING_STEEL_GEARBOX.get(),
                GTBlocks.CASING_BRONZE_PIPE.get(), GTBlocks.CASING_STEEL_PIPE.get(),
                GTBlocks.FIREBOX_BRONZE.get(), GTBlocks.FIREBOX_STEEL.get(),
                com.raishxn.gtna.common.data.GTNABlocks.INDUSTRIAL_STEAM_CASING.get(),
                com.raishxn.gtna.common.data.GTNABlocks.ADVANCED_INDUSTRIAL_STEAM_CASING.get(),
                ChemicalHelper.getBlock(TagPrefix.frameGt, GTMaterials.Bronze),
                ChemicalHelper.getBlock(TagPrefix.frameGt, GTMaterials.Steel));
        for (BlockPos p : BlockPos.betweenClosed(controller.offset(-r, -r, -r), controller.offset(r, r, r))) {
            Block steel = steelOf.get(level.getBlockState(p).getBlock());
            if (steel != null) level.setBlock(p, steel.defaultBlockState(), 2 | 16);
        }
        if (MetaMachine.getMachine(level, controller) instanceof MultiblockControllerMachine c &&
                c.checkPatternWithLock()) {
            c.onStructureFormed();
        }
    }
}
