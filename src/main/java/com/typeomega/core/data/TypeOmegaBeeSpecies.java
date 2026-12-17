package com.typeomega.core.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

/**
 * Bee species from LV (D-554), modelled on GTNH's comb table but with fixed-recipe breeding (D-271/272). Each
 * species lists its parents, what crossing consumes, and its comb routes: centrifuge (chance), reactor (needs an
 * ore) and fluid extractor.
 */
public final class TypeOmegaBeeSpecies {

    /** Ecological group for Apia-Core Biodiversity & Symbiosis bonuses (Phase B contract). */
    public enum BeeEcoGroup {
        ORGANIC,
        METAL,
        MINERAL,
        FLUID_EXO
    }

    /** Deterministic ecological group of a species. */
    public static BeeEcoGroup ecoGroup(Species s) {
        if (s.extract() != null) return BeeEcoGroup.FLUID_EXO;
        return switch (s.id()) {
            case "clay", "sticky_resin", "royal", "coal", "sulfur", "bio_polymer" -> BeeEcoGroup.ORGANIC;
            case "stone", "redstone", "lapis", "diamond", "glowing", "fluix", "salty", "netherrack", "soul_sand", "ruby",
                    "sapphire", "emerald", "fluorite", "borax", "spodumene", "monazite_rare" -> BeeEcoGroup.MINERAL;
            default -> BeeEcoGroup.METAL;
        };
    }

    /** One centrifuge output: a material form or a plain stack, with a chance out of 10000. */
    public record Out(TagPrefix prefix, Material material, ItemStack stack, int chance) {}

    /**
     * {@code parents} empty: a root species, bred from a wild bee in the Chemical Reactor. {@code cross} is what the
     * recipe consumes: a Material (2 storage blocks) or an ItemStack. {@code ore} null: no reactor route.
     */
    public record Species(String id, int tier, String[] parents, Object cross, Material ore, List<Out> centrifuge,
                          FluidStack extract) {

        public boolean isRoot() {
            return parents.length == 0;
        }
    }

    private static final int LV = GTValues.LV, MV = GTValues.MV, HV = GTValues.HV, EV = GTValues.EV, IV = GTValues.IV;

    private TypeOmegaBeeSpecies() {}

    private static Out dust(Material m, int chance) {
        return new Out(TagPrefix.dust, m, null, chance);
    }

    private static Out of(TagPrefix prefix, Material m, int chance) {
        return new Out(prefix, m, null, chance);
    }

    private static Out of(ItemStack stack, int chance) {
        return new Out(null, null, stack, chance);
    }

    private static Species root(String id, ItemStack cross, Out... centrifuge) {
        return new Species(id, LV, new String[0], cross, null, List.of(centrifuge), null);
    }

    private static Species bee(String id, int tier, String p1, String p2, Object cross, Material ore,
                               Out... centrifuge) {
        return new Species(id, tier, new String[] { p1, p2 }, cross, ore, List.of(centrifuge), null);
    }

    private static Species fluid(String id, int tier, String p1, String p2, Object cross, Material ore,
                                 FluidStack extract) {
        return new Species(id, tier, new String[] { p1, p2 }, cross, ore, List.of(), extract);
    }

    /** Null when the mod that owns the item is not loaded; the species is then skipped. */
    static ItemStack modItem(String id, int count) {
        var item = ForgeRegistries.ITEMS.getValue(ResourceLocation.tryParse(id));
        return item == null || item == Items.AIR ? null : new ItemStack(item, count);
    }

