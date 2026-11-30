package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.subsidiary.SubsidiaryData;
import com.typeomega.core.subsidiary.SubsidiaryPackages;

import java.util.UUID;

/** The subsidiary mode is chosen once per team, and every package has its items in both modes (playtest 01). */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class SubsidiaryGameTests {

    private SubsidiaryGameTests() {}

    @GameTest(template = "qa_empty_5x5", timeoutTicks = 20)
    public static void modeIsChosenOnce(GameTestHelper h) {
        var data = SubsidiaryData.get(h.getLevel().getServer());
        UUID player = UUID.randomUUID();
        h.assertTrue(data.mode(player) == SubsidiaryData.Mode.NORMAL, "a team that never chose gets Normal");
        h.assertTrue(data.choose(player, SubsidiaryData.Mode.EASY), "the first choice is taken");
        h.assertTrue(!data.choose(player, SubsidiaryData.Mode.NORMAL), "the second choice is refused");
        h.assertTrue(data.mode(player) == SubsidiaryData.Mode.EASY, "the first choice holds");
        h.succeed();
    }

    @GameTest(template = "qa_empty_5x5", timeoutTicks = 20)
    public static void everyPackageHasItsItems(GameTestHelper h) {
        for (String name : SubsidiaryPackages.names()) {
            for (var mode : SubsidiaryData.Mode.values()) {
                var stacks = SubsidiaryPackages.stacks(name, mode);
                h.assertTrue(!stacks.isEmpty() && stacks.stream().noneMatch(s -> s.isEmpty()),
                        name + " / " + mode + " has a missing item");
            }
        }
        var prospector = SubsidiaryPackages.stacks("prospector", SubsidiaryData.Mode.NORMAL).get(0);
        h.assertTrue(prospector.getTag() != null && prospector.getTag().getLong("Charge") == 1_600_000L,
                "the HV prospector comes charged");
        h.assertTrue(SubsidiaryPackages.stacks("hand_tools", SubsidiaryData.Mode.EASY).get(0).getItem().toString()
                .contains("neutronium"), "Easy gives neutronium tools");
        h.succeed();
    }
}
