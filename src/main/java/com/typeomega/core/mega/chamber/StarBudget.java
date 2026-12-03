package com.typeomega.core.mega.chamber;

import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;

import com.typeomega.core.mega.system.StarPhysics.Kind;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Manipulation budget of a team star (D-472): a Stellar Chamber holding the star gives it a budget per second from its
 * kind and mass; the megastructures working on that star ask for their demand every second, and above the budget all
 * of them slow down by the same proportional share. Without a chamber a megastructure runs at
 * {@link #NO_CHAMBER_YIELD}. Live state only (not saved): chambers and megastructures announce themselves every second.
 */
public final class StarBudget {

    // EN: 25 % without a chamber because the chamber needs Barrow BV- and Type I megastructures use a star before that
    // (D-472); the rings and the controller keep turning, the work happens one second in four.
    // PT: 25 % sem câmara porque a câmara exige Barrow BV- e as megas do Tipo I usam estrela antes disso (D-472); os
    // anéis e o controlador continuam girando, o trabalho acontece em um segundo de cada quatro.
    // ZH: 无恒星舱时为 25%，因为恒星舱需要 Barrow BV-，而 I 型巨构在此之前就要使用恒星（D-472）；
    // 环与控制器照常转动，只是每四秒工作一秒。
    public static final double NO_CHAMBER_YIELD = 0.25;
    /** A demand or a chamber not renewed for this many ticks is gone (the machine stopped or was unloaded). */
    static final long STALE = 40;
    /** Demand of one megastructure, manipulation units per second. */
    public static final double DEFAULT_DEMAND = 1;

    private record Chamber(GlobalPos pos, double budget, long tick) {}

    private record Demand(double units, long tick) {}

    private static final Map<ResourceLocation, Chamber> CHAMBERS = new HashMap<>();
    private static final Map<ResourceLocation, Map<GlobalPos, Demand>> DEMANDS = new HashMap<>();

    private StarBudget() {}

    // EN: Budget at the kind's nominal mass, units/s; it grows with the square root of the mass. A yellow dwarf of
    // 1 M☉ holds 4 megastructures at full speed; Barrow BVI- (particles) doubles every budget (D-472).
    // PT: Orçamento na massa nominal do tipo, unidades/s; cresce com a raiz da massa. Uma anã amarela de 1 M☉ segura 4
    // megas na velocidade total; Barrow BVI- (partículas) dobra todo orçamento (D-472).
    // ZH: 按类型标称质量的预算（单位/秒），随质量的平方根增长。1 M☉ 黄矮星可让 4 座巨构全速运行；
    // Barrow BVI-（粒子）使所有预算翻倍（D-472）。
    public static double base(Kind kind) {
        return switch (kind) {
            case RED_DWARF -> 2;
            case YELLOW_DWARF -> 4;
            case WHITE_STAR -> 6;
            case BLUE_GIANT -> 10;
            case WHITE_DWARF -> 3;
            case NEUTRON_STAR -> 8;
            case BLACK_HOLE -> 12;
            case NONE -> 0;
        };
    }

    public static double budget(Kind kind, double mass, boolean particles) {
        if (kind == Kind.NONE || kind.mass <= 0 || mass <= 0) return 0;
        return base(kind) * Math.sqrt(mass / kind.mass) * (particles ? 2 : 1);
    }

    /** Fraction of full speed every megastructure on the star gets: 1 within the budget, budget / demand above it. */
    public static double share(double budget, double demand) {
        return demand <= 0 ? 1 : Math.min(1, budget / demand);
    }

    /** A megastructure asks for {@code units} this second; returns the fraction of full speed it runs at. */
    public static synchronized double claim(ResourceLocation star, GlobalPos pos, double units, long now) {
        DEMANDS.computeIfAbsent(star, k -> new HashMap<>()).put(pos, new Demand(units, now));
        var chamber = chamber(star, now);
        return chamber == null ? NO_CHAMBER_YIELD : share(chamber.budget(), demand(star, now));
    }

    /**
     * A chamber holds {@code star} with {@code budget} this second; false when another live chamber already holds it
     * (one chamber per star).
     */
    public static synchronized boolean hold(ResourceLocation star, GlobalPos pos, double budget, long now) {
        var old = chamber(star, now);
        if (old != null && !old.pos().equals(pos)) return false;
        CHAMBERS.put(star, new Chamber(pos, budget, now));
        return true;
    }

    public static synchronized void release(@Nullable ResourceLocation star, GlobalPos pos) {
        if (star == null) return;
        var c = CHAMBERS.get(star);
        if (c != null && c.pos().equals(pos)) CHAMBERS.remove(star);
    }

    public static synchronized double demand(ResourceLocation star, long now) {
        double sum = 0;
        for (var d : live(star, now).values()) sum += d.units();
        return sum;
    }

    public static synchronized int linked(ResourceLocation star, long now) {
        return live(star, now).size();
    }

    /** Forgets everything (GameTests). */
    public static synchronized void clear() {
        CHAMBERS.clear();
        DEMANDS.clear();
    }

    @Nullable
    private static Chamber chamber(ResourceLocation star, long now) {
        var c = CHAMBERS.get(star);
        if (c != null && stale(c.tick(), now)) {
            CHAMBERS.remove(star);
            return null;
        }
        return c;
    }

    private static Map<GlobalPos, Demand> live(ResourceLocation star, long now) {
        var map = DEMANDS.computeIfAbsent(star, k -> new HashMap<>());
        map.values().removeIf(d -> stale(d.tick(), now));
        return map;
    }

    private static boolean stale(long tick, long now) {
        return now - tick > STALE || tick > now;
    }
}
