package com.typeomega.core.integration.jade;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.common.MegaMachine;
import com.typeomega.core.mega.common.MegaShape;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * State of a megastructure in Jade: working, paused, out of its star system or idle with the reason, and the built
 * phases.
 */
public final class MegaStatusProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final MegaStatusProvider INSTANCE = new MegaStatusProvider();
    private static final String TAG = "TypeOmegaMega";

    private MegaStatusProvider() {}

    @Override
    public ResourceLocation getUid() {
        return TypeOmegaMod.id("mega_status");
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof MetaMachineBlockEntity entity) ||
                !(entity.getMetaMachine() instanceof MegaMachine mega) || !mega.isFormed())
            return;
        var tag = new CompoundTag();
        tag.putString("id", mega.getDefinition().getId().getPath());
        tag.putBoolean("running", mega.isRunning());
        tag.putBoolean("enabled", mega.isWorkingEnabled());
        tag.putBoolean("inPlace", mega.inPlace());
        tag.putInt("phases", mega.phases());
        tag.putString("blocked", mega.blocked());
        data.put(TAG, tag);
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (!accessor.getServerData().contains(TAG)) return;
        var tag = accessor.getServerData().getCompound(TAG);
        tooltip.add(state(tag));
        tooltip.add(Component.translatable("typeomega.jade.mega.phases",
                Component.literal(tag.getInt("phases") + "/" + MegaShape.PHASES).withStyle(ChatFormatting.AQUA))
                .withStyle(ChatFormatting.GRAY));
    }

    private static Component state(CompoundTag tag) {
        if (!tag.getBoolean("enabled"))
            return Component.translatable("typeomega.jade.mega.paused").withStyle(ChatFormatting.YELLOW);
        if (!tag.getBoolean("inPlace"))
            return Component.translatable("typeomega.jade.mega.not_in_place").withStyle(ChatFormatting.RED);
        if (tag.getBoolean("running"))
            return Component.translatable("typeomega.jade.mega.working").withStyle(ChatFormatting.GREEN);
        String blocked = tag.getString("blocked");
        // EN: Each megastructure already names its stop reasons for its own screen; Jade reuses those texts.
        // PT: Cada mega já nomeia os motivos de parada na própria tela; o Jade reaproveita esses textos.
        // ZH: 每个巨构已在自身界面中命名停机原因；Jade 复用这些文本。
        String key = "typeomega." + tag.getString("id") + ".ui.idle." + blocked;
        if (blocked.isEmpty() || !I18n.exists(key))
            return Component.translatable("typeomega.jade.mega.idle").withStyle(ChatFormatting.GOLD);
        return Component.translatable("typeomega.jade.mega.idle_reason", Component.translatable(key))
                .withStyle(ChatFormatting.GOLD);
    }
}
