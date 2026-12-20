"""Bake four R01 authoring exports into the runtime's front-to-back aisles; needs NumPy.

Usage: python tools/import_plus_patterns.py <folder of the four approved machine exports>
No authoring paths, meshes, placeholder blocks or Python dependencies are used at game runtime.
"""
from pathlib import Path
import json
import struct
import sys

import numpy as np

ROOT = Path(__file__).resolve().parents[1]
DEST = ROOT / "src/main/resources/data/typeomega/multiblock/plus"
FAMILIES = ("processing_plus", "assembling_plus", "separating_plus", "mixing_plus")
# All port cells (except the controller) still accept exactly the same casing/abilities.
PORT_KEYS = {
    "processing_plus": "@iofemr",
    "assembling_plus": "CIUFEHB",
    "separating_plus": "@ifolemp",
    "mixing_plus": "@ijkouem",
}
PORT_ROLES = {
    "processing_plus": "@iofemr",  # spare casing: no fictitious mandatory fluid output
    "assembling_plus": "@ifoemr",
    "separating_plus": "@ifouemr",
    "mixing_plus": "@ifqouem",
}
NORMAL = {(-1,0,0): "east", (1,0,0): "west", (0,0,-1): "north", (0,0,1): "south"}
EPS = 2e-5  # positive-volume intersection, not a flush fastening face
XYZ = [0,2,1]


def obj_triangles(file):
    verts, tris = [], []
    for line in file.read_text().splitlines():
        if line.startswith("v "):
            verts.append(tuple(map(float, line.split()[1:4])))
        elif line.startswith("f "):
            face = [int(i.split("/")[0])-1 for i in line.split()[1:]]
            assert len(face) == 3 and min(face) >= 0
            tris.append(face)
    return np.asarray(verts)[:,XYZ][tris]


