package com.typeomega.core.data.tooltip;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import com.typeomega.core.data.TypeOmegaTooltips;
import com.typeomega.core.mega.creator.CreatorPhysics;
import com.typeomega.core.mega.engine.EnginePhysics;
import com.typeomega.core.mega.harvester.HarvesterPhysics;
import com.typeomega.core.mega.hoop.HoopPhysics;
import com.typeomega.core.mega.lifter.LifterPhysics;
import com.typeomega.core.mega.matrioshka.MatrioshkaDefinition;
import com.typeomega.core.mega.matrioshka.MatrioshkaShells;
import com.typeomega.core.mega.suppressor.SuppressorPhysics;
import com.typeomega.core.mega.system.StarPhysics;
import com.typeomega.core.mega.system.StarSystems;
import com.typeomega.lib.tooltip.MultiblockTooltipBuilder;
import com.typeomega.lib.tooltip.TooltipIcon;
import com.typeomega.lib.tooltip.TooltipRow;
import com.typeomega.lib.tooltip.TooltipTheme;

import java.util.List;
import java.util.StringJoiner;

import static com.typeomega.core.data.TypeOmegaTooltips.finish;
import static com.typeomega.core.data.TypeOmegaTooltips.own;
import static com.typeomega.core.data.TypeOmegaTooltips.shared;
import static com.typeomega.core.data.TypeOmegaTooltips.start;
import static com.typeomega.core.data.tooltip.Fmt.num;
import static com.typeomega.core.data.tooltip.Fmt.pct;
import static com.typeomega.core.data.tooltip.Fmt.perMille;
import static com.typeomega.core.data.tooltip.Fmt.pow2;
import static com.typeomega.core.data.tooltip.Fmt.sci;
import static com.typeomega.core.data.tooltip.Fmt.times;
import static com.typeomega.lib.tooltip.TooltipArg.bonus;
import static com.typeomega.lib.tooltip.TooltipArg.casing;
import static com.typeomega.lib.tooltip.TooltipArg.configurable;
import static com.typeomega.lib.tooltip.TooltipArg.eu;
import static com.typeomega.lib.tooltip.TooltipArg.fluid;
import static com.typeomega.lib.tooltip.TooltipArg.heat;
import static com.typeomega.lib.tooltip.TooltipArg.highlight;
import static com.typeomega.lib.tooltip.TooltipArg.item;
import static com.typeomega.lib.tooltip.TooltipArg.malus;
import static com.typeomega.lib.tooltip.TooltipArg.speed;
import static com.typeomega.lib.tooltip.TooltipArg.time;
import static com.typeomega.lib.tooltip.TooltipArg.value;

/**
 * Megastructures that work on a star: Stellar Engine, Matrioshka Brain, Star Lifter, Stellar Hoop, Stellar
 * Harvester, Fusion Suppressor and Interstellar System Creator. Every number comes from their physics classes.
 */
public final class StellarTooltips {

    private StellarTooltips() {}

    public static void register() {
        TypeOmegaTooltips.register("stellar_engine", TooltipTheme.MEGA, StellarTooltips::engine);
        TypeOmegaTooltips.register("matrioshka_brain", TooltipTheme.MEGA, StellarTooltips::matrioshka);
        TypeOmegaTooltips.register("star_lifter", TooltipTheme.MEGA, StellarTooltips::lifter);
        TypeOmegaTooltips.register("stellar_hoop", TooltipTheme.MEGA, StellarTooltips::hoop);
        TypeOmegaTooltips.register("stellar_harvester", TooltipTheme.MEGA, StellarTooltips::harvester);
        TypeOmegaTooltips.register("fusion_suppressor", TooltipTheme.MEGA, StellarTooltips::suppressor);
        TypeOmegaTooltips.register("system_creator", TooltipTheme.MEGA, StellarTooltips::creator);
    }

    /** Machine Type, the purpose line and the five-phase rule every megastructure shares. */
    static MultiblockTooltipBuilder begin(String id, String... types) {
        return start(types).line(own(id, "purpose")).line(shared("mega.phases"), casing(5))
                .section(TooltipIcon.STAR, shared("sec.mechanics"));
    }

    /** "Repair: idle, put its blocks in an input bus: +5% each". */
    static MultiblockTooltipBuilder repair(MultiblockTooltipBuilder b, String id, int perMille) {
        return b.line(shared("mega.repair"), highlight(own(id, "repair_blocks")), malus(perMille(perMille)));
    }

