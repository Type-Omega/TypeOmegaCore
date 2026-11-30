package com.typeomega.core.subsidiary;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import com.typeomega.core.kardashev.KardashevLedger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * The subsidiary mode each team chose (playtest 01): Normal (steel) or Easy (neutronium). Chosen once per world and
 * kept for good; a team that never chose gets Normal.
 */
public final class SubsidiaryData extends SavedData {

    private static final String NAME = "typeomega_subsidiary";

    public enum Mode {
        NORMAL,
        EASY
    }

    private final Map<UUID, Mode> modes = new HashMap<>();

    public static SubsidiaryData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(SubsidiaryData::load, SubsidiaryData::new, NAME);
    }

    /** The team of a player (the FTB party when FTB Teams is loaded, else the player). */
    public static UUID scope(UUID player) {
        UUID team = KardashevLedger.teamOf(player);
        return team == null ? player : team;
    }

    public Mode mode(UUID player) {
        return modes.getOrDefault(scope(player), Mode.NORMAL);
    }

    public boolean chosen(UUID player) {
        return modes.containsKey(scope(player));
    }

    /** Records the choice; false when the team already chose, because the choice holds for the whole world. */
    public boolean choose(UUID player, Mode mode) {
        if (chosen(player)) return false;
        modes.put(scope(player), mode);
        setDirty();
        return true;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        modes.forEach((team, mode) -> tag.putString(team.toString(), mode.name()));
        return tag;
    }

    private static SubsidiaryData load(CompoundTag tag) {
        SubsidiaryData data = new SubsidiaryData();
        for (String key : tag.getAllKeys()) {
            try {
                data.modes.put(UUID.fromString(key), Mode.valueOf(tag.getString(key)));
            } catch (IllegalArgumentException ignored) {
                // A key or mode from an older save that no longer exists: that team chooses again.
            }
        }
        return data;
    }
}
