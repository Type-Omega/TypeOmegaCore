package com.typeomega.core.mega.common.ui;

import com.lowdragmc.lowdraglib.gui.texture.TransformTexture;

import net.minecraft.client.gui.GuiGraphics;

import com.typeomega.core.mega.common.client.MegaArt;

import java.util.function.DoubleSupplier;

/** A star of the given temperature, as a texture for the centre of a structure view; nothing when it is 0 K. */
public final class StarTexture extends TransformTexture {

    private final DoubleSupplier kelvin;

    public StarTexture(DoubleSupplier kelvin) {
        this.kelvin = kelvin;
    }

    @Override
    protected void drawInternal(GuiGraphics g, int mouseX, int mouseY, float x, float y, int width, int height) {
        double k = kelvin.getAsDouble();
        if (k <= 0) return;
        MegaArt.star(g, Math.round(x + width / 2f), Math.round(y + height / 2f), Math.max(3, width / 2), k);
    }
}
