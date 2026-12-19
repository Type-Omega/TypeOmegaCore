package com.typeomega.core.mega.title;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.SafetyScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ScreenEvent;

import com.mojang.blaze3d.systems.RenderSystem;
import com.typeomega.core.TypeOmegaMod;

import java.util.function.Consumer;

/**
 * Native Type Omega title screen layout replacing FancyMenu: renders the cosmic left vignette, Type Omega emblem,
 * custom-textured navigation buttons, and the Discord link button while hiding cluttering vanilla widgets.
 */
public final class TitleMenuOverlay {

    private static final String DISCORD_URL = "https://discord.gg/TW5vugknk5";

    private static final ResourceLocation EMBLEM = TypeOmegaMod.id("textures/gui/title/emblem.png");
    private static final ResourceLocation BTN_NORMAL = TypeOmegaMod.id("textures/gui/title/button_normal.png");
    private static final ResourceLocation BTN_HOVER = TypeOmegaMod.id("textures/gui/title/button_hover.png");
    private static final ResourceLocation DISCORD = TypeOmegaMod.id("textures/gui/title/discord.png");
    private static final ResourceLocation DISCORD_HOVER = TypeOmegaMod.id("textures/gui/title/discord_hover.png");

    private TitleMenuOverlay() {}

    /**
     * EN: Replaces vanilla/Forge title buttons with the left-aligned Type Omega navigation stack and Discord icon.
     * PT: Substitui os botões vanilla/Forge pela coluna de navegação Type Omega à esquerda e pelo botão do Discord.
     * ZH: 用左侧对齐的 Type Omega 导航按钮和 Discord 图标按钮替换原版/Forge 标题按钮。
     */
    public static void applyLayout(TitleScreen screen, Consumer<AbstractWidget> addRenderableWidget) {
        for (var listener : screen.children()) {
            if (listener instanceof AbstractWidget widget && !(widget instanceof PlainTextButton)) {
                widget.visible = false;
                widget.active = false;
            }
        }

        Minecraft mc = Minecraft.getInstance();
        int midY = screen.height / 2;
        int x = 40;
        int w = 160;
        int h = 24;

        addRenderableWidget.accept(new OmegaButton(x, midY - 22, w, h,
                Component.translatable("typeomega.menu.singleplayer"),
                btn -> mc.setScreen(new SelectWorldScreen(screen))));

        addRenderableWidget.accept(new OmegaButton(x, midY + 6, w, h,
                Component.translatable("typeomega.menu.multiplayer"),
                btn -> {
                    var next = mc.options.skipMultiplayerWarning ? new JoinMultiplayerScreen(screen) :
                            new SafetyScreen(screen);
                    mc.setScreen(next);
                }));

        addRenderableWidget.accept(new OmegaButton(x, midY + 34, w, h,
                Component.translatable("typeomega.menu.settings"),
                btn -> mc.setScreen(new OptionsScreen(screen, mc.options))));

        addRenderableWidget.accept(new OmegaButton(x, midY + 62, w, h,
                Component.translatable("typeomega.menu.quit"),
                btn -> mc.stop()));

        var discord = new DiscordButton(screen.width - 32, screen.height - 40, 24, 24,
                btn -> mc.setScreen(new ConfirmLinkScreen(confirmed -> {
                    if (confirmed) Util.getPlatform().openUri(DISCORD_URL);
                    mc.setScreen(screen);
                }, DISCORD_URL, true)));
        discord.setTooltip(Tooltip.create(Component.translatable("typeomega.menu.discord")));
        addRenderableWidget.accept(discord);
    }

    // EN: Hides third-party mod widgets added during ScreenEvent.Init.Post so they don't float over the 3D title scene.
    // PT: Oculta widgets de mods terceiros adicionados no ScreenEvent.Init.Post para não flutuarem sobre a cena 3D.
    // ZH: 隐藏在 ScreenEvent.Init.Post 阶段添加的第三方模组控件，防止其悬浮在 3D 标题场景上方。
    public static void onScreenInitPost(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen screen) || !TitleScene.active()) return;
        hideThirdPartyWidgets(screen);
        for (var listener : event.getListenersList()) {
            if (isThirdPartyWidget(listener)) {
                AbstractWidget widget = (AbstractWidget) listener;
                widget.visible = false;
                widget.active = false;
            }
        }
    }

    // EN: Also suppresses third-party widgets (such as Slate's hub button) injected or re-shown after Init.Post.
    // PT: Também oculta widgets de terceiros (como o botão do Slate) injetados ou reexibidos após o Init.Post.
    // ZH: 同样隐藏在 Init.Post 之后注入或重新显示的第三方控件（如 Slate 按钮）。
    public static void onScreenRenderPre(ScreenEvent.Render.Pre event) {
        if (!(event.getScreen() instanceof TitleScreen screen) || !TitleScene.active()) return;
        hideThirdPartyWidgets(screen);
    }

    private static void hideThirdPartyWidgets(TitleScreen screen) {
        for (var listener : screen.children()) {
            if (isThirdPartyWidget(listener)) {
                AbstractWidget widget = (AbstractWidget) listener;
                widget.visible = false;
                widget.active = false;
            }
        }
    }

    private static boolean isThirdPartyWidget(Object listener) {
        return listener instanceof AbstractWidget widget && !(widget instanceof PlainTextButton) &&
                !(widget instanceof OmegaButton) && !(widget instanceof DiscordButton);
    }

    /** Draws the left-side dark cosmic vignette and Type Omega emblem in place of the vanilla Minecraft logo. */
    public static void renderBackground(GuiGraphics graphics, int width, int height) {
        TitleScene.renderVignette(graphics, width, height);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        int emblemX = 70;
        int emblemY = height / 2 - 136;
        graphics.blit(EMBLEM, emblemX, emblemY, 100, 100, 0f, 0f, 256, 256, 256, 256);
    }

    private static final class OmegaButton extends Button {

        OmegaButton(int x, int y, int width, int height, Component message, OnPress onPress) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            ResourceLocation tex = this.isHoveredOrFocused() ? BTN_HOVER : BTN_NORMAL;
            graphics.blit(tex, this.getX(), this.getY(), this.width, this.height, 0f, 0f, 200, 48, 200, 48);
            int color = this.isHoveredOrFocused() ? 0xFFE8F6FF : 0xFFD0DCE8;
            var font = Minecraft.getInstance().font;
            int textY = this.getY() + (this.height - 8) / 2;
            graphics.drawCenteredString(font, this.getMessage(), this.getX() + this.width / 2, textY, color);
        }
    }

    private static final class DiscordButton extends Button {

        DiscordButton(int x, int y, int width, int height, OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            ResourceLocation tex = this.isHoveredOrFocused() ? DISCORD_HOVER : DISCORD;
            graphics.blit(tex, this.getX(), this.getY(), this.width, this.height, 0f, 0f, 48, 48, 48, 48);
        }
    }
}
