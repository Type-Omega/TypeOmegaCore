package com.typeomega.core.processing.client;

import java.util.ArrayList;
import java.util.List;

final class FurnaceHeaters {

    record Point(float x, float y, float z) {}

    record Face(Point a, Point b, Point c, Point d, Point normal, int rgb, boolean filament) {}

    private static final float[] HEIGHTS = { 0.18f, 0.52f, 0.85f };
    private static final float[][] SECTION = {
            { -0.035f, 3.142f }, { 0.035f, 3.142f }, { 0.067f, 3.182f }, { 0.067f, 3.267f },
            { 0.041f, 3.317f }, { -0.041f, 3.317f }, { -0.067f, 3.267f }, { -0.067f, 3.182f },
    };
    static final List<Face> FACES = mesh();

    private FurnaceHeaters() {}

    private static List<Face> mesh() {
        var out = new ArrayList<Face>();
        for (int x : new int[] { 5, 6, 7, 9, 10, 11 }) {
            for (int y = 3; y <= 4; y++) {
                for (float row : HEIGHTS) rod(out, x, y + row);
            }
            // EN: The only block contacts are the two rear brackets seated on the inner floor and ceiling.
            // PT: Só as duas cantoneiras traseiras tocam os blocos, apoiadas no piso e no teto da câmara.
            // ZH: 只有两个后支架接触方块，支撑在内舱底面和顶面上。
            bracket(out, x + 0.23f, x + 0.30f);
            bracket(out, x + 0.70f, x + 0.77f);
        }
        return List.copyOf(out);
    }

    private static void rod(List<Face> out, int x, float y) {
        float left = x + 0.035f, right = x + 0.965f;
        for (int i = 0; i < SECTION.length; i++) {
            float[] p = SECTION[i], q = SECTION[(i + 1) % SECTION.length];
            float dy = q[0] - p[0], dz = q[1] - p[1];
            float length = (float) Math.sqrt(dy * dy + dz * dz);
            var normal = new Point(0, dz / length, -dy / length);
            int count = i == 0 ? 6 : 1;
            int rgb = switch (i) {
                case 0 -> 0x534844;
                case 1, 7 -> 0x7e6f62;
                case 2, 6 -> 0xa49b90;
                default -> 0x716761;
            };
            for (int k = 0; k < count; k++) {
                float a = left + (right - left) * k / count, b = left + (right - left) * (k + 1) / count;
                out.add(new Face(new Point(a, y + p[0], p[1]), new Point(a, y + q[0], q[1]),
                        new Point(b, y + q[0], q[1]), new Point(b, y + p[0], p[1]), normal, rgb, i == 0));
            }
            var middleA = new Point(left, y, 3.229f);
            var middleB = new Point(right, y, 3.229f);
            out.add(new Face(middleA, new Point(left, y + p[0], p[1]), new Point(left, y + q[0], q[1]),
                    middleA, new Point(-1, 0, 0), 0x776b60, false));
            out.add(new Face(middleB, new Point(right, y + q[0], q[1]), new Point(right, y + p[0], p[1]),
                    middleB, new Point(1, 0, 0), 0x776b60, false));
        }
    }

    private static void bracket(List<Face> out, float left, float right) {
        // The bracket meets the rod's back face, but is not drawn over any contacting patch.
        float y0 = 3, y1 = 5, z0 = 3.317f, z1 = 3.44f;
        int rgb = 0x77736d;
        out.add(new Face(new Point(left, y0, z1), new Point(left, y0, z0), new Point(left, y1, z0),
                new Point(left, y1, z1), new Point(-1, 0, 0), rgb, false));
        out.add(new Face(new Point(right, y0, z0), new Point(right, y0, z1), new Point(right, y1, z1),
                new Point(right, y1, z0), new Point(1, 0, 0), rgb, false));
        out.add(new Face(new Point(left, y0, z1), new Point(right, y0, z1), new Point(right, y1, z1),
                new Point(left, y1, z1), new Point(0, 0, 1), rgb, false));
        float y = y0;
        for (int cell = 3; cell <= 4; cell++) {
            for (float row : HEIGHTS) {
                bracketFront(out, left, right, y, cell + row - 0.041f, z0, rgb);
                y = cell + row + 0.041f;
            }
        }
        bracketFront(out, left, right, y, y1, z0, rgb);
    }

    private static void bracketFront(List<Face> out, float left, float right, float low, float high, float z, int rgb) {
        out.add(new Face(new Point(left, low, z), new Point(left, high, z), new Point(right, high, z),
                new Point(right, low, z), new Point(0, 0, -1), rgb, false));
    }
}
