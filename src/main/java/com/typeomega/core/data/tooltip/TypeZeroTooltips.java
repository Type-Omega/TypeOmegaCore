package com.typeomega.core.data.tooltip;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import com.typeomega.core.data.TypeOmegaTooltips;
import com.typeomega.core.kardashev.KardashevScale;
import com.typeomega.core.mega.typezero.CosmodromeMachine;
import com.typeomega.core.mega.typezero.Tokamak;
import com.typeomega.core.mega.typezero.TokamakMachine;
import com.typeomega.core.mega.typezero.TypeZeroRecipes;
import com.typeomega.lib.tooltip.MultiblockTooltipBuilder;
import com.typeomega.lib.tooltip.TooltipIcon;
import com.typeomega.lib.tooltip.TooltipRow;
import com.typeomega.lib.tooltip.TooltipTheme;

import java.util.List;
import java.util.Locale;

import static com.typeomega.core.data.TypeOmegaTooltips.finish;
import static com.typeomega.core.data.TypeOmegaTooltips.own;
import static com.typeomega.core.data.TypeOmegaTooltips.shared;
import static com.typeomega.core.data.TypeOmegaTooltips.start;
import static com.typeomega.lib.tooltip.TooltipArg.emphasis;
import static com.typeomega.lib.tooltip.TooltipArg.eu;
import static com.typeomega.lib.tooltip.TooltipArg.highlight;
import static com.typeomega.lib.tooltip.TooltipArg.overclock;
import static com.typeomega.lib.tooltip.TooltipArg.scale;
import static com.typeomega.lib.tooltip.TooltipArg.tier;
import static com.typeomega.lib.tooltip.TooltipArg.time;
import static com.typeomega.lib.tooltip.TooltipArg.value;

/** The three megastructures of Type 0: National Dispatch Center, Cosmodrome and Tokamak. */
public final class TypeZeroTooltips {

    private TypeZeroTooltips() {}

    public static void register() {
        TypeOmegaTooltips.register("national_dispatch_center", TooltipTheme.MEGA, TypeZeroTooltips::dispatchCenter);
        TypeOmegaTooltips.register("cosmodrome", TooltipTheme.MEGA, TypeZeroTooltips::cosmodrome);
        TypeOmegaTooltips.register(Tokamak.ID, TooltipTheme.MEGA, TypeZeroTooltips::tokamak);
    }

    /** "Megastructure n of Type 0: raises your team's Kardashev cap to 0.nn". */
    private static MultiblockTooltipBuilder typeZero(int number, String... types) {
        String cap = String.format(Locale.ROOT, "%.2f", KardashevScale.capHundredths(number) / 100.0);
        return start(types).line(shared("type_zero.mega"), value(number))
                .line(shared("type_zero.cap"), scale(cap));
    }

    private static List<Component> dispatchCenter() {
        String id = "national_dispatch_center";
        var b = typeZero(1, "grid_dispatch", "megastructure")
                .line(own(id, "purpose"), highlight(own(id, "transponder")))
                .section(TooltipIcon.STAR, shared("sec.operation"))
                .line(own(id, "recipe"), eu(GTValues.VA[GTValues.HV]), tier(GTValues.HV))
                .warning(own(id, "gate"))
                .line(shared("overclock"))
                .line(shared("overclock.rule"), overclock("x2"), eu("x4"));
        return finish(b, id);
    }

    private static List<Component> cosmodrome() {
        String id = "cosmodrome";
        var b = typeZero(2, "mission_control", "megastructure")
                .line(own(id, "purpose"))
                .warning(own(id, "no_survey"))
                .section(TooltipIcon.STAR, shared("sec.operation"))
                .line(own(id, "link"), value(CosmodromeMachine.LINK_RANGE))
                .line(shared("overclock"))
                .line(shared("overclock.rule"), overclock("x2"), eu("x4"));
        return finish(b, id);
    }

    private static List<Component> tokamak() {
        String id = Tokamak.ID;
        var b = start("fusion_reactor", "generator", "megastructure")
                .line(shared("type_zero.mega"), value(3))
                .line(own(id, "closes"))
                .section(TooltipIcon.HEAT, shared("sec.fusion"))
                .table(TooltipRow.of("D-T", ChatFormatting.LIGHT_PURPLE,
                        shared("eut").component(TypeZeroRecipes.DT_EUT))
                        .effect(own(id, "dt"), value(TypeZeroRecipes.TRITIUM_BRED),
                                value(TypeZeroRecipes.TRITIUM_BURNT)),
                        TooltipRow.of("D-He3", ChatFormatting.LIGHT_PURPLE,
                                shared("eut").component(TypeZeroRecipes.DHE3_EUT)).effect(own(id, "dhe3")))
                .line(own(id, "cycle"), time(TypeZeroRecipes.FUSION_TICKS / 20))
                .line(own(id, "coolant"))
                .section(TooltipIcon.WARNING, shared("sec.limits"), ChatFormatting.RED)
                .line(own(id, "start"), eu(Fmt.num(TokamakMachine.START_EU)))
                .warning(own(id, "cools"), time(TokamakMachine.COOL_AFTER_TICKS / 20))
                .line(own(id, "dynamos"), value(Tokamak.DYNAMOS), eu(TypeZeroRecipes.DT_AMPS),
                        eu(TypeZeroRecipes.DHE3_AMPS))
                .warning(own(id, "no_overclock"), emphasis(own(id, "no")));
        return finish(b, id);
    }
}
