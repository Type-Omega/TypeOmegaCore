package com.typeomega.core.infohud.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.infohud.InfoHudConfig;
import com.typeomega.core.infohud.InfoHudText;
import com.typeomega.lib.ui.hud.MoveableHud;

import java.util.List;

/**
 * The world info HUD: player, world and location sections on a dark glass panel, in the lib's HUD editor (key H)
 * with the other HUDs. The lines are built once a tick at most, not once per frame.
 */
@OnlyIn(Dist.CLIENT)
public final class InfoHudOverlay implements MoveableHud {

    public static final InfoHudOverlay INSTANCE = new InfoHudOverlay();
    private static final int LINE = 11;
    private static final int PAD = 6;

    private List<InfoHudLines.Line> cached = List.of();
    private long cachedTick = Long.MIN_VALUE;

    private InfoHudOverlay() {}

    private List<InfoHudLines.Line> lines() {
        var level = Minecraft.getInstance().level;
        long tick = level == null ? Long.MIN_VALUE : level.getGameTime();
        if (tick != cachedTick) {
            cached = InfoHudLines.build();
            cachedTick = tick;
        }
        return cached;
    }

    @Override
    public String id() {
        return TypeOmegaMod.MOD_ID + ":info";
    }

    @Override
    public Component displayName() {
        return InfoHudText.tr("name");
    }

    @Override
    public int defaultXPercent() {
        return 1;
    }

    @Override
    public int defaultYPercent() {
        return 2;
    }

    @Override
    public int width() {
        var font = Minecraft.getInstance().font;
        int width = 120;
        for (var line : lines()) width = Math.max(width, font.width(line.text()));
        return (int) Math.ceil((width + PAD * 2) * InfoHudConfig.scaleX());
    }

    @Override
    public int height() {
        return (int) Math.ceil((Math.max(1, lines().size()) * LINE + PAD * 2) * InfoHudConfig.scaleY());
    }

    @Override
    public void render(GuiGraphics graphics, int x, int y, int width, int height) {
        // The width and height scale set with /omegahud scale: the panel is drawn at full size and shrunk or grown
        // around its
        // corner.
        float sx = (float) InfoHudConfig.scaleX(), sy = (float) InfoHudConfig.scaleY();
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(sx, sy, 1);
        draw(graphics, 0, 0, Math.round(width / sx), Math.round(height / sy));
        graphics.pose().popPose();
    }

    private void draw(GuiGraphics graphics, int x, int y, int width, int height) {
        // EN: Rounded translucent panel and thin rules, to sit with Modern UI's smooth text and rounded widgets.
        // PT: Painel translúcido arredondado e linhas finas, para combinar com o texto suave e os widgets
        // arredondados do Modern UI.
        // ZH: 圆角半透明面板与细分隔线，以配合 Modern UI 的平滑字体和圆角控件。
        roundedRect(graphics, x, y, width, height, 6, 0xA8101418);
        var font = Minecraft.getInstance().font;
        var lines = lines();
        for (int i = 0; i < lines.size(); i++) {
            var line = lines.get(i);
            int ly = y + PAD + i * LINE;
            if (line.header()) {
                if (i > 0) graphics.fill(x + PAD, ly - 3, x + width - PAD, ly - 2, 0x26FFFFFF);
                graphics.fill(x + PAD, ly + 1, x + PAD + 2, ly + 8, 0xFF7FD8FF);
                graphics.drawString(font, line.text(), x + PAD + 6, ly, 0xFFFFFF, false);
            } else {
                graphics.drawString(font, line.text(), x + PAD + 6, ly, 0xC8D0D8, false);
            }
        }
    }

    /** A filled rectangle with rounded corners, drawn row by row at the corners. */
    private static void roundedRect(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt((double) r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    @Override
    public boolean isEnabled() {
        return InfoHudConfig.enabled();
    }

    @Override
    public void setEnabled(boolean enabled) {
        InfoHudConfig.set(enabled);
    }

    @Override
    public boolean shouldRenderInGame() {
        var mc = Minecraft.getInstance();
        return mc.level != null && mc.player != null && !mc.options.renderDebug;
    }
}
