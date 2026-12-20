"""Regenerate the National Dispatch Center R02 GT pattern and its working-air envelope.
Run from any working directory with Python 3, NumPy and SciPy. Only the final text
pattern is written; --check compares it without changing the checkout.
The JSON/SHA-verified OBJ exports are the sources of truth, never a preview PNG.
"""
import argparse
from collections import Counter
import hashlib
from itertools import product
from pathlib import Path
import json

import numpy as np
from scipy.spatial import cKDTree

# Contacts at a cell face are allowed; do not claim positive overlap from rounding at those faces.
EPSILON = 1e-5


def read_triangles(path):
    lines = path.read_text().splitlines()
    vertices = np.array([list(map(float, line.split()[1:])) for line in lines if line.startswith('v ')])
    faces = np.array([[int(field.split('/')[0]) - 1 for field in line.split()[1:]]
                      for line in lines if line.startswith('f ')])
    return vertices[faces]


def candidate_cells(low, high):
    axes = [range(int(np.floor(a - .5)), int(np.ceil(b + .5)) + 1) for a, b in zip(low, high)]
    return np.array(list(product(*axes)), dtype=float)


def surface_intersects_cell(triangles, centers):
    """Paired triangles and unit cubes; XYZ slab tests have already run in the broad phase."""
    tri = triangles - centers[:, None, :]
    edges = tri - np.roll(tri, 1, axis=1)
    hit = np.ones(len(tri), dtype=bool)
    axes = [np.cross(edges[:, 0], edges[:, 1])]
    axes.extend(np.cross(edges[:, i], axis) for i in range(3) for axis in np.eye(3))
    for axis in axes:
        projected = (axis[:, None, :] * tri).sum(2)
        radius = np.abs(axis).sum(1) * (.5 - EPSILON)
        hit &= ((radius < 1e-14) |
                ((projected.min(1) < radius) & (projected.max(1) > -radius)))
    return hit


def static_surface(triangles):
    grid = candidate_cells(triangles.min((0, 1)), triangles.max((0, 1)))
    tree = cKDTree(grid)
    result = set()
    for start in range(0, len(triangles), 1200):
        tri = triangles[start:start + 1200]
        low, high = tri.min(1), tri.max(1)
        candidates = tree.query_ball_point((low + high) / 2, ((high - low) / 2).max(1) + .5, p=np.inf)
        i = np.repeat(np.arange(len(candidates)), list(map(len, candidates)))
        j = np.array([index for row in candidates for index in row], dtype=int)
        intersection = ((low[i] < grid[j] + .5 - EPSILON) & (high[i] > grid[j] - .5 + EPSILON)).all(1)
        i, j = i[intersection], j[intersection]
        if len(i):
            hits = grid[np.unique(j[surface_intersects_cell(tri[i], grid[j])])]
            result.update(map(tuple, hits.astype(int).tolist()))
    return result


def rotating_atlas(triangles):
    """Continuous union: each z-band may contain a partially occupied annulus, never just 121 snapshots."""
    xy = triangles[:, :, :2]
    z_low, z_high = triangles[:, :, 2].min(1), triangles[:, :, 2].max(1)
    edges = np.roll(xy, -1, axis=1) - xy
    along = np.clip(-(xy * edges).sum(2) / np.maximum((edges * edges).sum(2), 1e-16), 0, 1)
    min_radius = np.linalg.norm(xy + along[:, :, None] * edges, axis=2).min(1)
    cross = edges[:, :, 1] * xy[:, :, 0] - edges[:, :, 0] * xy[:, :, 1]
    contains_axis = (np.abs(cross).max(1) > 1e-10) & (
        (cross >= -1e-12).all(1) | (cross <= 1e-12).all(1))
    min_radius[contains_axis] = 0
    max_radius = np.linalg.norm(xy, axis=2).max(1)
    reach = np.ceil(max_radius.max() + .5)
    grid = candidate_cells([-reach, -reach, z_low.min()], [reach, reach, z_high.max()])
    result = set()
    for z in np.unique(grid[:, 2]):
        band = (z_high > z - .5 + EPSILON) & (z_low < z + .5 - EPSILON)
        if not band.any():
            continue
        cells = grid[grid[:, 2] == z]
        near = np.linalg.norm(np.maximum(abs(cells[:, :2]) - .5, 0), axis=1)
        far = np.linalg.norm(abs(cells[:, :2]) + .5, axis=1)
        overlap = (far > min_radius[band].min() + EPSILON) & (near < max_radius[band].max() - EPSILON)
        result.update(map(tuple, cells[overlap].astype(int).tolist()))
    return result


