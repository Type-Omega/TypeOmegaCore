package com.typeomega.core.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

import com.typeomega.core.mega.TypeOmegaMegastructures;
import com.typeomega.core.mega.common.MegaShape;
import com.typeomega.core.mega.common.client.MegaMotion;
import com.typeomega.core.mega.nidavellir.NidavellirRegia;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Shape checks of the controller mount (D-445), from the data files alone: the controller cell and its 3x3 on a static
 * wall, no station, and the sweep of every moving track against the mount's box.
 */
final class MegaMountShapeRig {

    /** Blocks of clear space wanted between the mount's box and anything a moving piece reaches. */
    static final int MARGIN = 4;

    /** The megastructures whose controller moved into the structure (the pilot of D-445). */
    static final String[] PILOT = { TypeOmegaMegastructures.YGGDRASIL, TypeOmegaMegastructures.NIDAVELLIR,
            TypeOmegaMegastructures.STAR_LIFTER };

    /** Every megastructure with shape files whose controller sits on a mount (D-445). */
    static java.util.List<String> mounted() {
        var out = new java.util.ArrayList<String>();
        for (String name : TypeOmegaMegastructures.ALL)
            if (MegaShape.get(name) != null && MegaShape.get(name).hasMount()) out.add(name);
        return out;
    }

    /**
     * EN: megastructures whose controller the author placed bare on the structure, with no mount (2026-12-08/09).
     * PT: megas cujo controlador o autor pôs direto na estrutura, sem doca (2026-12-08/09).
     * ZH: 作者将控制器直接放在结构上、不设平台的巨构（2026-12-08/09）。
     */
    static java.util.List<String> bare() {
        var out = new java.util.ArrayList<String>();
        for (String name : TypeOmegaMegastructures.ALL)
            if (MegaShape.get(name) != null && !MegaShape.get(name).hasMount()) out.add(name);
        return out;
    }

    /** A bare controller: the ~ cell and its 8 hatch casings, attached to a static piece (no loose controller). */
    static void bareControllerOnStaticFace(GameTestHelper helper, String name) {
        var shape = MegaShape.get(name);
        helper.assertTrue(shape != null, name + " has its shape files");
        helper.assertTrue(shape.letter(shape.ck, shape.cj, shape.ci) == '~', name + ": the controller cell is ~");
        if (name.equals(TypeOmegaMegastructures.NIDAVELLIR) && NidavellirRegia.present()) {
            NidavellirRegiaGameTests.embeddedFace(helper, shape);
            return;
        }
        int hatches = 0, attached = 0;
        int[][] six = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        for (int dj = -1; dj <= 1; dj++)
            for (int dk = -1; dk <= 1; dk++) {
                int k = shape.ck + dk, j = shape.cj + dj;
                if ((dj != 0 || dk != 0) && shape.letter(k, j, shape.ci) == MegaShape.Part.HATCH) hatches++;
                for (int[] d : six) {
                    int x = k + d[0], y = j + d[1], z = shape.ci + d[2];
                    if (x < 0 || y < 0 || z < 0 || x >= shape.nx || y >= shape.ny || z >= shape.nz) continue;
                    char c = shape.letter(x, y, z);
                    var part = shape.part(c);
                    if (c != MegaShape.Part.HATCH && c != '~' && part != null && !part.moving()) attached++;
                }
            }
        helper.assertTrue(hatches == 8, name + ": the controller has its 8 hatch casings (" + hatches + ")");
        helper.assertTrue(attached > 0, name + ": the controller is attached to a static piece (no loose controller)");
    }

    private MegaMountShapeRig() {}