    private static List<Component> engine() {
        String id = "stellar_engine";
        StringJoiner regions = new StringJoiner(" · ");
        for (var r : EnginePhysics.Region.values()) if (r.dv > 0) regions.add(num(r.dv));
        var b = begin(id, "propulsion", "megastructure")
                .line(own(id, "shkadov"), value(num(EnginePhysics.MIRROR_SHARE)))
                .line(own(id, "caplan"), value(sci(EnginePhysics.MDOT_MAX) + " kg/s"), speed("0.01 c"))
                .line(own(id, "power"), eu(pow2(EnginePhysics.CAPLAN_EUT) + " EU/t"))
                .line(own(id, "plasma"), fluid(EnginePhysics.HYDROGEN_PLASMA, 0x38BDF8),
                        fluid(EnginePhysics.HELIUM_PLASMA, 0xFBBF24))
                .line(own(id, "dv"), time(sci(EnginePhysics.YEARS_PER_SECOND)))
                .line(own(id, "beta"), configurable(EnginePhysics.BETA_MIN + "%"),
                        configurable(EnginePhysics.BETA_MAX + "%"),
                        configurable(EnginePhysics.BETA_STEP + "%"))
                .warning(own(id, "tension"), malus(EnginePhysics.BETA_SAFE + "%"),
                        malus(perMille(EnginePhysics.WEAR)))
                .section(TooltipIcon.STAR, shared("sec.regions"))
                .line(own(id, "regions"), value(regions.toString()))
                .line(own(id, "bonuses"), bonus(pct(EnginePhysics.mdotBonus(EnginePhysics.Region.GALACTIC_CORE) - 1)),
                        bonus(pct(1 - EnginePhysics.shellCooling(EnginePhysics.Region.GALACTIC_CORE))),
                        speed(times(EnginePhysics.hydrogenBonus(EnginePhysics.Region.GALACTIC_CORE))))
                .line(own(id, "era"), value(EnginePhysics.Region.GALACTIC_CORE.era));
        repair(b, id, EnginePhysics.REPAIR);
        return finish(b, id);
    }

    private static List<Component> matrioshka() {
        String id = "matrioshka_brain";
        var b = begin(id, "computer", "megastructure")
                .line(own(id, "shell"), heat(num(MatrioshkaShells.T_REF) + " K"),
                        value(pow2(MatrioshkaShells.shellCwut(1, MatrioshkaShells.T_REF, 100))),
                        value(pow2(MatrioshkaShells.shellCwut(5, MatrioshkaShells.T_REF, 100))))
                .line(own(id, "temperature"), heat(num(MatrioshkaShells.T_1AU) + " K"),
                        value(num(MatrioshkaShells.BLOCKS_PER_AU)))
                .line(own(id, "clock"), configurable(MatrioshkaShells.CLOCK_MIN + "%"),
                        configurable(MatrioshkaShells.CLOCK_MAX + "%"), configurable(MatrioshkaShells.CLOCK_STEP + "%"))
                .line(own(id, "coolant"));
        for (var c : MatrioshkaShells.Coolant.values()) {
            if (c == MatrioshkaShells.Coolant.NONE) continue;
            b.table(TooltipRow.of(own(id, "coolant." + c.name().toLowerCase(java.util.Locale.ROOT)),
                    ChatFormatting.AQUA, num(c.kelvin) + " K", "η " + num(c.eta), c.perPhase + " mB/s"));
        }
        b.line(own(id, "inertia"), value(pct(MatrioshkaShells.INERTIA)))
                .warning(own(id, "overheat"), heat(num(MatrioshkaShells.limit(1)) + " K"),
                        heat(num(MatrioshkaShells.limit(4)) + " K"), malus(perMille(MatrioshkaShells.WEAR)))
                .warning(own(id, "fracture"))
                .separator()
                .line(own(id, "psi"), value(pow2(MatrioshkaShells.CWU_PER_PSI)))
                .line(own(id, "hatches"), value(MatrioshkaDefinition.DATA_HATCHES))
                .line(own(id, "void"), bonus(pct(1 - EnginePhysics.shellCooling(EnginePhysics.Region.INTERARM_VOID))));
        repair(b, id, MatrioshkaShells.REPAIR);
        return finish(b, id);
    }

