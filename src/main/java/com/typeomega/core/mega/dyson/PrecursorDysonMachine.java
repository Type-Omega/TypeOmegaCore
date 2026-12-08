package com.typeomega.core.mega.dyson;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.recipe.IO;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.data.recipe.builder.GTRecipeBuilder;

import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

import com.raishxn.gtna.common.data.GTNAItems;
import com.typeomega.core.mega.common.MegaMachine;

import java.util.HashMap;
import java.util.List;

/**
 * Precursor Dyson Sphere (D-528, from ACOT): a restored Precursor Dyson shell that launches Dyson Swarm Modules, as
 * GTNA's Dyson launch recipe does (64 modules a launch), into a swarm of its own, which feeds the owner's Nexus network
 * as GTNA's Dyson Sphere Receiving Station does.
 */
public class PrecursorDysonMachine extends MegaMachine {

    public static final String SHAPE = "precursor_dyson_sphere";
    /** Launches a second per built phase. */
    public static final int LAUNCHES_PER_PHASE = 4;
    /** Modules a launch takes and adds, as GTNA's {@code dyson_sphere/launch}. */
    public static final int MODULES_PER_LAUNCH = 64;
    // EN: A launch costs what GTNA's launch recipe costs in EU (VA[UIV] for 200 ticks); its 512 CWU/t is left out,
    // EN: because the megastructure runs recipes without computation hatches. The shell is the computer.
    // PT: Um lançamento custa o EU da receita de lançamento do GTNA (VA[UIV] por 200 ticks); os 512 CWU/t ficam de
    // PT: fora, porque a megaestrutura roda receitas sem hatch de computação. A casca é o computador.
    // ZH: 一次发射消耗与 GTNA 发射配方相同的 EU（VA[UIV]，200 tick）；其 512 CWU/t 被省略，
    // ZH: 因为巨构运行配方时没有算力仓。外壳本身就是计算机。
    public static final double EU_PER_LAUNCH = (double) GTValues.VA[GTValues.UIV] * 200;
    // EN: Up to 2 000 modules per built phase (10 000 with five), a tenth of GTNA's planetary swarm cap (100 000):
    // EN: one shell round one star, not a whole system.
    // PT: Até 2 000 módulos por fase construída (10 000 com as cinco), um décimo do teto do enxame planetário do GTNA
    // PT: (100 000): uma casca em volta de uma estrela, não um sistema inteiro.
    // ZH: 每个已建阶段最多 2000 个模块（五个阶段为 10000），为 GTNA 行星蜂群上限（100000）的十分之一：
    // ZH: 只是一颗恒星外的一层壳，而非整个星系。
    public static final int MODULES_PER_PHASE = 2_000;
    /** EU per tick each module gives, as GTNA's receiving station: V[MAX]. */
    public static final long EUT_PER_MODULE = GTValues.V[GTValues.MAX];

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            PrecursorDysonMachine.class, MegaMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    @DescSynced
    private int modules;
    @DescSynced
    private String blocked = "";

    public PrecursorDysonMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public String shapeName() {
        return SHAPE;
    }

    public int modules() {
        return modules;
    }

    public String blocked() {
        return blocked;
    }

    @Override
    public com.lowdragmc.lowdraglib.gui.modular.ModularUI createUI(net.minecraft.world.entity.player.Player player) {
        var spec = com.typeomega.core.mega.common.ui.MegaWorkScreen.spec(SHAPE);
        var theme = spec.era().theme();
        java.util.List<com.typeomega.core.mega.common.ui.MegaWorkScreen.Kpi> kpis = java.util.List.of(
                new com.typeomega.core.mega.common.ui.MegaWorkScreen.Kpi("phases",
                        () -> phases() + " / " + com.typeomega.core.mega.common.MegaShape.PHASES, theme::accent),
                new com.typeomega.core.mega.common.ui.MegaWorkScreen.Kpi("modules",
                        () -> modules() + " / " + capacity(), theme::accentBright),
                new com.typeomega.core.mega.common.ui.MegaWorkScreen.Kpi("output",
                        () -> com.gregtechceu.gtceu.utils.FormattingUtil
                                .formatNumbers((double) modules() * EUT_PER_MODULE) + " EU/t",
                        () -> 0xFF9BE8FF));
        return com.typeomega.core.mega.common.ui.MegaWorkScreen.create(this, player, spec,
                () -> isFormed() && modules() > 0,
                () -> com.typeomega.core.mega.common.ui.MegaWorkScreen.ticker(this, modules() > 0 && isWorkingEnabled(),
                        blocked),
                kpis);
    }

    public int capacity() {
        return MODULES_PER_PHASE * Math.max(1, phases);
    }

    private static GTRecipe launch() {
        return GTRecipeBuilder.ofRaw().duration(1)
                .inputItems(GTNAItems.DYSON_SWARM_MODULE.asStack(MODULES_PER_LAUNCH)).buildRawRecipe();
    }

    @Override
    protected boolean megaSecond(ServerLevel level) {
        if (!isWorkingEnabled()) return false;
        blocked = "";
        var launch = launch();
        int launches = LAUNCHES_PER_PHASE * Math.max(1, phases);
        for (int i = 0; i < launches && modules + MODULES_PER_LAUNCH <= capacity(); i++) {
            if (!RecipeHelper.matchContents(this, launch).isSuccess()) break;
            if (!pay(level, EU_PER_LAUNCH)) {
                blocked = "power";
                break;
            }
            RecipeHelper.handleRecipeIO(this, launch, IO.IN, new HashMap<>());
            modules += MODULES_PER_LAUNCH;
        }
        if (modules > 0) payOut(level, (double) EUT_PER_MODULE * modules * 20);
        return modules > 0;
    }

    /** Adds modules directly (GameTests and dev aids). */
    public void addModules(int count) {
        modules = Math.min(capacity(), modules + Math.max(0, count));
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.translatable("typeomega.precursor_dyson_sphere.swarm", modules, capacity())
                .withStyle(ChatFormatting.GOLD));
        if (!blocked.isEmpty())
            text.add(Component.translatable("typeomega.batch_mega.blocked." + blocked).withStyle(ChatFormatting.RED));
    }
}
