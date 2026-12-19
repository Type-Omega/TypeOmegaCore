package com.typeomega.core.mixin.ae;

import appeng.block.crafting.CraftingUnitType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * // EN: Gives AE2 Crafting Storage units built-in co-processor threads scaling by tier (1k=2 .. 256k=32).
 * // PT: Dá às Crafting Storages do AE2 co-processadores embutidos escalando por tier (1k=2 .. 256k=32).
 * // ZH: 为 AE2 合成存储器提供按等级递增的内置并行处理单元（1k=2 .. 256k=32）。
 */
@Mixin(value = CraftingUnitType.class, remap = false)
public abstract class CraftingUnitTypeMixin {

    @Inject(method = "getAcceleratorThreads", at = @At("HEAD"), cancellable = true)
    private void typeomega$builtinStorageCoprocessors(CallbackInfoReturnable<Integer> cir) {
        CraftingUnitType self = (CraftingUnitType) (Object) this;
        int threads = switch (self) {
            case STORAGE_1K -> 2;
            case STORAGE_4K -> 4;
            case STORAGE_16K -> 8;
            case STORAGE_64K -> 16;
            case STORAGE_256K -> 32;
            default -> -1;
        };
        if (threads > 0) {
            cir.setReturnValue(threads);
        }
    }
}
