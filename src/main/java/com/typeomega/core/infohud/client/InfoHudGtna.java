package com.typeomega.core.infohud.client;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.raishxn.gtna.client.hud.WirelessEnergyHudState;
import com.raishxn.gtna.config.ConfigHolder;

import java.util.List;

/** The GTNA wireless energy lines; only touched when GTNA is loaded, so the core runs without it. */
@OnlyIn(Dist.CLIENT)
final class InfoHudGtna {

    private InfoHudGtna() {}

    /** The player turned the wireless energy HUD on (in GTNA's config or the HUD editor). */
    static boolean wirelessOn() {
        return ConfigHolder.INSTANCE != null && ConfigHolder.INSTANCE.client.wirelessEnergyHud;
    }

    static boolean hasNetwork() {
        return WirelessEnergyHudState.hasNetwork();
    }

    static List<Component> wirelessLines() {
        return List.of(
                Component.translatable("gtna.hud.wireless_energy.balance", WirelessEnergyHudState.balance(),
                        WirelessEnergyHudState.capacity()),
                Component.translatable("gtna.hud.wireless_energy.flow", WirelessEnergyHudState.input(),
                        WirelessEnergyHudState.output()),
                Component.translatable("gtna.hud.wireless_energy.connections",
                        WirelessEnergyHudState.connections()));
    }
}
