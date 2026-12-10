package com.typeomega.core.mixin.client;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// EN: Sets the native game window title to "Type Omega" without relying on FancyMenu.
// PT: Define o título nativo da janela do jogo como "Type Omega" sem depender do FancyMenu.
// ZH: 将游戏窗口标题直接设为 "Type Omega"，不再依赖 FancyMenu。
@Mixin(Minecraft.class)
public abstract class MinecraftTitleMixin {

    @Inject(method = "createTitle", at = @At("HEAD"), cancellable = true)
    private void typeomega$windowTitle(CallbackInfoReturnable<String> cir) {
        cir.setReturnValue("Type Omega");
    }
}
