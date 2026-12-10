package com.typeomega.core.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

import com.typeomega.core.mega.title.TitleMenuOverlay;
import com.typeomega.core.mega.title.TitleScene;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// EN: Applies the native Type Omega title layout and emblem when the 3D title scene is active.
// PT: Aplica o layout nativo e o emblema da tela inicial Type Omega quando a cena 3D está ativa.
// ZH: 当 3D 标题场景激活时，应用 Type Omega 原生标题界面布局与徽标。
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {

    @Shadow
    @Nullable
    private SplashRenderer splash;

    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void typeomega$applyTitleLayout(CallbackInfo ci) {
        if (!TitleScene.active()) return;
        this.splash = null;
        TitleMenuOverlay.applyLayout((TitleScreen) (Object) this, this::addRenderableWidget);
    }

    @Redirect(method = "render",
              at = @At(value = "INVOKE",
                       target = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V"))
    private void typeomega$renderEmblem(LogoRenderer logoRenderer, GuiGraphics graphics, int width, float alpha) {
        if (TitleScene.active()) {
            TitleMenuOverlay.renderBackground(graphics, this.width, this.height);
        } else {
            logoRenderer.renderLogo(graphics, width, alpha);
        }
    }
}
