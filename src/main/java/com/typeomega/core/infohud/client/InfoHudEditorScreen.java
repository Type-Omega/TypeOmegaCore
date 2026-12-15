package com.typeomega.core.infohud.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.typeomega.core.infohud.InfoHudConfig;
import com.typeomega.core.infohud.InfoHudText;
import com.typeomega.lib.ui.hud.HudRegistry;
import com.typeomega.lib.ui.hud.MoveableHud;
import org.jetbrains.annotations.NotNull;

/**
 * Editor of the world info HUD, opened with {@code /omegahud} or its key: drag the panel to move it, drag the
 * corner handle to resize it, and switch each line on or off with the buttons. Everything is saved as it changes.
 */
@OnlyIn(Dist.CLIENT)
public final class InfoHudEditorScreen extends Screen {

    private static final int HANDLE = 8;
    private static final int OUTLINE = 0xFF7FDBFF;
    private static final int BUTTON_W = 110, BUTTON_H = 18;

    private enum Drag {
        NONE,
        MOVE,
        RESIZE
    }

    private Drag drag = Drag.NONE;
    private int startX, startY, offsetX, offsetY;
    private int startWidth, startHeight;
    private double startScaleX, startScaleY;

    public InfoHudEditorScreen() {
        super(InfoHudText.tr("editor.title"));
    }

    @Override
    protected void init() {
        int x = width - BUTTON_W - 6;
        int y = 6;
        addRenderableWidget(Button.builder(onOff(InfoHudText.tr("name"), InfoHudConfig.enabled()), b -> {
            InfoHudConfig.set(!InfoHudConfig.enabled());
            b.setMessage(onOff(InfoHudText.tr("name"), InfoHudConfig.enabled()));
        }).bounds(x, y, BUTTON_W, BUTTON_H).build());
        y += BUTTON_H + 4;
        for (String line : InfoHudConfig.LINES) {
            Component name = InfoHudText.tr("line." + line);
            addRenderableWidget(Button.builder(onOff(name, InfoHudConfig.shown(line)), b -> {
                InfoHudConfig.setShown(line, !InfoHudConfig.shown(line));
                b.setMessage(onOff(name, InfoHudConfig.shown(line)));
            }).bounds(x, y, BUTTON_W, BUTTON_H).build());
            y += BUTTON_H + 2;
        }
        y += 4;
        addRenderableWidget(Button.builder(InfoHudText.tr("editor.reset"), b -> {
            InfoHudConfig.reset();
            rebuildWidgets();
        }).bounds(x, y, BUTTON_W, BUTTON_H).build());
        y += BUTTON_H + 2;
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(x, y, BUTTON_W, BUTTON_H).build());
    }

    private static Component onOff(Component name, boolean on) {
        return Component.empty().append(name).append(": ")
                .append(on ? CommonComponents.OPTION_ON.copy().withStyle(s -> s.withColor(0x55FF55)) :
                        CommonComponents.OPTION_OFF.copy().withStyle(s -> s.withColor(0xFF5555)));
    }

    private Rect2i bounds() {
        MoveableHud hud = InfoHudOverlay.INSTANCE;
        Rect2i base = HudRegistry.bounds(hud, width, height);
        if (drag != Drag.MOVE) return base;
        return new Rect2i(Mth.clamp(base.getX() + offsetX, 0, Math.max(0, width - base.getWidth())),
                Mth.clamp(base.getY() + offsetY, 0, Math.max(0, height - base.getHeight())),
                base.getWidth(), base.getHeight());
    }

    @Override
    public void render(@NotNull GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Rect2i b = bounds();
        InfoHudOverlay.INSTANCE.render(g, b.getX(), b.getY(), b.getWidth(), b.getHeight());
        MoveableHud.drawOutline(g, b, OUTLINE);
        int hx = b.getX() + b.getWidth() - HANDLE, hy = b.getY() + b.getHeight() - HANDLE;
        g.fill(hx, hy, hx + HANDLE, hy + HANDLE, onHandle(b, mouseX, mouseY) || drag == Drag.RESIZE ?
                0xFFFFFFFF : OUTLINE);
        g.drawCenteredString(font, title, (width - BUTTON_W) / 2, height - 30, 0xFFFFFFFF);
        g.drawCenteredString(font, InfoHudText.tr("editor.hint",
                String.format(java.util.Locale.ROOT, "%.2f", InfoHudConfig.scaleX()),
                String.format(java.util.Locale.ROOT, "%.2f", InfoHudConfig.scaleY())),
                (width - BUTTON_W) / 2, height - 18, 0xFFAAAAAA);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private static boolean onHandle(Rect2i b, double x, double y) {
        int right = b.getX() + b.getWidth(), bottom = b.getY() + b.getHeight();
        return x >= right - HANDLE - 2 && x <= right + 2 && y >= bottom - HANDLE - 2 && y <= bottom + 2;
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics graphics) {
        // The world stays visible so the HUD is placed against the real scene.
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;
        Rect2i b = bounds();
        if (onHandle(b, mouseX, mouseY)) {
            drag = Drag.RESIZE;
            startWidth = b.getWidth();
            startHeight = b.getHeight();
            startScaleX = InfoHudConfig.scaleX();
            startScaleY = InfoHudConfig.scaleY();
        } else if (b.contains((int) mouseX, (int) mouseY)) {
            drag = Drag.MOVE;
        } else {
            return false;
        }
        startX = (int) mouseX;
        startY = (int) mouseY;
        offsetX = offsetY = 0;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (drag == Drag.MOVE) {
            offsetX = (int) mouseX - startX;
            offsetY = (int) mouseY - startY;
            return true;
        }
        if (drag == Drag.RESIZE) {
            // EN: Each axis follows the mouse on its own (new size / old size); Shift keeps the proportion.
            // PT: Cada eixo segue o mouse sozinho (tamanho novo / antigo); com Shift mantém a proporção.
            // ZH: 每个轴独立跟随鼠标（新尺寸 / 旧尺寸）；按住 Shift 保持比例。
            double rx = Math.max(1, startWidth + (mouseX - startX)) / (double) Math.max(1, startWidth);
            double ry = Math.max(1, startHeight + (mouseY - startY)) / (double) Math.max(1, startHeight);
            if (hasShiftDown()) ry = rx;
            InfoHudConfig.setScale(Math.round(startScaleX * rx * 20) / 20.0, Math.round(startScaleY * ry * 20) / 20.0);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (drag == Drag.MOVE && (offsetX != 0 || offsetY != 0)) {
            Rect2i b = bounds();
            drag = Drag.NONE;
            HudRegistry.setTopLeftPosition(InfoHudOverlay.INSTANCE, b.getX(), b.getY(), width, height);
            return true;
        }
        boolean was = drag != Drag.NONE;
        drag = Drag.NONE;
        return was || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
