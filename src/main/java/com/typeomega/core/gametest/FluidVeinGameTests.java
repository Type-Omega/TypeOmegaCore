package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;

/** The Martian Radon deposit loads from the core's own data (it used to live in KubeJS). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class FluidVeinGameTests {

    private FluidVeinGameTests() {}

    @GameTest(template = "qa_empty_5x5", timeoutTicks = 20)
    public static void marsRadonFluidVeinLoadsFromCore(GameTestHelper h) {
        var vein = GTRegistries.BEDROCK_FLUID_DEFINITIONS.get(TypeOmegaMod.id("mars_radon"));
        h.assertTrue(vein != null, "typeomega:mars_radon fluid vein is not loaded");
        h.succeed();
    }
}
