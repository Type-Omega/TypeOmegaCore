package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.util.valueproviders.UniformInt;

/** Bigger, denser ore veins for every registered vein, GTCEu's and ours (D-545). */
public final class TypeOmegaVeinScale {

    // EN: 50-58 and 0.5, about double the GTCEu 25-29 and 0.25: one vein should feed a line for a long time (D-545).
    // PT: 50-58 e 0,5, cerca do dobro dos 25-29 e 0,25 do GTCEu: uma veia deve sustentar uma linha por muito tempo
    // (D-545).
    // ZH: 50-58 与 0.5，约为 GTCEu 默认 25-29 与 0.25 的两倍：一条矿脉应能长期供应一条产线（D-545）。
    public static final int CLUSTER_MIN = 50;
    public static final int CLUSTER_MAX = 58;
    public static final float DENSITY = 0.5f;

    private TypeOmegaVeinScale() {}

    public static void apply() {
        for (var vein : GTRegistries.ORE_VEINS) {
            vein.clusterSize(UniformInt.of(CLUSTER_MIN, CLUSTER_MAX)).density(DENSITY);
        }
    }
}