    /** Built on demand: the GT materials and AE2 items must already be registered. */
    public static List<Species> all() {
        // EN: Centrifuge chances are GTNH's (copper 70 %, iron 30 %...). No ore means no reactor route, like GTNH.
        // PT: As chances da centrífuga são as do GTNH (cobre 70 %, ferro 30 %...). Sem minério, sem rota de reator,
        // como no GTNH.
        // ZH: 离心机概率沿用 GTNH（铜 70%、铁 30%……）。没有矿石就没有反应釜路线，与 GTNH 相同。
        return List.of(
                // LV
                root("clay", new ItemStack(Items.CLAY, 4), of(new ItemStack(Items.CLAY_BALL, 2), 10000)),
                root("stone", new ItemStack(Items.STONE, 4), dust(Stone, 7000), dust(Granite, 2000),
                        dust(Diorite, 2000), dust(Andesite, 2000)),
                bee("coal", LV, "clay", "stone", Coal, Coal, of(TagPrefix.gem, Coal, 500)),
                bee("copper", LV, "clay", "stone", Copper, Copper, dust(Copper, 7000)),
                bee("tin", LV, "clay", "copper", Tin, Tin, dust(Tin, 6000)),
                bee("iron", LV, "copper", "tin", Iron, Iron, dust(Iron, 3000)),
                bee("lead", LV, "coal", "copper", Lead, Lead, dust(Lead, 4500)),
                bee("sticky_resin", LV, "clay", "coal", GTBlocks.RUBBER_LOG.asStack(4), null,
                        of(GTItems.STICKY_RESIN.asStack(), 5000), of(GTItems.PLANT_BALL.asStack(), 1500)),
                bee("sulfur", LV, "coal", "stone", ChemicalHelper.get(TagPrefix.dust, Sulfur, 16), Sulfur,
                        dust(Sulfur, 10000)),
                bee("steel", LV, "iron", "coal", Steel, null, dust(Steel, 4000)),
                bee("redstone", LV, "iron", "stone", Redstone, Redstone),
                // MV
                bee("nickel", MV, "iron", "copper", Nickel, Nickel),
                bee("zinc", MV, "iron", "tin", Zinc, Sphalerite),
                bee("silver", MV, "lead", "tin", Silver, Silver, dust(Silver, 8000)),
                bee("gold", MV, "lead", "copper", Gold, Gold),
                bee("aluminum", MV, "nickel", "zinc", Aluminium, Aluminium),
                bee("lapis", MV, "redstone", "stone", Lapis, Lapis),
                bee("diamond", MV, "coal", "lapis", Diamond, Diamond),
                bee("glowing", MV, "redstone", "gold", new ItemStack(Items.GLOWSTONE, 4), null,
                        dust(Glowstone, 5000)),
                bee("fluix", MV, "redstone", "lapis", modItem("ae2:fluix_block", 2), null,
                        of(modItem("ae2:fluix_dust", 1), 2500)),
                bee("salty", MV, "clay", "aluminum", ChemicalHelper.get(TagPrefix.dust, Salt, 16), null,
                        dust(Salt, 10000), dust(RockSalt, 5000), dust(Saltpeter, 1000)),
                fluid("oily", MV, "coal", "sticky_resin", ChemicalHelper.get(TagPrefix.dust, Oilsands, 8), Oilsands,
                        Oil.getFluid(200)),
                bee("netherrack", MV, "stone", "coal", new ItemStack(Items.NETHERRACK, 16), null,
                        of(new ItemStack(Items.NETHERRACK), 10000), of(TagPrefix.dustSmall, Sulfur, 1000)),
                bee("soul_sand", MV, "netherrack", "clay", new ItemStack(Items.SOUL_SAND, 16), null,
                        of(new ItemStack(Items.SOUL_SAND), 7000)),
                fluid("magmatic", MV, "netherrack", "coal", new ItemStack(Items.MAGMA_BLOCK, 4), null,
                        Lava.getFluid(100)),
                bee("royal", MV, "sticky_resin", "gold", new ItemStack(Items.HONEY_BLOCK, 4), null,
                        of(TypeOmegaItems.ROYAL_JELLY.asStack(), 5000), of(new ItemStack(Items.HONEY_BOTTLE), 5000)),
                // HV
                bee("ruby", HV, "redstone", "diamond", Ruby, Ruby),
                bee("sapphire", HV, "lapis", "diamond", Sapphire, Sapphire),
                bee("emerald", HV, "diamond", "aluminum", Emerald, Emerald),
                bee("chromite", HV, "aluminum", "ruby", Chromium, Chromite),
                bee("pyrolusite", HV, "aluminum", "iron", Manganese, Pyrolusite),
                bee("stainless_steel", HV, "chromite", "steel", StainlessSteel, null, dust(StainlessSteel, 5000)),
                // EV
                bee("titanium", EV, "iron", "aluminum", Titanium, Ilmenite, of(TagPrefix.dustSmall, Titanium, 10000)),
                bee("tungsten", EV, "titanium", "tin", Tungsten, Tungstate, of(TagPrefix.dustSmall, Tungsten, 10000)),
                bee("molybdenum", EV, "copper", "lead", Molybdenum, Molybdenum,
                        of(TagPrefix.dustSmall, Molybdenum, 10000)),
                // HV (Block 3)
                bee("fluorite", HV, "lapis", "stone",
                        com.typeomega.core.chem.FluorineAndFuelMaterials.FLUORITE,
                        com.typeomega.core.chem.FluorineAndFuelMaterials.FLUORITE,
                        dust(com.typeomega.core.chem.FluorineAndFuelMaterials.FLUORITE, 7000)),
                bee("borax", HV, "salty", "clay", Borax, Borax, dust(Borax, 7000)),
                bee("spodumene", HV, "aluminum", "salty", Spodumene, Spodumene, dust(Spodumene, 7000)),
                // EV Exo-Bees (Block 3)
                bee("lunar_zircon", EV, "titanium", "diamond",
                        com.typeomega.core.chem.ExoMetallurgyMaterials.LUNAR_ZIRCON,
                        com.typeomega.core.chem.ExoMetallurgyMaterials.LUNAR_ZIRCON,
                        dust(com.typeomega.core.chem.ExoMetallurgyMaterials.LUNAR_ZIRCON, 6000)),
                bee("martian_rhenium", EV, "molybdenum", "tungsten",
                        com.typeomega.core.chem.ExoMetallurgyMaterials.MARTIAN_MOLYBDENITE,
                        com.typeomega.core.chem.ExoMetallurgyMaterials.MARTIAN_MOLYBDENITE,
                        dust(com.typeomega.core.chem.ExoMetallurgyMaterials.MARTIAN_MOLYBDENITE, 6000)),
                bee("monazite_rare", EV, "emerald", "redstone", Monazite, Monazite, dust(Monazite, 6000)),
                fluid("radon_exo", EV, "glowing", "titanium",
                        ChemicalHelper.get(TagPrefix.dust, Thorium, 4), null, Radon.getFluid(50)),
                // IV (Block 3 — chemical sludge only, never raw Platinum)
                bee("platinum_sludge", IV, "tungsten", "gold", Platinum, null,
                        dust(PlatinumGroupSludge, 5000)),
                bee("venusian_germanium", IV, "lunar_zircon", "martian_rhenium",
                        TypeOmegaItems.VENUS_SURVEY_DATA.asStack(),
                        com.typeomega.core.chem.ExoMetallurgyMaterials.GERMANITE,
                        dust(com.typeomega.core.chem.ExoMetallurgyMaterials.GERMANITE, 5000),
                        dust(com.typeomega.core.chem.ExoMetallurgyMaterials.SCANDITE, 4000)),
                bee("bio_polymer", IV, "royal", "oily", Rubber, null,
                        of(GTItems.STICKY_RESIN.asStack(2), 8000), dust(Carbon, 5000)));
    }

    /** The sixteen species Type Omega adds to Productive Bees (data/productivebees/productivebees/typeomega/). */
    public static final List<String> NEW_SPECIES = List.of("clay", "stone", "netherrack", "soul_sand",
            "stainless_steel", "royal", "fluorite", "borax", "spodumene", "lunar_zircon", "martian_rhenium",
            "monazite_rare", "radon_exo", "platinum_sludge", "venusian_germanium", "bio_polymer");
}
