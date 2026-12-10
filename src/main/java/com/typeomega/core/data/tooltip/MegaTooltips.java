package com.typeomega.core.data.tooltip;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import com.typeomega.core.data.TypeOmegaTooltips;
import com.typeomega.core.mega.birch.BirchPhysics;
import com.typeomega.core.mega.captivestar.CaptiveStarMachine;
import com.typeomega.core.mega.chamber.StarBudget;
import com.typeomega.core.mega.disintegrator.DisintegratorPhysics;
import com.typeomega.core.mega.dyson.PrecursorDysonMachine;
import com.typeomega.core.mega.gateway.BasementGatewayPhysics;
import com.typeomega.core.mega.gigaforge.GigaforgePhysics;
import com.typeomega.core.mega.hraemc.HraePhysics;
import com.typeomega.core.mega.kugelblitz.KugelblitzPhysics;
import com.typeomega.core.mega.nidavellir.NidavellirPhysics;
import com.typeomega.core.mega.penrose.PenrosePhysics;
import com.typeomega.core.mega.precursornexus.PrecursorScienceNexusMachine;
import com.typeomega.core.mega.qso.QsoPhysics;
import com.typeomega.core.mega.seeder.SeederPhysics;
import com.typeomega.core.mega.shipyard.EquatorialShipyardPhysics;
import com.typeomega.core.mega.stripmine.AutomatedStripmineMachine;
import com.typeomega.core.mega.suprashell.ShellPhysics;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.yard.YardPhysics;
import com.typeomega.core.mega.yggdrasil.YggdrasilPhysics;
import com.typeomega.lib.tooltip.TooltipIcon;
import com.typeomega.lib.tooltip.TooltipTheme;

import java.util.List;

import static com.typeomega.core.data.TypeOmegaTooltips.finish;
import static com.typeomega.core.data.TypeOmegaTooltips.own;
import static com.typeomega.core.data.TypeOmegaTooltips.shared;
import static com.typeomega.core.data.TypeOmegaTooltips.start;
import static com.typeomega.core.data.tooltip.Fmt.num;
import static com.typeomega.core.data.tooltip.Fmt.pct;
import static com.typeomega.core.data.tooltip.Fmt.pow2;
import static com.typeomega.core.data.tooltip.Fmt.sci;
import static com.typeomega.core.data.tooltip.Fmt.times;
import static com.typeomega.core.data.tooltip.StellarTooltips.begin;
import static com.typeomega.core.data.tooltip.StellarTooltips.repair;
import static com.typeomega.lib.tooltip.TooltipArg.bonus;
import static com.typeomega.lib.tooltip.TooltipArg.casing;
import static com.typeomega.lib.tooltip.TooltipArg.configurable;
import static com.typeomega.lib.tooltip.TooltipArg.eu;
import static com.typeomega.lib.tooltip.TooltipArg.fluid;
import static com.typeomega.lib.tooltip.TooltipArg.highlight;
import static com.typeomega.lib.tooltip.TooltipArg.item;
import static com.typeomega.lib.tooltip.TooltipArg.malus;
import static com.typeomega.lib.tooltip.TooltipArg.mechanic;
import static com.typeomega.lib.tooltip.TooltipArg.parallels;
import static com.typeomega.lib.tooltip.TooltipArg.scale;
import static com.typeomega.lib.tooltip.TooltipArg.speed;
import static com.typeomega.lib.tooltip.TooltipArg.thread;
import static com.typeomega.lib.tooltip.TooltipArg.time;
import static com.typeomega.lib.tooltip.TooltipArg.value;

/**
 * Megastructures that run recipes, hold black holes or take systems apart: Assembly Yard, Nidavellir, Yggdrasil,
 * Kugelblitz, HRAE-MC, Suprashell, Disintegrator, Birch World and the Quasi-Stellar Obliterator.
 */
public final class MegaTooltips {

    private MegaTooltips() {}