def export_meshes(folder):
    family = folder.name
    if family == "assembling_plus":
        data = (folder/"modelo/cabecote-montagem.glb").read_bytes()
        length = struct.unpack_from("<I", data, 12)[0]
        model = json.loads(data[20:20+length])
        blob = data[28+length:]

        def acc(idx):
            a = model["accessors"][idx]
            v = model["bufferViews"][a["bufferView"]]
            dt = np.dtype({5126:"<f4",5121:"u1",5123:"<u2",5125:"<u4"}[a["componentType"]])
            dim = {"VEC3":3,"SCALAR":1}[a["type"]]
            return np.ndarray((a["count"],dim), dt, blob, a.get("byteOffset",0)+v.get("byteOffset",0),
                              (v.get("byteStride",dim*dt.itemsize),dt.itemsize))

        motion = {}
        for clip in model["animations"]:
            for ch in clip["channels"]:
                sampler = clip["samplers"][ch["sampler"]]
                assert sampler["interpolation"]=="LINEAR" and ch["target"]["path"]=="translation"
                motion[ch["target"]["node"]] = acc(sampler["output"])*[1,1,-1]
        for idx, node in enumerate(model["nodes"]):
            assert not node.get("children") and "matrix" not in node
            x,y,z,w = node.get("rotation",[0,0,0,1])
            rot = np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],
                            [2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],
                            [2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
            for p in model["meshes"][node["mesh"]]["primitives"]:
                pos = acc(p["attributes"]["POSITION"])*node.get("scale",[1,1,1])
                p0 = (pos@rot.T)*[1,1,-1]+.5  # grid centers -> minimum voxel corner
                tri = p0[acc(p["indices"]).reshape(-1,3)]
                if idx in motion:
                    # Linearly interpolated translations stay within these continuous bounds.
                    offsets = motion[idx]
                    yield None, (tri.min(1)+offsets.min(0),tri.max(1)+offsets.max(0))
                else:
                    yield tri+np.array(node.get("translation",[0,0,0]))*[1,1,-1], None
        return
    if family=="processing_plus":
        for name in ["fixo","indicador","curso"]:
            tri = obj_triangles(folder/(name+".obj"))
            if name == "curso":
                yield None, (tri.min(1)-[0,.48,0],tri.max(1))
            else:
                yield tri,None
    elif family in ("mixing_plus","separating_plus"):
        if family=="mixing_plus":
            fixed,fluid,rotor = [folder/"modelo"/(s+".obj") for s in ("fixos","liquido","impulsor")]
            a,axis = np.array([4.5,0,3.5]),np.array([0,1.,0])
        else:
            fixed,fluid,rotor = [folder/"export"/(s+".obj") for s in ("fixo","amostra_peneiramento","rotor")]
            transforms=json.loads((folder/"export/transform.json").read_text())
            a,b = [np.array(transforms[k])[XYZ] for k in ("axis_start","axis_end")]
            axis=(b-a)/np.linalg.norm(b-a)
        yield obj_triangles(fixed),None
        yield obj_triangles(fluid),None
        # Per-triangle swept bounding boxes for a complete turn; enclose intermediate phases as well.
        v = obj_triangles(rotor)-a
        t = v@axis
        on_axis = a+t[:,:,None]*axis
        offsets = v-t[:,:,None]*axis
        radial = np.linalg.norm(offsets,axis=2).max(1)
        if family == "separating_plus":
            # At the midpoint pose, every point is at most the chord-length bound away
            # from its position anywhere in this interval. Test against enlarged boxes:
            # a continuous guarantee while avoiding the empty center of the trommel.
            steps = 48
            padding = 2*radial*np.sin(np.pi/(2*steps))
            tangent = np.cross(axis,offsets)
            for k in range(steps):
                angle=2*np.pi*k/steps
                mid=on_axis+offsets*np.cos(angle)+tangent*np.sin(angle)
                yield mid,(mid.min(1)-padding[:,None],mid.max(1)+padding[:,None],padding)
            return
        pa,pb = [a+v[:,None]*axis for v in (t.min(1),t.max(1))]
        rr=radial[:,None]*np.sqrt(np.maximum(0,1-axis*axis))
        yield None,(np.minimum(pa,pb)-rr,np.maximum(pa,pb)+rr)


def mark_surfaces(grid, folder):
    """Exact triangle SAT for fixed surfaces; conservative continuous hulls for moving pieces."""
    for tri,bounds in export_meshes(folder):
        lo,hi = (tri.min(1),tri.max(1)) if bounds is None else bounds[:2]
        padding = bounds[2] if bounds is not None and len(bounds)==3 else None
        # AABB broadphase: ignore mere contact with a voxel boundary.
        start=np.floor(lo.min(0)).astype(int); end=np.floor(hi.max(0)).astype(int)
        for rel in np.ndindex(tuple(end-start+1)):
            cell=start+rel
            which=np.flatnonzero(((hi>=cell+EPS)&(lo<=cell+1-EPS)).all(1))
            if not len(which):
                continue
            if tri is None and folder.name == "mixing_plus":
                # With a vertical rotor, use the swept radial discs rather than the
                # corners of their axis-aligned boxes (the vat sides are stepped).
                axis_xz=np.array([4.5,3.5])
                ixz=cell[[0,2]]
                gap=np.maximum(0,np.maximum(ixz+EPS-axis_xz,axis_xz-(ixz+1-EPS)))
                if np.linalg.norm(gap) > (hi[which,0]-axis_xz[0]).max():
                    continue
            if tri is not None:
                vs=tri[which]-(cell+.5)
                edge=np.roll(vs,-1,axis=1)-vs
                axes=np.concatenate([np.cross(edge[:,0],edge[:,1])[:,None,:],
                                     np.cross(edge[:,:,None,:],np.eye(3)[None,None,:,:]).reshape(-1,9,3)],axis=1)
                projs=np.einsum("nvc,nkc->nvk",vs,axes)
                half_size = .5-EPS if padding is None else .5-EPS+padding[which,None]
                half=half_size*np.abs(axes).sum(2)
                if not (((projs.min(1)<=half+1e-10)&(projs.max(1)>=-half-1e-10)).all(1)).any():
                    continue
            assert (cell>=0).all() and (cell<grid.shape).all(), (folder.name,"outside grid",cell)
            p=tuple(cell)
            assert grid[p] in (".","h"), (folder.name, "mesh would clash with",p,grid[p])
            grid[p]="h"


def write_layout(folder):
    family=folder.name; data=json.loads((folder/"grade.json").read_text())
    dims=next(data[k] for k in ("dims","dims_xyz","dimensions_xyz") if k in data)
    grid=np.full(dims,".",dtype="<U1")
    if "cells" in data:
        for x,y,z,sym in data["cells"]:
            assert grid[x,y,z]=="."
            grid[x,y,z]=sym
    else:
        grid[:]=np.array([[list(row) for row in layer] for layer in data["layers"]]).transpose((2,0,1))
    facings={}
    for src,role in zip(PORT_KEYS[family],PORT_ROLES[family],strict=True):
        port=data["ports"][src]
        at,normal=port[:2] if isinstance(port,list) else (port["xyz"],port["normal"])
        assert grid[tuple(at)]==src
        grid[tuple(at)]=role
        facings[role]=NORMAL[tuple(normal)]
    assert (grid=="@").sum()==1 and (grid!=".").sum()==sum(data["counts"].values())
    mark_surfaces(grid,folder)
    # rows per aisle bottom-up; JSON retained as text to make review of revisions possible
    aisles=[["".join(grid[:,y,z]) for y in range(dims[1])] for z in range(dims[2])]
    out='{"facings": '+json.dumps(facings,sort_keys=True)+',\n "aisles": [\n'
    out+=",\n".join("  "+json.dumps(rows) for rows in aisles)+"\n ]\n}\n"
    DEST.mkdir(parents=True,exist_ok=True)
    (DEST/(family+".json")).write_text(out)
    print(family, dims, "solid",int(np.count_nonzero(~np.isin(grid,[".","h"]))),
          "required air",int((grid=="h").sum()),"first h",np.argwhere(grid=="h")[0].tolist(),flush=True)


if __name__=="__main__":
    for name in FAMILIES:
        write_layout(Path(sys.argv[1])/name)
