package com.typeomega.core.data.tooltip;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import com.typeomega.core.data.TypeOmegaTooltips;
import com.typeomega.core.data.rocket.TypeOmegaRocketRecipes;
import com.typeomega.core.miner.FragmentCollectorLogic;
import com.typeomega.core.processing.TierParallel;
import com.typeomega.lib.lang.Tr;
import com.typeomega.lib.tooltip.MultiblockTooltipBuilder;
import com.typeomega.lib.tooltip.TooltipIcon;
import com.typeomega.lib.tooltip.TooltipRow;
import com.typeomega.lib.tooltip.TooltipTheme;

import java.util.List;

import static com.typeomega.core.data.TypeOmegaTooltips.finish;
import static com.typeomega.core.data.TypeOmegaTooltips.own;
import static com.typeomega.core.data.TypeOmegaTooltips.shared;
import static com.typeomega.core.data.TypeOmegaTooltips.start;
import static com.typeomega.lib.tooltip.TooltipArg.bonus;
import static com.typeomega.lib.tooltip.TooltipArg.emphasis;
import static com.typeomega.lib.tooltip.TooltipArg.eu;
import static com.typeomega.lib.tooltip.TooltipArg.highlight;
import static com.typeomega.lib.tooltip.TooltipArg.overclock;
import static com.typeomega.lib.tooltip.TooltipArg.parallels;
import static com.typeomega.lib.tooltip.TooltipArg.tier;

/** Large Furnace, Ore Processing Plant, the four Plus factories, Rocket Assembler and the Fragment Collectors. */
public final class ProcessingTooltips {

    private ProcessingTooltips() {}

    public static void register() {
        TypeOmegaTooltips.register("cryo_fissile_reactor", TooltipTheme.ELECTRIC, ProcessingTooltips::cryoReactor);
        TypeOmegaTooltips.register("large_furnace", TooltipTheme.THERMAL, ProcessingTooltips::largeFurnace);
        TypeOmegaTooltips.register("ore_processing_plant", TooltipTheme.ELECTRIC, ProcessingTooltips::orePlant);
        for (String id : List.of("processing_plus", "assembling_plus", "separating_plus", "mixing_plus")) {
            TypeOmegaTooltips.register(id, TooltipTheme.ELECTRIC, () -> plus(id));
        }
        TypeOmegaTooltips.register("rocket_assembler", TooltipTheme.ELECTRIC, ProcessingTooltips::rocketAssembler);
        TypeOmegaTooltips.register("fragment_collector", TooltipTheme.ELECTRIC, ProcessingTooltips::fragmentCollector);
        TypeOmegaTooltips.register("large_fragment_collector", TooltipTheme.ELECTRIC,
                ProcessingTooltips::largeFragmentCollector);
    }

    static Component parallelText(int amount) {
        return shared("parallels").component(com.typeomega.lib.tooltip.TooltipArg.parallels(amount));
    }

    /** Parallel rules and the GTCEu overclock every electric multiblock of the core shares. */
    static MultiblockTooltipBuilder electric(MultiblockTooltipBuilder b) {
        return b.line(shared("parallels_items"), emphasis(shared("not")))
                .line(shared("overclock"))
                .line(shared("overclock.rule"), overclock("x2"), eu("x4"));
    }

    private static List<Component> cryoReactor() {
        String id = "cryo_fissile_reactor";
        var b = start("generator")
                .line(own(id, "purpose"))
                .line(own(id, "size"), com.typeomega.lib.tooltip.TooltipArg.value("41 × 49 × 42"))
                .section(TooltipIcon.HEAT, shared("sec.operation"))
                .line(own(id, "fuel"))
                .line(own(id, "dynamos"), tier(GTValues.IV))
                .line(own(id, "temp"), com.typeomega.lib.tooltip.TooltipArg.value("300–1200 K"),
                        com.typeomega.lib.tooltip.TooltipArg.value("0–15"))
                .line(own(id, "coolant"))
                .line(own(id, "recycle"))
                .line(own(id, "chamber"));
        return finish(b, id);
    }

    private static List<Component> largeFurnace() {
        String id = "large_furnace";
        var b = start("furnace")
                .line(own(id, "purpose"), highlight(own(id, "purpose.parallels")))
                .section(TooltipIcon.PARALLELS, shared("sec.operation"))
                .line(own(id, "parallels"), parallelText(TierParallel.largeFurnace(GTValues.LV)),
                        tier(GTValues.LV))
                .line(own(id, "cap"), parallelText(TierParallel.largeFurnace(GTValues.UV)),
                        tier(GTValues.UV))
                .line(shared("parallel_hatch"), highlight(shared("parallel_hatch.name")));
        electric(b);
        return finish(b, id);
    }

