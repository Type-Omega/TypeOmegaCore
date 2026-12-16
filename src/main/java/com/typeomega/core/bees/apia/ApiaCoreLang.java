package com.typeomega.core.bees.apia;

import com.typeomega.core.TypeOmegaMod;

/** English text of the Apia-Core; pt_br and zh_cn live in the lang files. */
public final class ApiaCoreLang {

    private ApiaCoreLang() {}

    private static void add(String key, String value) {
        TypeOmegaMod.REGISTRATE.addRawLang(key, value);
    }

    public static void init() {
        String k = "typeomega.apia_core.";
        add(k + "colony", "Colony: %s / %s bees, %s species");
        add(k + "biodiversity", "Biodiversity bonus: +%s%%");
        add(k + "symbiosis", "Symbiosis: all 4 eco groups");
        add(k + "glass", "Dome glass: %s");
        add(k + "status.glass", "An Energy Hatch is above the dome glass (%s)");
        add(k + "status.empty", "No bees: put caged bees in an input bus");
        add(k + "status.nutrient", "Not enough nutrient for the colony");
        add(k + "status.energy", "Not enough energy for this cycle");
        add(k + "stick.saved", "Colony saved to the Data Stick");
        add(k + "stick.applied", "Preset applied: the dome now only takes in these bees");
        add(k + "stick.empty", "Right-click an Apia-Core to save its colony");
        add(k + "stick.colony", "%s bees, %s species");
        add(k + "stick.bonus", "Biodiversity bonus: +%s%%");
    }
}
