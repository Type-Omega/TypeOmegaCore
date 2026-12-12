package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.fluids.store.FluidStorageKeys;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.machine.multiblock.part.EnergyHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.data.rocket.TypeOmegaRocketAssembler;
import com.typeomega.core.kardashev.KardashevData;
import com.typeomega.core.mega.typezero.Cosmodrome;
import com.typeomega.core.mega.typezero.CosmodromeMachine;
import com.typeomega.core.mega.typezero.LunarAccess;
import com.typeomega.core.mega.typezero.NationalDispatchCenter;
import com.typeomega.core.mega.typezero.Tokamak;
import com.typeomega.core.mega.typezero.TokamakMachine;
import com.typeomega.core.mega.typezero.TypeZeroBlocks;
import com.typeomega.core.mega.typezero.TypeZeroItems;
import com.typeomega.core.mega.typezero.TypeZeroRecipes;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The three Type 0 megastructures (D-390): each forms from its preview and fails without a part, counts once on
 * its team's Kardashev meter, and does its job (transponder gate, Cosmodrome link and Moon gate, Tokamak fusion).
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class TypeZeroMegaGameTests {

    private static final String TEMPLATE = "qa_empty_5x5";

    private TypeZeroMegaGameTests() {}

    private static KardashevData kardashev(GameTestHelper h) {
        return KardashevData.get(h.getLevel().getServer());
    }

    // ---------------------------------------------------------------------------------------- mega 1: Dispatch

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 60)
    public static void dispatchCenterFormsAndRaisesTheCap(GameTestHelper h) {
        UUID team = UUID.randomUUID();
        var placed = TypeZeroTestRig.place(h, NationalDispatchCenter.DEFINITION, TypeZeroTestRig.slot(h, 0), team,
                null);
        h.assertTrue(TypeZeroTestRig.form(placed.controller()), "the Dispatch Center preview must form");
        h.assertTrue(kardashev(h).built(team, NationalDispatchCenter.ID), "the team counts the Dispatch Center");
        h.assertTrue(kardashev(h).megastructures(team) == 1, "one megastructure: cap 0.89");
        placed.controller().onStructureFormed();
        h.assertTrue(kardashev(h).megastructures(team) == 1, "forming again does not count twice");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 60)
    public static void dispatchCenterNeedsItsTransformers(GameTestHelper h) {
        UUID team = UUID.randomUUID();
        var placed = TypeZeroTestRig.place(h, NationalDispatchCenter.DEFINITION, TypeZeroTestRig.slot(h, 1), team,
                null);
        // EN: Remove one transformer tank of the substation yard; the hall alone is not a dispatch center.
        // PT: Tira um tanque de transformador do pátio; a sala sozinha não é um centro de despacho.
        // ZH: 移除变电站场区的一个变压器油箱；仅有控制大厅不构成调度中心。
        BlockPos tank = placed.find(h, GTBlocks.CASING_ALUMINIUM_FROSTPROOF.get()).get(0);
        h.getLevel().setBlock(tank, Blocks.AIR.defaultBlockState(), 2 | 16);
        h.assertFalse(TypeZeroTestRig.form(placed.controller()), "a yard missing a transformer must not form");
        h.assertTrue(kardashev(h).megastructures(team) == 0, "an unformed Dispatch Center counts nothing");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 20)
    public static void wirelessHatchesNeedTheTransponder(GameTestHelper h) {
        var manager = h.getLevel().getServer().getRecipeManager();
        h.assertTrue(manager.byKey(TypeOmegaMod.id("grid_dispatch/grid_transponder")).isPresent(),
                "the Dispatch Center programs the transponder");
        if (!ModList.get().isLoaded("gtna")) {
            h.succeed();
            return;
        }
        for (String io : new String[] { "in", "out" }) {
            String path = "wireless_energy_" + io + "_1a_hv";
            h.assertTrue(manager.byKey(new ResourceLocation("gtceu", "assembler/" + path)).isEmpty(),
                    "GTNA's ungated " + path + " is removed");
            var gated = (GTRecipe) manager.byKey(TypeOmegaMod.id("assembler/wireless/" + path)).orElse(null);
            h.assertTrue(gated != null, "the gated " + path + " exists");
            boolean transponder = RecipeHelper.getInputItems(gated).stream()
                    .anyMatch(stack -> stack.is(TypeZeroItems.GRID_TRANSPONDER.get()));
            h.assertTrue(transponder, path + " takes a Grid Transponder");
            String merged = "assembler/wireless_energy_" + io + "_64a_lv";
            h.assertTrue(manager.byKey(new ResourceLocation("gtceu", merged)).isPresent(),
                    "GTNA's 4-to-1 " + merged + " stays, gated through its inputs");
        }
        h.succeed();
    }

    // -------------------------------------------------------------------------------------- mega 2: Cosmodrome

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 100)
    public static void cosmodromeCountsOnlyLinkedToARocketAssembler(GameTestHelper h) {
        UUID team = UUID.randomUUID();
        BlockPos origin = TypeZeroTestRig.slot(h, 2);
        var cosmodrome = TypeZeroTestRig.place(h, Cosmodrome.DEFINITION, origin, team, null);
        var mission = (CosmodromeMachine) cosmodrome.controller();
        TypeZeroTestRig.removeControllers(h, TypeOmegaRocketAssembler.ROCKET_ASSEMBLER, mission.getPos(),
                CosmodromeMachine.LINK_RANGE + 16);
        h.assertTrue(TypeZeroTestRig.form(mission), "the Cosmodrome preview must form");
        mission.relink();
        h.assertTrue(mission.linkedAssembler() == null, "no Rocket Assembler nearby: no link");
        h.assertFalse(kardashev(h).built(team, Cosmodrome.ID), "an unlinked Cosmodrome does not count");
        var survey = (GTRecipe) h.getLevel().getServer().getRecipeManager()
                .byKey(TypeOmegaMod.id("mission_control/lunar_survey")).orElse(null);
        h.assertTrue(survey != null, "the lunar survey mission exists");
        h.assertTrue(CosmodromeMachine.requireLink(mission, survey).apply(survey) == null,
                "no mission runs without the link");

        var assembler = TypeZeroTestRig.place(h, TypeOmegaRocketAssembler.ROCKET_ASSEMBLER,
                origin.offset(cosmodrome.nx() + 3, 0, 0), team, null);
        h.assertTrue(TypeZeroTestRig.form(assembler.controller()), "the Rocket Assembler preview must form");
        mission.relink();
        h.assertTrue(mission.linkedAssembler() != null, "a formed Rocket Assembler beside it links");
        h.assertTrue(kardashev(h).built(team, Cosmodrome.ID), "the linked Cosmodrome counts");
        h.assertTrue(CosmodromeMachine.requireLink(mission, survey).apply(survey) != null,
                "missions run once linked");
        var mars = (GTRecipe) h.getLevel().getServer().getRecipeManager()
                .byKey(TypeOmegaMod.id("mission_control/mars_survey")).orElse(null);
        h.assertTrue(mars != null, "the Mars survey mission exists (D-541)");
        h.assertTrue(CosmodromeMachine.requireLink(mission, mars).apply(mars) != null,
                "the Mars survey runs in a linked Cosmodrome");
        h.assertTrue(h.getLevel().getServer().getRecipeManager()
                .byKey(TypeOmegaMod.id("assembler/mars_probe")).isPresent(), "the Mars Probe has a recipe");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 60)
    public static void cosmodromeNeedsItsConsoles(GameTestHelper h) {
        var placed = TypeZeroTestRig.place(h, Cosmodrome.DEFINITION, TypeZeroTestRig.slot(h, 4), UUID.randomUUID(),
                null);
        BlockPos console = placed.find(h, TypeZeroBlocks.CONSOLE_CASING.get()).get(0);
        h.getLevel().setBlock(console, GTBlocks.CASING_STAINLESS_CLEAN.get().defaultBlockState(), 2 | 16);
        h.assertFalse(TypeZeroTestRig.form(placed.controller()), "a control hall missing a console must not form");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 20)
    public static void theMoonNeedsTheSurvey(GameTestHelper h) {
        var player = TestPlayers.survival(h);
        ResourceKey<Level> moon = ResourceKey.create(Registries.DIMENSION, LunarAccess.MOON);
        h.assertFalse(LunarAccess.mayLand(player, moon), "no survey: no Moon");
        h.assertTrue(LunarAccess.mayLand(player, Level.OVERWORLD), "the Earth is always open");
        player.getInventory().add(new ItemStack(TypeZeroItems.LUNAR_SURVEY_DATA.get()));
        h.assertTrue(LunarAccess.mayLand(player, moon), "carrying the Lunar Survey Data opens the Moon");
        h.succeed();
    }

    // ----------------------------------------------------------------------------------------- mega 3: Tokamak

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 60)
    public static void tokamakNeedsItsBlanket(GameTestHelper h) {
        UUID team = UUID.randomUUID();
        var placed = TypeZeroTestRig.place(h, Tokamak.DEFINITION, TypeZeroTestRig.slot(h, 5), team, null);
        var level = h.getLevel();
        // EN: Without one lithium blanket block the chamber is open: no Tokamak and nothing counted.
        // PT: Sem um bloco de manta de lítio a câmara fica aberta: nada de Tokamak e nada contado.
        // ZH: 缺少一块锂包层，腔室即不完整：托卡马克不成型，也不计数。
        BlockPos blanket = placed.find(h, TypeZeroBlocks.LITHIUM_BREEDING_BLANKET.get()).get(0);
        level.setBlock(blanket, GTBlocks.CASING_TITANIUM_STABLE.get().defaultBlockState(), 2 | 16);
        h.assertFalse(TypeZeroTestRig.form(placed.controller()), "a chamber missing a blanket block must not form");
        h.assertFalse(kardashev(h).built(team, Tokamak.ID), "an unformed Tokamak counts nothing");
        level.setBlock(blanket, TypeZeroBlocks.LITHIUM_BREEDING_BLANKET.get().defaultBlockState(), 2 | 16);
        h.assertTrue(TypeZeroTestRig.form(placed.controller()), "the full chamber forms");
        h.assertTrue(kardashev(h).built(team, Tokamak.ID), "the Tokamak counts as the third megastructure");
        h.succeed();
    }

    /** One dynamo per amp of D-He3 (D-438): with one missing the Tokamak does not form. */
    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 60)
    public static void tokamakNeedsEveryDynamo(GameTestHelper h) {
        var placed = TypeZeroTestRig.place(h, Tokamak.DEFINITION, TypeZeroTestRig.slot(h, 9), UUID.randomUUID(),
                null);
        h.assertTrue(TypeZeroTestRig.form(placed.controller()), "the preview forms");
        BlockPos dynamo = null;
        int count = 0;
        for (var part : placed.controller().getParts())
            if (part instanceof EnergyHatchPartMachine hatch && hatch.energyContainer.getInputVoltage() == 0) {
                dynamo = hatch.self().getPos();
                count++;
            }
        h.assertTrue(count == Tokamak.DYNAMOS, "the preview carries " + Tokamak.DYNAMOS + " dynamos: " + count);
        h.getLevel().setBlock(dynamo, TypeZeroBlocks.NEUTRON_SHIELD_CASING.get().defaultBlockState(), 2 | 16);
        h.assertFalse(TypeZeroTestRig.form(placed.controller()), "a Tokamak short of one dynamo must not form");
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "type_zero_megas", timeoutTicks = 400)
    public static void tokamakLightsAndBurnsDeuteriumTritium(GameTestHelper h) {
        var placed = TypeZeroTestRig.place(h, Tokamak.DEFINITION, TypeZeroTestRig.slot(h, 6), UUID.randomUUID(),
                null);
        var level = h.getLevel();
        // EN: Put the test's own hatches on the neutron shield, which takes hatches anywhere.
        // PT: Põe os hatches do teste na blindagem de nêutrons, que aceita hatch em qualquer bloco.
        // ZH: 在中子屏蔽层上放置测试用的仓口，屏蔽层任意位置都可安装仓口。
        var shield = placed.find(h, TypeZeroBlocks.NEUTRON_SHIELD_CASING.get());
        var hatches = new com.gregtechceu.gtceu.api.machine.MachineDefinition[] {
                GTMachines.FLUID_IMPORT_HATCH[GTValues.HV], GTMachines.FLUID_IMPORT_HATCH[GTValues.HV],
                GTMachines.FLUID_IMPORT_HATCH[GTValues.HV], GTMachines.ITEM_IMPORT_BUS[GTValues.HV],
                GTMachines.FLUID_EXPORT_HATCH[GTValues.HV], GTMachines.FLUID_EXPORT_HATCH[GTValues.HV] };
        BlockPos[] at = new BlockPos[hatches.length];
        for (int i = 0; i < hatches.length; i++) {
            at[i] = shield.get(i);
            level.setBlock(at[i], hatches[i].getBlock().defaultBlockState(), 2 | 16);
        }
        h.assertTrue(TypeZeroTestRig.form(placed.controller()), "the Tokamak forms with the test's hatches");
        var tokamak = (TokamakMachine) placed.controller();
        FluidStack[] fuel = { GTMaterials.Deuterium.getFluid(4000), GTMaterials.Tritium.getFluid(4000),
                GTMaterials.Helium.getFluid(FluidStorageKeys.LIQUID, 4000) };
        for (int i = 0; i < 3; i++)
            ((FluidHatchPartMachine) MetaMachine.getMachine(level, at[i])).tank.fillInternal(fuel[i],
                    IFluidHandler.FluidAction.EXECUTE);
        ((ItemBusPartMachine) MetaMachine.getMachine(level, at[3])).getInventory().storage.insertItem(0,
                com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper.get(
                        com.gregtechceu.gtceu.api.data.tag.TagPrefix.dust, GTMaterials.Lithium),
                false);
        EnergyHatchPartMachine input = null;
        List<EnergyHatchPartMachine> dynamos = new ArrayList<>();
        for (var part : tokamak.getParts()) {
            if (!(part instanceof EnergyHatchPartMachine hatch)) continue;
            if (hatch.energyContainer.getInputVoltage() > 0) input = hatch;
            else dynamos.add(hatch);
        }
        h.assertTrue(input != null && dynamos.size() == Tokamak.DYNAMOS,
                "the preview has an Energy Hatch and " + Tokamak.DYNAMOS + " Dynamo Hatches: " + dynamos.size());
        var feed = input.energyContainer;
        h.assertFalse(tokamak.lit(), "a new Tokamak is cold");
        // EN: The hatch feeds the charge for real; the test adds the rest instead of waiting minutes.
        // PT: O hatch alimenta a carga de verdade; o teste completa o resto em vez de esperar minutos.
        // ZH: 能源仓真实地为启动充能；测试直接补足其余部分，免去数分钟等待。
        // EN: EU every tick (D-438): the dynamos fill while the first cycle still runs, before its fluids.
        // PT: EU a cada tick (D-438): os dínamos enchem com o primeiro ciclo ainda rodando, antes dos fluidos.
        // ZH: 每 tick 产出 EU（D-438）：第一个周期仍在运行、流体尚未产出时动力仓就开始充能。
        var euDuringCycle = new java.util.concurrent.atomic.AtomicBoolean();
        h.onEachTick(() -> {
            feed.changeEnergy(feed.getEnergyCapacity() - feed.getEnergyStored());
            if (tokamak.startCharge() > 0 && !tokamak.lit()) tokamak.addStartChargeForTests(TokamakMachine.START_EU);
            var logic = tokamak.getRecipeLogic();
            if (logic.isWorking() && logic.getProgress() < TypeZeroRecipes.FUSION_TICKS - 1 &&
                    dynamos.stream().mapToLong(d -> d.energyContainer.getEnergyStored()).sum() > 0)
                euDuringCycle.set(true);
        });
        h.succeedWhen(() -> {
            if (!tokamak.lit()) {
                var dt = (GTRecipe) level.getServer().getRecipeManager()
                        .byKey(TypeOmegaMod.id("tokamak_fusion/deuterium_tritium")).orElse(null);
                var match = dt == null ? null : RecipeHelper.matchRecipe(tokamak, dt);
                h.fail("the plasma lights after the start-up charge (" + tokamak.startCharge() + " EU; formed " +
                        tokamak.isFormed() + ", logic " + tokamak.getRecipeLogic().getStatus() + " " +
                        tokamak.getRecipeLogic().getWaitingReason() + ", D-T " +
                        (match == null ? "missing" : match.isSuccess() + " " + match.reason()) + ", modifiers " +
                        (dt == null || tokamak.fullModifyRecipe(dt) != null ? "pass" : "refuse") + ")");
            }
            h.assertTrue(euDuringCycle.get(), "fusion EU reaches the dynamos during the cycle");
            var helium = ((FluidHatchPartMachine) MetaMachine.getMachine(level, at[4])).tank.getFluidInTank(0);
            var tritium = ((FluidHatchPartMachine) MetaMachine.getMachine(level, at[5])).tank.getFluidInTank(0);
            h.assertTrue(!helium.isEmpty() || !tritium.isEmpty(), "helium and bred tritium leave the chamber");
            h.assertTrue(com.typeomega.core.mega.typezero.FusionIgnition.ignited(level.getServer(),
                    tokamak.getOwnerUUID()), "a finished D-T cycle marks the owner's team as ignited (D-541)");
        });
    }
}