    private static List<Component> orePlant() {
        String id = "ore_processing_plant";
        int mv = TierParallel.orePlant(GTValues.MV);
        var b = start("ore_processor")
                .line(own(id, "purpose"), highlight(own(id, "purpose.water")))
                .section(TooltipIcon.PARALLELS, shared("sec.operation"))
                .line(own(id, "parallels"), parallelText(mv), tier(GTValues.MV),
                        parallels(TierParallel.orePlant(GTValues.HV) - mv))
                .warning(own(id, "no_hatches"), emphasis(own(id, "no")));
        electric(b);
        return finish(b, id);
    }

    private static List<Component> plus(String id) {
        var b = start(id)
                .line(own(id, "purpose"))
                .section(TooltipIcon.PARALLELS, shared("sec.operation"))
                .line(shared("plus.parallels"), parallelText(TierParallel.plus(GTValues.LV)),
                        tier(GTValues.LV), parallels(TierParallel.plus(GTValues.IV)),
                        tier(GTValues.IV))
                .line(shared("parallel_hatch"), highlight(shared("parallel_hatch.name")))
                .line(shared("switch_type"));
        electric(b);
        return finish(b, id);
    }

    private static List<Component> rocketAssembler() {
        String id = "rocket_assembler";
        var b = start("rocket_assembler")
                .line(own(id, "purpose"))
                .section(TooltipIcon.STAR, shared("sec.operation"))
                .table(rocket(own(id, "tier_1"), TypeOmegaRocketRecipes.TIER_1_EUT,
                        TypeOmegaRocketRecipes.TIER_1_TICKS),
                        rocket(own(id, "tier_2"), TypeOmegaRocketRecipes.TIER_2_EUT,
                                TypeOmegaRocketRecipes.TIER_2_TICKS))
                .section(TooltipIcon.OVERCLOCK, shared("sec.overclock"))
                .line(own(id, "pad"), highlight("3 x 3"))
                .line(shared("overclock"))
                .line(shared("overclock.rule"), overclock("x2"), eu("x4"));
        return finish(b, id);
    }

    private static TooltipRow rocket(Tr name, int eut, int ticks) {
        return TooltipRow.of(name, ChatFormatting.GOLD, shared("eut").component(eut),
                shared("seconds").component(ticks / 20));
    }

    private static List<Component> fragmentCollector() {
        String id = "fragment_collector";
        int seconds = FragmentCollectorLogic.DURATION / 20;
        var b = start("miner")
                .line(own(id, "purpose"), highlight(own(id, "fragment")))
                .section(TooltipIcon.PARALLELS, shared("sec.operation"))
                .table(TooltipRow.of(own(id, "alone"), ChatFormatting.GOLD, FragmentCollectorLogic.OPERATIONS,
                        shared("seconds").component(seconds)).effect(own(id, "alone.effect")),
                        TooltipRow.of(own(id, "card"), ChatFormatting.GOLD, FragmentCollectorLogic.OPERATIONS,
                                shared("seconds").component(seconds)).effect(own(id, "card.effect")))
                .line(own(id, "energy"), eu(GTValues.VA[GTValues.LV]), tier(GTValues.LV))
                .section(TooltipIcon.OVERCLOCK, shared("sec.overclock"))
                .line(own(id, "keep"), emphasis(own(id, "never")),
                        bonus(Fmt.pct(FragmentCollectorLogic.DUPLICATE_CHANCE / 10000.0)))
                .line(shared("overclock"))
                .line(shared("overclock.rule"), overclock("x2"), eu("x4"));
        return finish(b, id);
    }

    private static List<Component> largeFragmentCollector() {
        String id = "large_fragment_collector";
        var b = start("miner")
                .line(own(id, "purpose"), parallels(FragmentCollectorLogic.LARGE_PARALLEL),
                        tier(GTValues.EV))
                .section(TooltipIcon.PARALLELS, shared("sec.operation"))
                .line(own(id, "energy"), eu(GTValues.VA[GTValues.EV]),
                        parallels(FragmentCollectorLogic.OPERATIONS * FragmentCollectorLogic.LARGE_PARALLEL))
                .line(own(id, "parallel"), highlight(shared("parallel_hatch.name")))
                .line(own(id, "keep"), bonus(Fmt.pct(FragmentCollectorLogic.DUPLICATE_CHANCE / 10000.0)))
                .line(shared("overclock"))
                .line(shared("overclock.rule"), overclock("x2"), eu("x4"));
        return finish(b, id);
    }
}
