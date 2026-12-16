package com.typeomega.core.steampipe;

import com.gregtechceu.gtceu.api.pipenet.IPipeType;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

import com.typeomega.core.TypeOmegaMod;

import java.util.Locale;

public enum SteamPipeType implements IPipeType<SteamPipeType.SteamPipeData>, StringRepresentable {

    STEAM;

    /** The steam net carries no per-node data. */
    public static final class SteamPipeData {

        public static final SteamPipeData INSTANCE = new SteamPipeData();

        private SteamPipeData() {}
    }

    public static final ResourceLocation TYPE_ID = TypeOmegaMod.id("steam");

    @Override
    public float getThickness() {
        return 0.5F;
    }

    @Override
    public SteamPipeData modifyProperties(SteamPipeData base) {
        return SteamPipeData.INSTANCE;
    }

    @Override
    public boolean isPaintable() {
        return true;
    }

    @Override
    public ResourceLocation type() {
        return TYPE_ID;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
