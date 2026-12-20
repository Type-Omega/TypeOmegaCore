package com.typeomega.core.processing.client;

import java.util.ArrayList;
import java.util.List;

import static com.typeomega.core.processing.client.FurnaceHeaters.Face;
import static com.typeomega.core.processing.client.FurnaceHeaters.Point;

final class FurnaceDucts {

    private static final float[] RUN = { 2.0f, 2.32f, 2.92f, 4.05f, 5.0f };
    private static final float[] RISE = { 5.68f, 5.72f, 6.23f, 6.24f, 6.24f };
    private static final float[] SLOPE = { 0.0f, 0.28f, 0.08f, 0.0f, 0.0f };
    private static final int SIDES = 8;
    private static final int STEPS = 5;

    record Duct(List<Face> faces, List<Point> clearance) {}

    static final List<Duct> DUCTS = mesh();

    private FurnaceDucts() {}

    private static List<Duct> mesh() {
        var ducts = new ArrayList<Duct>(4);
        for (boolean mirror : new boolean[] { false, true }) {
            for (float z : new float[] { 3.26f, 4.73f }) {
                var faces = new ArrayList<Face>(160);
                Ring before = ring(mirror, z, 0, 0);
                for (int i = 0; i < RUN.length - 1; i++) {
                    for (int sample = 1; sample <= STEPS; sample++) {
                        Ring after = ring(mirror, z, i, sample / (float) STEPS);
                        for (int side = 0; side < SIDES; side++) {
                            int next = (side + 1) % SIDES;
                            float angle = ((side + 0.5f) / SIDES) * (float) (2 * Math.PI);
                            float a = (float) Math.cos(angle), b = (float) Math.sin(angle);
                            var n = new Point(a * (before.nx + after.nx) * 0.5f,
                                    a * (before.ny + after.ny) * 0.5f, b);
                            int color = i == 0 && sample == 1 || i == RUN.length - 2 && sample == STEPS ?
                                    0x928476 : 0x72665d;
                            faces.add(new Face(before.points[side], after.points[side], after.points[next],
                                    before.points[next], n, color, false));
                        }
                        before = after;
                    }
                }
                // EN: These four cells are free in the block pattern; wiring can hide only the affected duct.
                // PT: Estas quatro células são livres no pattern; cabos escondem só o duto afetado.
                // ZH: 这四格不受结构判定；布线只会隐藏对应导管。
                ducts.add(new Duct(List.copyOf(faces), List.of(
                        cell(2, 5, z, mirror), cell(2, 6, z, mirror),
                        cell(3, 6, z, mirror), cell(4, 6, z, mirror))));
            }
        }
        return List.copyOf(ducts);
    }

    private static Point cell(int x, int y, float z, boolean mirror) {
        return new Point((mirror ? 16 - x : x) + 0.5f, y + 0.5f, (int) z + 0.5f);
    }

    private static Ring ring(boolean mirror, float z, int i, float t) {
        float span = RUN[i + 1] - RUN[i];
        float x = RUN[i] + span * t;
        float t2 = t * t, t3 = t2 * t;
        float y0 = RISE[i], y1 = RISE[i + 1], m0 = SLOPE[i] * span, m1 = SLOPE[i + 1] * span;
        float y = (2 * t3 - 3 * t2 + 1) * y0 + (t3 - 2 * t2 + t) * m0 +
                (-2 * t3 + 3 * t2) * y1 + (t3 - t2) * m1;
        float dy = ((6 * t2 - 6 * t) * y0 + (3 * t2 - 4 * t + 1) * m0 +
                (-6 * t2 + 6 * t) * y1 + (3 * t2 - 2 * t) * m1) / span;
        float ny = 1.0f / (float) Math.sqrt(1 + dy * dy);
        float nx = -dy * ny;
        float radius = Math.min(x - RUN[0], RUN[RUN.length - 1] - x) < 0.07f ? 0.117f : 0.075f;
        if (mirror) {
            x = 17 - x;
            nx = -nx;
        }
        Point[] vertices = new Point[SIDES];
        for (int k = 0; k < SIDES; k++) {
            float angle = ((float) k / SIDES) * (float) (2 * Math.PI);
            float a = radius * (float) Math.cos(angle), b = radius * (float) Math.sin(angle);
            vertices[k] = new Point(x + a * nx, y + a * ny, z + b);
        }
        return new Ring(vertices, nx, ny);
    }

    private record Ring(Point[] points, float nx, float ny) {}
}
