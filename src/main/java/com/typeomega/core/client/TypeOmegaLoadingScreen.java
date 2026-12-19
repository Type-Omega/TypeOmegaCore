package com.typeomega.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import com.mojang.blaze3d.systems.RenderSystem;
import com.typeomega.core.TypeOmegaMod;

/**
 * // EN: Shared GTNH-style cosmic loading screen renderer used by both LoadingOverlay and ForgeLoadingOverlay.
 * // PT: Renderizador compartilhado da tela de carregamento cósmica estilo GTNH para LoadingOverlay e
 * ForgeLoadingOverlay.
 * // ZH: LoadingOverlay 与 ForgeLoadingOverlay 共用的 GTNH 风格宇宙加载界面渲染器。
 */
@OnlyIn(Dist.CLIENT)
public final class TypeOmegaLoadingScreen {

    private static final ResourceLocation TYPEOMEGA_LOGO = TypeOmegaMod.id("textures/logo.png");

    private TypeOmegaLoadingScreen() {}

    public static void draw(GuiGraphics gfx, Minecraft mc, float alpha, float progress) {
        int w = gfx.guiWidth();
        int h = gfx.guiHeight();
        int aByte = Math.round(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F);
        int bgTop = (aByte << 24) | 0x0A0D14;
        int bgBot = (aByte << 24) | 0x141B29;
        gfx.fillGradient(0, 0, w, h, bgTop, bgBot);

        RenderSystem.enableBlend();
        gfx.setColor(1.0F, 1.0F, 1.0F, alpha);
        int logoSize = Math.min(128, Math.min(w, h) / 3);
        int logoX = (w - logoSize) / 2;
        int logoY = h / 2 - logoSize + 10;
        gfx.blit(TYPEOMEGA_LOGO, logoX, logoY, 0, 0, logoSize, logoSize, logoSize, logoSize);
        gfx.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        int barW = Math.min(320, w - 60);
        int barH = 10;
        int barX = (w - barW) / 2;
        int barY = h / 2 + 34;
        int borderCol = (aByte << 24) | 0x334155;
        int trackCol = (aByte << 24) | 0x0F172A;
        int fillLeft = (aByte << 24) | 0x38BDF8;
        int fillRight = (aByte << 24) | 0x6366F1;
        gfx.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, borderCol);
        gfx.fill(barX, barY, barX + barW, barY + barH, trackCol);
        int fillW = Math.round(barW * Mth.clamp(progress, 0.0F, 1.0F));
        if (fillW > 0) {
            gfx.fillGradient(barX, barY, barX + fillW, barY + barH, fillLeft, fillRight);
        }

        if (aByte > 8) {
            int pct = Math.round(Mth.clamp(progress, 0.0F, 1.0F) * 100.0F);
            String label = "Type Omega  •  " + pct + "%";
            gfx.drawCenteredString(mc.font, label, w / 2, barY + 18, (aByte << 24) | 0xCBD5E1);
        }
    }
}
