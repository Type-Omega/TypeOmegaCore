"""Draft textures for Omega casings, coil, and glass following pixelfx BLOCK_PIPELINE.md
and GTO/GTNA casing & animated bloom conventions:
- 2px chamfered bevels (outer, top-left light, bottom-right shadow, inner transition).
- Calm brushed-metal interior (2-4px horizontal streaks, 6-12 colors, zero #000000).
- Canonical GTCEu 2px rim + 4px diagonal conductor bands for omega_stellar_coil.
- Animated 8-frame vertical strips (16x128) for _bloom.png overlays with .mcmeta animation.
- 2px framed translucent glass with crisp 45-deg speculars for omega_hyperglass.

    python3 tools/omega_textures.py [--force] [--preview DIR] [block ...]
"""
import json
import math
import pathlib
import sys

import numpy as np
from PIL import Image, ImageDraw

ROOT = pathlib.Path(__file__).resolve().parents[1]
CASING_OUT = ROOT / "src/main/resources/assets/typeomega/textures/block/casing"
GLASS_OUT = ROOT / "src/main/resources/assets/typeomega/textures/block/glass"


def rgb(h, a=255):
    h = h.lstrip("#")
    return np.array([int(h[i:i + 2], 16) for i in (0, 2, 4)] + [a], dtype=np.uint8)


def mix(a, b, t):
    return (a.astype(float) * (1 - t) + b.astype(float) * t).astype(np.uint8)


def blank(color=None, h=16, w=16):
    img = np.zeros((h, w, 4), np.uint8)
    if color is not None:
        img[:, :] = color
    return img


def chamfer_frame(img, sides, outer, bevel_l, bevel_s, inner):
    """2px GTO/GTNA-style chamfered industrial frame."""
    if "T" in sides:
        img[0, :] = outer
        img[1, 1:15] = bevel_l
        img[2, 2:14] = inner
    if "L" in sides:
        img[:, 0] = outer
        img[1:15, 1] = bevel_l
        img[2:14, 2] = inner
    if "B" in sides:
        img[15, :] = outer
        img[14, 1:15] = bevel_s
        img[13, 2:14] = inner
    if "R" in sides:
        img[:, 15] = outer
        img[1:15, 14] = bevel_s
        img[2:14, 13] = inner
    return img


def add_rivets(img, sides, light, shadow):
    pts = []
    if "T" in sides and "L" in sides:
        pts.append((3, 3))
    if "T" in sides and "R" in sides:
        pts.append((12, 3))
    if "B" in sides and "L" in sides:
        pts.append((3, 12))
    if "B" in sides and "R" in sides:
        pts.append((12, 12))
    for x, y in pts:
        img[y, x] = light
        img[y + 1, x] = shadow
        img[y, x + 1] = shadow


def brushed_panel(mid, alt, seam, accent=None):
    """Calm brushed-metal interior with subtle 2-3px horizontal streaks and center seam."""
    img = blank(mid)
    for x in range(16):
        img[8, x] = seam
    for y in (4, 6, 10, 12):
        for x in range(4, 7):
            img[y, x] = alt
        for x in range(9, 12):
            img[y, x] = alt
    if accent is not None:
        img[7:9, 7:9] = accent
    return img


def connected_sheet(make):
    sheet = np.zeros((32, 32, 4), np.uint8)
    for (qx, qy), sides in (((0, 0), ""), ((1, 0), "LR"), ((0, 1), "TB"), ((1, 1), "LRTB")):
        sheet[qy * 16:qy * 16 + 16, qx * 16:qx * 16 + 16] = make(sides)
    return sheet


# --- Connected Casings ---

def omega_stellar_casing():
    outer = rgb("#12100b")
    inner = rgb("#1c1912")
    mid = rgb("#262219")
    alt = rgb("#2e291f")
    seam = rgb("#17140e")
    bevel_l = rgb("#d4a243")
    bevel_s = rgb("#6e521e")
    rivet_l = rgb("#f0c465")

    def make(sides):
        img = brushed_panel(mid, alt, seam, accent=bevel_l)
        chamfer_frame(img, sides, outer, bevel_l, bevel_s, inner)
        add_rivets(img, sides, rivet_l, outer)
        return img

    return make


