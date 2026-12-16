package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.block.PipeBlock;
import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;
import com.gregtechceu.gtceu.api.pipenet.IPipeNode;
import com.gregtechceu.gtceu.api.registry.registrate.provider.GTBlockstateProvider;
import com.gregtechceu.gtceu.client.model.pipe.PipeModel;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.steampipe.SteamPipeType.SteamPipeData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class SteamPipeBlock extends PipeBlock<SteamPipeType, SteamPipeData, SteamPipeNet.Level> {

    public SteamPipeBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
        super(properties, SteamPipeType.STEAM);
    }

    /** A steam pipe connects to anything that handles fluids on that face. */
    static boolean acceptsPipe(@Nullable BlockEntity be, Direction side) {
        return be != null && !(be instanceof SteamPipeBlockEntity) &&
                be.getCapability(ForgeCapabilities.FLUID_HANDLER, side.getOpposite()).isPresent();
    }

    @Override
    public SteamPipeNet.Level getWorldPipeNet(ServerLevel level) {
        return SteamPipeNet.Level.getOrCreate(level);
    }

    @Override
    public BlockEntityType<? extends PipeBlockEntity<SteamPipeType, SteamPipeData>> getBlockEntityType() {
        return SteamPipes.BLOCK_ENTITY.get();
    }

    @Override
    public SteamPipeData createRawData(BlockState state, @Nullable ItemStack stack) {
        return SteamPipeData.INSTANCE;
    }

    @Override
    public SteamPipeData createProperties(IPipeNode<SteamPipeType, SteamPipeData> pipe) {
        return SteamPipeData.INSTANCE;
    }

    @Override
    public SteamPipeData getFallbackType() {
        return SteamPipeData.INSTANCE;
    }

    @Override
    public PipeModel createPipeModel(GTBlockstateProvider provider) {
        return new PipeModel(this, provider, SteamPipeType.STEAM.getThickness(),
                TypeOmegaMod.id("block/pipe/steam_pipe_side"), TypeOmegaMod.id("block/pipe/steam_pipe_in"));
    }

    @Override
    public boolean canPipesConnect(IPipeNode<SteamPipeType, SteamPipeData> self, Direction side,
                                   IPipeNode<SteamPipeType, SteamPipeData> other) {
        return self instanceof SteamPipeBlockEntity && other instanceof SteamPipeBlockEntity;
    }

    @Override
    public boolean canPipeConnectToBlock(IPipeNode<SteamPipeType, SteamPipeData> self, Direction side,
                                         @Nullable BlockEntity be) {
        return acceptsPipe(be, side);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip,
                                TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable(SteamPipes.TIP_ONLY_STEAM).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(SteamPipes.TIP_UNLIMITED).withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable(SteamPipes.TIP_PULL).withStyle(ChatFormatting.GRAY));
    }
}