    /** The casings each pilot shape must use (D-445 M2); the first of each list is the controller's casing. */
    static final java.util.Map<String, String[]> CASINGS = java.util.Map.of(
            TypeOmegaMegastructures.YGGDRASIL, new String[] { "orchid_window_rim", "orchid_cell_frame",
                    "orchid_cell_glass", "giga_truss", "giga_lamp" },
            TypeOmegaMegastructures.NIDAVELLIR, new String[] { "forge_cobalt_plate", "terrace_rim_light",
                    "giga_truss", "giga_lamp" },
            TypeOmegaMegastructures.STAR_LIFTER, new String[] { "lifter_girdle_hull", "heated_hex_plate",
                    "giga_truss", "giga_lamp" });

    /** The shape uses its own casings, every one of them is a registered block, and the controller wears the first. */
    static void usesItsOwnCasings(GameTestHelper helper, String name) {
        var shape = MegaShape.get(name);
        helper.assertTrue(shape != null, name + " has its shape files");
        var used = new java.util.HashSet<String>();
        for (var part : shape.parts.values()) used.add(part.block());
        var casings = CASINGS.get(name);
        for (String id : casings) {
            var block = net.minecraftforge.registries.ForgeRegistries.BLOCKS
                    .getValue(new net.minecraft.resources.ResourceLocation("typeomega", id));
            helper.assertTrue(block != null && block != net.minecraft.world.level.block.Blocks.AIR,
                    id + " is a registered block");
            helper.assertTrue(used.contains("typeomega:" + id), name + " uses " + id);
        }
        helper.assertTrue(shape.controllerBlock().equals("typeomega:" + casings[0]),
                name + ": the controller's casing is " + casings[0] + ", not " + shape.controllerBlock());
    }

    static MegaShape shape(GameTestHelper helper, String name) {
        var shape = MegaShape.get(name);
        helper.assertTrue(shape != null, name + " has its shape files");
        helper.assertTrue(shape.hasMount(), name + " has a controller mount");
        return shape;
    }

    static void controllerOnStaticMount(GameTestHelper helper, String name) {
        var shape = shape(helper, name);
        helper.assertTrue(shape.letter(shape.ck, shape.cj, shape.ci) == '~', name + ": the controller cell is ~");
        helper.assertTrue(shape.part(MegaShape.Part.STATION) == null, name + " has no station letter");
        for (var part : shape.parts.values()) {
            helper.assertTrue(!part.ring().equals("station") && !part.ring().equals("bridge"),
                    name + " keeps no " + part.ring());
            if (part.mount() || part.letter() == MegaShape.Part.HATCH)
                helper.assertTrue(part.phase() == 1 && !part.moving(),
                        name + ": " + part.ring() + " is phase 1 and static");
        }
        // The 3x3 of hatch casings around the controller, all of the hatch letter.
        int hatches = 0;
        for (int dj = -1; dj <= 1; dj++)
            for (int dk = -1; dk <= 1; dk++)
                if ((dj != 0 || dk != 0) && shape.letter(shape.ck + dk, shape.cj + dj, shape.ci) ==
                        MegaShape.Part.HATCH)
                    hatches++;
        helper.assertTrue(hatches == 8, name + ": the controller has its 8 hatch casings (" + hatches + ")");
        // Nothing near the controller is a moving piece: the mount hangs from a static one.
        for (int di = -3; di <= 3; di++)
            for (int dj = -3; dj <= 3; dj++)
                for (int dk = -3; dk <= 3; dk++) {
                    int k = shape.ck + dk, j = shape.cj + dj, i = shape.ci + di;
                    if (k < 0 || j < 0 || i < 0 || k >= shape.nx || j >= shape.ny || i >= shape.nz) continue;
                    var part = shape.part(shape.letter(k, j, i));
                    helper.assertTrue(part == null || !part.moving(),
                            name + ": a moving piece (" + (part == null ? "" : part.ring()) +
                                    ") within 3 blocks of the controller");
                }
        // Phase 1 is required, so the structure forms with the mount and nothing of the later phases.
        int[] lo = { Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE }, hi = { -1, -1, -1 };
        mountBox(shape, lo, hi);
        helper.assertTrue(hi[2] - lo[2] >= 7 && hi[0] - lo[0] >= 6, name + ": the mount is at least 7 wide and 5 deep");
        // The mount is held by the structure: a mount or arm cell touches a static piece that is neither.
        int touching = 0;
        int[][] near = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        for (int i = 0; i < shape.nz; i++)
            for (int j = 0; j < shape.ny; j++)
                for (int k = 0; k < shape.nx; k++) {
                    var part = shape.part(shape.letter(k, j, i));
                    if (part == null || !(part.mount() || part.ring().equals("arm"))) continue;
                    for (int[] n : near) {
                        int a = k + n[0], b = j + n[1], c = i + n[2];
                        if (a < 0 || b < 0 || c < 0 || a >= shape.nx || b >= shape.ny || c >= shape.nz) continue;
                        var other = shape.part(shape.letter(a, b, c));
                        if (other != null && other.phase() == 1 && !other.moving() && !other.mount() &&
                                !other.ring().equals("arm") && other.letter() != MegaShape.Part.HATCH)
                            touching++;
                    }
                }
        helper.assertTrue(touching > 0, name + ": the mount touches the static structure (no loose piece)");
    }

