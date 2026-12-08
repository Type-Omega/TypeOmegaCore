package com.typeomega.core.mega;

import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;

import com.typeomega.core.mega.common.MegaShape;
import org.jetbrains.annotations.Nullable;

/**
 * Megastructures (D-311, D-315, D-316). They reuse GTNA's original-multiblock base (incremental structure
 * checks, moving parts), so they are registered only with GTNA loaded, each one only with its data files. GTNA's
 * classes are only touched past that check.
 */
public final class TypeOmegaMegastructures {

    public static final String MATRIOSHKA = "matrioshka_brain", STELLAR_ENGINE = "stellar_engine",
            STAR_LIFTER = "star_lifter", STELLAR_HOOP = "stellar_hoop",
            SYSTEM_CREATOR = "system_creator", FUSION_SUPPRESSOR = "fusion_suppressor",
            KUGELBLITZ = "kugelblitz", HRAEMC = "hraemc", PENROSE_SPHERE = "penrose_sphere",
            NIDAVELLIR = "nidavellir", NEUTRONIUM_GIGAFORGE = "neutronium_gigaforge",
            EQUATORIAL_SHIPYARD = "equatorial_shipyard",
            ASSEMBLY_YARD = "assembly_yard", PLANETARY_SEEDER_NEXUS = "planetary_seeder_nexus",
            YGGDRASIL = "yggdrasil", STELLAR_HARVESTER = "stellar_harvester",
            SUPRASHELL = "suprashell", DISINTEGRATOR = "disintegrator", BASEMENT_GATEWAY = "basement_gateway",
            BIRCH_WORLD = "birch_world",
            QSO = "qso", STELLAR_CHAMBER = "stellar_chamber",
            AUTOMATED_STRIPMINE = "automated_stripmine", CAPTIVE_STAR = "captive_star",
            PRECURSOR_SCIENCE_NEXUS = "precursor_science_nexus", PRECURSOR_DYSON_SPHERE = "precursor_dyson_sphere",
            NANITE_DISASSEMBLER = "nanite_disassembler", DIMENSIONAL_TEARER = "dimensional_tearer";

    /** Every megastructure, for the client renderer check. */
    public static final String[] ALL = { MATRIOSHKA, STELLAR_ENGINE, STAR_LIFTER, STELLAR_HOOP, SYSTEM_CREATOR,
            FUSION_SUPPRESSOR, KUGELBLITZ, HRAEMC, PENROSE_SPHERE,
            NIDAVELLIR, NEUTRONIUM_GIGAFORGE, EQUATORIAL_SHIPYARD, ASSEMBLY_YARD, PLANETARY_SEEDER_NEXUS, YGGDRASIL,
            STELLAR_HARVESTER,
            SUPRASHELL, DISINTEGRATOR, BASEMENT_GATEWAY, BIRCH_WORLD, QSO, STELLAR_CHAMBER,
            AUTOMATED_STRIPMINE, CAPTIVE_STAR, PRECURSOR_SCIENCE_NEXUS, PRECURSOR_DYSON_SPHERE, NANITE_DISASSEMBLER,
            DIMENSIONAL_TEARER };

    @Nullable
    public static MultiblockMachineDefinition MATRIOSHKA_BRAIN, STELLAR_ENGINE_DEF, STAR_LIFTER_DEF,
            STELLAR_HOOP_DEF, SYSTEM_CREATOR_DEF, FUSION_SUPPRESSOR_DEF,
            KUGELBLITZ_DEF, HRAEMC_DEF, PENROSE_SPHERE_DEF, NIDAVELLIR_DEF, NEUTRONIUM_GIGAFORGE_DEF,
            EQUATORIAL_SHIPYARD_DEF, ASSEMBLY_YARD_DEF, PLANETARY_SEEDER_NEXUS_DEF, YGGDRASIL_DEF,
            STELLAR_HARVESTER_DEF, SUPRASHELL_DEF,
            DISINTEGRATOR_DEF, BASEMENT_GATEWAY_DEF, BIRCH_WORLD_DEF, QSO_DEF, STELLAR_CHAMBER_DEF,
            AUTOMATED_STRIPMINE_DEF, CAPTIVE_STAR_DEF, PRECURSOR_SCIENCE_NEXUS_DEF, PRECURSOR_DYSON_SPHERE_DEF,
            NANITE_DISASSEMBLER_DEF, DIMENSIONAL_TEARER_DEF;

    private TypeOmegaMegastructures() {}

    public static boolean gtna() {
        return net.minecraftforge.fml.ModList.get().isLoaded("gtna");
    }

    public static boolean available(String name) {
        return gtna() && MegaShape.present(name);
    }

    /** Any megastructure can be registered: the client then needs the shared renderer. */
    public static boolean available() {
        for (String name : ALL) if (available(name)) return true;
        return false;
    }

