package com.typeomega.core.data;

import com.typeomega.core.TypeOmegaMod;

public final class TypeOmegaLang {

    private TypeOmegaLang() {}

    public static void init() {
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.kardashev_boost.tooltip.main",
                "Amplifies real product outputs by the Era multiplier.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.kardashev_boost.tooltip.mult",
                "Output Multiplier: %s | Energy Overhead: %s EU/t");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.kardashev_boost.tooltip.conservation",
                "Closed-loop reagents preserve 5% net loss (capped at <=99% return).");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.kardashev_boost.tooltip.limit",
                "Max 1 per multiblock. Acts as Item & Fluid Export Hatch.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.cryo_fissile.temp",
                "Core Temp: %d K | Redstone: %d");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.fission_cryo", "Cryo-Fissile Reactor");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.tooltip.tiers",
                "Target Tiers: %s");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.tooltip.speed",
                "Max Speed: %sx (30s per step)");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.tooltip.time",
                "Stored Time: %s");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.tooltip.use",
                "Right-click a machine to accelerate (stacks x2)");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.msg.no_generator",
                "Generators and boilers cannot be accelerated");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.msg.wrong_tier",
                "Machine tier %s is outside this bottle's range (%s)");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.msg.no_time",
                "Not enough stored time (need %s)");
        TypeOmegaMod.REGISTRATE.addRawLang("item.typeomega.chronos.msg.boosted",
                "Accelerated to %sx for %ss");
        TypeOmegaOrganLang.init();
        com.typeomega.core.data.rocket.AdAstraNames.registerLang();
        com.typeomega.core.miner.TypeOmegaMinerLang.init();
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.config.title_scene", "Live 3D title screen");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.config.title_mega", "Title screen megastructure");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.config.title_lite", "Light title screen");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.menu.singleplayer", "Singleplayer");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.menu.multiplayer", "Multiplayer");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.menu.settings", "Settings");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.menu.quit", "Quit");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.menu.discord", "Discord");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.tab",
                "%s (%s)");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.empty",
                "Place chests or other containers against any side of the station, above and below too, to craft from them.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.dump",
                "Move the crafting grid into the containers");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.side.up",
                "above");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.side.north",
                "north");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.side.east",
                "east");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.side.south",
                "south");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.side.west",
                "west");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.crafting_station.side.down",
                "below");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_double_ingot", "Double %s Ingot");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_triple_ingot", "Triple %s Ingot");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_quadruple_ingot", "Quadruple %s Ingot");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_quintuple_ingot", "Quintuple %s Ingot");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_triple_plate", "Triple %s Plate");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_quadruple_plate", "Quadruple %s Plate");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_quintuple_plate", "Quintuple %s Plate");
        TypeOmegaMod.REGISTRATE.addRawLang("tagprefix.type_omega_superdense_plate", "Superdense %s Plate");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega:certus_quartz_vein_ow", "Certus Quartz Vein");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega:sphalerite_stibnite_vein_ow", "Sphalerite and Stibnite Vein");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega:fluorite_vein_ow", "Fluorite Vein");
        TypeOmegaMod.REGISTRATE.addRawLang("gtceu.jei.ore_vein.certus_quartz_vein_ow", "Certus Quartz Vein");
        TypeOmegaMod.REGISTRATE.addRawLang("gtceu.jei.ore_vein.sphalerite_stibnite_vein_ow", "Sphalerite and Stibnite Vein");
        TypeOmegaMod.REGISTRATE.addRawLang("gtceu.jei.ore_vein.fluorite_vein_ow", "Fluorite Vein");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.nether_gate.closed",
                "The Nether stays sealed until you land on Mars.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.jade.mega.working", "Working");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.jade.mega.paused", "Paused");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.jade.mega.not_in_place", "Outside its star system");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.jade.mega.idle", "Idle");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.jade.mega.idle_reason", "Idle: %s");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.jade.mega.phases", "Phases: %s");
        TypeOmegaMod.REGISTRATE.addRawLang("config.jade.plugin_typeomega.mega_status", "Megastructure status");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.nether_gate.no_implants",
                "The Nether's heat would kill you: install a tier 1 implant set first.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.nether_gate.burning", "Overheating! Leave the Nether.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.nether_gate.warning",
                "Your implants can take %s more minute(s) of heat.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.nether_gate.heat", "Heat %s %s");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.industrial_apiary", "Industrial Apiary");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.rocket_assembly", "Rocket Assembly");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.mutation_chamber", "Mutation Chamber");
        TypeOmegaMod.REGISTRATE.addRawLang("entity.productivebees.clay_bee", "Clay Bee");
        TypeOmegaMod.REGISTRATE.addRawLang("entity.productivebees.stone_bee", "Stone Bee");
        TypeOmegaMod.REGISTRATE.addRawLang("entity.productivebees.netherrack_bee", "Netherrack Bee");
        TypeOmegaMod.REGISTRATE.addRawLang("entity.productivebees.soul_sand_bee", "Soul Sand Bee");
        TypeOmegaMod.REGISTRATE.addRawLang("entity.productivebees.stainless_steel_bee", "Stainless Steel Bee");
        TypeOmegaMod.REGISTRATE.addRawLang("entity.productivebees.royal_bee", "Royal Bee");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.orbital_bio_synthesis", "Orbital Bio-Synthesis");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.stellar_nucleosynthesis", "Stellar Nucleosynthesis");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.quantum_computation", "Quantum Computation");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.causal_inversion", "Causal Inversion");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.negentropy_harvest", "Negentropy Harvest");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.recipe.psi_cost", "Thought cycle load: %s CWU");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.recipe.causal_debt", "Causal debt booked: %s EU");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.recipe.negentropy_yield", "Negentropy harvest: %s");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.machine.mutation_chamber.tooltip",
                "Two caged parent bees (kept) turn a caged wild bee into a new species. No luck involved.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.machine.industrial_apiary.tooltip.purpose",
                "Keeps a caged bee as an item and produces its combs.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.machine.industrial_apiary.tooltip.bees",
                "Put a bee caught with a Bee Cage in the bee slot; it is never spent. Needs water.");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.machine.industrial_apiary.tooltip.upgrades",
                "4 upgrade slots: Productivity I-IV (+25/50/100/200% combs, x1.4/1.8/2.5/4 energy) and Time (-20% time, x1.5 energy, up to 2).");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.apiary.upgrade_slot",
                "Apiary upgrade: Productivity I-IV or Time");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.config.structure_conduit_quality",
                "Structure 3D Conduit Quality");
        TypeOmegaMod.REGISTRATE.addRawLang("typeomega.config.structure_conduit_distance",
                "Structure 3D Conduit Max Distance");
    }
}
