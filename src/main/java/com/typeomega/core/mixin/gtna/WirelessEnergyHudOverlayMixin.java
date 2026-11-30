package com.typeomega.core.mixin.gtna;

import com.raishxn.gtna.client.hud.WirelessEnergyHudOverlay;
import com.typeomega.core.infohud.client.InfoHudMerge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * EN: While the world info HUD shows the wireless energy section, GTNA's own wireless energy panel is hidden so the
 * numbers are not drawn twice. Its on/off choice stays GTNA's and still turns the section on.
 * PT: Enquanto o HUD de informações mostra a seção da energia sem fio, o painel próprio do GTNA fica escondido para os
 * números não aparecerem duas vezes. A escolha de ligar continua sendo do GTNA e é ela que liga a seção.
 * ZH: 世界信息 HUD 显示无线能量分区时，隐藏 GTNA 自带的无线能量面板，避免数字重复显示。开关仍由 GTNA 的设置
 * 决定，并由它控制该分区是否显示。
 */
@Mixin(value = WirelessEnergyHudOverlay.class, remap = false)
public abstract class WirelessEnergyHudOverlayMixin {

    @Inject(method = "shouldRenderInGame", at = @At("HEAD"), cancellable = true, require = 0)
    private void typeomega$mergedIntoInfoHud(CallbackInfoReturnable<Boolean> cir) {
        if (InfoHudMerge.wireless()) cir.setReturnValue(false);
    }
}