    public static void init() {
        if (available()) com.typeomega.core.mega.common.CreativeEnvironmentHatch.register();
        if (available(MATRIOSHKA))
            MATRIOSHKA_BRAIN = com.typeomega.core.mega.matrioshka.MatrioshkaDefinition.register();
        if (available(STELLAR_ENGINE))
            STELLAR_ENGINE_DEF = com.typeomega.core.mega.engine.StellarEngineDefinition.register();
        if (available(STAR_LIFTER)) STAR_LIFTER_DEF = com.typeomega.core.mega.lifter.StarLifterDefinition.register();
        if (available(STELLAR_HOOP))
            STELLAR_HOOP_DEF = com.typeomega.core.mega.hoop.StellarHoopDefinition.register();
        if (available(SYSTEM_CREATOR))
            SYSTEM_CREATOR_DEF = com.typeomega.core.mega.creator.SystemCreatorDefinition.register();
        if (available(FUSION_SUPPRESSOR))
            FUSION_SUPPRESSOR_DEF = com.typeomega.core.mega.suppressor.FusionSuppressorDefinition.register();
        if (available(KUGELBLITZ)) KUGELBLITZ_DEF = com.typeomega.core.mega.kugelblitz.KugelblitzDefinition.register();
        if (available(HRAEMC)) HRAEMC_DEF = com.typeomega.core.mega.hraemc.HraeDefinition.register();
        if (available(PENROSE_SPHERE))
            PENROSE_SPHERE_DEF = com.typeomega.core.mega.penrose.PenroseDefinition.register();
        if (available(NIDAVELLIR))
            NIDAVELLIR_DEF = com.typeomega.core.mega.nidavellir.NidavellirDefinition.register();
        if (available(NEUTRONIUM_GIGAFORGE))
            NEUTRONIUM_GIGAFORGE_DEF = com.typeomega.core.mega.gigaforge.GigaforgeDefinition.register();
        if (available(EQUATORIAL_SHIPYARD))
            EQUATORIAL_SHIPYARD_DEF = com.typeomega.core.mega.shipyard.EquatorialShipyardDefinition.register();
        if (available(ASSEMBLY_YARD))
            ASSEMBLY_YARD_DEF = com.typeomega.core.mega.yard.AssemblyYardDefinition.register();
        if (available(PLANETARY_SEEDER_NEXUS))
            PLANETARY_SEEDER_NEXUS_DEF = com.typeomega.core.mega.seeder.SeederDefinition.register();
        if (available(YGGDRASIL)) YGGDRASIL_DEF = com.typeomega.core.mega.yggdrasil.YggdrasilDefinition.register();
        if (available(STELLAR_HARVESTER))
            STELLAR_HARVESTER_DEF = com.typeomega.core.mega.harvester.StellarHarvesterDefinition.register();
        if (available(SUPRASHELL)) SUPRASHELL_DEF = com.typeomega.core.mega.suprashell.SuprashellDefinition.register();
        if (available(DISINTEGRATOR))
            DISINTEGRATOR_DEF = com.typeomega.core.mega.disintegrator.DisintegratorDefinition.register();
        if (available(BASEMENT_GATEWAY))
            BASEMENT_GATEWAY_DEF = com.typeomega.core.mega.gateway.BasementGatewayDefinition.register();
        if (available(BIRCH_WORLD)) BIRCH_WORLD_DEF = com.typeomega.core.mega.birch.BirchWorldDefinition.register();
        if (available(QSO)) QSO_DEF = com.typeomega.core.mega.qso.QsoDefinition.register();
        if (available(STELLAR_CHAMBER))
            STELLAR_CHAMBER_DEF = com.typeomega.core.mega.chamber.StellarChamberDefinition.register();
        if (available(AUTOMATED_STRIPMINE))
            AUTOMATED_STRIPMINE_DEF = com.typeomega.core.mega.stripmine.AutomatedStripmineDefinition.register();
        if (available(CAPTIVE_STAR))
            CAPTIVE_STAR_DEF = com.typeomega.core.mega.captivestar.CaptiveStarDefinition.register();
        if (available(PRECURSOR_SCIENCE_NEXUS))
            PRECURSOR_SCIENCE_NEXUS_DEF = com.typeomega.core.mega.precursornexus.PrecursorScienceNexusDefinition
                    .register();
        if (available(PRECURSOR_DYSON_SPHERE))
            PRECURSOR_DYSON_SPHERE_DEF = com.typeomega.core.mega.dyson.PrecursorDysonDefinition.register();
        if (available(NANITE_DISASSEMBLER))
            NANITE_DISASSEMBLER_DEF = com.typeomega.core.mega.nanite.NaniteDisassemblerDefinition.register();
        if (available(DIMENSIONAL_TEARER))
            DIMENSIONAL_TEARER_DEF = com.typeomega.core.mega.tearer.DimensionalTearerDefinition.register();
    }

    /** True for the controller item of a Type Omega megastructure. */
    public static boolean isController(net.minecraft.world.item.ItemStack stack) {
        if (!(stack.getItem() instanceof com.gregtechceu.gtceu.api.item.MetaMachineItem item)) return false;
        var id = item.getDefinition().getId();
        if (!com.typeomega.core.TypeOmegaMod.MOD_ID.equals(id.getNamespace())) return false;
        for (String name : ALL) if (name.equals(id.getPath())) return true;
        return false;
    }
}
