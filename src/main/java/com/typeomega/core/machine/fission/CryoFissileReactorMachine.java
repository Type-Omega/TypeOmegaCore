package com.typeomega.core.machine.fission;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;

import com.lowdragmc.lowdraglib.syncdata.annotation.DescSynced;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.syncdata.field.ManagedFieldHolder;

import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * EN: Cryo-Fissile Reactor controller (EV-IV). Tracks core temperature and exposes a proportional Redstone signal
 * (0-15) for safe AE2/comparator automation.
 * PT: Controlador do Reator Criofíssil (EV-IV). Monitora a temperatura do núcleo e expõe sinal de Redstone
 * proporcional (0-15) para automação segura via AE2/comparador.
 * ZH: 低温裂变反应堆控制器（EV-IV）。追踪堆芯温度并输出比例红石信号（0-15），便于 AE2/比较器安全自动化。
 */
public class CryoFissileReactorMachine extends WorkableElectricMultiblockMachine {

    private static final ManagedFieldHolder FIELDS = new ManagedFieldHolder(CryoFissileReactorMachine.class,
            WorkableElectricMultiblockMachine.MANAGED_FIELD_HOLDER);

    @Persisted
    @DescSynced
    private int coreTemp = 300;

    public CryoFissileReactorMachine(IMachineBlockEntity holder, Object... args) {
        super(holder, args);
    }

    @Override
    public ManagedFieldHolder getFieldHolder() {
        return FIELDS;
    }

    public int getCoreTemp() {
        return coreTemp;
    }

    public int getRedstoneSignal() {
        return Math.min(15, Math.max(0, (int) Math.round(((coreTemp - 300.0) / 1700.0) * 15.0)));
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (isRemote()) CryoCherenkovRenderer.track(this);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (isRemote()) CryoCherenkovRenderer.untrack(this);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (isRemote() && isFormed()) CryoCherenkovRenderer.track(this);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (isRemote()) CryoCherenkovRenderer.untrack(this);
    }

    @Override
    public boolean onWorking() {
        if (coreTemp < 1200) {
            coreTemp = Math.min(1200, coreTemp + 2);
        }
        return super.onWorking();
    }

    @Override
    public void onWaiting() {
        super.onWaiting();
        if (coreTemp > 300) {
            coreTemp = Math.max(300, coreTemp - 1);
        }
    }

    @Override
    public void addDisplayText(List<Component> textList) {
        super.addDisplayText(textList);
        if (isFormed()) {
            textList.add(Component.translatable("typeomega.cryo_fissile.temp", coreTemp, getRedstoneSignal()));
        }
    }
}
