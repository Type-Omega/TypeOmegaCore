package com.typeomega.core.infohud.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import com.typeomega.core.infohud.InfoHudConfig;
import com.typeomega.lib.ui.hud.HudRegistry;

/** Client side of the world info HUD: its config file and its place in the lib's HUD registry. */
@OnlyIn(Dist.CLIENT)
public final class InfoHudClient {

    private InfoHudClient() {}

    @SuppressWarnings("removal")
    public static void init() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, InfoHudConfig.SPEC, "typeomega-info-hud.toml");
        FMLJavaModLoadingContext.get().getModEventBus().addListener(InfoHudClient::onClientSetup);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(InfoHudCommand::register);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> HudRegistry.register(InfoHudOverlay.INSTANCE));
    }
}
