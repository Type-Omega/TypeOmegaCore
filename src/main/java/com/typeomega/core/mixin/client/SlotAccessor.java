package com.typeomega.core.mixin.client;

import net.minecraft.world.inventory.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * EN: Slot positions are final in 1.20.1; the Crafting Station places its container slots by screen size, as the
 * GTNH station did in 1.7.10, so it needs to move them.
 * PT: A posição do slot é final no 1.20.1; a Crafting Station posiciona os slots dos contêineres pelo tamanho da
 * tela, como a estação do GTNH fazia no 1.7.10, então precisa movê-los.
 * ZH: 1.20.1 中槽位位置是 final 的；合成站像 1.7.10 的 GTNH 合成站一样按屏幕尺寸摆放容器槽位，因此需要移动它们。
 */
@Mixin(Slot.class)
public interface SlotAccessor {

    @Mutable
    @Accessor("x")
    void typeomega$setX(int x);

    @Mutable
    @Accessor("y")
    void typeomega$setY(int y);
}