    public static void register() {
        TypeOmegaTooltips.register("assembly_yard", TooltipTheme.MEGA, MegaTooltips::yard);
        TypeOmegaTooltips.register("equatorial_shipyard", TooltipTheme.MEGA, MegaTooltips::equatorialShipyard);
        TypeOmegaTooltips.register("nidavellir", TooltipTheme.MEGA, MegaTooltips::nidavellir);
        TypeOmegaTooltips.register("neutronium_gigaforge", TooltipTheme.MEGA, MegaTooltips::neutroniumGigaforge);
        TypeOmegaTooltips.register("planetary_seeder_nexus", TooltipTheme.MEGA, MegaTooltips::planetarySeederNexus);
        TypeOmegaTooltips.register("yggdrasil", TooltipTheme.MEGA, MegaTooltips::yggdrasil);
        TypeOmegaTooltips.register("kugelblitz", TooltipTheme.MEGA, MegaTooltips::kugelblitz);
        TypeOmegaTooltips.register("hraemc", TooltipTheme.MEGA, MegaTooltips::hraemc);
        TypeOmegaTooltips.register("penrose_sphere", TooltipTheme.MEGA, MegaTooltips::penroseSphere);
        TypeOmegaTooltips.register("suprashell", TooltipTheme.MEGA, MegaTooltips::suprashell);
        TypeOmegaTooltips.register("disintegrator", TooltipTheme.MEGA, MegaTooltips::disintegrator);
        TypeOmegaTooltips.register("basement_gateway", TooltipTheme.MEGA, MegaTooltips::basementGateway);
        TypeOmegaTooltips.register("birch_world", TooltipTheme.MEGA, MegaTooltips::birch);
        TypeOmegaTooltips.register("qso", TooltipTheme.MEGA, MegaTooltips::qso);
        TypeOmegaTooltips.register("stellar_chamber", TooltipTheme.MEGA, MegaTooltips::stellarChamber);
        TypeOmegaTooltips.register("automated_stripmine", TooltipTheme.MEGA, () -> batch("automated_stripmine", "miner",
                AutomatedStripmineMachine.runs(), AutomatedStripmineMachine.parallelForPhase(1),
                AutomatedStripmineMachine.parallelForPhase(5), AutomatedStripmineMachine.threadsForPhase(1),
                AutomatedStripmineMachine.threadsForPhase(5)));
        TypeOmegaTooltips.register("captive_star", TooltipTheme.MEGA, () -> batch("captive_star", "generator",
                CaptiveStarMachine.runs(), CaptiveStarMachine.parallelForPhase(1),
                CaptiveStarMachine.parallelForPhase(5), CaptiveStarMachine.threadsForPhase(1),
                CaptiveStarMachine.threadsForPhase(5)));
        TypeOmegaTooltips.register("precursor_science_nexus", TooltipTheme.MEGA, () -> batch("precursor_science_nexus",
                "research", PrecursorScienceNexusMachine.runs(), PrecursorScienceNexusMachine.parallelForPhase(1),
                PrecursorScienceNexusMachine.parallelForPhase(5), PrecursorScienceNexusMachine.threadsForPhase(1),
                PrecursorScienceNexusMachine.threadsForPhase(5)));
        TypeOmegaTooltips.register("nanite_disassembler", TooltipTheme.MEGA, () -> batch("nanite_disassembler",
                "demolition", com.typeomega.core.mega.nanite.NaniteDisassemblerMachine.runs(),
                com.typeomega.core.mega.nanite.NaniteDisassemblerMachine.parallelForPhase(1),
                com.typeomega.core.mega.nanite.NaniteDisassemblerMachine.parallelForPhase(5),
                com.typeomega.core.mega.nanite.NaniteDisassemblerMachine.threadsForPhase(1),
                com.typeomega.core.mega.nanite.NaniteDisassemblerMachine.threadsForPhase(5)));
        TypeOmegaTooltips.register("dimensional_tearer", TooltipTheme.MEGA, () -> batch("dimensional_tearer",
                "mixing_plus", com.typeomega.core.mega.tearer.DimensionalTearerMachine.runs(),
                com.typeomega.core.mega.tearer.DimensionalTearerMachine.parallelForPhase(1),
                com.typeomega.core.mega.tearer.DimensionalTearerMachine.parallelForPhase(5),
                com.typeomega.core.mega.tearer.DimensionalTearerMachine.threadsForPhase(1),
                com.typeomega.core.mega.tearer.DimensionalTearerMachine.threadsForPhase(5)));
        TypeOmegaTooltips.register("precursor_dyson_sphere", TooltipTheme.MEGA, MegaTooltips::precursorDyson);
    }

