package com.typeomega.core.trophy;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.kardashev.KardashevData;
import com.typeomega.core.kardashev.KardashevLedger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Kardashev trophies (D-476): when the meter shows a team reaching a new type (I to VI), each member who is online,
 * or who logs in later, gets one Trofers large pillar for it, once.
 */
public final class KardashevTrophies extends SavedData {

    private static final String NAME = "typeomega_kardashev_trophies";
    private static final int CHECK_TICKS = 100;
    private static final String[] NAMES = { "", "Type I", "Type II", "Type III", "Type IV", "Type V", "Type VI" };

    /** Bit i set: the player already got the type i trophy. */
    private final Map<UUID, Integer> given = new HashMap<>();

    public static void init() {
        for (int i = 1; i < NAMES.length; i++) {
            TypeOmegaMod.REGISTRATE.addRawLang("typeomega.trophy.kardashev_" + i, "Kardashev " + NAMES[i]);
        }
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.trophy.kardashev_given",
                "Your team reached %s: trophy added to your inventory");
    }

    public static KardashevTrophies get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(KardashevTrophies::load, KardashevTrophies::new,
                NAME);
    }

    private static KardashevTrophies load(CompoundTag tag) {
        var out = new KardashevTrophies();
        for (String k : tag.getAllKeys()) out.given.put(UUID.fromString(k), tag.getInt(k));
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        given.forEach((k, v) -> tag.putInt(k.toString(), v));
        return tag;
    }

    /** The trophy item for type {@code type}, or empty when Trofers is not loaded. */
    public static ItemStack trophy(int type) {
        var item = BuiltInRegistries.ITEM.get(new ResourceLocation("trofers", "large_pillar"));
        if (item == Items.AIR) return ItemStack.EMPTY;
        var stack = new ItemStack(item);
        var entity = new CompoundTag();
        entity.putString("Trophy", TypeOmegaMod.MOD_ID + ":kardashev_" + type);
        stack.getOrCreateTag().put("BlockEntityTag", entity);
        return stack;
    }

    /** Gives the player every trophy up to {@code reachedType} not yet given; returns how many. */
    public int give(ServerPlayer player, int reachedType) {
        int mask = given.getOrDefault(player.getUUID(), 0);
        int count = 0;
        for (int t = 1; t <= Math.min(reachedType, NAMES.length - 1); t++) {
            if ((mask & (1 << t)) != 0) continue;
            ItemStack stack = trophy(t);
            if (stack.isEmpty()) return count;
            if (!player.getInventory().add(stack)) player.drop(stack, false);
            mask |= 1 << t;
            count++;
            player.sendSystemMessage(Component.translatable("typeomega.trophy.kardashev_given",
                    Component.translatable("typeomega.trophy.kardashev_" + t)).withStyle(ChatFormatting.GOLD));
        }
        if (count > 0) {
            given.put(player.getUUID(), mask);
            setDirty();
        }
        return count;
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        var server = event.getServer();
        if (event.phase != TickEvent.Phase.END || server.getTickCount() % CHECK_TICKS != 50) return;
        var data = KardashevData.get(server);
        var trophies = get(server);
        long time = server.overworld().getGameTime();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID team = KardashevLedger.teamOf(player.getUUID());
            if (team == null) continue;
            trophies.give(player, data.view(team, time).reading().reachedType());
        }
    }
}
