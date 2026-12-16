package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.pipenet.PipeNetWalker;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import com.typeomega.core.steampipe.SteamPipeType.SteamPipeData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Walks a steam net from one pipe and lists every fluid-handling neighbour, nearest first. */
final class SteamNetWalker extends PipeNetWalker<SteamPipeBlockEntity, SteamPipeData, SteamPipeNet> {

    private final List<SteamRoutePath> routes;

    static List<SteamRoutePath> walk(SteamPipeNet net, BlockPos from) {
        var walker = new SteamNetWalker(net, from, 1, new ArrayList<>());
        walker.traversePipeNet();
        return walker.isFailed() ? List.of() : List.copyOf(walker.routes);
    }

    private SteamNetWalker(SteamPipeNet net, BlockPos pos, int walked, List<SteamRoutePath> routes) {
        super(net, pos, walked);
        this.routes = routes;
    }

    @Override
    protected SteamNetWalker createSubWalker(SteamPipeNet net, Direction facing, BlockPos next, int walked) {
        return new SteamNetWalker(net, next, walked, routes);
    }

    @Override
    protected void checkPipe(SteamPipeBlockEntity pipe, BlockPos pos) {}

    @Override
    protected void checkNeighbour(SteamPipeBlockEntity pipe, BlockPos pos, Direction facing,
                                  @Nullable BlockEntity neighbour) {
        if (neighbour != null && !(neighbour instanceof SteamPipeBlockEntity) && pipe.isConnected(facing) &&
                neighbour.getCapability(ForgeCapabilities.FLUID_HANDLER, facing.getOpposite()).isPresent()) {
            routes.add(new SteamRoutePath(pipe, facing, getWalkedBlocks()));
        }
    }

    @Override
    protected Class<SteamPipeBlockEntity> getBasePipeClass() {
        return SteamPipeBlockEntity.class;
    }
}