def omega_void_hull():
    outer = rgb("#0a0e17")
    inner = rgb("#111929")
    mid = rgb("#182338")
    alt = rgb("#1f2e47")
    seam = rgb("#0e1421")
    bevel_l = rgb("#5c7ea8")
    bevel_s = rgb("#2a3d57")
    rivet_l = rgb("#82a6d4")

    def make(sides):
        img = brushed_panel(mid, alt, seam)
        chamfer_frame(img, sides, outer, bevel_l, bevel_s, inner)
        add_rivets(img, sides, rivet_l, outer)
        return img

    return make


def omega_hyper_alloy_casing():
    outer = rgb("#121017")
    inner = rgb("#1b1924")
    mid = rgb("#242230")
    alt = rgb("#2c2a3b")
    seam = rgb("#171520")
    bevel_l = rgb("#4fd1b5")
    bevel_s = rgb("#226658")
    rivet_l = rgb("#82ebd5")

    def make(sides):
        img = brushed_panel(mid, alt, seam, accent=bevel_l)
        chamfer_frame(img, sides, outer, bevel_l, bevel_s, inner)
        add_rivets(img, sides, rivet_l, outer)
        return img

    return make


# --- Connected + Animated Emissive Casings ---

def omega_dark_matter_casing():
    outer = rgb("#0c0817")
    inner = rgb("#140f24")
    mid = rgb("#1d1633")
    alt = rgb("#251c40")
    seam = rgb("#110c1f")
    bevel_l = rgb("#786bc9")
    bevel_s = rgb("#3a3266")
    rivet_l = rgb("#a497f0")

    def make(sides):
        img = brushed_panel(mid, alt, seam)
        for i in range(5, 11):
            img[i, 7] = outer
            img[7, i] = outer
        chamfer_frame(img, sides, outer, bevel_l, bevel_s, inner)
        add_rivets(img, sides, rivet_l, outer)
        return img

    # 8-frame animated bloom strip (16x128)
    bloom = blank(h=16 * 8, w=16)
    c_dim = rgb("#5a4eb0")
    c_hi = rgb("#d2c9ff")
    for f in range(8):
        t = 0.5 + 0.5 * math.sin(2 * math.pi * f / 8)
        c = mix(c_dim, c_hi, t)
        y0 = f * 16
        for i in range(5, 11):
            bloom[y0 + i, 7] = c
            bloom[y0 + 7, i] = c
        bloom[y0 + 7, 7] = c_hi
    return make, bloom


# --- Connected Glass ---

def omega_hyperglass():
    outer = rgb("#0b222e")
    bevel_l = rgb("#52d6ed")
    bevel_s = rgb("#18485c")
    inner = rgb("#103242")
    pane = rgb("#2aa4c4", 72)
    glint = rgb("#e6fcff", 195)

    def make(sides):
        img = blank(pane)
        for k in range(3):
            img[3 + k, 5 - k] = glint
        img[11, 12] = glint
        img[12, 11] = glint
        chamfer_frame(img, sides, outer, bevel_l, bevel_s, inner)
        return img

    return make


# --- Canonical GTCEu Heating Coil + Animated Bloom ---

def omega_stellar_coil():
    rim_o = rgb("#1b1e24")
    rim_l = rgb("#6a6e78")
    rim_m = rgb("#3b3f47")
    rim_s = rgb("#282b33")
    wire_d = rgb("#8c3b12")
    wire_m = rgb("#d96b1e")
    wire_l = rgb("#ffb347")

    img = blank(rim_m)
    for y in range(16):
        for x in range(16):
            if x in (0, 1, 14, 15) or y in (0, 1, 14, 15):
                if x == 0 or y == 0:
                    img[y, x] = rim_l
                elif x == 15 or y == 15:
                    img[y, x] = rim_o
                else:
                    img[y, x] = rim_s if (x == 14 or y == 14) else rim_m
            else:
                band = (x + y) % 6
                img[y, x] = wire_l if band in (0, 1) else (wire_m if band in (2, 3) else wire_d)

    bloom = blank(h=16 * 8, w=16)
    for f in range(8):
        t = 0.5 + 0.5 * math.sin(2 * math.pi * f / 8)
        c_hi = mix(wire_m, rgb("#ffe099"), t)
        y0 = f * 16
        for y in range(2, 14):
            for x in range(2, 14):
                if (x + y) % 6 in (0, 1):
                    bloom[y0 + y, x] = c_hi
    return img, bloom


# --- Emissive (non-CTM) Casings with Animated Bloom ---

