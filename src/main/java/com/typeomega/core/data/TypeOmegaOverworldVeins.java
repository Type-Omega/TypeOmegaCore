package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.data.worldgen.GTLayerPattern;
import com.gregtechceu.gtceu.api.data.worldgen.WorldGenLayers;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTOres;

import net.minecraft.tags.BiomeTags;
import net.minecraft.util.valueproviders.UniformInt;

import com.typeomega.core.TypeOmegaMod;

/**
 * Overworld copies of the two Nether veins that Type 0 needs while the Nether stays closed (D-453): quartzite and
 * certus for the LV sensor, emitter and AE2, and a rare zinc and antimony vein. The Nether originals stay as they
 * are for Type I.
 */
public final class TypeOmegaOverworldVeins {

    private TypeOmegaOverworldVeins() {}

    public static void register() {
        GTOres.create(TypeOmegaMod.id("certus_quartz_vein_ow"), vein -> vein
                .clusterSize(UniformInt.of(25, 29)).density(0.25f).weight(40)
                .layer(WorldGenLayers.STONE)
                .heightRangeUniform(10, 50)
                .biomes(BiomeTags.IS_OVERWORLD)
                .layeredVeinGenerator(generator -> generator
                        .withLayerPattern(() -> GTLayerPattern.builder(GTOres.OVERWORLD_RULES)
                                .layer(l -> l.weight(3).mat(GTMaterials.Quartzite).size(2, 4))
                                .layer(l -> l.weight(2).mat(GTMaterials.CertusQuartz).size(1, 1))
                                .layer(l -> l.weight(1).mat(GTMaterials.Barite).size(1, 1))
                                .build()))
                .surfaceIndicatorGenerator(indicator -> indicator.surfaceRock(GTMaterials.Quartzite)));
        // EN: Weight 15 against 40 for the common veins: zinc and antimony are a find, not a staple (D-453 M4).
        // PT: Peso 15 contra 40 dos veios comuns: zinco e antimônio são achado, não base (D-453 M4).
        // ZH: 权重 15，普通矿脉为 40：锌和锑是难得的发现，而不是常见资源（D-453 M4）。
        GTOres.create(TypeOmegaMod.id("sphalerite_stibnite_vein_ow"), vein -> vein
                .clusterSize(UniformInt.of(25, 29)).density(0.2f).weight(15)
                .layer(WorldGenLayers.STONE)
                .heightRangeUniform(-10, 40)
                .biomes(BiomeTags.IS_OVERWORLD)
                .layeredVeinGenerator(generator -> generator
                        .withLayerPattern(() -> GTLayerPattern.builder(GTOres.OVERWORLD_RULES)
                                .layer(l -> l.weight(3).mat(GTMaterials.Sphalerite).size(2, 4))
                                .layer(l -> l.weight(2).mat(GTMaterials.Tetrahedrite).size(1, 2))
                                .layer(l -> l.weight(1).mat(GTMaterials.Stibnite).size(1, 1))
                                .build()))
                .surfaceIndicatorGenerator(indicator -> indicator.surfaceRock(GTMaterials.Sphalerite)));
        GTOres.create(TypeOmegaMod.id("fluorite_vein_ow"), vein -> vein
                .clusterSize(UniformInt.of(26, 32)).density(0.3f).weight(25)
                .layer(WorldGenLayers.STONE)
                .heightRangeUniform(0, 50)
                .biomes(BiomeTags.IS_OVERWORLD)
                .layeredVeinGenerator(generator -> generator
                        .withLayerPattern(() -> GTLayerPattern.builder(GTOres.OVERWORLD_RULES)
                                .layer(l -> l.weight(3).mat(com.typeomega.core.chem.FluorineAndFuelMaterials.FLUORITE)
                                        .size(2, 4))
                                .layer(l -> l.weight(2).mat(GTMaterials.Calcite).size(1, 2))
                                .layer(l -> l.weight(1).mat(GTMaterials.Quartzite).size(1, 1))
                                .build()))
                .surfaceIndicatorGenerator(indicator -> indicator
                        .surfaceRock(com.typeomega.core.chem.FluorineAndFuelMaterials.FLUORITE)));
    }
}
