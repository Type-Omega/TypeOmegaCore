package com.typeomega.core.mega.system;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.system.StarPhysics.Kind;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Star systems as dimensions (D-316): the Nexus System and {@link #SLOTS} systems the Interstellar System Creator
 * can make, each with its own star. Megastructures that lift, burn, suppress or take apart a star change the star of
 * the system they stand in; this keeps those stars with the world.
 */
public final class StarSystems extends SavedData {

    /** Systems the Interstellar System Creator can fill. */
    public static final int SLOTS = 6;
    public static final ResourceKey<Level> NEXUS = key("nexus_system");

    private static final String NAME = "typeomega_star_systems";
    /** The server this store was read for (not saved): a new star cancels a pending wipe of its slot. */
    @Nullable
    private transient MinecraftServer server;

    /** The star of one system. */
    public static final class Star {

        public Kind kind;
        /** Mass, M☉ (for a black hole, its mass). */
        public double mass;
        /** Core hydrogen left, 0..1 (main sequence only). */
        public double fuel;
        @Nullable
        public UUID owner;
        /** Picks the system's ore mix and the look of its star. */
        public long seed;
        /** Times the system was made (a disintegrated slot can be made again). */
        public int generation;
        /** Metal content, × the Sun's: richer systems give more when mined or taken apart. */
        public double metallicity = 1;
        /** Spin of a black hole, a = Jc / GM² (0 to 0.998). */
        public double spin = 0.6;
        /** Live suppression fraction (0..1) from an active Fusion Suppressor, not saved. */
        public transient float suppression;
        /** Server tick when {@link #suppression} was last updated, not saved. */
        public transient long suppressionTick;
        /** Server tick when a Star Lifter last lifted mass from this star, not saved. */
        public transient long liftedTick;

        /** A star that belongs to no system (Creative Environment Hatch). */
        public static Star simulated(Kind kind, double mass) {
            return new Star(kind, mass, 1.0, null, 0);
        }

        Star(Kind kind, double mass, double fuel, @Nullable UUID owner, long seed) {
            this.kind = kind;
            this.mass = mass;
            this.fuel = fuel;
            this.owner = owner;
            this.seed = seed;
        }

        public double luminosity() {
            return StarPhysics.luminosity(kind, mass);
        }

        public double temperature() {
            return StarPhysics.temperature(kind, mass);
        }

        public float drawnScale() {
            return StarPhysics.drawnScale(kind, mass);
        }

        CompoundTag save() {
            var t = new CompoundTag();
            t.putString("kind", kind.name());
            t.putDouble("mass", mass);
            t.putDouble("fuel", fuel);
            if (owner != null) t.putUUID("owner", owner);
            t.putLong("seed", seed);
            t.putInt("generation", generation);
            t.putDouble("z", metallicity);
            t.putDouble("spin", spin);
            return t;
        }

        static Star load(CompoundTag t) {
            var s = new Star(Kind.valueOf(t.getString("kind")), t.getDouble("mass"), t.getDouble("fuel"),
                    t.hasUUID("owner") ? t.getUUID("owner") : null, t.getLong("seed"));
            s.generation = t.getInt("generation");
            s.metallicity = t.contains("z") ? t.getDouble("z") : 1;
            s.spin = t.contains("spin") ? t.getDouble("spin") : 0.6;
            return s;
        }
    }

    private final Map<ResourceLocation, Star> stars = new LinkedHashMap<>();

    public static ResourceKey<Level> key(String path) {
        return ResourceKey.create(Registries.DIMENSION, TypeOmegaMod.id(path));
    }

    public static ResourceKey<Level> slot(int index) {
        return key("stellar_system_" + (index + 1));
    }

    /** Index of a created-system dimension, or -1. */
    public static int slotOf(ResourceKey<Level> dimension) {
        for (int i = 0; i < SLOTS; i++) if (slot(i) == dimension) return i;
        return -1;
    }

    public static StarSystems get(MinecraftServer server) {
        var out = server.overworld().getDataStorage().computeIfAbsent(StarSystems::load, StarSystems::new, NAME);
        out.server = server;
        out.ensureNexus();
        return out;
    }

    /**
     * EN: Ensures the Nexus System starts with a G-type yellow dwarf (1 M☉) on first load without overwriting
     * existing worlds (even if the Nexus star was later altered or disintegrated).
     * PT: Garante que o Sistema Nexus comece com uma anã amarela tipo G (1 M☉) no primeiro carregamento sem
     * sobrescrever mundos existentes (mesmo que a estrela do Nexus tenha sido alterada ou desintegrada depois).
     * ZH: 确保连结星系在首次加载时即拥有一颗 G 型黄矮星（1 M☉），且不覆盖已有存档（即使之后被改造或解体）。
     */
    private void ensureNexus() {
        if (!stars.containsKey(NEXUS.location())) {
            stars.put(NEXUS.location(), new Star(Kind.YELLOW_DWARF, 1.0, 0.5, null, 0));
            setDirty();
        }
    }

    private static StarSystems load(CompoundTag tag) {
        var out = new StarSystems();
        for (String k : tag.getAllKeys()) out.stars.put(new ResourceLocation(k), Star.load(tag.getCompound(k)));
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        stars.forEach((k, s) -> tag.put(k.toString(), s.save()));
        return tag;
    }

    /**
     * The star of a system: the Nexus System starts with a Sun-like star halfway through its life; an empty slot has
     * none until the Interstellar System Creator makes one.
     */
    @Nullable
    public Star star(ResourceKey<Level> dimension) {
        var s = stars.get(dimension.location());
        if (s == null && dimension == NEXUS) {
            s = new Star(Kind.YELLOW_DWARF, 1.0, 0.5, null, 0);
            stars.put(dimension.location(), s);
            setDirty();
        }
        return s;
    }

    // ------------------------------------------------------------------ team stars (D-471)

    // EN: Stars belong to the team (D-471): a home star created on first use and up to SLOTS lit by the Interstellar
    // System Creator. A null team (GameTests, machines without an owner) keeps the old shared keys.
    // PT: As estrelas são do time (D-471): uma estrela de casa criada no primeiro uso e até SLOTS acesas pelo
    // Interstellar System Creator. Time nulo (GameTests, máquinas sem dono) mantém as chaves compartilhadas antigas.
    // ZH: 恒星归团队所有（D-471）：首次使用时创建母星，另可由星际系统创造器点亮至多 SLOTS 颗。团队为空时（GameTest、
    // 无主机器）沿用旧的共享键。
    public static ResourceLocation homeKey(@Nullable UUID team) {
        return team == null ? NEXUS.location() : TypeOmegaMod.id("team/" + team + "/home");
    }

    public static ResourceLocation slotKey(@Nullable UUID team, int index) {
        return team == null ? slot(index).location() : TypeOmegaMod.id("team/" + team + "/slot_" + (index + 1));
    }

    /** The star under {@code key}; a home key gets its yellow dwarf the first time it is asked for. */
    @Nullable
    public Star star(ResourceLocation key) {
        var s = stars.get(key);
        if (s == null && (key.equals(NEXUS.location()) || key.getPath().endsWith("/home"))) {
            s = new Star(Kind.YELLOW_DWARF, 1.0, 0.5, null, 0);
            stars.put(key, s);
            setDirty();
        }
        return s;
    }

    public boolean create(@Nullable UUID team, int slot, Kind kind, UUID owner, long seed, double z) {
        var key = slotKey(team, slot);
        var old = stars.get(key);
        if (old != null && old.kind != Kind.NONE) return false;
        var s = new Star(kind, kind.mass, kind.mainSequence() ? 1.0 : 0, owner, seed);
        s.generation = old == null ? 1 : old.generation + 1;
        s.metallicity = z;
        stars.put(key, s);
        setDirty();
        return true;
    }

    public int freeSlot(@Nullable UUID team) {
        for (int i = 0; i < SLOTS; i++) {
            var s = stars.get(slotKey(team, i));
            if (s == null || s.kind == Kind.NONE) return i;
        }
        return -1;
    }

    public void clear(@Nullable UUID team, int slot) {
        var s = stars.get(slotKey(team, slot));
        if (s != null) {
            s.kind = Kind.NONE;
            s.owner = null;
            setDirty();
        }
    }

    /** Puts a new star in an empty (or emptied) slot. */
    public boolean create(int slot, Kind kind, UUID owner, long seed) {
        return create(slot, kind, owner, seed, 1);
    }

    /** Puts a new star of metallicity {@code z} in an empty (or emptied) slot. */
    public boolean create(int slot, Kind kind, UUID owner, long seed, double z) {
        return create(null, slot, kind, owner, seed, z);
    }

    /** First slot without a star, or -1. */
    public int freeSlot() {
        return freeSlot(null);
    }

    /** Systems an owner has made: the level of the Dimensional era (D-312). */
    public int madeBy(UUID owner) {
        return madeBy(owner, null);
    }

    /** Stars an owner has lit in {@code team}'s slots (a null team: the shared ones). */
    public int madeBy(UUID owner, @Nullable UUID team) {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) {
            var s = stars.get(slotKey(team, i));
            if (s != null && owner.equals(s.owner) && s.kind != Kind.NONE) n++;
        }
        return n;
    }

    /** Empties a slot (the Disintegrator; GameTests clean up with it). */
    public void clear(int slot) {
        clear(null, slot);
    }

    public void changed() {
        setDirty();
    }

    /** The home star (D-471: stars no longer live in dimensions), or null without a server. */
    @Nullable
    public static Star of(Level level) {
        return level.getServer() == null ? null : get(level.getServer()).star(NEXUS);
    }
}
