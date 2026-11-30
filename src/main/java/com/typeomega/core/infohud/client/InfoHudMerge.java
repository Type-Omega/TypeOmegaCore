package com.typeomega.core.infohud.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.ModList;

import com.typeomega.core.infohud.InfoHudConfig;
import com.typeomega.core.kardashev.hud.KardashevHudConfig;

/**
 * Which other HUDs the world info HUD takes in. A HUD the player turned on shows as a section of the info panel while
 * that panel is on, and its own panel is hidden so nothing is drawn twice.
 */
@OnlyIn(Dist.CLIENT)
public final class InfoHudMerge {

    private InfoHudMerge() {}

    public static boolean kardashev() {
        return InfoHudConfig.enabled() && KardashevHudConfig.enabled();
    }

    public static boolean wireless() {
        return InfoHudConfig.enabled() && ModList.get().isLoaded("gtna") && InfoHudGtna.wirelessOn();
    }
}