def omega_photonic_casing():
    outer = rgb("#141a24")
    inner = rgb("#212a36")
    mid = rgb("#2e3a4a")
    alt = rgb("#384759")
    seam = rgb("#1c2430")
    bevel_l = rgb("#8ad8f0")
    bevel_s = rgb("#38657a")

    img = brushed_panel(mid, alt, seam)
    for y in range(4, 12):
        img[y, 7:9] = rgb("#4eb8d9")
    chamfer_frame(img, "LRTB", outer, bevel_l, bevel_s, inner)
    add_rivets(img, "LRTB", bevel_l, outer)

    bloom = blank(h=16 * 8, w=16)
    for f in range(8):
        t = 0.5 + 0.5 * math.sin(2 * math.pi * f / 8)
        c = mix(rgb("#66d9ff"), rgb("#ffffff"), t)
        y0 = f * 16
        for y in range(4, 12):
            bloom[y0 + y, 7:9] = c
    return img, bloom


def omega_matrioshka_computronium():
    outer = rgb("#171010")
    inner = rgb("#241919")
    mid = rgb("#332424")
    alt = rgb("#3d2c2c")
    seam = rgb("#211717")
    bevel_l = rgb("#d98b48")
    bevel_s = rgb("#6e421e")

    img = brushed_panel(mid, alt, seam)
    for y in (4, 11):
        for x in (4, 11):
            img[y, x] = rgb("#ffb347")
    chamfer_frame(img, "LRTB", outer, bevel_l, bevel_s, inner)

    bloom = blank(h=16 * 8, w=16)
    for f in range(8):
        t = 0.5 + 0.5 * math.sin(2 * math.pi * f / 8)
        c = mix(rgb("#ff8822"), rgb("#ffe6a3"), t)
        y0 = f * 16
        for y in (4, 11):
            for x in (4, 11):
                bloom[y0 + y, x] = c
    return img, bloom


# --- Flat (Type 0) Casings ---

