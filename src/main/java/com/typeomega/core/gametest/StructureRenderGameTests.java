package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.client.render.conduit.StructureConduitData;
import com.typeomega.core.machine.fission.CryoCherenkovRenderer;

/**
 * // EN: Runtime resource verification for D-567 conduit payloads and Cryo-Fissile DynamicRenderType registration.
 * // PT: Verificação em runtime dos recursos D-567 de conduítes e registro do DynamicRenderType do Reator Criofíssil.
 * // ZH: 运行时验证 D-567 导管资源以及低温裂变反应堆 DynamicRenderType 注册。
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class StructureRenderGameTests {

    private StructureRenderGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "structure_render")
    public static void conduitAndExoskeletonResourcesLoad(GameTestHelper helper) {
        helper.assertTrue(CryoCherenkovRenderer.TYPE != null,
                "CryoCherenkovRenderer.TYPE must be registered");

        StructureConduitData cfr = StructureConduitData
                .get("assets/typeomega/render/cryo_fissile_reactor/conduits.json");
        helper.assertTrue(cfr != null, "Cryo-Fissile Reactor conduits.json must load");
        int cfrPaths = cfr.arcs.size() + cfr.feeds.size() + cfr.channels.size() + cfr.waves.size();
        helper.assertTrue(cfrPaths > 0, "Cryo-Fissile Reactor conduits.json must contain paths");

        helper.succeed();
    }
}
