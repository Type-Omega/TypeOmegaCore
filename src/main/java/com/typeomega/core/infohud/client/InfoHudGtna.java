package com.typeomega.core.infohud.client;

import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.raishxn.gtna.client.hud.WirelessEnergyHudState;
import com.typeomega.lib.ui.hud.HudRegistry;
import com.typeomega.lib.ui.hud.MoveableHud;

import java.util.List;

/** The GTNA wireless energy lines; only touched when GTNA is loaded, so the core runs without it. */
@OnlyIn(Dist.CLIENT)
final class InfoHudGtna {

    private InfoHudGtna() {}

    // EN: Asked through the lib's HUD registry, not GTNA's config class: the packed GTNA build and the one the core
    // compiles against declare that config field with different types, and reading it crashed the client.
    // PT: Perguntado pelo registro de HUDs da lib, não pela classe de config do GTNA: o GTNA do pack e o que o core
    // usa para compilar declaram esse campo com tipos diferentes, e lê-lo derrubava o cliente.
    // ZH: 通过 lib 的 HUD 注册表查询，而不是读取 GTNA 的配置类：整合包中的 GTNA 与核心编译所用的版本对该配置
    // 字段声明的类型不同，直接读取会导致客户端崩溃。
    /** The player turned the wireless energy HUD on (in GTNA's config or the HUD editor). */
    static boolean wirelessOn() {
        return HudRegistry.get("gtna:wireless_energy").map(MoveableHud::isEnabled).orElse(false);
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
