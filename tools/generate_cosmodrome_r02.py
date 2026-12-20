"""Bake the approved R02 authored Z-up cell file into GTCEu's LEFT, UP, FRONT ordering.

The constructed envelope is 48 × 93 × 43. The separate working clearance includes
the exhaust below the apron and the vehicle's full 28-block animated excursion.
Re-run from the Core tree; uses the proposal's .venv (NumPy and SciPy) and writes only cosmodrome.txt.
"""
import json
from itertools import product
import hashlib

import numpy as np
from scipy.spatial import cKDTree
from collections import Counter
from pathlib import Path

root = Path(__file__).resolve().parents[1]
source = root.parent / 'design/propostas/tipo0_r02/cosmodrome/cosmodrome_r02.json'
out = root / 'src/main/resources/data/typeomega/multiblock/typezero/cosmodrome.txt'
model = json.loads(source.read_text())
grid = {(x, y, z): c for x, y, z, c in model['cells']}
assert len(grid) == len(model['cells']) == 9968
assert model['ctrl'] == [0, -25, 1]
assert Counter(grid.values()) == dict(C=4260, J=6, K=1, O=1010, R=937, S=2062, U=1662, W=30)
for x, code in zip((-3, -2, -1, 1, 2, 3), 'IFEQHJ'):
    assert grid[x, -25, 1] == 'J'
    grid[x, -25, 1] = code

# Test static triangles against candidate unit voxels by all 13 separating axes.
# A contracted half-size ignores intended face/edge assembly contacts.
def touched(triangles):
    low = triangles.min(axis=(0, 1))
    high = triangles.max(axis=(0, 1))
    candidates = np.array(list(product(*(range(int(np.floor(a - .5)), int(np.ceil(b + .5)) + 1)
                                        for a, b in zip(low, high)))), dtype=int)
    tree = cKDTree(candidates)
    result = set()
    half = .5 - 1e-5
    for batch in np.array_split(triangles, max(1, (len(triangles) + 999) // 1000)):
        lo, hi = batch.min(1), batch.max(1)
        neighbours = tree.query_ball_point((lo + hi) / 2, ((hi - lo) / 2).max(1) + .5, p=np.inf)
        ti = np.repeat(np.arange(len(batch)), list(map(len, neighbours)))
        ci = np.array([c for row in neighbours for c in row], dtype=int)
        keep = ((lo[ti] < candidates[ci] + half) & (hi[ti] > candidates[ci] - half)).all(1)
        ci = ci[keep]
        rel = batch[ti[keep]] - candidates[ci, None, :]
        edges = rel - np.roll(rel, 1, axis=1)
        keep = np.ones(len(ci), dtype=bool)
        axes = [np.cross(edges[:, 0], edges[:, 1])]
        axes.extend(np.cross(edges[:, i], axis) for i in range(3) for axis in np.eye(3))
        for axis in axes:
            projections = (rel * axis[:, None, :]).sum(2)
            radius = abs(axis).sum(1) * half
            keep &= ((radius < 1e-14) |
                     ((projections.min(1) < radius) & (projections.max(1) > -radius)))
        result.update(map(tuple, candidates[ci[keep]].tolist()))
    return result

meshes = source.parent / 'producao/assets/typeomega/models/obj/cosmodrome'
fx = json.loads((meshes / 'fx.json').read_text())
static_air = set()
flight_radii = {}
for name, part in fx['parts'].items():
    path = meshes / (name + '.obj')
    assert hashlib.sha256(path.read_bytes()).hexdigest() == part['sha256'], path
    lines = path.read_text().splitlines()
    v = np.array([list(map(float, l.split()[1:])) for l in lines if l.startswith('v ')])
    faces = np.array([[int(i.split('/')[0]) - 1 for i in l.split()[1:]] for l in lines if l.startswith('f ')])
    assert len(faces) == part['triangles']
    if 'translation' in part:
        assert name in ('flame', 'vehicle') and all(t[:2] == [0, 0] for t in part['translation'])
        travel = [t[2] for t in part['translation'][part.get('visibleFrom', 1) - 1:]]
        for triangle in v[faces]:
            radius = np.linalg.norm(triangle[:, :2], axis=1).max()
            lo, hi = triangle[:, 2].min() + min(travel), triangle[:, 2].max() + max(travel)
            for layer in range(int(np.floor(lo - .5)) + 1, int(np.ceil(hi + .5))):
                if lo < layer + .5 - 1e-5 and hi > layer - .5 + 1e-5:
                    flight_radii[layer] = max(flight_radii.get(layer, 0.), radius)
    else:
        static_air.update(touched(v[faces]))
assert not static_air.intersection(grid)
assert (min(flight_radii), max(flight_radii)) == (-10, 98) and max(flight_radii.values()) < 4.85

def cell(x, y, z):
    # Protect even the hollow interior throughout the flight, not merely sampled surface frames.
    shaft = max(0, abs(x) - .5)**2 + max(0, abs(y) - .5)**2 < (flight_radii.get(z, 1e-5) - 1e-5)**2
    if shaft or (x, y, z) in static_air:
        assert (x, y, z) not in grid
        return 'A'
    return grid.get((x, y, z), '.')

header = ['# Cosmodrome R02 / physical 48x93x43; fit including shaft clearance 48x109x43.',
          '# K controller; C clean casing; S solid steel; W console; R steel pipe; O orange sheet; U white large sheet.',
          '# Facade I item import, F fluid import, E energy, Q item export, H maintenance, J reserve/clean.',
          '# A unobstructed well: authored z=-10..98; dot is unconstrained surrounding terrain.']
out.write_text('\n'.join(header) + '\n' + '\n\n'.join(
    '\n'.join(''.join(cell(x, y, z) for x in range(-23, 25)) for z in range(-10, 99))
    for y in range(17, -26, -1)) + '\n')
