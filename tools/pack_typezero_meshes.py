#!/usr/bin/env python3
"""Compile the three approved Tipo 0 OBJ atlases for Minecraft. Default: read-only, full roundtrip.
Pass --write to regenerate the packed streams, then run again without it to audit the actual outputs.
"""
import argparse
import gzip
import hashlib
import json
import struct
from pathlib import Path

CORE = Path(__file__).resolve().parents[1]
SOURCE = CORE.parent / "design/propostas/tipo0_r02"
DEST = CORE / "src/main/resources/assets/typeomega/models/tipo0"
# Minecraft DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL (28 bytes, little endian).
VERT = struct.Struct("<5f4B3bx")
HEADER = struct.Struct(">4sI32s")


def compile_verify(machine, write):
    src = SOURCE / machine / "producao/assets/typeomega/models/obj" / machine
    fx = json.loads((src / "fx.json").read_text())
    mats = list(fx["materials"].values())
    total = 0
    for name, part in fx["parts"].items():
        obj = (src / (name + ".obj")).read_bytes()
        digest = hashlib.sha256(obj).digest()
        assert digest.hex() == part["sha256"], name
        verts, normals, tex, faces = [], [], [], []
        for line in obj.splitlines():
            cols = line.split()
            if not cols:
                continue
            op = cols[0]
            if op == b"v":
                verts.append(tuple(map(float, cols[1:])))
            elif op == b"vn":
                normals.append(tuple(map(float, cols[1:])))
            elif op == b"vt":
                tex.append(tuple(map(float, cols[1:])))
            elif op == b"f":
                assert len(cols) == 4
                faces.extend(tuple(int(x)-1 for x in s.split(b"/")) for s in cols[1:])
        assert len(faces) == part["triangles"] * 3 and len(tex) == len(mats)
        path = DEST / machine / (name + ".mesh.gz")
        header = HEADER.pack(b"TZM1", len(faces), digest)
        def attributes(corner):
            v,t,n = corner
            assert 0 <= v < len(verts) and 0 <= n < len(normals) and 0 <= t < len(tex)
            mat = mats[t]
            return (*verts[v], *tex[t], round(255*mat[1]), round(255*min(1,mat[2]/16)), 255, 255,
                    *(max(-127,min(127,round(127*x))) for x in normals[n]))
        if write:
            path.parent.mkdir(parents=True, exist_ok=True)
            with path.open("wb") as raw, gzip.GzipFile(filename="", mode="wb", fileobj=raw, compresslevel=6, mtime=0) as out:
                out.write(header)
                out.write(b"".join(VERT.pack(*attributes(corner)) for corner in faces))
        with gzip.open(path, "rb") as source:
            assert source.read(len(header)) == header, path
            packed = source.read()
        assert len(packed) == len(faces)*VERT.size, name
        error = 0.0
        for corner, readback in zip(faces, VERT.iter_unpack(packed)):
            expected = attributes(corner)
            error = max(error, *(abs(a-b) for a,b in zip(expected[:5],readback[:5])))
            assert expected[5:] == readback[5:]
        assert error <= 1e-5, (name, error)
        total += len(faces)//3
        print(f"{machine}/{name}: {len(faces)//3:,} triangles, max XYZ/UV error {error:.3g}, {path.stat().st_size:,} B")
    return total


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--write", action="store_true")
    args = parser.parse_args()
    count = sum(compile_verify(m, args.write) for m in ("tokamak_hv","national_dispatch_center","cosmodrome"))
    print(f"All {count:,} triangles verified against approved OBJs.")
