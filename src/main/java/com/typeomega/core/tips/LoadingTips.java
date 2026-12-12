package com.typeomega.core.tips;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;

import java.util.concurrent.ThreadLocalRandom;

/**
 * D-540: one tip under the screens shown while a world loads or the client joins a server. The tip is picked when
 * the screen opens, so it does not change while it is read.
 */
public final class LoadingTips {

    private static Screen shownOn;
    private static int tip;

    private LoadingTips() {}

    private static boolean loading(Screen screen) {
        return screen instanceof LevelLoadingScreen || screen instanceof ReceivingLevelScreen ||
                screen instanceof ProgressScreen || screen instanceof ConnectScreen ||
                screen instanceof GenericDirtMessageScreen;
    }

    public static void onRender(ScreenEvent.Render.Post event) {
        Screen screen = event.getScreen();
        if (!loading(screen)) return;
        if (screen != shownOn) {
            shownOn = screen;
            tip = ThreadLocalRandom.current().nextInt(LoadingTipText.ENGLISH.length);
        }
        var font = Minecraft.getInstance().font;
        var text = Component.translatable(LoadingTipText.PREFIX + tip);
        int width = Math.min(screen.width - 40, 420);
        var lines = font.split(text, width);
        int y = screen.height - 18 - lines.size() * (font.lineHeight + 2);
        for (var line : lines) {
            event.getGuiGraphics().drawString(font, line, (screen.width - font.width(line)) / 2, y, 0xFFE8B04A);
            y += font.lineHeight + 2;
        }
    }
}
