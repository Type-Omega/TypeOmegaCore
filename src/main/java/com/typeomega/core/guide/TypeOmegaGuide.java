package com.typeomega.core.guide;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.lib.guide.GuideOmega;

import java.util.List;

/**
 * The Type Omega guide on GuideOmega (D-474): pages in {@code assets/typeomega/guides/typeomega/}, opened by holding
 * [G] over a machine that has a page.
 */
public final class TypeOmegaGuide {

    /** Machines with a page of the same name ({@code <id>.md}): every megastructure. */
    static final List<String> PAGES = List.of(com.typeomega.core.mega.TypeOmegaMegastructures.ALL);

    private TypeOmegaGuide() {}

    public static void init() {
        GuideOmega.register(TypeOmegaMod.MOD_ID);
        for (String id : PAGES) GuideOmega.link(TypeOmegaMod.id(id), TypeOmegaMod.id(id + ".md"));
    }
}
