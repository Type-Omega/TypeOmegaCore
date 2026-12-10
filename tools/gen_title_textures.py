#!/usr/bin/env python3
"""Generate high-resolution seamless 3D title-screen space textures for Type Omega."""

from __future__ import annotations

from pathlib import Path
import numpy as np
from PIL import Image

OUT_DIR = Path(__file__).resolve().parents[1] / "src" / "main" / "resources" / "assets" / "typeomega" / "textures" / "title"


def _smoothstep(t: np.ndarray) -> np.ndarray:
    return t * t * (3.0 - 2.0 * t)


def fbm_sphere(
    nx: np.ndarray,
    ny: np.ndarray,
    nz: np.ndarray,
    octaves: int = 5,
    base_freq: float = 2.0,
    seed: int = 42,
    lacunarity: float = 2.05,
    gain: float = 0.5,
) -> np.ndarray:
    """Seamless 3D trigonometric/value fBm evaluated directly on unit sphere coordinates."""
    rng = np.random.default_rng(seed)
    total = np.zeros_like(nx, dtype=np.float32)
    amp = 1.0
    norm = 0.0
    freq = base_freq
    for _ in range(octaves):
        # Random 3D wave directions + phases give smooth, isotropic, seam-free noise on S^2.
        acc = np.zeros_like(nx, dtype=np.float32)
        for _k in range(6):
            v = rng.normal(size=3)
            v /= np.linalg.norm(v) + 1e-8
            phase = rng.uniform(0.0, 2.0 * np.pi)
            acc += np.sin((nx * v[0] + ny * v[1] + nz * v[2]) * freq + phase)
        acc = acc / 6.0
        total += amp * acc
        norm += amp
        amp *= gain
        freq *= lacunarity
    return np.clip((total / max(norm, 1e-6)) * 0.5 + 0.5, 0.0, 1.0)


def sphere_coords(width: int, height: int) -> tuple[np.ndarray, np.ndarray, np.ndarray, np.ndarray, np.ndarray]:
    u = (np.arange(width, dtype=np.float32) + 0.5) / width
    v = (np.arange(height, dtype=np.float32) + 0.5) / height
    phi = u[None, :] * (2.0 * np.pi)
    theta = v[:, None] * np.pi
    sin_t = np.sin(theta)
    nx = sin_t * np.cos(phi)
    ny = np.cos(theta)
    nz = sin_t * np.sin(phi)
    return nx, ny, nz, u[None, :], v[:, None]


