package com.typeomega.core.mega.common.client.blackhole;

import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.client.event.RegisterShadersEvent;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.typeomega.core.TypeOmegaMod;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.io.IOException;

/**
 * A ray-traced black hole (D-525): the light bent round the horizon, the shadow, the photon ring and, when the hole has
 * one, its accretion disk with Doppler beaming. Ported from GTLAdditions' Heart of the Universe (Dragonators, used
 * under
 * LGPL-3.0 with permission); see {@code mega_black_hole.fsh} and THIRD_PARTY_LICENSES.md.
 */
public final class BlackHoleRenderer {

    // EN: Shadow radius of a Schwarzschild hole in its own units (RS = 1): the critical impact parameter, sqrt(27)/2.
    // The fx.json radius r0 is the shadow seen from afar, so it sets the blocks per model unit.
    // PT: Raio da sombra de um buraco de Schwarzschild nas unidades dele (RS = 1): o parâmetro de impacto crítico,
    // sqrt(27)/2. O r0 do fx.json é a sombra vista de longe, então define os blocos por unidade do modelo.
    // ZH: 史瓦西黑洞在自身单位下（RS = 1）的阴影半径：临界碰撞参数 sqrt(27)/2。fx.json 的 r0 是远处看到的阴影，因此决定每模型单位对应的方块数。
    static final float SHADOW = 2.598f;
    /** Proxy radius with no disk, model units: the photon ring and the glow round it fit inside. */
    static final float BARE_PROXY = 7f;

    @Nullable
    private static ShaderInstance shader;

    private BlackHoleRenderer() {}

    public static boolean ready() {
        return shader != null;
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), TypeOmegaMod.id("mega_black_hole"),
                DefaultVertexFormat.POSITION_TEX), s -> shader = s);
    }

    /**
     * Draws one hole. {@code centre} is its model matrix in view space without scale, turned so +Y is the disk's
     * normal; {@code shadow} the shadow radius and {@code diskIn}/{@code diskOut} the disk's radii in blocks (0: no
     * disk); {@code hot}/{@code cool} tint the disk.
     */
    public static boolean draw(VertexBuffer sphere, Matrix4f centre, Matrix4f projection, float time, float shadow,
                               float diskIn, float diskOut, float spin, float strength, float[] hot, float[] cool) {
        var sh = shader;
        if (sh == null || shadow <= 0) return false;
        float scale = shadow / SHADOW;
        float in = diskOut > 0 ? Math.max(diskIn / scale, 2.2f) : 0, out = diskOut > 0 ? diskOut / scale : 0;
        float proxy = Math.max(BARE_PROXY, out * 1.13f);
        float blocks = proxy * scale;
        sh.safeGetUniform("Time").set(time);
        sh.safeGetUniform("Hole").set(proxy, scale, spin, strength);
        sh.safeGetUniform("Disk").set(in, out, 0f, 0f);
        sh.safeGetUniform("ColorA").set(hot[0], hot[1], hot[2], 1f);
        sh.safeGetUniform("ColorB").set(cool[0], cool[1], cool[2], 1f);
        try {
            sphere.bind();
            sphere.drawWithShader(new Matrix4f(centre).scale(blocks), projection, sh);
        } finally {
            com.mojang.blaze3d.vertex.VertexBuffer.unbind();
        }
        return true;
    }
}