    private static List<Component> equatorialShipyard() {
        String id = "equatorial_shipyard";
        var b = begin(id, "shipyard", "megastructure")
                .line(own(id, "recipes"))
                .line(own(id, "inner"), value(EquatorialShipyardPhysics.SLIPWAYS_PHASE_2),
                        eu(pct(EquatorialShipyardPhysics.HARVEST_EU_FACTOR)))
                .line(own(id, "outer"), value(EquatorialShipyardPhysics.SLIPWAYS_PHASE_3),
                        parallels(EquatorialShipyardPhysics.PARALLEL_PER_SLIPWAY))
                .line(own(id, "max_parallel"),
                        parallels(EquatorialShipyardPhysics.parallel(EquatorialShipyardPhysics.SLIPWAYS_PHASE_3)))
                .line(own(id, "closed"))
                .line(own(id, "light"), speed(times(EquatorialShipyardPhysics.SPEED_MIN)),
                        speed(times(EquatorialShipyardPhysics.SPEED_MAX)))
                .line(own(id, "rush"), speed(times(EquatorialShipyardPhysics.RUSH_SPEED)),
                        eu(times(EquatorialShipyardPhysics.RUSH_EU)))
                .line(own(id, "controllers"), bonus(pct(EquatorialShipyardPhysics.MEGA_DISCOUNT)))
                .line(own(id, "energy"));
        return finish(b, id);
    }

    private static List<Component> yard() {
        String id = "assembly_yard";
        var b = begin(id, "shipyard", "megastructure")
                .line(own(id, "recipes"))
                .line(own(id, "slipways"), value(YardPhysics.SLIPWAYS_PER_PHASE), value(YardPhysics.slipways(5)),
                        parallels(YardPhysics.PARALLEL_PER_SLIPWAY))
                .line(own(id, "closed"))
                .line(own(id, "light"), speed(times(YardPhysics.SPEED_MIN)), speed(times(YardPhysics.SPEED_MAX)))
                .line(own(id, "rush"), speed(times(YardPhysics.RUSH_SPEED)), eu(times(YardPhysics.RUSH_EU)))
                .line(own(id, "controllers"), bonus(pct(YardPhysics.MEGA_DISCOUNT)))
                .line(own(id, "energy"));
        return finish(b, id);
    }

    private static List<Component> nidavellir() {
        String id = "nidavellir";
        int max = NidavellirPhysics.COMPRESSION_MAX;
        var b = begin(id, "alloy_forge", "megastructure")
                .line(own(id, "recipes"))
                .line(own(id, "compression"), value(max), parallels(NidavellirPhysics.parallel(0)))
                .line(own(id, "range"), parallels(num(NidavellirPhysics.parallel(max))),
                        value(NidavellirPhysics.neutronium(max, false)))
                .line(own(id, "magnetosphere"), speed(times(NidavellirPhysics.SPEED_NEUTRON_STAR)))
                .line(own(id, "pulsar"))
                .line(own(id, "energy"))
                .warning(own(id, "waits"));
        return finish(b, id);
    }

