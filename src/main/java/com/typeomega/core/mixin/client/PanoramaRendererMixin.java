package com.typeomega.core.mixin.client;

import net.minecraft.client.renderer.PanoramaRenderer;

import com.typeomega.core.mega.title.TitleScene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// EN: The title screen draws the live megastructure scene instead of the vanilla panorama (TitleScene).
// PT: A tela inicial desenha a cena viva da megaestrutura no lugar do panorama vanilla (TitleScene).
// ZH: 标题界面绘制实时巨构场景，取代原版全景图（TitleScene）。
@Mixin(PanoramaRenderer.class)
public abstract class PanoramaRendererMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void typeomega$titleScene(float partialTick, float alpha, CallbackInfo ci) {
        if (!TitleScene.active()) return;
        TitleScene.render();
        ci.cancel();
    }
}
