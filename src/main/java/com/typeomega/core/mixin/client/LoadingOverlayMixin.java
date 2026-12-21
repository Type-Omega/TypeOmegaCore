package com.typeomega.core.mixin.client;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;

import com.typeomega.core.client.TypeOmegaLoadingScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * // EN: GTNH-style custom cosmic loading screen with Type Omega emblem and progress bar.
 * // PT: Tela de carregamento customizada estilo GTNH com emblema Type Omega e barra de progresso.
 * // ZH: 类似 GTNH 的自定义宇宙加载界面，带有 Type Omega 徽标与进度条。
 */
@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Final
    private ReloadInstance reload;

    @Shadow
    @Final
    private Consumer<Optional<Throwable>> onFinish;

    @Shadow
    @Final
    private boolean fadeIn;

    @Shadow
    private float currentProgress;

    @Shadow
    private long fadeOutStart;

    @Shadow
    private long fadeInStart;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void typeomega$renderCustomLoading(GuiGraphics gfx, int mouseX, int mouseY, float partialTick,
                                               CallbackInfo ci) {
        int w = gfx.guiWidth();
        int h = gfx.guiHeight();
        long now = Util.getMillis();
        if (this.fadeIn && this.fadeInStart == -1L) {
            this.fadeInStart = now;
        }

        float fadeOut = this.fadeOutStart > -1L ? (float) (now - this.fadeOutStart) / 1000.0F : -1.0F;
        float fadeInFrac = this.fadeInStart > -1L ? (float) (now - this.fadeInStart) / 500.0F : -1.0F;
        float alpha;
        if (fadeOut >= 1.0F) {
            if (this.minecraft.screen != null) {
                this.minecraft.screen.render(gfx, 0, 0, partialTick);
            }
            alpha = 1.0F - Mth.clamp(fadeOut - 1.0F, 0.0F, 1.0F);
        } else if (this.fadeIn) {
            if (this.minecraft.screen != null && fadeInFrac < 1.0F) {
                this.minecraft.screen.render(gfx, mouseX, mouseY, partialTick);
            }
            alpha = Mth.clamp(fadeInFrac, 0.0F, 1.0F);
        } else {
            alpha = 1.0F;
        }

        // Update progress
        float actual = this.reload.getActualProgress();
        this.currentProgress = Mth.clamp(this.currentProgress * 0.95F + actual * 0.05F, 0.0F, 1.0F);
        TypeOmegaLoadingScreen.draw(gfx, this.minecraft, alpha, this.currentProgress);

        if (fadeOut >= 2.0F) {
            this.minecraft.setOverlay(null);
        }

        if (this.fadeOutStart == -1L && this.reload.isDone() && (!this.fadeIn || fadeInFrac >= 2.0F)) {
            // EN: Quick Play may render this overlay again inside the completion callback.
            // PT: O jogo rápido pode renderizar este overlay de novo dentro do callback de conclusão.
            // ZH: 快速游玩可能在完成回调中再次渲染此加载界面。
            this.fadeOutStart = Util.getMillis();
            try {
                this.reload.checkExceptions();
                this.onFinish.accept(Optional.empty());
            } catch (Throwable t) {
                this.onFinish.accept(Optional.of(t));
            }
            if (this.minecraft.screen != null) {
                this.minecraft.screen.init(this.minecraft, w, h);
            }
        }
        ci.cancel();
    }
}