    private static List<Component> stellarChamber() {
        String id = "stellar_chamber";
        // EN: The budget is this machine's one new concept (D-474): pink, underlined the first time, with the gem icon.
        // PT: O orçamento é o conceito novo desta máquina (D-474): rosa, sublinhado na primeira vez, com o ícone de
        // gema.
        // ZH: 预算是这台机器唯一的新概念（D-474）：粉色，首次出现时加下划线，并带宝石图标。
        var b = start("star_lifting", "megastructure")
                .line(own(id, "purpose"), mechanic(own(id, "budget_term")))
                .line(shared("mega.phases"), casing(5))
                .section(TooltipIcon.STAR, shared("sec.operation"))
                .line(own(id, "budget"), rate(StarBudget.budget(Kind.YELLOW_DWARF, Kind.YELLOW_DWARF.mass, false)),
                        rate(StarBudget.budget(Kind.BLUE_GIANT, Kind.BLUE_GIANT.mass, false)))
                .steps(own(id, "step_ask").component(rate(StarBudget.DEFAULT_DEMAND)),
                        own(id, "step_sum").component(),
                        own(id, "step_share").component(malus(pct(0.5))))
                .line(own(id, "without"), malus(pct(StarBudget.NO_CHAMBER_YIELD)))
                .separator()
                .line(own(id, "barrow"), scale("Barrow BV-"), scale("Barrow BVI-"), bonus(times(2)))
                .line(own(id, "one"))
                .line(own(id, "conduits"), highlight(own(id, "conduits_term")
                        .component(value(com.typeomega.core.mega.chamber.StellarChamberMachine.CONDUITS))));
        return finish(b, id);
    }

    /** A manipulation rate, with the unique-mechanic icon in its pink. */
    private static Component rate(double perSecond) {
        return com.typeomega.lib.tooltip.TooltipArg.icon(com.typeomega.lib.tooltip.TooltipIcon.MECHANIC,
                num(perSecond) + "/s", net.minecraft.ChatFormatting.LIGHT_PURPLE);
    }

    private static List<Component> neutroniumGigaforge() {
        String id = "neutronium_gigaforge";
        var b = begin(id, "star_lifting", "megastructure")
                .line(own(id, "star"))
                .line(own(id, "extract"), item(GigaforgePhysics.maxDustPerSecond(1)),
                        item(GigaforgePhysics.maxDustPerSecond(GigaforgePhysics.PHASES)))
                .line(own(id, "phases"), item(GigaforgePhysics.maxDustPerSecond(2)),
                        item(GigaforgePhysics.maxDustPerSecond(3)))
                .line(own(id, "rate"), configurable(GigaforgePhysics.RATE_MIN + "%"),
                        configurable(GigaforgePhysics.RATE_MAX + "%"))
                .line(own(id, "pair"))
                .line(own(id, "output"))
                .line(own(id, "energy"), eu(sci(GigaforgePhysics.EU_PER_DUST) + " EU"));
        return finish(b, id);
    }

    private static List<Component> planetarySeederNexus() {
        String id = "planetary_seeder_nexus";
        var b = begin(id, "greenhouse", "megastructure")
                .warning(own(id, "where"))
                .line(own(id, "recipes"))
                .line(own(id, "parallel"), parallels(SeederPhysics.PARALLEL_PER_PHASE),
                        parallels(SeederPhysics.PARALLEL_PER_PHASE * SeederPhysics.PHASES))
                .line(own(id, "biomass"), value(SeederPhysics.BIOMASS_PER_CRAFT))
                .line(own(id, "flux"), configurable(SeederPhysics.FLUX_MIN + "%"),
                        configurable(SeederPhysics.FLUX_MAX + "%"),
                        configurable(SeederPhysics.FLUX_STEP + "%"))
                .line(own(id, "speed"), speed(num(SeederPhysics.SPEED_MIN) + "x"),
                        speed(num(SeederPhysics.SPEED_MAX) + "x"))
                .line(own(id, "phases"))
                .line(own(id, "companion"))
                .line(own(id, "energy"));
        return finish(b, id);
    }

