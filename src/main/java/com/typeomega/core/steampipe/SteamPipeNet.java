package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.pipenet.LevelPipeNet;
import com.gregtechceu.gtceu.api.pipenet.Node;
import com.gregtechceu.gtceu.api.pipenet.PipeNet;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.steampipe.SteamPipeType.SteamPipeData;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Steam pipe net: caches, per pipe, every machine face the net can reach (cleared on any change). */
public final class SteamPipeNet extends PipeNet<SteamPipeData> {

    private final Map<BlockPos, List<SteamRoutePath>> routes = new HashMap<>();

    public SteamPipeNet(Level world) {
        super(world);
    }

    public List<SteamRoutePath> routes(BlockPos pipePos) {
        return routes.computeIfAbsent(pipePos, pos -> SteamNetWalker.walk(this, pos));
    }

    @Override
    public void onNeighbourUpdate(BlockPos fromPos) {
        routes.clear();
    }

    @Override
    public void onPipeConnectionsUpdate() {
        routes.clear();
    }

    @Override
    protected void transferNodeData(Map<BlockPos, Node<SteamPipeData>> transferred, PipeNet<SteamPipeData> parent) {
        super.transferNodeData(transferred, parent);
        routes.clear();
        ((SteamPipeNet) parent).routes.clear();
    }

    @Override
    protected void writeNodeData(SteamPipeData data, CompoundTag tag) {}

    @Override
    protected SteamPipeData readNodeData(CompoundTag tag) {
        return SteamPipeData.INSTANCE;
    }

    public static final class Level extends LevelPipeNet<SteamPipeData, SteamPipeNet> {

        private static final String DATA_ID = "typeomega_steam_pipe_net";

        public static Level getOrCreate(ServerLevel level) {
            return level.getDataStorage().computeIfAbsent(tag -> new Level(level, tag), () -> new Level(level),
                    DATA_ID);
        }

        public Level(ServerLevel level) {
            super(level);
        }

        public Level(ServerLevel level, CompoundTag tag) {
            super(level, tag);
        }

        @Override
        protected SteamPipeNet createNetInstance() {
            return new SteamPipeNet(this);
        }
    }
}