    /** Bounding box (k, j, i) of the cells of the mount's pieces and the controller. */
    static void mountBox(MegaShape shape, int[] lo, int[] hi) {
        for (int i = 0; i < shape.nz; i++)
            for (int j = 0; j < shape.ny; j++)
                for (int k = 0; k < shape.nx; k++) {
                    char c = shape.letter(k, j, i);
                    var part = shape.part(c);
                    if (c != '~' && (part == null || !part.mount() && c != MegaShape.Part.HATCH)) continue;
                    int[] at = { k, j, i };
                    for (int a = 0; a < 3; a++) {
                        lo[a] = Math.min(lo[a], at[a]);
                        hi[a] = Math.max(hi[a], at[a]);
                    }
                }
    }

    /** Turns every cell of every moving track by the track's samples; none may come within {@link #MARGIN}. */
    static void sweepIsClear(GameTestHelper helper, String name) {
        var shape = shape(helper, name);
        var motion = MegaMotion.get(name);
        helper.assertTrue(motion != null, name + " has its tracks");
        int[] lo = { Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE }, hi = { -1, -1, -1 };
        mountBox(shape, lo, hi);
        float[] pivot = { shape.pivotX, shape.pivotY, shape.pivotZ };
        double gap = Double.MAX_VALUE;
        var q = new Quaternionf();
        var v = new Vector3f();
        for (var part : shape.parts.values()) {
            if (!part.moving()) continue;
            var track = motion.tracks.get(part.track());
            helper.assertTrue(track != null, name + ": track " + part.track() + " exists");
            int step = Math.max(1, track.samples().length / 60);
            for (int s = 0; s < track.samples().length; s += step) {
                var sample = track.samples()[s];
                q.set(sample[0], sample[1], sample[2], sample[3]);
                for (int i = 0; i < shape.nz; i++)
                    for (int j = 0; j < shape.ny; j++)
                        for (int k = 0; k < shape.nx; k++) {
                            if (shape.letter(k, j, i) != part.letter()) continue;
                            v.set(k - pivot[0], j - pivot[1], i - pivot[2]);
                            q.transform(v);
                            double x = v.x + sample[4] + pivot[0], y = v.y + sample[5] + pivot[1],
                                    z = v.z + sample[6] + pivot[2];
                            double d = Math.max(Math.max(lo[0] - x, x - hi[0]),
                                    Math.max(Math.max(lo[1] - y, y - hi[1]), Math.max(lo[2] - z, z - hi[2])));
                            gap = Math.min(gap, d);
                        }
            }
        }
        helper.assertTrue(gap >= MARGIN, name + ": a moving piece passes " + gap + " blocks from the mount (at least " +
                MARGIN + ")");
    }
}