def generate_nebula() -> None:
    w, h = 4096, 2048
    nx, ny, nz, _, _ = sphere_coords(w, h)

    # Galactic plane tilted at ~28 degrees
    tilt = 0.49
    gal_y = ny * np.cos(tilt) - nz * np.sin(tilt)
    band = np.exp(-((gal_y / 0.34) ** 2))

    # Multi-octave domain-warped fBm for dust & ionized clouds
    warp_x = fbm_sphere(nx, ny, nz, octaves=4, base_freq=2.3, seed=11) - 0.5
    warp_y = fbm_sphere(nx, ny, nz, octaves=4, base_freq=2.3, seed=23) - 0.5
    warp_z = fbm_sphere(nx, ny, nz, octaves=4, base_freq=2.3, seed=37) - 0.5

    wx = nx + 0.45 * warp_x
    wy = ny + 0.45 * warp_y
    wz = nz + 0.45 * warp_z

    violet = fbm_sphere(wx, wy, wz, octaves=6, base_freq=2.8, seed=101)
    cyan = fbm_sphere(wx + 0.2, wy - 0.1, wz + 0.15, octaves=6, base_freq=3.4, seed=202)
    amber = fbm_sphere(wx - 0.15, wy + 0.2, wz - 0.1, octaves=5, base_freq=4.5, seed=303)
    dust = fbm_sphere(wx, wy, wz, octaves=6, base_freq=5.2, seed=404)

    violet_mask = np.clip((violet - 0.42) * 2.2, 0.0, 1.0) ** 1.5 * (0.35 + 0.65 * band)
    cyan_mask = np.clip((cyan - 0.48) * 2.5, 0.0, 1.0) ** 1.7 * (0.28 + 0.72 * band)
    amber_mask = np.clip((amber - 0.56) * 3.0, 0.0, 1.0) ** 2.0 * band
    dark_lane = 1.0 - 0.65 * (np.clip((dust - 0.45) * 2.4, 0.0, 1.0) ** 1.4) * band

    r = np.full((h, w), 0.012, dtype=np.float32)
    g = np.full((h, w), 0.018, dtype=np.float32)
    b = np.full((h, w), 0.038, dtype=np.float32)

    # Galactic glow base
    r += 0.035 * band
    g += 0.032 * band
    b += 0.085 * band

    # Nebula color layers
    r += 0.24 * violet_mask
    g += 0.07 * violet_mask
    b += 0.42 * violet_mask

    r += 0.04 * cyan_mask
    g += 0.24 * cyan_mask
    b += 0.36 * cyan_mask

    r += 0.28 * amber_mask
    g += 0.12 * amber_mask
    b += 0.05 * amber_mask

    r *= dark_lane
    g *= dark_lane
    b *= dark_lane

    # Crisp multi-magnitude starfield (~8000 stars)
    rng = np.random.default_rng(777)
    spectral = np.array([
        [0.70, 0.84, 1.00],  # O/B blue-white
        [0.92, 0.96, 1.00],  # A white
        [1.00, 0.96, 0.86],  # F/G cream
        [1.00, 0.80, 0.54],  # K/M warm gold
    ], dtype=np.float32)

    def splat_stars(count: int, min_b: float, max_b: float, radius: int) -> None:
        ys = rng.integers(radius, h - radius, size=count)
        xs = rng.integers(0, w, size=count)
        cols = spectral[rng.integers(0, len(spectral), size=count)]
        bright = rng.uniform(min_b, max_b, size=count).astype(np.float32)
        if radius == 0:
            r[ys, xs] += cols[:, 0] * bright
            g[ys, xs] += cols[:, 1] * bright
            b[ys, xs] += cols[:, 2] * bright
            return
        for dy in range(-radius, radius + 1):
            for dx in range(-radius, radius + 1):
                dist2 = dx * dx + dy * dy
                if dist2 > radius * radius:
                    continue
                falloff = float(np.exp(-dist2 / max(0.6, (radius * 0.55) ** 2)))
                yy = ys + dy
                xx = (xs + dx) % w
                r[yy, xx] += cols[:, 0] * bright * falloff
                g[yy, xx] += cols[:, 1] * bright * falloff
                b[yy, xx] += cols[:, 2] * bright * falloff

    splat_stars(6800, 0.18, 0.65, 0)
    splat_stars(1100, 0.45, 0.95, 1)
    splat_stars(130, 0.85, 1.35, 3)

    rgb = np.stack([r, g, b], axis=-1)
    img = np.clip(rgb * 255.0, 0, 255).astype(np.uint8)
    Image.fromarray(img, mode="RGB").save(OUT_DIR / "nebula.png", optimize=True)


