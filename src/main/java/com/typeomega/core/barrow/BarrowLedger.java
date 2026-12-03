package com.typeomega.core.barrow;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;

import com.typeomega.core.kardashev.KardashevLedger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Which Barrow milestones each team has reached (a bit per level), checked from the players' inventories. */
public final class BarrowLedger extends SavedData {

    private static final String NAME = "typeomega_barrow";
    /** Inventories are checked every 5 s: a milestone is a first-time event, not something to react to at once. */
    private static final int CHECK_TICKS = 100;

    private final Map<UUID, Integer> masks = new HashMap<>();

    public static BarrowLedger get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(BarrowLedger::load, BarrowLedger::new, NAME);
    }

    private static BarrowLedger load(CompoundTag tag) {
        var out = new BarrowLedger();
        for (String k : tag.getAllKeys()) out.masks.put(UUID.fromString(k), tag.getInt(k));
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        masks.forEach((k, v) -> tag.putInt(k.toString(), v));
        return tag;
    }

    public int level(UUID team) {
        return team == null ? 0 : BarrowScale.level(masks.getOrDefault(team, 0));
    }

    /** GameTests: puts {@code team} at {@code level} (every milestone up to it held). */
    public void setLevelForTests(UUID team, int level) {
        masks.put(team, level <= 0 ? 0 : (1 << (level + 1)) - 2);
        setDirty();
    }

    /** Marks the milestones the player holds for the player's team; tells the player about each new one. */
    public void check(ServerPlayer player) {
        UUID team = KardashevLedger.teamOf(player.getUUID());
        if (team == null) return;
        int mask = masks.getOrDefault(team, 0);
        int before = mask;
        for (int i = 1; i < BarrowScale.LEVELS.length; i++) {
            if ((mask & (1 << i)) != 0) continue;
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(BarrowScale.LEVELS[i].milestone()));
            if (item == net.minecraft.world.item.Items.AIR ||
                    !player.getInventory().contains(item.getDefaultInstance()))
                continue;
            mask |= 1 << i;
            player.sendSystemMessage(Component.translatable("typeomega.barrow.reached",
                    BarrowScale.LEVELS[i].label(), BarrowScale.name(i)).withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (mask != before) {
            masks.put(team, mask);
            setDirty();
        }
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.getServer().getTickCount() % CHECK_TICKS != 0) return;
        var ledger = get(event.getServer());
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) ledger.check(player);
    }
}
