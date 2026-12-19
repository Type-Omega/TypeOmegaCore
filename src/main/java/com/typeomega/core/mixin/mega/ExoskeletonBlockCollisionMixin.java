package com.typeomega.core.mixin.mega;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * // EN: Applies TOCV v1 half-voxel collision exclusively to air blocks inside active exoskeletons.
 * // PT: Aplica colisão half-voxel TOCV v1 exclusivamente em blocos de ar dentro de exoesqueletos ativos.
 * // ZH: 仅对激活外骨骼内的空气方块应用 TOCV v1 半体素碰撞。
 */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class ExoskeletonBlockCollisionMixin {

    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true)
    private void typeomega$exoskeletonCollision(BlockGetter world, BlockPos pos,
                                                CallbackInfoReturnable<VoxelShape> cir) {
        if (!ExoskeletonCollisionRegistry.anyActive()) return;
        BlockState state = (BlockState) (Object) this;
        if (!state.isAir()) return;
        if (world instanceof Level level) {
            VoxelShape shape = ExoskeletonCollisionRegistry.collision(level, pos, state);
            if (shape != null) cir.setReturnValue(shape);
        }
    }

    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"),
            cancellable = true)
    private void typeomega$exoskeletonContextualCollision(BlockGetter world, BlockPos pos, CollisionContext context,
                                                          CallbackInfoReturnable<VoxelShape> cir) {
        typeomega$exoskeletonCollision(world, pos, cir);
    }
}
