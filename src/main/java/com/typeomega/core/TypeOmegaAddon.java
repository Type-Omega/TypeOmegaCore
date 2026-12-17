package com.typeomega.core;

import com.gregtechceu.gtceu.api.addon.GTAddon;
import com.gregtechceu.gtceu.api.addon.IGTAddon;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;

import com.typeomega.core.data.TypeOmegaAgroRecipes;
import com.typeomega.core.data.TypeOmegaBeeRecipes;
import com.typeomega.core.data.TypeOmegaExtraFormRecipes;
import com.typeomega.core.data.TypeOmegaExtraForms;
import com.typeomega.core.data.TypeOmegaRecipes;

import java.util.function.Consumer;

@GTAddon
public final class TypeOmegaAddon implements IGTAddon {

    @Override
    public GTRegistrate getRegistrate() {
        return TypeOmegaMod.REGISTRATE;
    }

    @Override
    public void initializeAddon() {
        TypeOmegaMod.LOGGER.info("TypeOmegaCore initialized");
    }

    @Override
    public void addRecipes(Consumer<FinishedRecipe> provider) {
        TypeOmegaMod.LOGGER.info("Registering Type Omega recipes");
        TypeOmegaRecipes.addRecipes(provider);
        com.typeomega.core.chem.ChemLineRecipes.addRecipes(provider);
        TypeOmegaExtraFormRecipes.addRecipes(provider);
        TypeOmegaBeeRecipes.addRecipes(provider);
        com.typeomega.core.bees.apia.ApiaCoreRecipes.addRecipes(provider);
        TypeOmegaAgroRecipes.addRecipes(provider);
        com.typeomega.core.data.rocket.TypeOmegaRocketRecipes.addRecipes(provider);
        com.typeomega.core.steampipe.SteamPipes.addRecipes(provider);
        com.typeomega.core.data.rocket.SpaceGearRecipes.addRecipes(provider);
        com.typeomega.core.chem.ZipDRecipes.addRecipes(provider);
        com.typeomega.core.chem.Type0LineRecipes.addRecipes(provider);
        com.typeomega.core.chem.FluorineAndFuelRecipes.addRecipes(provider);
        com.typeomega.core.chem.ExoMetallurgyRecipes.addRecipes(provider);
        com.typeomega.core.chem.PgeAndPolymerRecipes.addRecipes(provider);
        com.typeomega.core.machine.boost.KardashevBoostHatches.addRecipes(provider);
        com.typeomega.core.machine.fission.CryoFissileRecipes.addRecipes(provider);
        com.typeomega.core.chem.ReactionFurnaceRecipes.addRecipes(provider);
        com.typeomega.core.data.TypeOmegaNexusRecipes.addRecipes(provider);
        com.typeomega.core.route.SophisticatedTankGates.addRecipes(provider);
        com.typeomega.core.organ.OrganRecipes.addRecipes(provider);
        com.typeomega.core.chem.ChemRecipes.addRecipes(provider);
        com.typeomega.core.route.RouteRecipes.addRecipes(provider);
        com.typeomega.core.route.ProgressionGates.addRecipes(provider);
        com.typeomega.core.route.Type0ComponentGates.addRecipes(provider);
        com.typeomega.core.route.SteamManufacturerGates.addRecipes(provider);
        com.typeomega.core.route.GtnaEarlyGates.addRecipes(provider);
        com.typeomega.core.route.FamilyHulls.addRecipes(provider);
        com.typeomega.core.route.AE2Gates.addRecipes(provider);
        com.typeomega.core.integration.ae.TypeOmegaAe.addRecipes(provider);
        com.typeomega.core.route.NanoCircuits.addRecipes(provider);
        com.typeomega.core.route.PhotonicCircuitRecipes.addRecipes(provider);
        com.typeomega.core.miner.TypeOmegaMiners.addRecipes(provider);
        com.typeomega.core.processing.OrePlantRecipes.add(provider);
        com.typeomega.core.processing.ProcessingRecipes.add(provider);
        com.typeomega.core.mega.MegaRecipes.addRecipes(provider);
        com.typeomega.core.data.EndgameTypeRecipes.addRecipes(provider);
        com.typeomega.core.data.PackGtnaRecipes.addRecipes(provider);
        com.typeomega.core.mega.typezero.TypeZeroRecipes.addRecipes(provider);
        com.typeomega.core.mega.typezero.WirelessHatchGate.addRecipes(provider);
    }

    @Override
    public void removeRecipes(Consumer<ResourceLocation> consumer) {
        com.typeomega.core.chem.ChemRouteRemovals.removeRecipes(consumer);
        com.typeomega.core.route.RouteRemovals.removeRecipes(consumer);
        com.typeomega.core.route.SophisticatedTankGates.removeRecipes(consumer);
        com.typeomega.core.route.ProgressionGates.removeRecipes(consumer);
        com.typeomega.core.route.Type0ComponentGates.removeRecipes(consumer);
        com.typeomega.core.route.SteamManufacturerGates.removeRecipes(consumer);
        com.typeomega.core.route.GtnaEarlyGates.removeRecipes(consumer);
        com.typeomega.core.route.FamilyHulls.removeRecipes(consumer);
        com.typeomega.core.route.NanoCircuits.removeRecipes(consumer);
        com.typeomega.core.mega.typezero.WirelessHatchGate.removeRecipes(consumer);
    }

    @Override
    public void registerOreVeins() {
        com.typeomega.core.data.TypeOmegaEndVeins.register();
        com.typeomega.core.data.TypeOmegaOverworldVeins.register();
        com.typeomega.core.data.TypeOmegaVeinScale.apply();
    }

    @Override
    public void registerBedrockOreVeins() {
        com.typeomega.core.miner.BedrockVeins.register();
    }

    @Override
    public void registerTagPrefixes() {
        TypeOmegaExtraForms.register();
    }

    @Override
    public String addonModId() {
        return TypeOmegaMod.MOD_ID;
    }
}
