package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.blockentity.PipeBlockEntity;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.TickableSubscription;
import com.gregtechceu.gtceu.api.machine.feature.IAutoOutputFluid;
import com.gregtechceu.gtceu.common.data.GTMaterials;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import com.typeomega.core.steampipe.SteamPipeType.SteamPipeData;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.EnumMap;
import java.util.Map;

/**
 * Steam pipe (ported from GTOCore): carries only GTCEu steam, with no rate limit, straight from the face it enters to
 * every machine face on the net. Every 10 ticks it also pulls steam from neighbouring machines that do not push it out
 * on their own.
 */
public class SteamPipeBlockEntity extends PipeBlockEntity<SteamPipeType, SteamPipeData> {

    private static final int PULL_INTERVAL = 10;

    private final Map<Direction, LazyOptional<IFluidHandler>> handlers = new EnumMap<>(Direction.class);
    private WeakReference<SteamPipeNet> net = new WeakReference<>(null);
    private @Nullable TickableSubscription pullTick;
    private boolean routing;

    public SteamPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isSteam(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid() == GTMaterials.Steam.getFluid();
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.FLUID_HANDLER && side != null && isConnected(side) && !isRemoved()) {
            return handlers.computeIfAbsent(side, s -> LazyOptional.of(() -> new Handler(s))).cast();
        }
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        handlers.values().forEach(LazyOptional::invalidate);
        handlers.clear();
    }

    @Override
    public boolean canAttachTo(Direction side) {
        return level != null && SteamPipeBlock.acceptsPipe(level.getBlockEntity(getBlockPos().relative(side)), side);
    }

    @Override
    public void setConnection(Direction side, boolean connected, boolean fromNeighbor) {
        super.setConnection(side, connected, fromNeighbor);
        var old = handlers.remove(side);
        if (old != null) old.invalidate();
        updatePullTick();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        updatePullTick();
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (pullTick != null) unsubscribe(pullTick);
        pullTick = null;
    }

    private void updatePullTick() {
        if (level == null || level.isClientSide) return;
        boolean wanted = false;
        for (Direction side : Direction.values()) {
            if (isConnected(side) && !(getNeighbor(side) instanceof SteamPipeBlockEntity)) wanted = true;
        }
        if (wanted && pullTick == null) pullTick = subscribeServerTick(this::pull);
        else if (!wanted && pullTick != null) {
            unsubscribe(pullTick);
            pullTick = null;
        }
    }

    private void pull() {
        if (getOffsetTimer() % PULL_INTERVAL != 0) return;
        for (Direction side : Direction.values()) {
            if (!isConnected(side)) continue;
            var be = getNeighbor(side);
            if (be == null || be instanceof SteamPipeBlockEntity) continue;
            // EN: a machine that already pushes steam into this pipe is left alone, or it would be moved twice.
            // PT: máquina que já empurra vapor para este cano fica de fora, senão o vapor andaria duas vezes.
            // ZH: 已主动向本管道输出蒸汽的机器跳过，否则蒸汽会被重复搬运。
            if (be instanceof IMachineBlockEntity mbe && mbe.getMetaMachine() instanceof IAutoOutputFluid out &&
                    out.isAutoOutputFluids() && out.getOutputFacingFluids() == side.getOpposite())
                continue;
            var source = be.getCapability(ForgeCapabilities.FLUID_HANDLER, side.getOpposite()).orElse(null);
            if (source == null) continue;
            var offer = source.drain(new FluidStack(GTMaterials.Steam.getFluid(), Integer.MAX_VALUE),
                    IFluidHandler.FluidAction.SIMULATE);
            if (offer.isEmpty()) continue;
            int accepted = route(offer, side, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) continue;
            var taken = source.drain(new FluidStack(offer.getFluid(), accepted), IFluidHandler.FluidAction.EXECUTE);
            int moved = route(taken, side, IFluidHandler.FluidAction.EXECUTE);
            if (moved < taken.getAmount()) source.fill(new FluidStack(taken.getFluid(), taken.getAmount() - moved),
                    IFluidHandler.FluidAction.EXECUTE);
        }
    }

    /** Sends steam entering from {@code from} to every other face on the net, nearest first. */
    int route(FluidStack stack, Direction from, IFluidHandler.FluidAction action) {
        if (!isSteam(stack) || routing || level == null || level.isClientSide) return 0;
        var current = net();
        if (current == null) return 0;
        int remaining = stack.getAmount();
        routing = true;
        try {
            for (var path : current.routes(getPipePos())) {
                if (remaining <= 0) break;
                if (path.pipe() == this && path.facing() == from) continue;
                var target = path.getHandler(level);
                if (target == null) continue;
                remaining -= target.fill(new FluidStack(stack.getFluid(), remaining), action);
            }
        } finally {
            routing = false;
        }
        return stack.getAmount() - remaining;
    }

    private @Nullable SteamPipeNet net() {
        var current = net.get();
        if (current != null && current.isValid() && current.containsNode(getPipePos())) return current;
        current = SteamPipeNet.Level.getOrCreate((ServerLevel) level).getNetFromPos(getPipePos());
        net = new WeakReference<>(current);
        return current;
    }

    private final class Handler implements IFluidHandler {

        private final Direction side;

        Handler(Direction side) {
            this.side = side;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return isSteam(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return route(resource, side, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
