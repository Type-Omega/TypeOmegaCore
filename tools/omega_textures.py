"""Draft textures for Omega casings and glasses (Stellaris-inspired & Type 0 megas).
Generated deterministically at 16x16 (with _ctm 32x32 LDLib sheets and _bloom emissive overlays where appropriate).
All textures are IA drafts for the author to review and replace.

    python3 tools/omega_textures.py [--force] [--preview DIR] [block ...]
"""
import json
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


def noise(x, y, salt=0):
    v = (x * 73856093) ^ (y * 19349663) ^ (salt * 83492791)
    return ((v >> 4) & 255) / 255.0


def mix(a, b, t):
    return (a.astype(float) * (1 - t) + b.astype(float) * t).astype(np.uint8)


def blank(color=None):
    img = np.zeros((16, 16, 4), np.uint8)
    if color is not None:
        img[:, :] = color
    return img


def frame(img, sides, outer, bevel, inner):
    for s in sides:
        for k, color in enumerate((outer, bevel, inner)):
            if s == "L":
                img[:, k] = color
            elif s == "R":
                img[:, 15 - k] = color
            elif s == "T":
                img[k, :] = color
            elif s == "B":
                img[15 - k, :] = color
    return img


def connected_sheet(make):
    sheet = np.zeros((32, 32, 4), np.uint8)
    for (qx, qy), sides in (((0, 0), ""), ((1, 0), "LR"), ((0, 1), "TB"), ((1, 1), "LRTB")):
        sheet[qy * 16:qy * 16 + 16, qx * 16:qx * 16 + 16] = make(sides)
    return sheet


def plates(pal, w, h, salt=3, accent=None):
    img = blank()
    for y in range(16):
        for x in range(16):
            px, py = x % w, y % h
            base = mix(pal[1], pal[2], 0.3 * noise(x, y, salt))
            if px == 0 or py == 0:
                base = pal[0]
            elif (px == 1 and py == 1) or (px == w - 1 and py == h - 1):
                base = pal[3]
            elif accent is not None and py == h - 1 and px in (w // 2 - 1, w // 2):
                base = accent
            img[y, x] = base
    return img


# --- Connected Casings ---

def omega_stellar_casing():
    # Sampled from Dyson/Stellar: dark charcoal/bronze with solar gold accent
    pal = [rgb("#111009"), rgb("#1c1b14"), rgb("#2c2a20"), rgb("#e5a93b")]
    return lambda sides: frame(plates(pal, 8, 8, salt=11, accent=pal[3]), sides, pal[0], pal[3], pal[2])


def omega_void_hull():
    # Sampled from Sparble/Hyperconstructs: deep void blue-black with cool steel bevel
    pal = [rgb("#080c14"), rgb("#121a28"), rgb("#1e2b40"), rgb("#5c7ea8")]
    return lambda sides: frame(plates(pal, 8, 4, salt=19), sides, pal[0], pal[3], pal[2])


def omega_hyper_alloy_casing():
    # Sampled from Nidavellir: dark slate-purple with cyan-emerald bevel
    pal = [rgb("#131118"), rgb("#222128"), rgb("#343340"), rgb("#4fd1b5")]
    return lambda sides: frame(plates(pal, 8, 8, salt=23, accent=pal[3]), sides, pal[0], pal[3], pal[2])


# --- Connected + Emissive Casings ---

def omega_dark_matter_casing():
    # Sampled from ACOT/Giga dark matter: deep indigo with glowing violet veins
    pal = [rgb("#0d0818"), rgb("#161028"), rgb("#241b3d"), rgb("#8073d6")]

    def make(sides):
        img = plates(pal, 8, 8, salt=29)
        return frame(img, sides, pal[0], pal[3], pal[2])

    bloom = blank()
    for i in range(4, 12):
        bloom[i, 7] = rgb("#8073d6")
        bloom[7, i] = rgb("#8073d6")
    bloom[7, 7] = rgb("#c8bfff")
    return make, bloom


# --- Connected Glass ---

def omega_hyperglass():
    # Sampled from ACOT/Sparble: translucent cyan-teal glass with dark opaque frame
    pal = [rgb("#0c2a3a", 145), rgb("#1c667f", 165), rgb("#66e6ff", 210)]
    dark = rgb("#081823")

    def make(sides):
        img = blank()
        for y in range(16):
            for x in range(16):
                c = mix(pal[0], pal[1], 0.5 * noise(x, y, 31))
                if (x + y) % 8 == 0 and 2 <= x <= 13 and 2 <= y <= 13:
                    c = pal[2]
                img[y, x] = c
        frame(img, sides, dark, rgb("#66e6ff"), rgb("#1c667f"))
        return img

    return make


# --- Emissive (non-CTM) Casings ---

def omega_stellar_coil():
    c0, c1 = rgb("#181210"), rgb("#2e201a")
    img = blank()
    bloom = blank()
    for y in range(16):
        for x in range(16):
            img[y, x] = mix(c0, c1, 0.4 * noise(x, y, 37))
            if x in (0, 15) or y in (0, 15):
                img[y, x] = rgb("#0e0a08")
            elif y in (4, 5, 10, 11):
                img[y, x] = rgb("#ff7a1a")
                bloom[y, x] = rgb("#ffb347") if y in (4, 10) else rgb("#ff7a1a")
    return img, bloom


def omega_photonic_casing():
    c0, c1 = rgb("#1e2630"), rgb("#364556")
    img = blank()
    bloom = blank()
    for y in range(16):
        for x in range(16):
            img[y, x] = mix(c0, c1, 0.4 * noise(x, y, 41))
            if x in (0, 15) or y in (0, 15):
                img[y, x] = rgb("#12171e")
            elif x in (7, 8) and 2 <= y <= 13:
                img[y, x] = rgb("#9be8ff")
                bloom[y, x] = rgb("#e6fbff")
    return img, bloom


def omega_matrioshka_computronium():
    c0, c1 = rgb("#201818"), rgb("#382828")
    img = blank()
    bloom = blank()
    for y in range(16):
        for x in range(16):
            img[y, x] = mix(c0, c1, 0.4 * noise(x, y, 43))
            if x in (0, 15) or y in (0, 15):
                img[y, x] = rgb("#120d0d")
            elif x % 4 == 2 and y % 4 == 2:
                img[y, x] = rgb("#ffd08a")
                bloom[y, x] = rgb("#ff9933")
    return img, bloom


# --- Flat (Type 0) Casings ---

def omega_substation_casing():
    pal = [rgb("#1a1e24"), rgb("#2c323b"), rgb("#404854"), rgb("#d9b23a")]
    img = plates(pal, 8, 8, salt=47)
    for x in range(1, 15):
        if x % 4 < 2:
            img[14, x] = pal[3]
    return img


def omega_tokamak_cryo_casing():
    pal = [rgb("#0e1c2a"), rgb("#183048"), rgb("#254a6e"), rgb("#7ec8f2")]
    return plates(pal, 8, 8, salt=53, accent=pal[3])


def omega_microwave_dish_casing():
    pal = [rgb("#4a525d"), rgb("#768290"), rgb("#9aa6b4"), rgb("#d8e0e8")]
    return plates(pal, 8, 8, salt=59)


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
        write_mcmeta(CASING_OUT, name + "_bloom", {"ldlib": {"emissive": True}, "shimmer": {"bloom": True}}, force)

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
        write_mcmeta(CASING_OUT, name + "_bloom", {"ldlib": {"emissive": True}, "shimmer": {"bloom": True}}, force)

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
