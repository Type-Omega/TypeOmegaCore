package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.data.recipe.CustomTags;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.TypeOmegaBeeSpecies;
import com.typeomega.core.route.PhotonicCircuitItems;

/**
 * EN: Block 3 verification: Exo-SMD, Photonic circuit family & tags, and 10 new HV-IV bee species.
 * PT: Verificação do Bloco 3: Exo-SMD, família e tags de circuitos Fotônicos, e 10 novas espécies de abelhas HV-IV.
 * ZH: 第三阶段验证：Exo-SMD、光子电路家族与标签及 10 种新 HV-IV 蜜蜂。
 */
@GameTestHolder(TypeOmegaMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class Block3PhotonicAndBeesGameTests {

    @GameTest(template = "qa_empty_5x5", batch = "block3")
    public static void photonicCircuitsAndRecipes(GameTestHelper h) {
        h.assertTrue(PhotonicCircuitItems.PHOTONIC_PROCESSOR.asStack().is(CustomTags.EV_CIRCUITS),
                "Photonic Processor must have EV_CIRCUITS tag");
        h.assertTrue(PhotonicCircuitItems.PHOTONIC_ASSEMBLY.asStack().is(CustomTags.IV_CIRCUITS),
                "Photonic Assembly must have IV_CIRCUITS tag");
        h.assertTrue(PhotonicCircuitItems.PHOTONIC_SUPERCOMPUTER.asStack().is(CustomTags.LuV_CIRCUITS),
                "Photonic Supercomputer must have LuV_CIRCUITS tag");
        h.assertTrue(PhotonicCircuitItems.PHOTONIC_MAINFRAME.asStack().is(CustomTags.ZPM_CIRCUITS),
                "Photonic Mainframe must have ZPM_CIRCUITS tag");

        var rm = h.getLevel().getRecipeManager();
        for (String id : new String[] {
                "typeomega:assembler/exo_smd/capacitor",
                "typeomega:assembler/exo_smd/transistor",
                "typeomega:chemical_reactor/photonic/board",
                "typeomega:electric_blast_furnace/photonic/sige_boule",
                "typeomega:cutter/photonic/sige_wafer",
                "typeomega:laser_engraver/photonic/waveguide_cpu",
                "typeomega:circuit_assembler/photonic/processor",
                "typeomega:assembly_line/photonic/supercomputer",
                "typeomega:assembly_line/photonic/mainframe"
        }) {
            h.assertTrue(rm.byKey(new ResourceLocation(id)).isPresent(), id + " must exist");
        }
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", batch = "block3")
    public static void tenNewBeeSpeciesPresent(GameTestHelper h) {
        var all = TypeOmegaBeeSpecies.all();
        h.assertTrue(all.size() == 45, "Expected 45 bee species (35 + 10), got " + all.size());
        var ptSludge = all.stream().filter(s -> s.id().equals("platinum_sludge")).findFirst().orElseThrow();
        h.assertTrue(ptSludge.centrifuge().stream().anyMatch(o -> o.material() == GTMaterials.PlatinumGroupSludge),
                "platinum_sludge bee must output PlatinumGroupSludge, never raw Platinum");
        h.succeed();
    }
}
