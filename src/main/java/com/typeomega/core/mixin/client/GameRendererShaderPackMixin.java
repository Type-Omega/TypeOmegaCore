package com.typeomega.core.mixin.client;

import net.minecraft.client.renderer.GameRenderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.typeomega.core.mega.common.client.MegaShaderPacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EN: Draws the megastructure effects kept back under an Oculus shader pack right after the level, once the pack has
 * written its final picture over the screen (it does so as the level ends, after the last Forge stage).
 * PT: Desenha os efeitos das megas guardados com shader pack do Oculus logo depois do mundo, quando o pack já escreveu
 * a imagem final na tela (ele faz isso no fim do mundo, depois do último estágio do Forge).
 * ZH: 在世界渲染结束后、Oculus 光影包已将最终画面写入屏幕时（光影包在世界结束、Forge 最后一个阶段之后才写入），绘制被暂存的巨构特效。
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererShaderPackMixin {

    @Inject(method = "renderLevel",
            at = @At(value = "INVOKE",
                     target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/vertex/PoseStack;FJZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;)V",
                     shift = At.Shift.AFTER))
    private void typeomega$drawDeferredMegaEffects(float partialTick, long finishNanos, PoseStack pose,
                                                   CallbackInfo ci) {
        MegaShaderPacks.drawDeferred();
    }
}
