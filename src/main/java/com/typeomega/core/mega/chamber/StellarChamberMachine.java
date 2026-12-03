package com.typeomega.core.mega.chamber;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import com.typeomega.core.barrow.BarrowLedger;
import com.typeomega.core.barrow.BarrowScale;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import com.typeomega.core.mega.system.StarSystems;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Controller of the Stellar Chamber (D-472, D-473): holds one star of its team in containment and gives it a
 * manipulation budget ({@link StarBudget}). The megastructures on that star share the budget; above it they slow down
 * proportionally. Needs Barrow BV- (nuclei); BVI- (particles) doubles the budget.
 */
public class StellarChamberMachine extends MegaMachine {

    public static final String SHAPE = "stellar_chamber";
    /** Barrow levels: containment (BV-) and the doubled budget (BVI-). */
    public static final int BARROW_CONTAIN = 4, BARROW_MORE = 5;
    /** Conduits in phase 2, one per linked megastructure. */
    public static final int CONDUITS = 6;

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            StellarChamberMachine.class, MegaMachine.MANAGED_FIELD_HOLDER);

    /** 0 the home star, 1..SLOTS the stars lit by the System Creator. */
    @Persisted
    @DescSynced
    private int selected;
    @DescSynced
    private String blocked = "";
    /**
     * What the screen shows: [0] budget, [1] demand, [2] share, [3] linked megastructures, [4] kind ordinal,
     * [5] mass, [6] holding (1/0), [7] temperature.
     */
    @DescSynced
    private double[] view = new double[8];
    @Nullable
    private transient ResourceLocation held;

    public StellarChamberMachine(IMachineBlockEntity holder, Object... args) {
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

    /** The chamber holds the budget; it does not draw from it. */
    @Override
    protected double starYield(ServerLevel level) {
        return 1;
    }

    public int selected() {
        return selected;
    }

    @Override
    public String blocked() {
        return blocked;
    }

    public double[] view() {
        return view;
    }

    public ResourceLocation starKey() {
        UUID team = starTeam();
        return selected == 0 ? StarSystems.homeKey(team) : StarSystems.slotKey(team, selected - 1);
    }

    private GlobalPos here() {
        return GlobalPos.of(getLevel().dimension(), getPos());
    }

    @Override
    protected boolean megaSecond(ServerLevel level) {
        var key = starKey();
        if (held != null && !held.equals(key)) StarBudget.release(held, here());
        held = null;
        var star = StarSystems.get(level.getServer()).star(key);
        if (star == null || star.kind == Kind.NONE) return idle("no_star");
        UUID team = starTeam();
        int barrow = team == null ? BarrowScale.LEVELS.length - 1 : BarrowLedger.get(level.getServer()).level(team);
        if (barrow < BARROW_CONTAIN) return idle("barrow");
        if (!isWorkingEnabled()) return idle("disabled");
        double budget = StarBudget.budget(star.kind, star.mass, barrow >= BARROW_MORE);
        long now = level.getGameTime();
        if (!StarBudget.hold(key, here(), budget, now)) return idle("taken");
        held = key;
        double demand = StarBudget.demand(key, now);
        blocked = "";
        view = new double[] { budget, demand, StarBudget.share(budget, demand), StarBudget.linked(key, now),
                star.kind.ordinal(), star.mass, 1, star.temperature() };
        return true;
    }

    private boolean idle(String why) {
        blocked = why;
        view = new double[8];
        return false;
    }

    @Override
    protected void stopped() {
        if (held != null && getLevel() != null) StarBudget.release(held, here());
        held = null;
        view = new double[8];
    }

    @Override
    public void onMachineRemoved() {
        stopped();
        super.onMachineRemoved();
    }

    /** Next star of the team: home, then each lit slot. */
    public void nextStar() {
        if (!(getLevel() instanceof ServerLevel level)) return;
        var systems = StarSystems.get(level.getServer());
        UUID team = starTeam();
        for (int step = 1; step <= StarSystems.SLOTS + 1; step++) {
            int next = (selected + step) % (StarSystems.SLOTS + 1);
            if (next == 0) {
                selected = 0;
                return;
            }
            var s = systems.star(StarSystems.slotKey(team, next - 1));
            if (s != null && s.kind != Kind.NONE) {
                selected = next;
                return;
            }
        }
    }

    @Override
    public float fxLevel(String effect) {
        boolean on = view[6] > 0;
        if (effect.startsWith("budget_")) {
            int i = effect.charAt(effect.length() - 1) - '0';
            return on && phases >= 2 && i < view[3] ? (float) Math.max(0.2, view[2]) : 0;
        }
        return on ? 1 : 0.3f;
    }

    @Override
    public float fxTemperature(String effect) {
        return "star".equals(effect) && view[7] > 0 ? (float) view[7] : 0;
    }

    @Override
    public com.lowdragmc.lowdraglib.gui.modular.ModularUI createUI(net.minecraft.world.entity.player.Player player) {
        return StellarChamberScreen.create(this, player);
    }

    @Override
    public void handleDisplayClick(String data, ClickData click) {
        if (click.isRemote) return;
        if ("next_star".equals(data)) nextStar();
        else super.handleDisplayClick(data, click);
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        String p = "typeomega.stellar_chamber.";
        text.add(ComponentPanelWidget.withButton(Component.translatable(p + "next_star"), "next_star"));
        text.add(Component.translatable(p + "star", selected == 0 ? Component.translatable(p + "home") :
                Component.translatable(p + "slot", selected)).withStyle(ChatFormatting.GOLD));
        if (!blocked.isEmpty()) {
            text.add(Component.translatable(p + "idle." + blocked).withStyle(ChatFormatting.RED));
            return;
        }
        text.add(Component.translatable(p + "budget", fmt(view[0]), fmt(view[1]), (int) view[3])
                .withStyle(ChatFormatting.AQUA));
        text.add(Component.translatable(p + "share", fmt(view[2] * 100))
                .withStyle(view[2] < 1 ? ChatFormatting.YELLOW : ChatFormatting.GREEN));
    }

    private static String fmt(double v) {
        return String.format(java.util.Locale.ROOT, "%.2f", v);
    }
}
