#!/usr/bin/env python3
"""Rebuild the exact three R03 Tokamak grids plus their conservative per-layer air envelope."""
import json
import math
import sys
from pathlib import Path

proposal = Path(sys.argv[1])   # .../design/propostas/tipo0_r02/tokamak_hv
output = Path(sys.argv[2])     # .../data/typeomega/multiblock/typezero/tokamak_hv.txt
stages = [{tuple(p[:3]): p[3] for p in json.loads((proposal / f"tokamak_hv_r03_{s}.json").read_text())["cells"]}
          for s in range(1, 4)]
assert stages[0].keys() == stages[1].keys() == stages[2].keys() and len(stages[0]) == 17839
groups = {"SCH": "1", "BCT": "2", "CXX": "3", "CCX": "4"}

def cross(a, b, c):
    return (b[0]-a[0])*(c[1]-a[1]) - (b[1]-a[1])*(c[0]-a[0])

def hull(points):
    def half(p):
        out = []
        for pt in p:
            while len(out) >= 2 and cross(out[-2], out[-1], pt) <= 0: out.pop()
            out.append(pt)
        return out[:-1]
    p = sorted(set(points))
    return half(p) + half(reversed(p)) if len(p) > 1 else p

slices = [{(x,y) for x,y,z in stages[0] if z == h} for h in range(30)]
radii = [0.0] * 30
base = proposal / "producao/assets/typeomega/models/obj/tokamak_hv"
for path in sorted(base.glob("*.obj")):
    verts = []
    for line in path.read_text().splitlines():
        if line.startswith("v "):
            verts.append(tuple(map(float, line.split()[1:4])))
        elif line.startswith("f "):
            tri = [verts[int(n.split("/")[0])-1] for n in line.split()[1:]]
            zmin, zmax = min(p[2] for p in tri), max(p[2] for p in tri)
            for h in range(max(0, math.ceil(zmin-.5)), min(29, math.floor(zmax+.5))+1):
                if path.stem == "plasma":
                    radii[h] = max(radii[h], *(math.hypot(x,y) for x,y,_ in tri))
                else:
                    slices[h].update((x,y) for x,y,_ in tri)
# A circumscribed polygon contains the continuously rotating plasma, not merely the sampled frames.
for h,r in enumerate(radii):
    if r:
        slices[h].update((r / math.cos(math.pi/64)*math.cos(i*math.tau/64),
                          r / math.cos(math.pi/64)*math.sin(i*math.tau/64)) for i in range(64))
# Plan-view hull per layer: include the chamber and space between its supports. Expand by half a cell
# to reserve even a face crossing a voxel without any vertex in it; unrelated exterior stays unconstrained.
hulls = [hull((x+dx,y+dy) for x,y in hull(s) for dx in [-.501,.501] for dy in [-.501,.501]) for s in slices]
air = [{(x,y) for x in range(-22,23) for y in range(-23,24)
        if poly and all(cross(p,poly[(i+1)%len(poly)],(x,y))>=0 for i,p in enumerate(poly))} for poly in hulls]
rows = ["# Tokamak R03: rear to front, floor to roof, author x increases to viewer right.",
        "# 1/2/3/4 = SCH, BCT, CXX, CCX stage substitutions. E = optional second startup hatch.",
        "# a..l = front service positions. . = reserved air; _ = unconstrained exterior.", ""]
for y in range(23, -24, -1):
    for z in range(30):
        row = []
        for x in range(-22, 23):
            p = x, y, z
            if p not in stages[0]:
                row.append("." if (x,y) in air[z] else "_")
                continue
            v = "".join(m[p] for m in stages)
            assert v in groups or len(set(v)) == 1
            ch = groups.get(v, v[0])
            if ch == "J": ch = "abcdefghijkl"[x+6 if x<0 else x+5]
            if p == (-7,-23,1):
                assert ch == "H"
                ch = "E"
            row.append(ch)
        rows.append("".join(row))
    rows.append("")
output.write_text("\n".join(rows))
