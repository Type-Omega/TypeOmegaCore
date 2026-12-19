package com.typeomega.core.mixin.mega;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import com.typeomega.core.mega.common.collision.ExoskeletonCollisionRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * // EN: Radium (Lithium) skips empty chunk sections; fall back to vanilla's block collision iterator near active
 * exoskeletons.
 * // PT: Radium (Lithium) pula seções de chunk vazias; volta ao iterador de colisão vanilla perto de exoesqueletos
 * ativos.
 * // ZH: Radium (Lithium) 会跳过空区块段；在激活的外骨骼附近回退到原版方块碰撞迭代器。
 */
@Pseudo
@Mixin(targets = "me.jellysquid.mods.lithium.common.entity.LithiumEntityCollisions", remap = false)
public abstract class ExoskeletonRadiumCollisionMixin {

    @Inject(method = "getBlockCollisions", at = @At("HEAD"), cancellable = true)
    private static void typeomega$exoskeletonSweep(Level level, Entity entity, AABB box,
                                                   CallbackInfoReturnable<List<VoxelShape>> cir) {
        if (ExoskeletonCollisionRegistry.intersects(level, box)) {
            var shapes = new ArrayList<VoxelShape>();
            level.getBlockCollisions(entity, box).forEach(shapes::add);
            cir.setReturnValue(shapes);
        }
    }

    @Inject(method = "doesBoxCollideWithBlocks", at = @At("HEAD"), cancellable = true)
    private static void typeomega$exoskeletonIntersection(Level level, Entity entity, AABB box,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (ExoskeletonCollisionRegistry.intersects(level, box)) {
            cir.setReturnValue(level.getBlockCollisions(entity, box).iterator().hasNext());
        }
    }

    @Inject(method = "getCollisionShapeBelowEntity", at = @At("HEAD"), cancellable = true)
    private static void typeomega$exoskeletonFloor(Level level, Entity entity, AABB box,
                                                   CallbackInfoReturnable<VoxelShape> cir) {
        if (ExoskeletonCollisionRegistry.intersects(level, box)) {
            cir.setReturnValue(null);
        }
    }
}