    private static List<Component> lifter() {
        String id = "star_lifter";
        var b = begin(id, "star_lifting", "megastructure")
                .line(own(id, "escape"), value(sci(LifterPhysics.G_M_OVER_R_SUN) + " J/kg"),
                        value(pct(LifterPhysics.LIFT_EFFICIENCY)))
                .line(own(id, "power"), eu(pow2(LifterPhysics.EUT_AT_FULL)),
                        value(sci(LifterPhysics.MDOT_RING)))
                .line(own(id, "modes"), value(LifterPhysics.Mode.THERMAL.phase),
                        value(sci(LifterPhysics.MDOT_THERMAL)), value(LifterPhysics.Mode.RING.phase),
                        value(sci(LifterPhysics.MDOT_RING)), value(LifterPhysics.Mode.DEEP.phase))
                .line(own(id, "rate"), configurable(LifterPhysics.RATE_MIN + "%"),
                        configurable(LifterPhysics.RATE_MAX + "%"),
                        configurable(LifterPhysics.RATE_STEP + "%"))
                .line(own(id, "capture"), bonus(pct(LifterPhysics.CAPTURE_CHALICES)),
                        bonus(pct(LifterPhysics.CAPTURE_OPEN)))
                .line(own(id, "output"), fluid(sci(LifterPhysics.MB_PER_KG)), item(sci(LifterPhysics.DUST_PER_KG)))
                .line(own(id, "star"), time(sci(LifterPhysics.YEARS_PER_SECOND)))
                .line(own(id, "deep"), value(num(LifterPhysics.FUEL_MIX)))
                .line(own(id, "orion"), bonus(pct(EnginePhysics.mdotBonus(EnginePhysics.Region.ORION_EDGE) - 1)))
                .warning(own(id, "instability"), malus(LifterPhysics.DEEP_SAFE + "%"),
                        malus(perMille(LifterPhysics.FLARE_WEAR)))
                .warning(own(id, "min_mass"), value(num(LifterPhysics.MIN_MASS)));
        repair(b, id, LifterPhysics.REPAIR);
        return finish(b, id);
    }

    private static List<Component> hoop() {
        String id = "stellar_hoop";
        StringJoiner p0 = new StringJoiner(" / ");
        for (int p : HoopPhysics.PARALLEL) p0.add(String.valueOf(p));
        var b = begin(id, "stellar_forge", "megastructure")
                .line(own(id, "recipes"))
                .line(own(id, "corona"), heat("10^4 K"), heat("2×10^6 K"),
                        heat(sci(HoopPhysics.coronaKelvin(HoopPhysics.HEIGHT_MAX)) + " K"))
                .line(own(id, "speed"), speed(times(HoopPhysics.SPEED)), eu(pct(HoopPhysics.EU_FACTOR)))
                .line(own(id, "height"), configurable(HoopPhysics.HEIGHT_MIN + "%"),
                        configurable(HoopPhysics.HEIGHT_MAX + "%"),
                        configurable(HoopPhysics.HEIGHT_STEP + "%"))
                .line(own(id, "parallel"), configurable(HoopPhysics.HEIGHT_MIN + "%"), value(p0.toString()))
                .line(own(id, "load"), bonus(pct(1 - HoopPhysics.RADIATORS)))
                .line(own(id, "coolants"), fluid(num(HoopPhysics.COOLANT_UNITS[1])),
                        fluid(num(HoopPhysics.COOLANT_UNITS[2])), fluid(num(HoopPhysics.COOLANT_UNITS[3])))
                .warning(own(id, "wear"), malus(perMille(HoopPhysics.WEAR)))
                .line(own(id, "second_hoop"));
        repair(b, id, HoopPhysics.REPAIR);
        return finish(b, id);
    }

