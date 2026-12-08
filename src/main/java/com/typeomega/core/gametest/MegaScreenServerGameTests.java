package com.typeomega.core.gametest;

import com.gregtechceu.gtceu.api.machine.IMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.mojang.authlib.GameProfile;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.TypeOmegaMegastructures;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Every megastructure screen mounts on the dedicated server: the server builds the same screen as the client to sync
 * it, and a painter lambda made there used to load a client class (GuiGraphics) and drop the player.
 */
@PrefixGameTestTemplate(false)
@GameTestHolder(TypeOmegaMod.MOD_ID)
public final class MegaScreenServerGameTests {

    private MegaScreenServerGameTests() {}

    @GameTest(template = "qa_empty_5x5", batch = "mega_screens", timeoutTicks = 200)
    public static void everyMegaScreenMountsOnTheServer(GameTestHelper h) {
        var player = FakePlayerFactory.get(h.getLevel(), new GameProfile(UUID.randomUUID(), "mega_screens"));
        BlockPos pos = new BlockPos(2, 2, 2);
        List<String> wrong = new ArrayList<>();
        int checked = 0, registered = 0;
        for (String name : TypeOmegaMegastructures.ALL) {
            if (!(GTRegistries.MACHINES.get(TypeOmegaMod.id(name)) instanceof MultiblockMachineDefinition def))
                continue;
            registered++;
            h.setBlock(pos, def.getBlock().defaultBlockState());
            try {
                var machine = ((IMachineBlockEntity) h.getBlockEntity(pos)).getMetaMachine();
                if (machine instanceof com.lowdragmc.lowdraglib.gui.modular.IUIHolder holder) {
                    if (holder.createUI(player) == null) wrong.add(name + ": no screen");
                    // Every mega has its own terminal, not GTNA's default original-multiblock window.
                    var declared = machine.getClass()
                            .getMethod("createUI", net.minecraft.world.entity.player.Player.class)
                            .getDeclaringClass();
                    if (!declared.getName().startsWith("com.typeomega.")) wrong.add(name + ": default screen");
                    checked++;
                }
            } catch (Throwable t) {
                wrong.add(name + ": " + t);
            }
            h.setBlock(pos, Blocks.AIR.defaultBlockState());
        }
        h.assertTrue(wrong.isEmpty(), "screens that fail on the server: " + wrong);
        // EN: CI compiles against GTNA without it at runtime, so no megastructure registers there; skip then.
        // PT: O CI compila contra o GTNA sem ele no runtime, então nenhuma mega é registrada lá; aí o teste passa.
        // ZH: CI 编译时依赖 GTNA 但运行时没有它，因此不会注册任何巨构；此时跳过。
        h.assertTrue(checked > 0 || registered == 0, "no megastructure screen was checked");
        h.succeed();
    }
}