    private static List<Component> yggdrasil() {
        String id = "yggdrasil";
        var b = begin(id, "greenhouse", "megastructure")
                .line(own(id, "recipes"))
                .line(own(id, "parallel"), parallels(YggdrasilPhysics.PARALLEL_PER_PHASE),
                        value(YggdrasilPhysics.BIOMASS_PER_CRAFT))
                .line(own(id, "growth"), value(num(YggdrasilPhysics.C0)), value(num(YggdrasilPhysics.K_I)),
                        value(num(YggdrasilPhysics.K_C)))
                .line(own(id, "depth"), value(num(YggdrasilPhysics.DEPTH_MAX)), value(num(YggdrasilPhysics.DEPTH_STEP)))
                .line(own(id, "rate"), speed(num(YggdrasilPhysics.SPEED_PER_G)),
                        speed(times(YggdrasilPhysics.SPEED_MIN)),
                        speed(times(YggdrasilPhysics.SPEED_MAX)))
                .line(own(id, "best"), value(num(YggdrasilPhysics.bestDepth(1))))
                .line(own(id, "energy"));
        return finish(b, id);
    }

    private static List<Component> kugelblitz() {
        String id = "kugelblitz";
        double[] targets = KugelblitzPhysics.TARGETS;
        var b = begin(id, "generator", "megastructure")
                .line(own(id, "mass"), eu(pow2(KugelblitzPhysics.EU_PER_KG) + " EU"),
                        value(sci(KugelblitzPhysics.FORM_MASS) + " kg"))
                .line(own(id, "lasers"), eu(pow2(KugelblitzPhysics.RATES[KugelblitzPhysics.maxRate(1)]) + " EU/t"),
                        eu(pow2(KugelblitzPhysics.RATES[KugelblitzPhysics.maxRate(2)]) + " EU/t"))
                .line(own(id, "hawking"), eu(pow2(KugelblitzPhysics.hawkingEut(1e6)) + " EU/t"))
                .line(own(id, "lifetime"))
                .line(own(id, "blades"), bonus(pct(KugelblitzPhysics.CATCH)))
                .line(own(id, "targets"), value(sci(targets[0]) + " kg"),
                        value(sci(targets[targets.length - 1]) + " kg"))
                .line(own(id, "vault"), value(num(KugelblitzPhysics.KG_PER_ITEM * 1000) + " g"))
                .warning(own(id, "critical"), value(sci(KugelblitzPhysics.CRITICAL) + " kg"),
                        value(sci(KugelblitzPhysics.CRITICAL_STABILISED) + " kg"));
        repair(b, id, KugelblitzPhysics.REPAIR);
        return finish(b, id);
    }

    private static List<Component> hraemc() {
        String id = "hraemc";
        var b = begin(id, "generator", "research", "megastructure")
                .warning(own(id, "where"))
                .line(own(id, "accretion"), eu(pow2(HraePhysics.EU_PER_UNIT) + " EU"),
                        bonus(pct(HraePhysics.efficiency(0))), bonus(pct(HraePhysics.efficiency(HraePhysics.MAX_SPIN))),
                        value(num(HraePhysics.MAX_SPIN)))
                .line(own(id, "eddington"), eu(pow2(HraePhysics.EDDINGTON_EUT) + " EU/t"))
                .line(own(id, "feed"), value(sci(HraePhysics.SPIN_PER_UNIT)))
                .line(own(id, "penrose"), eu(pow2(HraePhysics.PENROSE_EUT) + " EU/t"),
                        value(pct(HraePhysics.rotationalShare(1))), configurable(HraePhysics.SHARE_STEP + "%"))
                .line(own(id, "jets"))
                .line(own(id, "research"))
                .line(own(id, "mass"));
        return finish(b, id);
    }

    private static List<Component> penroseSphere() {
        String id = "penrose_sphere";
        var b = begin(id, "generator", "megastructure")
                .warning(own(id, "where"))
                .line(own(id, "phases"))
                .line(own(id, "extract"), eu(pow2(PenrosePhysics.PENROSE_EUT) + " EU/t"))
                .line(own(id, "spin"), configurable(PenrosePhysics.SHARE_STEP + "%"),
                        value(pct(PenrosePhysics.rotationalShare(PenrosePhysics.MAX_SPIN))))
                .line(own(id, "drain"))
                .line(own(id, "companion"))
                .line(own(id, "nexus"));
        return finish(b, id);
    }

