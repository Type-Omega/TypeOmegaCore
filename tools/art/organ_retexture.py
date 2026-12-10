"""Run: python3 tools/art/organ_retexture.py src/main/resources/assets/typeomega/textures/item/organ
GTO organ shapes (GTOCore, used with permission) recoloured into the Type Omega tier palette taken from the
author's current textures; accent pixels become the tier glow and pulse over 8 frames."""
import colorsys, json, math, os, sys
from PIL import Image
G=os.path.expanduser('~/MineProjects/references/GTOCore-Main/src/main/resources/assets/gtocore/textures/item/organ/part')
T=os.path.expanduser('~/MineProjects/GTIA/core/src/main/resources/assets/typeomega/textures/item/organ')
OUT=sys.argv[1]
PARTS=['eye','heart','lung','liver','spine','left_arm','right_arm','left_leg','right_leg']
FR=8
def hsv(c): return colorsys.rgb_to_hsv(*(x/255 for x in c[:3]))
def lum(c): return 0.299*c[0]+0.587*c[1]+0.114*c[2]
def palette(img):
    px=[p for p in img.getdata() if p[3]>200]
    glow=max(px,key=lambda p:hsv(p)[1]*hsv(p)[2])
    body=sorted([p for p in px if hsv(p)[1]<hsv(glow)[1]*0.8 or p==p], key=lum)
    body=[p for p in body if abs(lum(p)-lum(glow))>10 or hsv(p)[1]<0.5]
    n=len(body); q=[body[int(n*f)] for f in (0.03,0.25,0.5,0.75,0.97)]
    return q,glow
def lerp(a,b,t): return tuple(int(a[i]+(b[i]-a[i])*t) for i in range(3))
def ramp(q,l):
    l=max(0,min(1,l)); x=l*(len(q)-1); i=min(int(x),len(q)-2); return lerp(q[i],q[i+1],x-i)
for part in PARTS:
    for t in range(5):
        src=Image.open(f'{G}/{part}/tier{t}.png').convert('RGBA').crop((0,0,16,16))
        ref=Image.open(f'{T}/{part}/tier{t}.png').convert('RGBA').crop((0,0,16,16))
        q,glow=palette(ref)
        ls=[lum(p) for p in src.getdata() if p[3]>0]; lo,hi=min(ls),max(ls)
        # EN: only the strongest accents glow (at most 12% of the organ), so a tier-1 organ is not all light.
        sc=sorted((hsv(p)[1]*hsv(p)[2] for p in src.getdata() if p[3]>0), reverse=True)
        cut=max(0.35, sc[max(0,int(len(sc)*0.12)-1)])
        q=[q[0],q[1],lerp(q[2],(230,230,240),0.15),lerp(q[3],(240,240,250),0.30),lerp(q[4],(255,255,255),0.45)]
        frames=[]
        anim = t>0 or part=='heart'
        for f in range(FR if anim else 1):
            ph=(1+math.cos(2*math.pi*f/FR))/2
            if part=='heart': ph=max(0,math.cos(4*math.pi*f/FR))**2   # double beat
            im=Image.new('RGBA',(16,16))
            for i,p in enumerate(src.getdata()):
                if p[3]==0: continue
                h,s,v=hsv(p); l=(lum(p)-lo)/max(1,hi-lo)
                accent = t>0 and s*v>=cut and s>0.4
                if accent:
                    k=0.55+0.45*ph
                    c=lerp((0,0,0),glow,k); c=lerp(c,(255,255,255),0.25*ph*v)
                else:
                    c=ramp(q,l)
                    if part=='heart' and t==0: c=lerp(c,(255,90,90),0.18*ph)
                im.putpixel((i%16,i//16),c+(p[3],))
            frames.append(im)
        d=f'{OUT}/{part}'; os.makedirs(d,exist_ok=True)
        strip=Image.new('RGBA',(16,16*len(frames)))
        for k,im in enumerate(frames): strip.paste(im,(0,16*k))
        strip.save(f'{d}/tier{t}.png')
        if len(frames)>1:
            json.dump({'animation':{'frametime':3 if part=='heart' else 4,'interpolate':False}},open(f'{d}/tier{t}.png.mcmeta','w'))
print('ok')
