package com.typeomega.core.mega.common;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IUIMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;

import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.system.StarPhysics.Kind;

/**
 * Creative Environment Hatch (a test tool, always registered so the author can test in the pack): put in any hatch slot
 * of a megastructure, it lets the structure form
 * and run outside the star systems around a simulated star of the chosen kind and mass, with free power.
 */
public class CreativeEnvironmentHatch extends MultiblockPartMachine implements MegaEnvironment, IUIMachine {

    public static final String ID = "creative_environment_hatch";
    public static MachineDefinition DEFINITION;

    protected static final ManagedFieldHolder MANAGED_FIELD_HOLDER = new ManagedFieldHolder(
            CreativeEnvironmentHatch.class, MultiblockPartMachine.MANAGED_FIELD_HOLDER);

    private static final Kind[] KINDS = { Kind.YELLOW_DWARF, Kind.RED_DWARF, Kind.WHITE_STAR, Kind.BLUE_GIANT,
            Kind.WHITE_DWARF, Kind.NEUTRON_STAR, Kind.BLACK_HOLE };

    @Persisted
    @DescSynced
    private int kindIndex;
    @Persisted
    @DescSynced
    private double mass = Kind.YELLOW_DWARF.mass;
    @Persisted
    @DescSynced
    private int channel;

    public CreativeEnvironmentHatch(IMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return MANAGED_FIELD_HOLDER;
    }

    @Override
    public Kind starKind() {
        return KINDS[Math.floorMod(kindIndex, KINDS.length)];
    }

    @Override
    public double starMass() {
        return mass;
    }

    @Override
    public int channel() {
        return channel;
    }

    /** Dev and GameTests: sets the simulated star and channel. */
    public void set(Kind kind, double mass, int channel) {
        for (int i = 0; i < KINDS.length; i++) if (KINDS[i] == kind) kindIndex = i;
        this.mass = mass;
        this.channel = channel;
    }

    @Override
    public ModularUI createUI(Player player) {
        var ui = new ModularUI(176, 114, this, player).background(GuiTextures.BACKGROUND);
        ui.widget(new LabelWidget(8, 6, Component.translatable("block.typeomega." + ID).getString()));
        ui.widget(new LabelWidget(8, 24, () -> Component.translatable("typeomega.environment.star",
                Component.translatable("typeomega.environment.kind." + starKind().name().toLowerCase())).getString()));
        ui.widget(button(124, 20, "▶", () -> {
            kindIndex = Math.floorMod(kindIndex + 1, KINDS.length);
            mass = starKind().mass;
        }));
        ui.widget(new LabelWidget(8, 46, () -> Component.translatable("typeomega.environment.mass",
                String.format("%.1f", mass)).getString()));
        ui.widget(button(124, 42, "-", () -> mass = Math.max(0.1, Math.round(mass * 5) / 10.0)));
        ui.widget(button(148, 42, "+", () -> mass = Math.min(1e6, Math.round(mass * 20) / 10.0)));
        ui.widget(new LabelWidget(8, 68, () -> Component.translatable("typeomega.environment.channel", channel)
                .getString()));
        ui.widget(button(124, 64, "-", () -> channel = Math.max(0, channel - 1)));
        ui.widget(button(148, 64, "+", () -> channel = Math.min(99, channel + 1)));
        ui.widget(new LabelWidget(8, 80, Component.translatable("typeomega.environment.channel_hint").getString()));
        ui.widget(new LabelWidget(8, 96, Component.translatable("typeomega.environment.power").getString()));
        return ui;
    }

    private static ButtonWidget button(int x, int y, String text, Runnable action) {
        return new ButtonWidget(x, y, 20, 16,
                new com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup(GuiTextures.BUTTON, new TextTexture(text)),
                cd -> {
                    if (!cd.isRemote) action.run();
                });
    }

    // EN: Registered only outside production, like the /typeomega_dev_* commands: players never get it.
    // PT: Registrado só fora de produção, como os comandos /typeomega_dev_*: o jogador nunca o recebe.
    // ZH: 仅在非生产环境注册（与 /typeomega_dev_* 命令相同），玩家永远拿不到。
    public static void register() {
        DEFINITION = TypeOmegaMod.REGISTRATE
                .machine(ID, CreativeEnvironmentHatch::new)
                .langValue(MegaLang.english("block.typeomega." + ID))
                .tier(GTValues.MAX)
                .rotationState(RotationState.ALL)
                .abilities(ABILITY)
                .colorOverlayTieredHullModel(TypeOmegaMod.id("block/overlay/machine/me_requestable_input_bus"))
                .tooltips(Component.translatable("typeomega.environment.tooltip"))
                .register();
        com.typeomega.lib.tooltip.TooltipBorders.register(TypeOmegaMod.id(ID),
                com.typeomega.lib.tooltip.TooltipTheme.MEGA);
    }
}