def omega_substation_casing():
    outer = rgb("#16191f")
    inner = rgb("#22262e")
    mid = rgb("#323842")
    alt = rgb("#3c434f")
    seam = rgb("#262b33")
    bevel_l = rgb("#6c7687")
    bevel_s = rgb("#252a33")
    warn = rgb("#d9b23a")

    img = brushed_panel(mid, alt, seam)
    for x in range(3, 13):
        if (x // 2) % 2 == 0:
            img[12, x] = warn
    chamfer_frame(img, "LRTB", outer, bevel_l, bevel_s, inner)
    add_rivets(img, "LRTB", bevel_l, outer)
    return img


def omega_tokamak_cryo_casing():
    outer = rgb("#0b1621")
    inner = rgb("#122436")
    mid = rgb("#1b3652")
    alt = rgb("#234569")
    seam = rgb("#14293d")
    bevel_l = rgb("#7ec8f2")
    bevel_s = rgb("#2a5375")

    img = brushed_panel(mid, alt, seam, accent=bevel_l)
    chamfer_frame(img, "LRTB", outer, bevel_l, bevel_s, inner)
    add_rivets(img, "LRTB", bevel_l, outer)
    return img


def omega_microwave_dish_casing():
    outer = rgb("#38404a")
    inner = rgb("#56606b")
    mid = rgb("#798594")
    alt = rgb("#8895a6")
    seam = rgb("#636e7a")
    bevel_l = rgb("#c8d3de")
    bevel_s = rgb("#4a535e")

    img = brushed_panel(mid, alt, seam)
    chamfer_frame(img, "LRTB", outer, bevel_l, bevel_s, inner)
    add_rivets(img, "LRTB", bevel_l, outer)
    return img


CONNECTED_CASINGS = {
    "omega_stellar_casing": omega_stellar_casing,
    "omega_void_hull": omega_void_hull,
    "omega_hyper_alloy_casing": omega_hyper_alloy_casing,
}
CONNECTED_GLOW_CASINGS = {
    "omega_dark_matter_casing": omega_dark_matter_casing,
}
CONNECTED_GLASS = {
    "omega_hyperglass": omega_hyperglass,
}
GLOWING_CASINGS = {
    "omega_stellar_coil": omega_stellar_coil,
    "omega_photonic_casing": omega_photonic_casing,
    "omega_matrioshka_computronium": omega_matrioshka_computronium,
}
FLAT_CASINGS = {
    "omega_substation_casing": omega_substation_casing,
    "omega_tokamak_cryo_casing": omega_tokamak_cryo_casing,
    "omega_microwave_dish_casing": omega_microwave_dish_casing,
}


def save(out_dir, name, array, force):
    out_dir.mkdir(parents=True, exist_ok=True)
    path = out_dir / name
    if path.exists() and not force:
        print("keeps", path.relative_to(ROOT))
        return False
    Image.fromarray(array, "RGBA").save(path)
    print("wrote", path.relative_to(ROOT))
    return True


def write_mcmeta(out_dir, name, meta, force):
    path = out_dir / (name + ".png.mcmeta")
    if path.exists() and not force:
        return
    path.write_text(json.dumps(meta, indent=4) + "\n", encoding="utf-8")


def generate_previews(preview_dir, tiles):
    preview_dir.mkdir(parents=True, exist_ok=True)
    for name, arr in tiles:
        im = Image.fromarray(arr, "RGBA").resize((128, 128), Image.NEAREST)
        im.save(preview_dir / f"{name}_8x.png")
        tiled = np.tile(arr, (3, 3, 1))
        Image.fromarray(tiled, "RGBA").resize((192, 192), Image.NEAREST).save(preview_dir / f"{name}_3x3.png")

    cols = 4
    rows = (len(tiles) + cols - 1) // cols
    pad, cell, label_h = 16, 128, 24
    sheet = Image.new("RGBA", (cols * (cell + pad) + pad, rows * (cell + label_h + pad) + pad), (24, 26, 32, 255))
    draw = ImageDraw.Draw(sheet)
    for idx, (name, arr) in enumerate(tiles):
        r, c = divmod(idx, cols)
        x = pad + c * (cell + pad)
        y = pad + r * (cell + label_h + pad)
        im = Image.fromarray(arr, "RGBA").resize((cell, cell), Image.NEAREST)
        sheet.paste(im, (x, y), im)
        draw.text((x, y + cell + 4), name, fill=(230, 235, 245, 255))
    sheet.save(preview_dir / "contact_sheet.png")
    print("wrote", preview_dir / "contact_sheet.png")


def main(argv):
    force = "--force" in argv
    preview_dir = None
    if "--preview" in argv:
        idx = argv.index("--preview")
        preview_dir = pathlib.Path(argv[idx + 1])
        argv = argv[:idx] + argv[idx + 2:]
    only = [a for a in argv if not a.startswith("--")]

    bloom_meta = {
        "animation": {"frametime": 3, "interpolate": True},
        "ldlib": {"emissive": True},
        "shimmer": {"bloom": True},
    }

    tiles = []
    for name, factory in CONNECTED_CASINGS.items():
        if only and name not in only:
            continue
        make = factory()
        tile = make("LRTB")
        tiles.append((name, tile))
        save(CASING_OUT, name + ".png", tile, force)
        save(CASING_OUT, name + "_ctm.png", connected_sheet(make), force)
        write_mcmeta(CASING_OUT, name, {"ldlib": {"connection": "typeomega:block/casing/" + name + "_ctm"}}, force)

    for name, factory in CONNECTED_GLOW_CASINGS.items():
        if only and name not in only:
            continue
        make, bloom = factory()
        tile = make("LRTB")
        tiles.append((name, tile))
        save(CASING_OUT, name + ".png", tile, force)
        save(CASING_OUT, name + "_ctm.png", connected_sheet(make), force)
        write_mcmeta(CASING_OUT, name, {"ldlib": {"connection": "typeomega:block/casing/" + name + "_ctm"}}, force)
        save(CASING_OUT, name + "_bloom.png", bloom, force)
        write_mcmeta(CASING_OUT, name + "_bloom", bloom_meta, force)

    for name, factory in CONNECTED_GLASS.items():
        if only and name not in only:
            continue
        make = factory()
        tile = make("LRTB")
        tiles.append((name, tile))
        save(GLASS_OUT, name + ".png", tile, force)
        save(GLASS_OUT, name + "_ctm.png", connected_sheet(make), force)
        write_mcmeta(GLASS_OUT, name, {"ldlib": {"connection": "typeomega:block/glass/" + name + "_ctm"}}, force)

    for name, factory in GLOWING_CASINGS.items():
        if only and name not in only:
            continue
        base, bloom = factory()
        tiles.append((name, base))
        save(CASING_OUT, name + ".png", base, force)
        save(CASING_OUT, name + "_bloom.png", bloom, force)
        write_mcmeta(CASING_OUT, name + "_bloom", bloom_meta, force)

    for name, factory in FLAT_CASINGS.items():
        if only and name not in only:
            continue
        tile = factory()
        tiles.append((name, tile))
        save(CASING_OUT, name + ".png", tile, force)

    if preview_dir is not None:
        generate_previews(preview_dir, tiles)


if __name__ == "__main__":
    main(sys.argv[1:])
