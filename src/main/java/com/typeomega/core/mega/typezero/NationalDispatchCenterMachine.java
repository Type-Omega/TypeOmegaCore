package com.typeomega.core.mega.typezero;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;

/** R02 controller: preserve dispatch recipes and team progression; install/remove only the client scene. */
public class NationalDispatchCenterMachine extends TypeZeroMegaMachine {

    public NationalDispatchCenterMachine(IMachineBlockEntity holder) {
        super(holder, NationalDispatchCenter.ID);
    }

    /** Y bounds of actual solids (bottom -1) and conductor top clearance (+28). Max build height is exclusive. */
    public static boolean fitsBuildHeight(int controllerY, int minBuildHeight, int maxBuildHeight) {
        return controllerY > minBuildHeight && controllerY < maxBuildHeight - 28;
    }

    @Override
    public boolean checkPattern() {
        var level = getLevel();
        // GTCEu air accepts void air; never project a physically inaccessible conductor beyond the world.
        return level != null &&
                fitsBuildHeight(getPos().getY(), level.getMinBuildHeight(), level.getMaxBuildHeight()) &&
                super.checkPattern();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (isRemote() && isFormed()) NationalDispatchCenterRenderer.track(this);
    }

    @Override
    public void onUnload() {
        super.onUnload();
        if (isRemote()) NationalDispatchCenterRenderer.untrack(this);
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (isRemote()) NationalDispatchCenterRenderer.track(this);
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        if (isRemote()) NationalDispatchCenterRenderer.untrack(this);
    }
}
