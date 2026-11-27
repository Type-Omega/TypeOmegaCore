package com.typeomega.core.mega.common;

import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.StarSystems.Star;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A part that gives a megastructure a simulated environment: it may stand outside the star systems, around the star
 * this part describes, with free power. Only the Creative Environment Hatch (dev builds) implements it.
 */
public interface MegaEnvironment {

    PartAbility ABILITY = new PartAbility("typeomega_environment");

    Kind starKind();

    double starMass();

    int channel();

    // EN: Megastructures on the same channel in one dimension share one simulated star (spin, fuel), so pairs such as
    // EN: HRAE-MC + Penrose Sphere or Nidavellir + Gigaforge see each other's changes.
    // PT: Megas no mesmo canal e na mesma dimensão dividem uma estrela simulada (spin, combustível), para que duplas
    // PT: como HRAE-MC + Penrose Sphere ou Nidavellir + Gigaforge vejam as mudanças uma da outra.
    // ZH: 同一维度同一频道的巨构共享一颗模拟恒星（自旋、燃料），使 HRAE-MC + 彭罗斯球、尼达维勒 + 中子锻炉等组合互相可见。
    record Key(ResourceLocation dim, int channel) {}

    Map<Key, Star> STARS = new ConcurrentHashMap<>();

    /** The shared simulated star of {@code env}'s channel, updated to the kind and mass the hatch is set to. */
    static Star star(ServerLevel level, MegaEnvironment env) {
        var star = STARS.computeIfAbsent(new Key(level.dimension().location(), env.channel()),
                k -> Star.simulated(env.starKind(), env.starMass()));
        if (star.kind != env.starKind() || star.mass != env.starMass()) {
            star.kind = env.starKind();
            star.mass = env.starMass();
            star.fuel = 1.0;
        }
        return star;
    }
}
