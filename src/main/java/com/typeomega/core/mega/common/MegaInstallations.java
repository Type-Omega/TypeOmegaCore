package com.typeomega.core.mega.common;

import net.minecraft.core.BlockPos;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Megastructures loaded on this client (D-481): the renderer draws from here, not from the controller's block entity
 * render, so a megastructure keeps drawing when its controller is behind the camera or in a hidden chunk section.
 */
public final class MegaInstallations {

    private static final Map<BlockPos, MegaMachine> LOADED = new ConcurrentHashMap<>();

    private MegaInstallations() {}

    static void loaded(MegaMachine m) {
        if (m.getLevel() != null && m.getLevel().isClientSide) LOADED.put(m.getPos().immutable(), m);
    }

    static void unloaded(MegaMachine m) {
        if (m.getLevel() != null && m.getLevel().isClientSide) LOADED.remove(m.getPos(), m);
    }

    /** Every loaded megastructure; callers skip the invalid, unformed and other-level ones. */
    public static Collection<MegaMachine> all() {
        LOADED.values().removeIf(MegaMachine::isInValid);
        return LOADED.values();
    }

    public static void clear() {
        LOADED.clear();
    }
}
