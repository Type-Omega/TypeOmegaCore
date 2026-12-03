package com.typeomega.core.barrow;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import com.typeomega.core.TypeOmegaMod;

/**
 * Barrow scale (D-471): mastery of the small, beside Kardashev's mastery of energy. Each level has one milestone: the
 * first time a team member holds that item, the team reaches the level. Levels can be reached out of order (the pack
 * reaches molecules before genes); the meter shows the deepest scale mastered.
 * <p>
 * EN: The milestone items are the first piece of each line in the pack; changing one here changes the milestone.
 * PT: Os itens-marco são a primeira peça de cada linha do pack; trocar um aqui troca o marco.
 * ZH: 里程碑物品是整合包中每条产线的第一件产物；在此更换即可更换里程碑。
 */
public final class BarrowScale {

    /** Level, roman label, English name and milestone item; index 0 needs nothing. */
    public record Level(String label, String english, String milestone) {}

    public static final Level[] LEVELS = {
            new Level("BI-", "Objects", null),
            new Level("BII-", "Genes", "gtceu:stem_cells"),
            new Level("BIII-", "Molecules", "gtceu:lv_chemical_reactor"),
            new Level("BIV-", "Atoms", "gtna:carbon_nanites"),
            new Level("BV-", "Nuclei", "gtceu:luv_fusion_reactor"),
            new Level("BVI-", "Particles", "gtna:antimatter_collider_ring"),
            new Level("BΩ-", "Spacetime", "gtna:entangled_spacetime_bucket") };

    private BarrowScale() {}

    public static void init() {
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.barrow.hud", "Barrow: %s · %s");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.barrow.reached", "Barrow scale %s reached: mastery of %s");
        for (int i = 0; i < LEVELS.length; i++) {
            TypeOmegaMod.REGISTRATE.addRawLang("typeomega.barrow.level." + i, LEVELS[i].english());
        }
    }

    public static MutableComponent name(int level) {
        return Component.translatable("typeomega.barrow.level." + level);
    }

    /** Deepest level whose bit is set in {@code mask} (bit i = level i); 0 when none. */
    public static int level(int mask) {
        for (int i = LEVELS.length - 1; i > 0; i--) if ((mask & (1 << i)) != 0) return i;
        return 0;
    }
}
