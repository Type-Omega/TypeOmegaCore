package com.typeomega.core.mixin.mega;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.typeomega.core.mega.common.MegaHidden;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * EN: A moving piece of a running megastructure has no collision or outline where it stands (the renderer draws it
 * elsewhere, turning). The quick block filter keeps this off the hot path when no megastructure runs.
 * PT: Uma peça móvel de mega rodando não tem colisão nem contorno onde está (o render a desenha em outro lugar,
 * girando). O filtro rápido de bloco tira isto do caminho quente quando nenhuma mega roda.
 * ZH: 运行中巨构的运动部件在其所在位置没有碰撞和轮廓（渲染器在别处旋转绘制它）。快速方块过滤可在没有巨构运行时避开热点路径。
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateHiddenMixin {

    @Shadow
    public abstract Block getBlock();

    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true)
    private void typeomega$hiddenCollision(BlockGetter getter, BlockPos pos, CollisionContext context,
                                           CallbackInfoReturnable<VoxelShape> cir) {
        if (typeomega$hidden(getter, pos)) cir.setReturnValue(Shapes.empty());
    }

    @Inject(method = "getShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true)
    private void typeomega$hiddenShape(BlockGetter getter, BlockPos pos, CollisionContext context,
                                       CallbackInfoReturnable<VoxelShape> cir) {
        if (typeomega$hidden(getter, pos)) cir.setReturnValue(Shapes.empty());
    }

    private boolean typeomega$hidden(BlockGetter getter, BlockPos pos) {
        if (!MegaHidden.candidate(getBlock())) return false;
        Level level = getter instanceof Level l ? l : getter instanceof LevelChunk c ? c.getLevel() : null;
        return MegaHidden.hidden(level, pos);
    }
}
