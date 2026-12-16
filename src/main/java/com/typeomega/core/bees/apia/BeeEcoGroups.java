package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;

import com.typeomega.core.data.TypeOmegaBeeSpecies;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Eco group and tier of each Type Omega bee species, for Biodiversity & Symbiosis. Species are read once from
 * {@link TypeOmegaBeeSpecies#all()}.
 */
public final class BeeEcoGroups {

    // shortcut: mirrors the contract's BeeEcoGroup enum (Fase A puts it in TypeOmegaBeeSpecies); switch to it after
    // the Fase A merge.
    public enum Group {
        ORGANIC,
        METAL,
        MINERAL,
        FLUID_EXO
    }

    private static final Set<String> ORGANIC = Set.of("sticky_resin", "soul_sand", "netherrack", "clay", "royal");
    private static Map<String, TypeOmegaBeeSpecies.Species> species;

    private BeeEcoGroups() {}

    private static Map<String, TypeOmegaBeeSpecies.Species> species() {
        if (species == null) {
            var map = new HashMap<String, TypeOmegaBeeSpecies.Species>();
            for (var s : TypeOmegaBeeSpecies.all()) map.put(s.id(), s);
            species = map;
        }
        return species;
    }

    public static boolean known(String id) {
        return species().containsKey(id);
    }

    /** Voltage tier of the species; unknown species count as LV. */
    public static int tier(String id) {
        var s = species().get(id);
        return s == null ? GTValues.LV : s.tier();
    }

    // EN: Fluid bees are FLUID_EXO, bees whose comb is a metal (ingot) are METAL, the living/soil ones ORGANIC and
    // the rest (gems, dusts, stone) MINERAL.
    // PT: Abelhas de fluido são FLUID_EXO, as de favo metálico (lingote) são METAL, as vivas/de solo ORGANIC e o
    // resto (gemas, pós, pedra) MINERAL.
    // ZH: 产流体的蜜蜂为 FLUID_EXO，蜂巢为金属（锭）的为 METAL，生物/土壤类为 ORGANIC，其余（宝石、粉、石头）为 MINERAL。
    public static Group of(String id) {
        var s = species().get(id);
        if (s == null || ORGANIC.contains(id)) return Group.ORGANIC;
        if (s.extract() != null) return Group.FLUID_EXO;
        Material m = s.cross() instanceof Material c ? c : s.ore();
        return m != null && m.hasProperty(PropertyKey.INGOT) ? Group.METAL : Group.MINERAL;
    }
}
