package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.pipenet.IRoutePath;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;

import org.jetbrains.annotations.Nullable;

/** One machine face reachable from a steam pipe: the pipe next to it and the side it faces. */
public record SteamRoutePath(SteamPipeBlockEntity pipe, Direction facing, int distance)
        implements IRoutePath<IFluidHandler> {

    @Override
    public BlockPos getTargetPipePos() {
        return pipe.getPipePos();
    }

    @Override
    public Direction getTargetFacing() {
        return facing;
    }

    @Override
    public int getDistance() {
        return distance;
    }

    @Override
    public @Nullable IFluidHandler getHandler(Level level) {
        var be = pipe.getNeighbor(facing);
        if (be == null || be instanceof SteamPipeBlockEntity) return null;
        return be.getCapability(ForgeCapabilities.FLUID_HANDLER, facing.getOpposite()).orElse(null);
    }
}
