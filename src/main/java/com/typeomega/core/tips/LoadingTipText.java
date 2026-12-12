package com.typeomega.core.tips;

import com.typeomega.core.TypeOmegaMod;

/** D-540: the tips shown under the world loading screens; English here, pt_br and zh_cn in the lang files. */
public final class LoadingTipText {

    public static final String PREFIX = "typeomega.loading_tip.";
    public static final String[] ENGLISH = {
            "PlanOmega: press P to open the factory planner, or hover any recipe in EMI and press Alt+P to add it to your plan.",
            "FTB Ultimine: hold the Ultimine key while mining to break up to 64 connected blocks of a vein at once (costs hunger and durability per block).",
            "Personal Dimension: build large chemical lines and multiblocks in your team's clean flat dimension, away from terrain and world lag.",
            "Nexus Terminal: link your wireless hatches to the Team Network and watch power, Kardashev progress and megastructures from one terminal.",
            "Kardashev Meter: it reads your team's real energy use; each tier of the book moves the reading up.",
            "Stuck? Every quest of the book says what to make, in which machine, at which EU/t, and how to prove it.",
    };

    private LoadingTipText() {}

    public static void init() {
        for (int i = 0; i < ENGLISH.length; i++) TypeOmegaMod.REGISTRATE.addRawLang(PREFIX + i, ENGLISH[i]);
    }
}
