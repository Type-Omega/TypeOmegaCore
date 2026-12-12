package com.typeomega.core.mega.typezero;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.kardashev.KardashevData;
import com.typeomega.core.kardashev.KardashevLedger;

import java.util.UUID;

/**
 * D-541: proof of the first D-T ignition for the 0.8 book. When a Tokamak finishes a deuterium-tritium cycle into its
 * dynamos, the owner's team is marked once (kept with the Kardashev data, so it survives restarts) and every member
 * gets the advancement, now or at the next login.
 */
@Mod.EventBusSubscriber(modid = TypeOmegaMod.MOD_ID)
public final class FusionIgnition {

    public static final String MARK = "dt_ignition";
    public static final ResourceLocation ADVANCEMENT = TypeOmegaMod.id("type_zero/dt_ignition");

    private FusionIgnition() {}

    /** Called by the Tokamak after a finished cycle. */
    public static void onCycle(TokamakMachine tokamak) {
        var recipe = tokamak.getRecipeLogic().getLastRecipe();
        UUID owner = tokamak.getOwnerUUID();
        if (recipe == null || owner == null || !(tokamak.getLevel() instanceof ServerLevel level)) return;
        if (!TypeZeroRecipes.DT_RECIPE.equals(recipe.getId())) return;
        if (tokamak.getEnergyContainer().getEnergyCapacity() <= 0) return;
        MinecraftServer server = level.getServer();
        UUID team = KardashevLedger.teamOf(owner);
        KardashevData.get(server).markBuilt(team, MARK, server.overworld().getGameTime());
        for (ServerPlayer player : server.getPlayerList().getPlayers())
            if (team.equals(KardashevLedger.teamOf(player.getUUID()))) award(player);
    }

    public static boolean ignited(MinecraftServer server, UUID owner) {
        return KardashevData.get(server).built(KardashevLedger.teamOf(owner), MARK);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && ignited(player.server, player.getUUID()))
            award(player);
    }

    private static void award(ServerPlayer player) {
        var advancement = player.server.getAdvancements().getAdvancement(ADVANCEMENT);
        if (advancement == null) return;
        var progress = player.getAdvancements().getOrStartProgress(advancement);
        for (String criterion : progress.getRemainingCriteria())
            player.getAdvancements().award(advancement, criterion);
    }
}