    private static List<Component> suprashell() {
        String id = "suprashell";
        var b = begin(id, "module_host", "megastructure")
                .warning(own(id, "where"))
                .line(own(id, "modules"), parallels(ShellPhysics.PARALLEL_PER_MODULE))
                .line(own(id, "room"), value(ShellPhysics.MODULES_PER_PHASE))
                .line(own(id, "radius"), value(num(ShellPhysics.R_MIN)), value(num(ShellPhysics.R_MAX)),
                        value(num(ShellPhysics.R_STEP)))
                .line(own(id, "tau"), bonus(pct(ShellPhysics.tau(ShellPhysics.R_MIN))), value(num(ShellPhysics.R_MIN)),
                        bonus(pct(ShellPhysics.tau(ShellPhysics.R_MAX))), value(num(ShellPhysics.R_MAX)))
                .line(own(id, "lowering"))
                .line(own(id, "energy"));
        return finish(b, id);
    }

    private static List<Component> disintegrator() {
        String id = "disintegrator";
        var b = begin(id, "demolition", "megastructure")
                .line(own(id, "binding"), eu(pow2(DisintegratorPhysics.EU_PER_SOLAR_MASS_SQ) + " EU"),
                        eu(pow2(DisintegratorPhysics.EUT_PER_PHASE) + " EU/t"))
                .line(own(id, "share"))
                .separator()
                .line(own(id, "crust"), value(pct(DisintegratorPhysics.CRUST)),
                        materials(DisintegratorPhysics.CRUST_YIELD))
                .line(own(id, "mantle"), value(pct(DisintegratorPhysics.MANTLE)),
                        materials(DisintegratorPhysics.MANTLE_YIELD))
                .line(own(id, "core"), value(pct(DisintegratorPhysics.CORE)),
                        materials(DisintegratorPhysics.CORE_YIELD))
                .line(own(id, "dust"), value(num(DisintegratorPhysics.DUST_PER_PERCENT)))
                .line(own(id, "star"), value(pct(1 - DisintegratorPhysics.CORE)),
                        value(num(DisintegratorPhysics.GAS_PER_PERCENT)))
                .line(own(id, "stop"))
                .warning(own(id, "wipe"));
        return finish(b, id);
    }

    private static List<Component> basementGateway() {
        String id = "basement_gateway";
        var b = begin(id, "wormhole_gateway", "megastructure")
                .line(own(id, "where"))
                .line(own(id, "phases"))
                .line(own(id, "companion"))
                .line(own(id, "aperture"), configurable(BasementGatewayPhysics.APERTURE_MIN + "%"),
                        configurable(BasementGatewayPhysics.APERTURE_MAX + "%"),
                        configurable(BasementGatewayPhysics.APERTURE_STEP + "%"))
                .line(own(id, "fluids"), fluid(num(BasementGatewayPhysics.HYDROGEN_MB_PER_PHASE)),
                        fluid(num(BasementGatewayPhysics.HELIUM_MB_PER_PHASE)))
                .line(own(id, "dusts"), value(BasementGatewayPhysics.DUST_PER_PHASE))
                .line(own(id, "power"), eu(pow2(BasementGatewayPhysics.EUT_PER_PHASE)))
                .line(own(id, "nexus"))
                .line(own(id, "mount"));
        return finish(b, id);
    }

    private static Component materials(Material[] yields) {
        MutableComponent out = Component.empty().withStyle(ChatFormatting.WHITE);
        for (int i = 0; i < yields.length; i++) {
            if (i > 0) out.append(", ");
            out.append(yields[i].getLocalizedName());
        }
        return out;
    }

