package com.typeomega.core.mega.qso;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.util.ClickData;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

import com.typeomega.core.mega.EraStore;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.system.StarPhysics.Kind;

import java.util.UUID;
import java.util.List;

/**
 * Controller of the Quasi-Stellar Obliterator (D-332, D-536): charges a capacitor from its system's quasar and the
 * Nexus network, fires it, and harvests negentropy from the world's finite stock. Once the stock is spent, the
 * player may arm the celebratory final shot; the world and machine remain playable afterwards.
 */
public class QsoMachine extends MegaMachine {

    public static final String SHAPE = "qso";

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(QsoMachine.class,
            MegaMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    @DescSynced
    private double charge;
    @Persisted
    @DescSynced
    private int draw = 4;
    @Persisted
    @DescSynced
    private int size;
    @Persisted
    @DescSynced
    private long shots;
    @Persisted
    @DescSynced
    private boolean finalArmed;
    @Persisted
    @DescSynced
    private boolean ended;
    /** Seconds since the last shot, for the beam effect. */
    @DescSynced
    private int sinceShot = 99;
    /**
     * What the screen shows: [0] charge, [1] shot energy, [2] ceiling, [3] input a second, [4] negentropy of the owner,
     * [5] world stock left, [6] world stock, [7] hole mass, [8] working (1/0), [9] max size.
     */
    @DescSynced
    private double[] view = new double[10];

    public QsoMachine(IMachineBlockEntity holder, Object... args) {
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

    /** Only round a black hole: the quasar is its accretion. */
    @Override
    public boolean inPlace() {
        if (getLevel() != null && getLevel().isClientSide) return view[7] > 0;
        var star = star();
        return star != null && star.kind == Kind.BLACK_HOLE && (anyDimension() ||
                (getLevel() != null));
    }

    public double charge() {
        return charge;
    }

    public int draw() {
        return draw;
    }

    public int size() {
        return size;
    }

    public long shots() {
        return shots;
    }

    public boolean finalArmed() {
        return finalArmed;
    }

    public boolean ended() {
        return ended;
    }

    public double[] view() {
        return view;
    }

    @Override
    public float fxLevel(String effect) {
        if (effect.equals("shot")) return sinceShot < 3 ? 1.6f : 0;
        if (effect.equals("charge")) return view[8] > 0 ? (float) (0.3 + Math.min(1.2, view[0] / Math.max(1,
                view[1]))) : 0;
        return 1;
    }

    @Override
    protected boolean megaSecond(ServerLevel level) {
        var star = star();
        double mass = star == null ? 0 : star.mass;
        var era = EraStore.get(level.getServer());
        // EN: Per-team stock (D-539): one team spending it cannot take the ending from the others.
        // PT: Estoque por time (D-539): um time que o gaste não tira o final dos outros.
        // ZH: 按团队计算储量（D-539）：一个团队耗尽储量不会夺走其他团队的结局。
        UUID team = networkOwner == null ? EraStore.WORLD : networkOwner;
        double stock = QsoPhysics.TEAM_STOCK;
        double left = Math.max(0, stock - era.get(EraStore.NEGENTROPY_TAKEN, team));
        int k = Math.min(size, QsoPhysics.maxSize(phases));
        double shot = QsoPhysics.shot(k);
        double input = 0;
        boolean working = false;
        if (sinceShot < 99) sinceShot++;
        if (isWorkingEnabled()) {
            double fromNet = QsoPhysics.DRAW_STEP * draw;
            boolean drew = fromNet <= 0 || pay(level, fromNet);
            input = QsoPhysics.input(mass, drew ? draw : 0);
            charge = QsoPhysics.charge(charge, input);
            working = true;
            if (charge >= shot) {
                charge -= shot;
                shots++;
                sinceShot = 0;
                if (left > 0) {
                    double got = Math.min(left, QsoPhysics.yield(k));
                    if (networkOwner != null) era.add(EraStore.NEGENTROPY, networkOwner, got);
                    era.add(EraStore.NEGENTROPY_TAKEN, team, got);
                    left -= got;
                } else if (!ended && finalArmed) {
                    end(level, era);
                }
            }
        }
        view = new double[] { charge, shot, QsoPhysics.ceiling(QsoPhysics.input(mass, draw)), input,
                networkOwner == null ? 0 : era.get(EraStore.NEGENTROPY, networkOwner), left, stock, mass,
                working ? 1 : 0, QsoPhysics.maxSize(phases) };
        return working || isWorkingEnabled();
    }

    /**
     * // EN: Celebratory campaign completion (D-536): marks FINAL_DONE and broadcasts, keeping the world playable.
     * // PT: Fechamento celebratório da campanha (D-536): marca FINAL_DONE e anuncia, mantendo o mundo jogável.
     * // ZH: 庆典式通关结算（D-536）：记录 FINAL_DONE 并全服公告，世界与设备仍可继续游玩。
     */
    private void end(ServerLevel level, EraStore era) {
        ended = true;
        era.set(EraStore.FINAL_DONE, EraStore.WORLD, 1);
        if (networkOwner != null) era.set(EraStore.FINAL_DONE, networkOwner, 1);
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.translatable("typeomega.qso.final_broadcast").withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }

    public void setFinalArmed(boolean armed) {
        finalArmed = armed;
    }

    public void setDraw(int level) {
        draw = Math.max(0, Math.min(QsoPhysics.DRAW_MAX, level));
    }

    public void setSize(int k) {
        size = Math.max(0, Math.min(QsoPhysics.SIZE_MAX, k));
    }

    @Override
    public ModularUI createUI(Player player) {
        return QsoScreen.create(this, player);
    }

    @Override
    public void handleDisplayClick(String data, ClickData click) {
        if (click.isRemote) return;
        switch (data) {
            case "draw_up" -> setDraw(draw + 1);
            case "draw_down" -> setDraw(draw - 1);
            case "size_up" -> setSize(size + 1);
            case "size_down" -> setSize(size - 1);
            case "arm_final" -> setFinalArmed(!finalArmed);
            default -> {
                if (data.equals("dev_show") && !net.minecraftforge.fml.loading.FMLEnvironment.production) {
                    sinceShot = 0;
                    charge = Math.max(charge, QsoPhysics.shot(size) * 0.7);
                } else super.handleDisplayClick(data, click);
            }
        }
    }

    @Override
    public void addDisplayText(List<Component> text) {
        super.addDisplayText(text);
        if (!isFormed()) return;
        text.add(Component.translatable("typeomega.qso.state", String.format("%.0f%%", 100 * view[0] / Math.max(1,
                view[1])), String.format("%.0f", view[5])).withStyle(ChatFormatting.AQUA));
    }
}
