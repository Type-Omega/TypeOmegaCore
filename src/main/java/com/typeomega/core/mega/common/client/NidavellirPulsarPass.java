package com.typeomega.core.mega.common.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.typeomega.core.TypeOmegaMod;
import com.typeomega.core.mega.nidavellir.NidavellirRegia;
import com.typeomega.lib.client.render.ShaderPackBridge;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

import java.io.IOException;

/** The Régia magnetar is one opaque TOM2 node, drawn instead of that node's generic surface pass. */
final class NidavellirPulsarPass {

    private static final net.minecraft.resources.ResourceLocation SURFACE = TypeOmegaMod
            .id("textures/mega/nidavellir_pulsar.png");
    @Nullable
    private static ShaderInstance shader;
    @Nullable
    private static AbstractTexture mipmappedTexture;
    private static int mipmappedTextureId = -1;

    private NidavellirPulsarPass() {}

    static void register(RegisterShadersEvent event) throws IOException {
        shader = null;
        mipmappedTexture = null;
        mipmappedTextureId = -1;
        if (!NidavellirRegia.present() || event.getResourceProvider().getResource(SURFACE).isEmpty()) return;
        event.registerShader(new ShaderInstance(event.getResourceProvider(), TypeOmegaMod.id("nidavellir_pulsar"),
                DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL), loaded -> shader = loaded);
    }

    static boolean canDraw(String shape) {
        return shader != null && shape.equals("nidavellir") && !ShaderPackBridge.shadowPass();
    }

    static void draw(Matrix4f modelView, Matrix4f projection, Matrix3f normal, float exposure, float phaseTime,
                     float load, Runnable geometry) {
        var activeShader = shader;
        if (activeShader == null) return;
        var texture = Minecraft.getInstance().getTextureManager().getTexture(SURFACE);
        int id = texture.getId();
        if (texture != mipmappedTexture || id != mipmappedTextureId) {
            GlStateManager._activeTexture(GL13.GL_TEXTURE0);
            GlStateManager._bindTexture(id);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 12);
            GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
            texture.setFilter(true, true);
            mipmappedTexture = texture;
            mipmappedTextureId = id;
        }
        activeShader.safeGetUniform("ModelViewMat").set(modelView);
        activeShader.safeGetUniform("ProjMat").set(projection);
        activeShader.safeGetUniform("NormalToWorld").set(normal);
        activeShader.safeGetUniform("Exposure").set(exposure);
        activeShader.safeGetUniform("PhaseTime").set(phaseTime);
        activeShader.safeGetUniform("Load").set(load);
        activeShader.setSampler("Sampler0", id);
        activeShader.apply();
        try {
            geometry.run();
        } finally {
            activeShader.clear();
        }
    }
}
