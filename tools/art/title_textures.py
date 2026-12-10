"""Run: python3 tools/art/title_textures.py src/main/resources/assets/typeomega/textures/title
Textures of the title screen scene: nebula sky (equirectangular, with the galaxy band and stars), gas giant bands,
rocky planet and planet ring. Same look as the approved web preview (js/space.js)."""
import sys, os, math
import numpy as np
from PIL import Image
OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(1234567)

def vnoise(shape, cells, seed):
    r = np.random.default_rng(seed)
    g = r.random((cells[0] + 1, cells[1] + 1))
    g[:, -1] = g[:, 0]
    y = np.linspace(0, cells[0], shape[0], endpoint=False)[:, None]
    x = np.linspace(0, cells[1], shape[1], endpoint=False)[None, :]
    yi, xi = y.astype(int), x.astype(int)
    fy, fx = y - yi, x - xi
    fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
    a = g[yi, xi]; b = g[yi, xi + 1]; c = g[yi + 1, xi]; d = g[yi + 1, xi + 1]
    return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy

def fbm(shape, base, seed, octaves=6):
    s = np.zeros(shape); amp = .5; c = base
    for o in range(octaves):
        s += amp * vnoise(shape, (c, c * 2), seed + o); amp *= .5; c *= 2
    return s

def sstep(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)

# Nebula sky, 2048x1024 equirectangular.
H, W = 1024, 2048
lat = np.linspace(math.pi / 2, -math.pi / 2, H)[:, None]; lon = np.linspace(-math.pi, math.pi, W)[None, :]
dx, dy, dz = np.cos(lat) * np.cos(lon), np.sin(lat) * np.ones_like(lon), np.cos(lat) * np.sin(lon)
n = np.array([.25, 1., .15]); n /= np.linalg.norm(n)
band = np.exp(-((dx * n[0] + dy * n[1] + dz * n[2]) * 3.2) ** 2)
a = fbm((H, W), 3, 10); b = fbm((H, W), 5, 20); c = fbm((H, W), 9, 30); dust = fbm((H, W), 14, 40)
violet, teal, ember = np.array([.32, .12, .55]), np.array([.05, .42, .55]), np.array([.75, .32, .12])
col = (violet * sstep(.45, .85, a)[..., None] * 1.1 + teal * sstep(.45, .85, b)[..., None] * 1.3
       + ember * sstep(.62, .95, c)[..., None] * .7)
col *= (.35 + .9 * band)[..., None]
col += np.array([.9, .85, 1.]) * (band ** 6 * .10 * sstep(.4, .8, b))[..., None]
col *= (1 - .55 * sstep(.55, .75, dust) * band)[..., None]
col *= 1.25
# stars: more along the band
for count, size, bright in ((9000, 1, .6), (2500, 1, 1.), (300, 2, 1.)):
    ys = rng.integers(0, H, count); xs = rng.integers(0, W, count)
    keep = rng.random(count) < (.25 + .75 * band[ys, xs])
    for y, x in zip(ys[keep], xs[keep]):
        t = rng.random(); v = bright * (.4 + .6 * rng.random())
        col[y:y + size, x:x + size] = np.maximum(col[y:y + size, x:x + size], [v * (.85 + .3 * t), v * .88, v * (1.15 - .4 * t)])
Image.fromarray((np.clip(col, 0, 1) * 255).astype(np.uint8)).save(f'{OUT}/nebula.png')

# Gas giant bands 512x256.
h, w = 256, 512
y = np.linspace(-1, 1, h)[:, None] * 14
s = .5 + .5 * np.sin(y + 2 * np.sin(y * .37) + fbm((h, w), 4, 50, 4) * 2.5)
A, B = np.array([201, 141, 85]) / 255, np.array([110, 74, 46]) / 255
img = A * s[..., None] + B * (1 - s[..., None])
Image.fromarray((img * 255).astype(np.uint8)).save(f'{OUT}/gas_giant.png')
# Rocky planet 512x256: oceans and land.
land = fbm((h, w), 4, 60, 6)
img = np.where((land > .52)[..., None], np.array([.27, .42, .26]) * (.8 + .4 * land[..., None]), np.array([.18, .38, .62]) * (.7 + .5 * land[..., None]))
img = np.where((np.abs(np.linspace(-1, 1, h))[:, None] > .82)[..., None], np.array([.9, .93, .97]), img)
Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8)).save(f'{OUT}/rocky.png')
# Ring 256x8 radial strip, alpha in the image.
t = np.linspace(0, 1, 256)
band = .5 + .5 * np.sin(t * 70) * np.sin(t * 23)
alpha = sstep(0, .08, t) * (1 - sstep(.85, 1, t)) * (.25 + .45 * band) * .8
ring = np.zeros((8, 256, 4)); ring[..., 0] = .85; ring[..., 1] = .72; ring[..., 2] = .55; ring[..., 3] = alpha
Image.fromarray((ring * 255).astype(np.uint8), 'RGBA').save(f'{OUT}/ring.png')
print('ok')
