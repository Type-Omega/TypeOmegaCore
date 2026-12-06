"""Draft textures for Omega casings, coil, and glass following pixelfx BLOCK_PIPELINE.md:
- Casings: 8-16 colors, zero #000000, top-left bevel (TL_V > BR_V), calm brushed/paneled interior, optional rivets.
- Coil: canonical GTCEu 2px metallic rim + 4px diagonal conductor bands + _bloom.
- Glass: 4-6 colors, 1-2px frame, ultra-calm translucent pane (alpha 65-85), crisp 45-deg specular glints.
- Generates 16x16 tiles, 32x32 _ctm sheets, _bloom overlays, 8x previews, 3x3 tiled previews, and contact_sheet.png.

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


def blank(color=None):
    img = np.zeros((16, 16, 4), np.uint8)
    if color is not None:
        img[:, :] = color
    return img


def apply_bevel(img, sides, light, mid, shadow):
    """1px top-left light bevel, 1px bottom-right cool shadow, mitered corners."""
    if "T" in sides:
        img[0, :] = light
    if "L" in sides:
        img[:, 0] = light
    if "B" in sides:
        img[15, :] = shadow
    if "R" in sides:
        img[:, 15] = shadow
    # Mitered corners
    if "T" in sides and "L" in sides:
        img[0, 0] = light
    if "B" in sides and "R" in sides:
        img[15, 15] = shadow
    if "T" in sides and "R" in sides:
        img[0, 15] = mid
    if "B" in sides and "L" in sides:
        img[15, 0] = mid
    return img


def add_rivets(img, sides, light, shadow):
    """Crisp 1x1 corner rivets inset 2px from connected/outer edges."""
    pts = []
    if "T" in sides and "L" in sides:
        pts.append((2, 2))
    if "T" in sides and "R" in sides:
        pts.append((13, 2))
    if "B" in sides and "L" in sides:
        pts.append((2, 13))
    if "B" in sides and "R" in sides:
        pts.append((13, 13))
    for x, y in pts:
        img[y, x] = light
        if x + 1 < 15 and y + 1 < 15:
            img[y + 1, x + 1] = shadow


def calm_panel(base_mid, base_alt, seam, accent=None, brushed=True):
    """Calm 16x16 interior with 2-3 close midtones and subtle 2-3px brushed streaks."""
    img = blank(base_mid)
    # Subtle horizontal/vertical panel seams at 8x8
    for i in range(16):
        img[8, i] = seam
        img[i, 8] = seam
    if brushed:
        for y in (3, 4, 11, 12):
            for x in range(3, 6):
                img[y, x] = base_alt
            for x in range(10, 13):
                img[y, x] = base_alt
    if accent is not None:
        img[7, 7] = accent
        img[7, 8] = accent
        img[8, 7] = accent
        img[8, 8] = accent
    return img


def connected_sheet(make):
    sheet = np.zeros((32, 32, 4), np.uint8)
    for (qx, qy), sides in (((0, 0), ""), ((1, 0), "LR"), ((0, 1), "TB"), ((1, 1), "LRTB")):
        sheet[qy * 16:qy * 16 + 16, qx * 16:qx * 16 + 16] = make(sides)
    return sheet


# --- Connected Casings ---

def omega_stellar_casing():
    # Dyson/Stellar palette: warm charcoal + solar gold bevel/accent (8 colors)
    seam = rgb("#1a1812")
    mid = rgb("#26231b")
    alt = rgb("#2e2a20")
    light = rgb("#c9963b")
    shadow = rgb("#14120d")
    rivet_l = rgb("#e5b454")

    def make(sides):
        img = calm_panel(mid, alt, seam, accent=rivet_l)
        apply_bevel(img, sides, light, mid, shadow)
        add_rivets(img, sides, rivet_l, shadow)
        return img

    return make


def omega_void_hull():
    # Sparble/Hyperconstructs: deep void navy-slate + cool steel bevel (7 colors)
    seam = rgb("#101724")
    mid = rgb("#182233")
    alt = rgb("#1f2c42")
    light = rgb("#5c7ea8")
    shadow = rgb("#0b101a")
    rivet_l = rgb("#7da0cc")

    def make(sides):
        img = calm_panel(mid, alt, seam)
        apply_bevel(img, sides, light, mid, shadow)
        add_rivets(img, sides, rivet_l, shadow)
        return img

    return make


def omega_hyper_alloy_casing():
    # Nidavellir: dark slate-purple + emerald-teal bevel (7 colors)
    seam = rgb("#191821")
    mid = rgb("#242330")
    alt = rgb("#2c2b3b")
    light = rgb("#4fd1b5")
    shadow = rgb("#121118")
    rivet_l = rgb("#7de8d0")

    def make(sides):
        img = calm_panel(mid, alt, seam, accent=light)
        apply_bevel(img, sides, light, mid, shadow)
        add_rivets(img, sides, rivet_l, shadow)
        return img

    return make


# --- Connected + Emissive Casings ---

def omega_dark_matter_casing():
    # ACOT/Giga dark matter: deep indigo hull + crisp violet energy cross in _bloom
    seam = rgb("#140f24")
    mid = rgb("#1d1633")
    alt = rgb("#251c40")
    light = rgb("#786bc9")
    shadow = rgb("#0e0a1a")
    rivet_l = rgb("#9d91eb")

    def make(sides):
        img = calm_panel(mid, alt, seam)
        for i in range(5, 11):
            img[i, 7] = seam
            img[7, i] = seam
        apply_bevel(img, sides, light, mid, shadow)
        add_rivets(img, sides, rivet_l, shadow)
        return img

    bloom = blank()
    for i in range(5, 11):
        bloom[i, 7] = rgb("#8073d6")
        bloom[7, i] = rgb("#8073d6")
    bloom[7, 7] = rgb("#d2c9ff")
    return make, bloom


# --- Connected Glass (4-6 colors, ultra-calm pane, 45-deg specular) ---

def omega_hyperglass():
    frame_l = rgb("#4fd1e8")
    frame_m = rgb("#1a4d63")
    frame_s = rgb("#0e2b38")
    pane = rgb("#2aa4c4", 72)      # ~28% opacity, ultra-calm
    glint = rgb("#e6fcff", 190)    # crisp 45-deg specular

    def make(sides):
        img = blank(pane)
        # Crisp 45-deg specular glint near top-left
        for k in range(3):
            img[3 + k, 5 - k] = glint
        img[11, 12] = glint
        img[12, 11] = glint
        apply_bevel(img, sides, frame_l, frame_m, frame_s)
        return img

    return make


# --- Canonical GTCEu-style Heating Coil ---

def omega_stellar_coil():
    # 2px metallic rim + 4px diagonal conductor bands + _bloom
    rim_l = rgb("#6a6e78")
    rim_m = rgb("#3b3f47")
    rim_s = rgb("#1e2126")
    wire_d = rgb("#8c3b12")
    wire_m = rgb("#d96b1e")
    wire_l = rgb("#ffb347")

    img = blank(rim_m)
    bloom = blank()
    for y in range(16):
        for x in range(16):
            if x in (0, 1, 14, 15) or y in (0, 1, 14, 15):
                if x == 0 or y == 0:
                    img[y, x] = rim_l
                elif x == 15 or y == 15:
                    img[y, x] = rim_s
                else:
                    img[y, x] = rim_m
            else:
                band = (x + y) % 6
                if band in (0, 1):
                    img[y, x] = wire_l
                    bloom[y, x] = wire_l
                elif band in (2, 3):
                    img[y, x] = wire_m
                    bloom[y, x] = wire_m
                else:
                    img[y, x] = wire_d
    return img, bloom


# --- Emissive (non-CTM) Casings ---

def omega_photonic_casing():
    seam = rgb("#212a36")
    mid = rgb("#2e3a4a")
    alt = rgb("#384759")
    light = rgb("#8ad8f0")
    shadow = rgb("#151c24")

    img = calm_panel(mid, alt, seam)
    for y in range(4, 12):
        img[y, 7] = rgb("#66d9ff")
        img[y, 8] = rgb("#66d9ff")
    apply_bevel(img, "LRTB", light, mid, shadow)
    add_rivets(img, "LRTB", light, shadow)

    bloom = blank()
    for y in range(4, 12):
        bloom[y, 7] = rgb("#9be8ff")
        bloom[y, 8] = rgb("#e6fbff")
    return img, bloom


def omega_matrioshka_computronium():
    seam = rgb("#261c1c")
    mid = rgb("#332525")
    alt = rgb("#3d2d2d")
    light = rgb("#d98b48")
    shadow = rgb("#171111")

    img = calm_panel(mid, alt, seam)
    for y in (4, 11):
        for x in (4, 11):
            img[y, x] = rgb("#ffb347")
    apply_bevel(img, "LRTB", light, mid, shadow)

    bloom = blank()
    for y in (4, 11):
        for x in (4, 11):
            bloom[y, x] = rgb("#ffd08a")
    return img, bloom


# --- Flat (Type 0) Casings ---

def omega_substation_casing():
    seam = rgb("#22262e")
    mid = rgb("#323842")
    alt = rgb("#3c434f")
    light = rgb("#6c7687")
    shadow = rgb("#181b21")
    warn = rgb("#d9b23a")

    img = calm_panel(mid, alt, seam)
    for x in range(2, 14):
        if (x // 2) % 2 == 0:
            img[13, x] = warn
    apply_bevel(img, "LRTB", light, mid, shadow)
    add_rivets(img, "LRTB", light, shadow)
    return img


def omega_tokamak_cryo_casing():
    seam = rgb("#122436")
    mid = rgb("#1b3652")
    alt = rgb("#234569")
    light = rgb("#7ec8f2")
    shadow = rgb("#0c1824")

    img = calm_panel(mid, alt, seam, accent=light)
    apply_bevel(img, "LRTB", light, mid, shadow)
    add_rivets(img, "LRTB", light, shadow)
    return img


def omega_microwave_dish_casing():
    seam = rgb("#56606b")
    mid = rgb("#798594")
    alt = rgb("#8895a6")
    light = rgb("#c8d3de")
    shadow = rgb("#3d444d")

    img = calm_panel(mid, alt, seam)
    apply_bevel(img, "LRTB", light, mid, shadow)
    add_rivets(img, "LRTB", light, shadow)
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
        # 3x3 tiled preview (48x48 -> 192x192)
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
