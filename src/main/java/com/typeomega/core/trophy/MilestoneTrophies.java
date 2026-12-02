package com.typeomega.core.trophy;

import static com.typeomega.core.TypeOmegaMod.REGISTRATE;

/**
 * Milestone trophies (D-470): Trofers trophies defined in {@code data/typeomega/trofers}, given as quest rewards at
 * the end of each Type 0 chapter. This class only holds their English names; pt_br and zh_cn are in the lang files.
 */
public final class MilestoneTrophies {

    /** Trophy ids, in chapter order. */
    public static final String[] IDS = { "first_fire", "steam_age", "electricity", "industrial_steel", "medium_voltage",
            "power_grid", "first_landing", "fusion" };

    private MilestoneTrophies() {}

    public static void init() {
        REGISTRATE.addRawLang("typeomega.trophy.first_fire", "First Fire");
        REGISTRATE.addRawLang("typeomega.trophy.steam_age", "The Steam Age");
        REGISTRATE.addRawLang("typeomega.trophy.electricity", "Electricity");
        REGISTRATE.addRawLang("typeomega.trophy.industrial_steel", "Industrial Steel");
        REGISTRATE.addRawLang("typeomega.trophy.medium_voltage", "Medium Voltage");
        REGISTRATE.addRawLang("typeomega.trophy.power_grid", "The Power Grid");
        REGISTRATE.addRawLang("typeomega.trophy.first_landing", "First Landing");
        REGISTRATE.addRawLang("typeomega.trophy.fusion", "Fusion");
    }
}
