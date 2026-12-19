package com.typeomega.core.mixin.client;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;
import net.minecraftforge.client.loading.ForgeLoadingOverlay;
import net.minecraftforge.fml.earlydisplay.DisplayWindow;
import net.minecraftforge.fml.loading.progress.ProgressMeter;

import com.typeomega.core.client.TypeOmegaLoadingScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Consumer;

/**
 * // EN: Replaces Forge's early-window loading overlay with Type Omega's cosmic loading screen.
 * // PT: Substitui o overlay de carregamento inicial do Forge pela tela cósmica do Type Omega.
 * // ZH: 将 Forge 早期加载覆盖层替换为 Type Omega 宇宙加载界面。
 */
@Mixin(ForgeLoadingOverlay.class)
public abstract class ForgeLoadingOverlayMixin {

    @Shadow(remap = false)
    @Final
    private Minecraft minecraft;

    @Shadow(remap = false)
    @Final
    private ReloadInstance reload;

    @Shadow(remap = false)
    @Final
    private Consumer<Optional<Throwable>> onFinish;

    @Shadow(remap = false)
    @Final
    private DisplayWindow displayWindow;

    @Shadow(remap = false)
    @Final
    private ProgressMeter progress;

    @Shadow(remap = false)
    private long fadeOutStart;

    @Unique
    private float typeomega$progress;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void typeomega$renderCustomForgeLoading(GuiGraphics graphics, int mouseX, int mouseY, float partialTick,
                                                    CallbackInfo ci) {
        long millis = Util.getMillis();
        float fadeOut = this.fadeOutStart > -1L ? (float) (millis - this.fadeOutStart) / 1000.0F : -1.0F;
        float actual = this.reload.getActualProgress();
        this.progress.setAbsolute(Mth.clamp((int) (actual * 100.0F), 0, 100));
        this.typeomega$progress = Mth.clamp(this.typeomega$progress * 0.95F + actual * 0.05F, 0.0F, 1.0F);
        float alpha = fadeOut >= 1.0F ? 1.0F - Mth.clamp(fadeOut - 1.0F, 0.0F, 1.0F) : 1.0F;

        if (fadeOut >= 1.0F && this.minecraft.screen != null) {
            this.minecraft.screen.render(graphics, 0, 0, partialTick);
        }

        TypeOmegaLoadingScreen.draw(graphics, this.minecraft, alpha, this.typeomega$progress);

        if (fadeOut >= 2.0F) {
            this.minecraft.setOverlay(null);
            this.displayWindow.close();
        }

        if (this.fadeOutStart == -1L && this.reload.isDone()) {
            this.progress.complete();
            this.fadeOutStart = Util.getMillis();
            try {
                this.reload.checkExceptions();
                this.onFinish.accept(Optional.empty());
            } catch (Throwable t) {
                this.onFinish.accept(Optional.of(t));
            }
            if (this.minecraft.screen != null) {
                this.minecraft.screen.init(this.minecraft, graphics.guiWidth(), graphics.guiHeight());
            }
        }
        ci.cancel();
    }
}