def pulse_sweep(triangles, keys):
    """A conservative swept solid box for each actual segment of a tiny moving pulse."""
    result = set()
    for a, b in zip(keys, keys[1:]):
        if np.linalg.norm(b - a) > 3:
            continue  # Instant reset to source, not a segment flying backwards through the yard.
        low = np.minimum(a, b) + triangles.min((0, 1))
        high = np.maximum(a, b) + triangles.max((0, 1))
        cells = candidate_cells(low, high)
        overlaps = ((high > cells - .5 + EPSILON) & (low < cells + .5 - EPSILON)).all(1)
        result.update(map(tuple, cells[overlaps].astype(int).tolist()))
    return result


def bake():
    root = Path(__file__).resolve().parents[1]
    mid = 'national_dispatch_center'
    authored = root.parent / 'design' / 'propostas' / 'tipo0_r02' / mid
    folder = authored / 'producao/assets/typeomega/models/obj' / mid
    fx = json.loads((folder / 'fx.json').read_bytes())
    g = json.loads((authored / f'{mid}_r02.json').read_bytes())
    assert fx['controller'] == g['ctrl'] == [0,-27,1]
    solids = {(x,y,z):c for x,y,z,c in g['cells']}
    assert len(solids) == len(g['cells']) == 9035
    assert Counter(solids.values()) == dict(C=3862,S=1785,R=1340,A=1314,U=324,W=207,O=196,J=6,K=1)
    air = set()
    for name, part in fx['parts'].items():
        path = folder / (name + '.obj')
        assert hashlib.sha256(path.read_bytes()).hexdigest() == part['sha256']
        triangles = read_triangles(path)
        assert len(triangles) == part['triangles']
        if name.startswith('pulse'):
            swept = pulse_sweep(triangles, np.array(part['translation']))
        elif 'rotationZ' in part:
            swept = rotating_atlas(triangles)
        else:
            swept = static_surface(triangles)
        assert not swept & solids.keys(), f"{name} touches occupied cells"
        air.update(swept)
    assert len(air) == 3638 and sum(z > 21 for x,y,z in air) == 1210
    assert all(-27<=x<=27 and -27<=y<=20 and 0<=z<30 for x,y,z in air)
    for x,role in zip((-3,-2,-1,1), 'IEMQ'):
        assert solids[x,-27,1] == 'J'
        solids[x,-27,1] = role
    header = """# National Dispatch Center R02: 55x22x48 construction / 55x30x48 acceptance incl. overhead conductors.
# K controller. Facade from player left: I item in, E power, M maintenance, K, Q item out, J/J reserve.
# C clean stainless, S solid steel, A frostproof, R steel pipe, W mission console, O orange sheet, U large white sheet.
# ~ reserved working air (static meshes, turning atlas, travelling pulses); . unconstrained terrain.
# Author coordinates +X to player right, +Y toward back and +Z up; LEFT,UP,FRONT aisles run back to front.
"""
    def code(x,y,z):
        return solids.get((x,y,z), '~' if (x,y,z) in air else '.')
    contents = header + '\n\n'.join('\n'.join(''.join(code(x,y,z) for x in range(-27,28))
                      for z in range(30)) for y in range(20,-28,-1)) + '\n'
    dst = root / 'src/main/resources/data/typeomega/multiblock/typezero' / (mid + '.txt')
    return dst, contents

if __name__ == '__main__':
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument('--check', action='store_true')
    args = cli.parse_args()
    dst, contents = bake()
    if args.check:
        if dst.read_text() != contents:
            raise SystemExit(f'Pattern differs: {dst}')
    else:
        dst.write_text(contents)
    print('R02: 9035 occupied + 3638 reserved air, including 1210 overhead.')
