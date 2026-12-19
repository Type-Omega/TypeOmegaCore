package com.typeomega.core.mega.nidavellir;

import com.typeomega.core.mega.common.MegaShape;

/** Runtime contract of the local Régia payload. The legacy shape has neither its fourth-phase cap nor its clock. */
public final class NidavellirRegia {

    public static final int LAST_PHASE = 4;
    public static final int PULSAR_NODE = 965;

    private NidavellirRegia() {}

    public static boolean present() {
        MegaShape shape = MegaShape.get(NidavellirMachine.SHAPE);
        return shape != null && shape.nx == 257 && shape.ny == 218 && shape.nz == 247 &&
                shape.ck == 104 && shape.cj == 2 && shape.ci == 218;
    }

    public static boolean streamVisible(String name, int frame) {
        if (name.startsWith("alimentacao")) return frame >= 27 && frame <= 62;
        if (name.startsWith("comprimir")) return frame >= 76 && frame <= 80;
        if (name.startsWith("saida") || name.startsWith("pressao")) return frame >= 76 && frame <= 111;
        return false;
    }
}