def generate_gas_giant() -> None:
    w, h = 2048, 1024
    nx, ny, nz, _, v = sphere_coords(w, h)
    lat = ny  # +1 north pole, -1 south pole

    turb1 = fbm_sphere(nx, ny, nz, octaves=6, base_freq=4.5, seed=51) - 0.5
    turb2 = fbm_sphere(nx * 1.4, ny * 3.0, nz * 1.4, octaves=5, base_freq=7.0, seed=62) - 0.5
    eddies = fbm_sphere(nx + 0.3 * turb1, ny * 2.2, nz + 0.3 * turb1, octaves=5, base_freq=9.5, seed=73)

    warped_lat = lat + 0.085 * turb1 + 0.032 * turb2

    # Multi-frequency zonal bands
    b1 = np.sin(warped_lat * 18.0 + 0.4) * 0.5 + 0.5
    b2 = np.sin(warped_lat * 42.0 - 1.1) * 0.5 + 0.5
    b3 = np.cos(warped_lat * 9.0 + 0.2) * 0.5 + 0.5
    band_val = np.clip(0.55 * b1 + 0.28 * b2 + 0.17 * b3 + 0.18 * (eddies - 0.5), 0.0, 1.0)

    # Palette stops: deep umber -> warm ochre -> cream -> rust amber
    c_umber = np.array([0.31, 0.19, 0.11], dtype=np.float32)
    c_ochre = np.array([0.74, 0.51, 0.29], dtype=np.float32)
    c_cream = np.array([0.91, 0.80, 0.62], dtype=np.float32)
    c_rust = np.array([0.64, 0.32, 0.17], dtype=np.float32)
    c_polar = np.array([0.24, 0.27, 0.35], dtype=np.float32)

    col = np.zeros((h, w, 3), dtype=np.float32)
    t1 = np.clip(band_val * 2.2, 0.0, 1.0)[..., None]
    t2 = np.clip((band_val - 0.45) * 2.2, 0.0, 1.0)[..., None]
    col = c_umber * (1.0 - t1) + c_ochre * t1
    col = col * (1.0 - t2) + c_cream * t2

    rust_mask = (np.exp(-((warped_lat + 0.14) / 0.11) ** 2) * (0.45 + 0.55 * eddies))[..., None]
    col = col * (1.0 - 0.55 * rust_mask) + c_rust * (0.55 * rust_mask)

    # Great Storm anticyclonic oval
    phi_grid = np.broadcast_to((np.arange(w, dtype=np.float32) + 0.5) / w * 2.0 * np.pi, (h, w))
    d_phi = np.arctan2(np.sin(phi_grid - 2.35), np.cos(phi_grid - 2.35))
    d_lat = lat + 0.27
    storm_r = np.sqrt((d_phi / 0.22) ** 2 + (d_lat / 0.095) ** 2)
    storm_mask = np.clip(1.0 - storm_r, 0.0, 1.0)
    swirl = 0.5 + 0.5 * np.sin(storm_r * 18.0 + np.arctan2(d_lat, d_phi) * 2.0)
    storm_col = (
        c_rust * (0.65 + 0.35 * swirl)[..., None]
        + np.array([0.22, 0.08, 0.03], dtype=np.float32) * (1.0 - swirl)[..., None]
    )
    s_blend = _smoothstep(storm_mask)[..., None]
    col = col * (1.0 - 0.88 * s_blend) + storm_col * (0.88 * s_blend)

    # Polar darkening / slate-blue haze
    polar_blend = _smoothstep(np.clip((np.abs(lat) - 0.68) / 0.30, 0.0, 1.0))[..., None]
    col = col * (1.0 - 0.72 * polar_blend) + c_polar * (0.72 * polar_blend)

    img = np.clip(col * 255.0, 0, 255).astype(np.uint8)
    Image.fromarray(img, mode="RGB").save(OUT_DIR / "gas_giant.png", optimize=True)


