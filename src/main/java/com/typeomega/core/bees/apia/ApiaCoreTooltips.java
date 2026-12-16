package com.typeomega.core.bees.apia;

import com.gregtechceu.gtceu.api.GTValues;

import net.minecraft.network.chat.Component;

import com.typeomega.core.data.TypeOmegaTooltips;
import com.typeomega.core.data.tooltip.Fmt;
import com.typeomega.lib.tooltip.TooltipIcon;
import com.typeomega.lib.tooltip.TooltipTheme;

import java.util.List;

import static com.typeomega.core.data.TypeOmegaTooltips.finish;
import static com.typeomega.core.data.TypeOmegaTooltips.own;
import static com.typeomega.core.data.TypeOmegaTooltips.shared;
import static com.typeomega.core.data.TypeOmegaTooltips.start;
import static com.typeomega.lib.tooltip.TooltipArg.bonus;
import static com.typeomega.lib.tooltip.TooltipArg.highlight;
import static com.typeomega.lib.tooltip.TooltipArg.tier;

/** Apia-Core tooltip in the GTNH layout (D-410, D-432); every number comes from the constants the dome uses. */
public final class ApiaCoreTooltips {

    private static final String ID = "apia_core";

    private ApiaCoreTooltips() {}

    public static void register() {
        TypeOmegaTooltips.register(ID, TooltipTheme.BIO, ApiaCoreTooltips::build);
    }

    private static List<Component> build() {
        var b = start("apiary")
                .line(own(ID, "purpose"))
                .section(TooltipIcon.TIME, shared("sec.operation"))
                .line(own(ID, "cycle"), highlight(Fmt.num(ApiaCoreColony.CYCLE_TICKS / 20)))
                .line(own(ID, "capacity"), tier(GTValues.EV))
                .line(own(ID, "glass"))
                .line(own(ID, "cwu"), tier(GTValues.IV), highlight(Fmt.num(ApiaCoreMachine.CWU_PER_BEE)))
                .section(TooltipIcon.BIO, shared("sec.mechanics"))
                .line(own(ID, "feed"))
                .line(own(ID, "diversity"), bonus(Fmt.pct(ApiaCoreColony.PER_SPECIES)),
                        bonus(Fmt.pct(ApiaCoreColony.DIVERSITY_CAP)))
                .line(own(ID, "symbiosis"), bonus(Fmt.pct(ApiaCoreColony.SYMBIOSIS)),
                        bonus(Fmt.pct(1 - ApiaCoreColony.SYMBIOSIS_NUTRIENT)))
                .line(own(ID, "stick"));
        return finish(b, ID);
    }
}
