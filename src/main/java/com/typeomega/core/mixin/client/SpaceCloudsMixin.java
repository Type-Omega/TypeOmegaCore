package com.typeomega.core.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;

import com.typeomega.core.mega.system.StarSystems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No clouds in the star systems (D-469).
 * <p>
 * EN: Ad Astra skips vanilla clouds there (custom_clouds), but Embeddium draws its own clouds from the cloud height
 * alone, so flat clouds glowed in open space at y 192. The height moves far beyond the far plane instead; a NaN
 * height (vanilla's "no clouds") made Embeddium drop the whole frame.
 * PT: A Ad Astra pula as nuvens vanilla ali (custom_clouds), mas o Embeddium desenha as próprias nuvens só pela altura
 * delas, e nuvens chatas brilhavam no espaço em y 192. A altura vai para muito além do plano de corte; altura NaN (o
 * "sem nuvens" do vanilla) fazia o Embeddium descartar o frame inteiro.
 * ZH: Ad Astra 在这些维度跳过原版云（custom_clouds），但 Embeddium 只根据云高度绘制自己的云，导致太空中 y 192 处出现发光的
 * 平面云。现在把高度移到远裁剪面之外；NaN 高度（原版的“无云”）会让 Embeddium 丢弃整帧。
 */
@Mixin(DimensionSpecialEffects.class)
public abstract class SpaceCloudsMixin {

    /** Far above the far plane, so no renderer draws them; NaN broke Embeddium's frame (black screen, no hand). */
    private static final float CLOUDS_OUT_OF_SIGHT = 12_000f;

    @Inject(method = "getCloudHeight", at = @At("HEAD"), cancellable = true)
    private void typeomega$noCloudsInSpace(CallbackInfoReturnable<Float> cir) {
        var level = Minecraft.getInstance().level;
        if (level != null && level.effects() == (Object) this && StarSystems.isSystem(level.dimension())) {
            cir.setReturnValue(CLOUDS_OUT_OF_SIGHT);
        }
    }
}