def generate_rocky() -> None:
    w, h = 2048, 1024
    nx, ny, nz, _, _ = sphere_coords(w, h)

    elev = fbm_sphere(nx, ny, nz, octaves=6, base_freq=2.6, seed=91)
    detail = fbm_sphere(nx, ny, nz, octaves=5, base_freq=9.0, seed=92)
    biome = fbm_sphere(nx + 0.2, ny - 0.2, nz, octaves=4, base_freq=4.2, seed=93)
    clouds_raw = fbm_sphere(nx * 1.2 + 0.35 * (detail - 0.5), ny * 1.6, nz * 1.2, octaves=6, base_freq=4.8, seed=94)

    height = elev * 0.78 + detail * 0.22
    sea = 0.50

    col = np.zeros((h, w, 3), dtype=np.float32)
    # Ocean bathymetry
    ocean_depth = np.clip((sea - height) / 0.22, 0.0, 1.0)[..., None]
    c_deep = np.array([0.05, 0.14, 0.34], dtype=np.float32)
    c_shallow = np.array([0.11, 0.36, 0.58], dtype=np.float32)
    ocean_col = c_shallow * (1.0 - ocean_depth) + c_deep * ocean_depth

    # Land biomes
    land_h = np.clip((height - sea) / 0.30, 0.0, 1.0)
    arid = np.clip((biome - 0.45) * 2.5, 0.0, 1.0) * (1.0 - np.abs(ny) * 0.65)
    c_forest = np.array([0.16, 0.36, 0.19], dtype=np.float32)
    c_desert = np.array([0.56, 0.46, 0.28], dtype=np.float32)
    c_mountain = np.array([0.40, 0.38, 0.36], dtype=np.float32)

    land_col = c_forest * (1.0 - arid[..., None]) + c_desert * arid[..., None]
    mtn_mask = _smoothstep(np.clip((land_h - 0.45) / 0.45, 0.0, 1.0))[..., None]
    land_col = land_col * (1.0 - mtn_mask) + c_mountain * mtn_mask

    # Subtle relief shading from height gradient
    grad_x = np.roll(height, -1, axis=1) - np.roll(height, 1, axis=1)
    relief = np.clip(1.0 + grad_x * 4.5, 0.78, 1.22)[..., None]
    land_col *= relief

    is_land = (height > sea)[..., None]
    col = np.where(is_land, land_col, ocean_col)

    # Organic irregular polar ice caps
    ice_threshold = 0.80 + 0.12 * (detail - 0.5)
    ice_mask = _smoothstep(np.clip((np.abs(ny) - ice_threshold) / 0.08, 0.0, 1.0))[..., None]
    c_ice = np.array([0.86, 0.92, 0.97], dtype=np.float32)
    col = col * (1.0 - ice_mask) + c_ice * ice_mask

    # Wispy cloud cover
    cloud_alpha = (np.clip((clouds_raw - 0.52) * 2.8, 0.0, 1.0) ** 1.35 * 0.72)[..., None]
    col = col * (1.0 - cloud_alpha) + np.array([0.96, 0.98, 1.0], dtype=np.float32) * cloud_alpha

    img = np.clip(col * 255.0, 0, 255).astype(np.uint8)
    Image.fromarray(img, mode="RGB").save(OUT_DIR / "rocky.png", optimize=True)


def generate_ring() -> None:
    w, h = 1024, 16
    u = (np.arange(w, dtype=np.float32) + 0.5) / w

    # Fine concentric ringlets + major Cassini & Encke gaps
    ringlets = (
        0.55
        + 0.22 * np.sin(u * 140.0)
        + 0.14 * np.sin(u * 310.0 + 0.8)
        + 0.09 * np.cos(u * 590.0)
    )
    edge_fade = _smoothstep(np.clip(u / 0.08, 0.0, 1.0)) * _smoothstep(np.clip((1.0 - u) / 0.08, 0.0, 1.0))
    cassini = 1.0 - 0.92 * np.exp(-((u - 0.62) / 0.028) ** 2)
    encke = 1.0 - 0.75 * np.exp(-((u - 0.84) / 0.011) ** 2)
    alpha = np.clip(ringlets * edge_fade * cassini * encke * 0.88, 0.0, 1.0)

    # Warm icy-cream to dusty-taupe radial tint
    r = 0.84 + 0.10 * np.sin(u * 16.0)
    g = 0.77 + 0.09 * np.sin(u * 16.0 + 0.2)
    b = 0.66 + 0.08 * np.cos(u * 12.0)

    rgba_1d = np.stack([r, g, b, alpha], axis=-1)
    rgba = np.broadcast_to(rgba_1d[None, :, :], (h, w, 4))
    img = np.clip(rgba * 255.0, 0, 255).astype(np.uint8)
    Image.fromarray(img, mode="RGBA").save(OUT_DIR / "ring.png", optimize=True)


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    generate_nebula()
    generate_gas_giant()
    generate_rocky()
    generate_ring()
    print("Generated title space textures in", OUT_DIR)


if __name__ == "__main__":
    main()