    private static List<Component> harvester() {
        String id = "stellar_harvester";
        var b = begin(id, "generator", "megastructure")
                .line(own(id, "boost"), value(HarvesterPhysics.exponent(1)),
                        value(HarvesterPhysics.exponent(HarvesterPhysics.CNO_MASS)),
                        value(num(HarvesterPhysics.CNO_MASS)))
                .line(own(id, "heat"), value(pct(HarvesterPhysics.HEAT_PER_PHASE)),
                        value(pct(HarvesterPhysics.HEAT_STEP)))
                .line(own(id, "power"), eu(pow2(HarvesterPhysics.EUT_PER_SUN) + " EU/t"),
                        bonus(sci(HarvesterPhysics.BOOST_MAX)))
                .line(own(id, "budget"), eu(pow2(HarvesterPhysics.EU_PER_SOLAR_MASS) + " EU"))
                .separator()
                .warning(own(id, "end"), value(num(HarvesterPhysics.WHITE_DWARF_LIMIT)),
                        value(num(HarvesterPhysics.NEUTRON_STAR_LIMIT) + " M☉"),
                        value(pct(SuppressorPhysics.HOLE_SHARE)))
                .line(own(id, "remnants"))
                .warning(own(id, "final"));
        return finish(b, id);
    }

    private static List<Component> suppressor() {
        String id = "fusion_suppressor";
        var b = begin(id, "research", "megastructure")
                .line(own(id, "suppression"), configurable(SuppressorPhysics.MAX + "%"),
                        configurable(SuppressorPhysics.STEP + "%"))
                .line(own(id, "research"), value(num(SuppressorPhysics.RESEARCH_FACTOR)))
                .line(own(id, "field"), eu(pow2(SuppressorPhysics.EUT_FULL) + " EU/t"),
                        heat(num(SuppressorPhysics.SURFACE_COOLING)))
                .line(own(id, "deficit"))
                .separator()
                .line(own(id, "ready"), time(num(SuppressorPhysics.COLLAPSE_MASS)))
                .line(own(id, "supernova"), item(SuppressorPhysics.DUST_PER_SOLAR_MASS),
                        value(num(SuppressorPhysics.NEUTRON_STAR_MASS)), value(SuppressorPhysics.SUPERNOVA_RESEARCH))
                .line(own(id, "hole"), value(pct(SuppressorPhysics.HOLE_SHARE)),
                        value(SuppressorPhysics.HOLE_RESEARCH))
                .warning(own(id, "flash"), malus(perMille(SuppressorPhysics.FLASH_WEAR)))
                .warning(own(id, "final"));
        repair(b, id, SuppressorPhysics.REPAIR);
        return finish(b, id);
    }

    private static List<Component> creator() {
        String id = "system_creator";
        var b = begin(id, "star_foundry", "megastructure")
                .line(own(id, "cloud"), fluid(num(CreatorPhysics.MB_PER_SOLAR_MASS)),
                        speed(times(CreatorPhysics.PLASMA_FACTOR)), fluid(num(CreatorPhysics.GATHER_MB_PER_SECOND)))
                .line(own(id, "cost"), value(pow2(CreatorPhysics.PSI_PER_SOLAR_MASS)),
                        item(CreatorPhysics.DUST_PER_SOLAR_MASS))
                .line(own(id, "collapse"), time(CreatorPhysics.collapseSeconds(StarPhysics.Kind.YELLOW_DWARF)),
                        time(CreatorPhysics.COLLAPSE_MIN), time(CreatorPhysics.COLLAPSE_MAX))
                .line(own(id, "ignite"), eu(pow2(CreatorPhysics.IGNITE_EU) + " EU"),
                        time(CreatorPhysics.IGNITE_SECONDS))
                .separator();
        for (var kind : CreatorPhysics.KINDS) {
            b.table(TooltipRow.of(own(id, "kind." + kind.name().toLowerCase(java.util.Locale.ROOT)),
                    ChatFormatting.GOLD, shared("mega.phase").component(CreatorPhysics.phase(kind)),
                    num(CreatorPhysics.cloudMass(kind)) + " M☉"));
        }
        StringJoiner z = new StringJoiner(", ");
        for (double m : CreatorPhysics.METALLICITY) z.add(num(m));
        b.line(own(id, "remnant_psi"), speed(times(CreatorPhysics.REMNANT_PSI)))
                .line(own(id, "metallicity"), value(z.toString()))
                .line(own(id, "systems"), value(StarSystems.SLOTS))
                .line(own(id, "era"), value(CreatorPhysics.ERA_SYSTEMS[0]), value(CreatorPhysics.ERA_SYSTEMS[1]),
                        value(CreatorPhysics.ERA_SYSTEMS[2]))
                .warning(own(id, "disperse"));
        return finish(b, id);
    }
}