    private static List<Component> birch() {
        String id = "birch_world";
        int[] era = BirchPhysics.ERA_EXPONENTS;
        var b = begin(id, "module_host", "megastructure")
                .line(own(id, "habitat"), value(Fmt.sci(BirchPhysics.POPULATION_PER_LAYER)),
                        value(BirchPhysics.LAYERS_PER_PHASE))
                .line(own(id, "modules"))
                .line(own(id, "speed"), speed(times(BirchPhysics.SPEED)))
                .line(own(id, "room"), parallels(BirchPhysics.PARALLEL_PER_MODULE),
                        value(BirchPhysics.MODULES_PER_LAYER),
                        value(BirchPhysics.LAYERS_PER_PHASE))
                .line(own(id, "interest"), malus(pct(BirchPhysics.INTEREST)))
                .line(own(id, "repay"), eu(pow2(BirchPhysics.REPAY_STEP) + " EU/s"), value(BirchPhysics.REPAY_MAX))
                .line(own(id, "credit"), eu(pow2(BirchPhysics.CREDIT_PER_LAYER_MASS) + " EU"))
                .warning(own(id, "paradox"), time(BirchPhysics.PARADOX_SECONDS))
                .line(own(id, "era"), value("2^" + era[0]), value("2^" + era[1]), value("2^" + era[2]));
        return finish(b, id);
    }

    private static List<Component> qso() {
        String id = "qso";
        var b = begin(id, "weapon", "megastructure")
                .line(own(id, "input"), eu(pow2(QsoPhysics.EUT_PER_SOLAR_MASS) + " EU/t"),
                        eu(pow2(QsoPhysics.DRAW_STEP) + " EU/s"), value(QsoPhysics.DRAW_MAX))
                .line(own(id, "leak"), malus(pct(QsoPhysics.LEAK)), value(num(QsoPhysics.LEAK)))
                .line(own(id, "shot"), value(pow2(QsoPhysics.AIM)), value(QsoPhysics.SIZE_MAX))
                .line(own(id, "negentropy"), value(pow2(QsoPhysics.AIM)), value(pow2(QsoPhysics.AIM)),
                        eu(pow2(QsoPhysics.EU_PER_UNIT)))
                .line(own(id, "tradeoff"))
                .separator()
                .warning(own(id, "finite"))
                .warning(own(id, "end"));
        return finish(b, id);
    }

    /** The D-500/D-528/D-536 ports: distinct concurrent recipe threads with era-scaled batch parallels. */
    private static List<Component> batch(String id, String type,
                                         List<com.gregtechceu.gtceu.api.recipe.GTRecipeType> runs,
                                         long parallelF1, long parallelF5, int threadsF1, int threadsF5) {
        MutableComponent runNames = Component.empty().withStyle(ChatFormatting.YELLOW);
        for (int i = 0; i < runs.size(); i++) {
            if (i > 0) runNames.append(" / ");
            runNames.append(Component.translatable(runs.get(i).registryName.toLanguageKey()));
        }
        var b = begin(id, type, "megastructure")
                .line(own(id, "runs"), runNames)
                .line(own(id, "parallel"), parallels(num(parallelF1)))
                .line(shared("batch.max_parallel"), parallels(num(parallelF5)))
                .line(shared("batch.threads"), thread(threadsF1), thread(threadsF5))
                .line(shared("batch.batches"), value(com.typeomega.core.mega.common.MegaRecipeEngine.MAX_BATCHES))
                .line(shared("batch.hatches"))
                .line(shared("batch.no_energy_hatch"))
                .line(own(id, "power"))
                .line(own(id, "detail"), parallels(num(parallelF5)))
                .warning(shared("batch.stops"))
                .line(own(id, "mount"));
        return finish(b, id);
    }

    private static List<Component> precursorDyson() {
        String id = "precursor_dyson_sphere";
        var b = begin(id, "generator", "megastructure")
                .line(own(id, "detail"), value(PrecursorDysonMachine.MODULES_PER_LAUNCH))
                .line(own(id, "launches"), value(PrecursorDysonMachine.LAUNCHES_PER_PHASE))
                .line(own(id, "launch"), eu(sci(PrecursorDysonMachine.EU_PER_LAUNCH) + " EU"))
                .line(own(id, "swarm"), value(num(PrecursorDysonMachine.MODULES_PER_PHASE)))
                .line(own(id, "output"), eu(pow2(PrecursorDysonMachine.EUT_PER_MODULE) + " EU/t"))
                .line(shared("batch.hatches"))
                .line(shared("batch.no_energy_hatch"))
                .warning(shared("batch.stops"))
                .line(own(id, "mount"));
        return finish(b, id);
    }
}
