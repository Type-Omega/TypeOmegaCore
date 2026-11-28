package com.typeomega.core.mega.common;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import com.typeomega.core.TypeOmegaMod;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sound event registry for megastructure lifecycle cues and per-megastructure working loops.
 */
public final class TypeOmegaMegaSounds {

    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS,
            TypeOmegaMod.MOD_ID);

    public static final RegistryObject<SoundEvent> FORM = sound("mega.form");
    public static final RegistryObject<SoundEvent> START = sound("mega.start");
    public static final RegistryObject<SoundEvent> STOP = sound("mega.stop");
    public static final RegistryObject<SoundEvent> ALERT = sound("mega.alert");

    private static final List<String> MEGA_IDS = List.of(
            "assembly_yard", "basement_gateway", "birch_world", "cosmodrome", "disintegrator",
            "equatorial_shipyard", "fusion_suppressor", "hraemc", "kugelblitz", "matrioshka_brain",
            "neutronium_gigaforge", "nidavellir", "penrose_sphere", "planetary_seeder_nexus", "qso",
            "star_lifter", "stellar_engine", "stellar_harvester", "stellar_hoop", "suprashell",
            "system_creator", "tokamak", "yggdrasil");

    private static final Map<String, RegistryObject<SoundEvent>> LOOPS = new LinkedHashMap<>();

    static {
        for (String id : MEGA_IDS) LOOPS.put(id, sound("mega.loop." + id));
    }

    private TypeOmegaMegaSounds() {}

    public static void register(IEventBus modBus) {
        SOUNDS.register(modBus);
    }

    private static RegistryObject<SoundEvent> sound(String path) {
        ResourceLocation id = TypeOmegaMod.id(path);
        return SOUNDS.register(path, () -> SoundEvent.createVariableRangeEvent(id));
    }

    /** Returns the exclusive loop SoundEvent for a megastructure id, or {@code null} if unknown. */
    public static SoundEvent loopFor(String id) {
        var ro = LOOPS.get(id);
        return ro != null ? ro.get() : null;
    }

    /** Family pitch multiplier for shared lifecycle cues (form/start/stop/alert). */
    public static float pitchFor(String id) {
        return switch (id) {
            case "hraemc", "penrose_sphere", "kugelblitz", "qso", "basement_gateway", "suprashell" -> 0.82f;
            case "yggdrasil", "planetary_seeder_nexus", "birch_world", "matrioshka_brain", "fusion_suppressor" -> 1.08f;
            default -> 0.96f;
        };
    }
}
