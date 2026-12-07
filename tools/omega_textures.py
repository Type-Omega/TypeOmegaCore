#!/usr/bin/env python3
"""Omega casing textures (D-524 redesign, 2026-12-07).

EN: Every casing has its own drawing function and motif; there is no shared template. CTM sheets are derived
    from the loose tile, bloom strips animate only the lit details. Writes PNGs only; .mcmeta files are kept.
PT: Cada casing tem a própria função de desenho e motivo; não há molde comum. O CTM sai do bloco solto e o
    bloom anima só os detalhes acesos. Grava só PNG; os .mcmeta ficam.
ZH: 每个外壳都有自己的绘制函数和图案，没有共用模板。CTM 由单块贴图派生，bloom 只为发光细节做动画。只写 PNG，保留 .mcmeta。

Usage: python3 tools/omega_textures.py [--out DIR]
"""
import argparse, math, os
from PIL import Image
def H(c): c=c.lstrip('#'); return tuple(int(c[i:i+2],16) for i in (0,2,4))+(255,)
def ramp(*cs): return [H(c) for c in cs]
def nz(x,y,s=0): return ((x*73856093)^(y*19349663)^(s*83492791))&0xff
class T:
    def __init__(s,fill=(0,0,0,0)): s.im=Image.new("RGBA",(16,16),fill); s.p=s.im.load()
    def __setitem__(s,k,v):
        x,y=k
        if 0<=x<16 and 0<=y<16: s.p[x,y]=v
    def __getitem__(s,k): return s.p[k] if 0<=k[0]<16 and 0<=k[1]<16 else None
    def rect(s,x0,y0,x1,y1,c):
        for y in range(y0,y1+1):
            for x in range(x0,x1+1): s[x,y]=c
    def grain(s,x0,y0,x1,y1,r,base,seed,amt=60):
        for y in range(y0,y1+1):
            for x in range(x0,x1+1):
                n=nz(x,y,seed); i=base+(1 if n<amt else -1 if n>255-amt//2 else 0)
                s[x,y]=r[max(0,min(len(r)-1,i))]
    def bevel(s,x0,y0,x1,y1,hi,lo):
        for x in range(x0,x1+1): s[x,y0]=hi; s[x,y1]=lo
        for y in range(y0,y1+1): s[x0,y]=hi; s[x1,y]=lo

def void_hull():  # staggered hull armour plates, brushed, weld beads on seams
    r=ramp('#0b0e17','#151a28','#1f2638','#2b3449','#3c4760','#56637f')
    t=T(); t.grain(0,0,15,15,r,2,1,70)
    for y in range(16):
        for x in range(16):
            if (x+nz(0,y,9)%3)%5==0 and nz(x,y,2)<90: t[x,y]=r[3]   # horizontal brushing
    for y0,off in ((0,0),(5,6),(11,3)):
        for x in range(16): t[x,y0]=r[0]; t[x,y0+1]=r[4] if y0 else r[0]
        for y in range(y0+1,min(16,y0+6)): t[(off+8)%16,y]=r[0]; t[(off+9)%16,y]=r[1]
    for x,y in ((3,5),(13,5),(7,11),(1,11)): t[x,y]=r[5]
    t.bevel(0,0,15,15,r[4],r[0]); return t

def hyper_alloy_casing():  # 2px chamfer frame with diagonal ribbed alloy core
    r=ramp('#0c1a1a','#163030','#21484a','#2f6466','#4a8e8c','#78c2b8','#b6ece0')
    t=T(); t.grain(0,0,15,15,r,3,3)
    for y in range(3,13):
        for x in range(3,13):
            d=(x+y)%4; t[x,y]=r[[1,3,5,4][d]]
            if d==2 and nz(x,y,4)<50: t[x,y]=r[6]
    t.bevel(0,0,15,15,r[5],r[0]); t.bevel(1,1,14,14,r[4],r[1]); t.bevel(2,2,13,13,r[1],r[5])
    for c in ((0,0),(15,0),(0,15),(15,15)): t[c]=r[1]
    return t

def stellar_casing():  # 2x2 heat-shield tiles, scorched toward the seams
    r=ramp('#1d1005','#33200b','#553611','#7a5417','#a8761f','#d6a43a','#f4d77a')
    t=T()
    for y in range(16):
        for x in range(16):
            lx,ly=x%8,y%8; edge=min(lx,ly,7-lx,7-ly)
            i=[1,3,4,5][min(edge,3)]-(1 if nz(x,y,5)<50 else 0)
            t[x,y]=r[i]
            if lx==0 or ly==0: t[x,y]=r[0]
            elif lx==1 or ly==1: t[x,y]=r[6] if (lx+ly)%3 else r[5]
            elif lx==7 or ly==7: t[x,y]=r[1]
    for x,y in ((4,4),(12,12),(11,4),(4,11)): t[x,y]=r[6]
    return t

def tokamak_cryo_casing():  # serpentine coolant pipe over steel, frost in the bends
    s=ramp('#141a20','#1f2830','#2e3a45','#43535f','#5d707d')
    c=ramp('#0d3552','#1767a0','#3aa6e0','#9be3ff','#eafaff')
    t=T(); t.grain(0,0,15,15,s,2,6)
    path=[(x,3) for x in range(2,14)]+[(13,y) for y in range(3,8)]+[(x,7) for x in range(13,1,-1)]+[(2,y) for y in range(7,12)]+[(x,11) for x in range(2,14)]
    for x,y in path:
        t[x,y-1]=c[3]; t[x,y]=c[2]; t[x,y+1]=c[1]
        if y in (3,7,11): pass
    for x,y in path:
        if x in (2,13): t[x-1,y]=c[3] if x==2 else c[1]; t[x+1 if x==13 else x,y]=c[2]
    for x,y in path[::5]: t[x,y]=c[0]
    for x,y in ((1,2),(14,6),(1,8),(14,12),(3,13),(12,1)): t[x,y]=c[4]
    t.bevel(0,0,15,15,s[4],s[0]); return t

def dark_matter_casing():  # frameless void stone with violet fracture veins and specks
    r=ramp('#050308','#0c0814','#150f22','#211835','#2f2349')
    v=ramp('#4a1f8a','#7b3ff0','#c8a2ff')
    t=T()
    for y in range(16):
        for x in range(16): t[x,y]=r[1+nz(x,y,7)%3 if nz(x//2,y//2,8)>60 else 1]
    vein=[(0,6),(1,6),(2,5),(3,5),(4,6),(5,7),(6,7),(7,8),(8,8),(9,7),(10,6),(11,6),(12,7),(13,8),(14,8),(15,9),
          (7,9),(6,10),(6,11),(5,12),(4,13),(4,14),(4,15),(10,5),(10,4),(11,3),(12,2),(12,1),(13,0)]
    for x,y in vein: t[x,y]=v[1]; t[x+1,y+1]=r[0] if t[x+1,y+1]!=v[1] else v[1]
    for x,y in ((7,8),(10,6),(4,13)): t[x,y]=v[2]
    for x,y in ((2,1),(14,13),(9,13),(1,11)): t[x,y]=v[0]
    return t

def photonic_casing():  # bundle of optical fibres between clamp bars, lit fibre tips
    m=ramp('#10161c','#1b2630','#2a3a48','#40576a','#6a8aa2','#c4dbe8')
    f=ramp('#0b3246','#155f80','#2a9cc8','#7fdcf6','#e0fbff')
    t=T(); t.grain(0,0,15,15,m,1,8)
    for x in range(2,14):
        base=[1,2,1,3][x%4]
        for y in range(4,12): t[x,y]=f[base-(1 if y==11 else 0)]
        t[x,4]=f[4] if x%4==3 else f[3]
        if nz(x,1,3)<70: t[x,7+x%3]=f[4]
    for y in (2,3,12,13):
        for x in range(1,15): t[x,y]=m[4] if y in (2,12) else m[2]
    for x in (4,11):
        for y in (2,3,12,13): t[x,y]=m[5] if y in (2,12) else m[3]
    t.bevel(0,0,15,15,m[3],m[0]); return t

def matrioshka_computronium():  # circuit board: traces, chip pads, two amber status LEDs
    b=ramp('#140a04','#24130a','#3a2010','#55331a')
    tr=ramp('#7a4a12','#c07a1c','#ffc15a','#fff0c0')
    t=T(); t.grain(0,0,15,15,b,1,12,40)
    traces=[[(x,2) for x in range(0,7)]+[(6,y) for y in range(2,6)],
            [(x,13) for x in range(9,16)]+[(9,y) for y in range(9,14)],
            [(13,y) for y in range(0,6)]+[(x,5) for x in range(10,14)],
            [(2,y) for y in range(8,16)]+[(x,8) for x in range(2,6)]]
    for tc in traces:
        for p in tc: t[p]=tr[1]
        t[tc[-1]]=tr[2]
    t.rect(6,6,9,9,b[3]); t.bevel(6,6,9,9,b[3],b[0]); t[7,7]=tr[0]; t[8,8]=tr[0]
    for i in range(6,10): t[i,5]=tr[0]; t[i,10]=tr[0]; t[5,i]=tr[0]; t[10,i]=tr[0]
    t[3,4]=tr[3]; t[12,11]=tr[3]; return t

def microwave_dish_casing():  # perforated waveguide plate: 4x4 round holes, lit lower lip, cross rib
    r=ramp('#16191c','#262b30','#3a4148','#535c64','#727d85','#9ba6ad','#d0d8dc')
    t=T(); t.grain(0,0,15,15,r,4,13,30)
    for cy in (2,5,10,13):
        for cx in (2,5,10,13):
            t[cx,cy]=r[0]; t[cx+1,cy]=r[0]; t[cx,cy+1]=r[1]; t[cx+1,cy+1]=r[1]
            t[cx,cy-1]=r[2]; t[cx+1,cy-1]=r[2]; t[cx,cy+2]=r[6]; t[cx+1,cy+2]=r[5]
    for i in range(16):
        t[i,8]=r[5]; t[i,7]=r[3]; t[8,i]=r[5]; t[7,i]=r[3]
    t[7,7]=r[2]; t[8,8]=r[6]
    t.bevel(0,0,15,15,r[6],r[1]); return t

def substation_casing():  # two cabinet doors with louvres, hazard stripe at the foot
    r=ramp('#13171b','#1e252b','#2d363e','#3f4a54','#58656f','#8492a0')
    y=ramp('#2a2208','#e0b020','#ffd95a')
    t=T(); t.grain(0,0,15,15,r,3,14,90)
    for dx in (1,9):
        t.grain(dx,1,dx+5,11,r,3,dx,90); t.bevel(dx,1,dx+5,11,r[5],r[1])
        for ly in range(3,10,2):
            for x in range(dx+1,dx+5): t[x,ly]=r[0]; t[x,ly+1]=r[4]
        t[dx+5 if dx==1 else dx,6]=y[2]
    for x in range(7,9):
        for yy in range(1,12): t[x,yy]=r[1]
    for x in range(16):
        for yy in range(12,15): t[x,yy]=y[1] if (x+yy)%4<2 else y[0]
    t.bevel(0,0,15,15,r[4],r[0]); return t

def stellar_coil():  # wound hot wire: cylinder-shaded turns, three dark retaining straps
    w=ramp('#3a1204','#7a2a06','#c2520c','#f08a1a','#ffc04a','#fff1b0')
    k=ramp('#120c0a','#231915','#3a2a22','#58443a','#7a6254')
    t=T()
    for y in range(16):
        band=y%3
        for x in range(16):
            i=[5,3,1][band] if nz(x,y,16)>60 else [4,2,1][band]
            t[x,y]=w[i]
    for x in (0,7,8,15):
        for y in range(16): t[x,y]=k[3] if x in (0,8) else k[1]
        for y in range(0,16,3): t[x,y]=k[4] if x in (0,8) else k[2]
    return t

def omega_hyperglass():  # clear pane; colour lives in the rim, two diagonal glints
    r=ramp('#0e3a48','#1e6f86','#45b4cc','#a6eef8')
    t=T()
    t.bevel(0,0,15,15,r[2],r[0])
    for i in range(1,15): t[i,1]=r[1]+(0,) if False else (r[1][0],r[1][1],r[1][2],255)
    for a,b in ((2,6),(3,5),(4,4),(5,3),(6,2),(9,13),(10,12),(11,11)): t[a,b]=(r[3][0],r[3][1],r[3][2],200)
    for x,y in ((1,1),(14,14)): t[x,y]=r[3]
    return t

ALL=[void_hull,hyper_alloy_casing,stellar_casing,tokamak_cryo_casing,dark_matter_casing,photonic_casing,
     matrioshka_computronium,microwave_dish_casing,substation_casing,stellar_coil,omega_hyperglass]

# Border thickness that the CTM drops where neighbours connect (0 = frameless, sheet is the tile four times).
CTM = {"void_hull": 1, "hyper_alloy_casing": 3, "stellar_casing": 0, "dark_matter_casing": 0, "hyperglass": 2}


def ctm_sheet(tile, b):
    src = tile.im
    def band(keep_lr, keep_tb):
        out = Image.new("RGBA", (16, 16)); p = out.load(); s = src.load(); n = 16 - 2 * b
        for y in range(16):
            for x in range(16):
                bx = x < b or x >= 16 - b; by = y < b or y >= 16 - b
                sx = x if (not bx or keep_lr) else b + (x - b) % n
                sy = y if (not by or keep_tb) else b + (y - b) % n
                p[x, y] = s[sx, sy]
        return out
    sheet = Image.new("RGBA", (32, 32))
    if b == 0:
        for q in ((0, 0), (16, 0), (0, 16), (16, 16)): sheet.paste(src, q)
        return sheet
    sheet.paste(band(False, False), (0, 0)); sheet.paste(band(True, False), (16, 0))
    sheet.paste(band(False, True), (0, 16)); sheet.paste(src, (16, 16))
    return sheet


# Lit pixels pulse in 8 frames; phase(x, y) makes the light travel instead of blinking all at once.
GLOW = {
    "dark_matter_casing": (lambda c: c[2] > 180 and c[0] < 220, lambda x, y: (x + y) / 16),
    "photonic_casing": (lambda c: c[2] > 190 and c[1] > 150, lambda x, y: y / 12 + x / 32),
    "matrioshka_computronium": (lambda c: c[0] > 180 and c[1] > 100, lambda x, y: (x * 3 + y) / 24),
    "stellar_coil": (lambda c: c[0] > 230 and c[1] > 130, lambda x, y: y / 16),
}


def bloom_strip(tile, lit, phase):
    s = tile.im.load(); strip = Image.new("RGBA", (16, 128)); p = strip.load()
    for f in range(8):
        for y in range(16):
            for x in range(16):
                c = s[x, y]
                if c[3] and lit(c):
                    k = 0.55 + 0.45 * math.sin(2 * math.pi * (f / 8 - phase(x, y)))
                    p[x, y + 16 * f] = (min(255, int(c[0] * k + 40 * k)), min(255, int(c[1] * k + 40 * k)),
                                        min(255, int(c[2] * k + 40 * k)), 255)
    return strip


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out", default="src/main/resources/assets/typeomega/textures/block")
    a = ap.parse_args()
    for f in ALL:
        key = f.__name__.replace("omega_", ""); name = "omega_" + key
        sub = os.path.join(a.out, "glass" if "glass" in key else "casing"); t = f()
        t.im.save(os.path.join(sub, name + ".png"))
        if key in CTM: ctm_sheet(t, CTM[key]).save(os.path.join(sub, name + "_ctm.png"))
        if key in GLOW: bloom_strip(t, *GLOW[key]).save(os.path.join(sub, name + "_bloom.png"))


if __name__ == "__main__":
    main()
