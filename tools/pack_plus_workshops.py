#!/usr/bin/env python3
"""Pack/verify the four approved workshop exports. No block or gameplay data is generated.
Input: R01 export directory. Runtime: right-handed north-facing controller-centred coordinates.
"""
from pathlib import Path
import argparse, collections, gzip, hashlib, json, math, struct
import numpy as np
from PIL import Image
import io

ROOT = Path(__file__).resolve().parents[1]
G = ROOT.parent / "design/propostas/fabricas_plus_r01"
A = ROOT / "src/main/resources/assets/typeomega"
V = struct.Struct(">3f3bB")
def norm(ns):
    mag = np.linalg.norm(ns, axis=-1, keepdims=True)
    return ns / np.maximum(mag, 1e-14)
def srgb(a):
    return int(round(255 * min(1, 12.92*a if a <= .0031308 else 1.055*a**(1/2.4)-.055)))
# OBJ=(x,z,y), coordinates at cell boundaries. Proper transform (det=+1).
O = np.array([[-1.,0,0],[0,0,1],[0,1,0]])
# GLB=(x,y,-z), cell centres. Also det=+1.
B = np.diag([-1.,1.,-1.])
def materials(path):
    out = {}; current = None
    for row in path.read_text().splitlines():
        p = row.split()
        if not p: continue
        if p[0] == "newmtl":
            current = out.setdefault(" ".join(p[1:]),{})
        elif current is not None and p[0] in ("Kd","Pr","Pm","Ns","Ka","Ke"):
            current[p[0]] = list(map(float,p[1:]))
    return out

class Scene:
    def __init__(self, machine, ctrl):
        self.id = machine
        self.ctrl = np.array(ctrl)
        self.mats = []
        self.parts = collections.defaultdict(list)
        self.tracks = {}
        self.sources = {}
    def source(self,path):
        self.sources[str(path.relative_to(G/self.id))] = hashlib.sha256(path.read_bytes()).hexdigest()
    def material(self,name,mat):
        entry = (name,tuple(srgb(float(c)) for c in mat["Kd"]),round(mat.get("Pr",[1-math.sqrt((mat.get("Ns",[0])[0])/1000)])[0],4),round(mat.get("Pm",mat.get("Ka",[0]))[0],4))
        if entry not in self.mats: self.mats.append(entry)
        return self.mats.index(entry)
    def add(self,part,positions,normals,material):
        assert np.isfinite(positions).all() and np.isfinite(normals).all()
        self.parts[part].extend(V.pack(*p,*np.clip(np.rint(n*127),-127,127).astype(int),material) for p,n in zip(positions,normals))
    def obj(self,part,path):
        self.source(path); verts=[]; norms=[]; faces=[]; nidx=[]; colors=[]
        for line in path.read_text().splitlines():
            it=line.split()
            if not it:continue
            tag = it[0]
            if tag == "mtllib":
                matpath=path.parent/" ".join(it[1:]);self.source(matpath);mats=materials(matpath)
            elif tag == 'usemtl':
                name=" ".join(it[1:]); mid=self.material(name,mats[name])
            elif tag == 'v': verts.append(tuple(map(float,it[1:4])))
            elif tag == 'vn': norms.append(tuple(map(float,it[1:4])))
            elif tag == 'f':
                assert len(it)==4
                corners=[i.split('/') for i in it[1:]]
                faces.append([int(i[0])-1 for i in corners]); nidx.append([int(i[2])-1 if len(i)>2 and i[2] else -1 for i in corners]);colors.append(mid)
        p=np.array(verts)@O.T - self.ctrl - np.array([-.5,.5,.5]); tri=p[np.array(faces)]
        if norms:
            assert (np.array(nidx)>=0).all()
            n=norm(np.array(norms)@O.T)[np.array(nidx)]
            # Legacy OBJ contains two nearly-collinear, nonzero-area facets with a zero split normal.
            # Repair only the invalid corners, without moving a vertex or replacing either triangle.
            bad=(np.linalg.norm(n,axis=2)<1.e-6)
            if np.any(bad):
                geometric=norm(np.cross(tri[:,1]-tri[:,0],tri[:,2]-tri[:,0]))
                assert (np.linalg.norm(geometric[bad.any(axis=1)],axis=1)>.99).all()
                n=np.where(bad[:,:,None],geometric[:,None,:],n)
        else:n=np.repeat(norm(np.cross(tri[:,1]-tri[:,0],tri[:,2]-tri[:,0]))[:,None,:],3,1)
        for t,ns,c in zip(tri,n,colors):self.add(part,t,ns,c)
    def glb(self,path):
        self.source(path);raw=path.read_bytes(); jlen=struct.unpack_from("<I",raw,12)[0];d=json.loads(raw[20:20+jlen]);blob=raw[28+jlen:]
        def acc(i):
            a=d['accessors'][i];v=d['bufferViews'][a['bufferView']];dt=np.dtype({5126:'<f4',5121:'u1',5123:'<u2',5125:'<u4'}[a['componentType']]);q={'VEC3':3,'SCALAR':1}[a['type']]
            return np.ndarray((a['count'],q),dtype=dt,buffer=blob,offset=v.get('byteOffset',0)+a.get('byteOffset',0),strides=(v.get('byteStride',q*dt.itemsize),dt.itemsize))
        anim={}
        for c in d['animations'][0]['channels']:
            s=d['animations'][0]['samplers'][c['sampler']]; assert s['interpolation']=='LINEAR' and c['target']['path']=='translation'
            t=acc(s['input']).ravel(); pos=acc(s['output']).astype(float); dif=pos -pos[0]
            track=np.stack([np.interp(t[0]+np.arange(121)/24,t,dif[:,k]) for k in range(3)],1)@B.T
            role='pin' if np.ptp(dif[:,1])>.05 else 'car';assert np.ptp(dif[:,0])>3
            anim[c['target']['node']]=(role,pos[0])
            if role in self.tracks: assert np.max(np.abs(np.array(self.tracks[role])-track))<3e-5
            self.tracks[role]=np.around(track,6).tolist()
        for i,node in enumerate(d['nodes']):
            role,base=anim.get(i,('fixed',node.get('translation',[0,0,0])));assert 'children' not in node
            x,y,z,w=node.get('rotation',[0,0,0,1]);r=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
            for pr in d['meshes'][node['mesh']]['primitives']:
                pts=(acc(pr['attributes']['POSITION'])*np.array(node.get('scale',[1,1,1]))@r.T+base)@B.T-self.ctrl
                normals=norm((acc(pr['attributes']['NORMAL'])/np.array(node.get('scale',[1,1,1])))@r.T@B.T)
                m=d['materials'][pr['material']];pbr=m['pbrMetallicRoughness']; mat=self.material(m['name'],{'Kd':pbr['baseColorFactor'][:3],'Pr':[pbr['roughnessFactor']],'Pm':[pbr['metallicFactor']]})
                ix=acc(pr['indices']).ravel()
                self.add(role,pts[ix],normals[ix],mat)
    def output(self,write):
        folder=A/'models/workshop'/self.id; tex=A/'textures/workshop'; entries={}
        def check(path,data):
            if write:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
            assert path.read_bytes()==data,path
        for p,rows in self.parts.items():
            unique=list(dict.fromkeys(rows));index={v:i for i,v in enumerate(unique)}
            assert len(unique)<65536 and len(rows)%3==0
            payload=struct.pack('>4sII',b'OWR1',len(unique),len(rows))+b''.join(unique)+np.array([index[v] for v in rows],dtype='>u2').tobytes()
            path=folder/(p+'.mesh.gz')
            if write:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(gzip.compress(payload,mtime=0))
            assert gzip.decompress(path.read_bytes())==payload
            entries[p]={'triangles':len(rows)//3,'vertices':len(unique),'uncompressedSha256':hashlib.sha256(payload).hexdigest()}
        w=16*len(self.mats);base=Image.new('RGB',(w,16));spec=Image.new('RGB',(w,16))
        for i,(_,rgb,rough,metal) in enumerate(self.mats):
            box=(i*16,0,(i+1)*16,16);base.paste(rgb,box)
            # Conventional shader-pack specular map (LabPBR): smoothness, dielectric F0, no porosity.
            # Do not advertise a hardcoded conductor species for authored mixed metal/paint.
            spec.paste((round(255*(1-rough)),round(255*(.04+.25*metal)),0),box)
        for img,suffix in [(base,''),(spec,'_s')]:
            out=io.BytesIO();img.save(out,format='PNG');check(tex/(self.id+suffix+'.png'),out.getvalue())
        obj={'format':1,'sourceSha256':self.sources,'materialSlots':len(self.mats),'materials':self.mats,'parts':entries,'tracks':self.tracks}
        check(folder/'scene.json',(json.dumps(obj,ensure_ascii=False,separators=(',',':'))+'\n').encode())
        print(self.id,sum(v['triangles'] for v in entries.values()),'triangles;',len(self.mats),'materials;',entries.keys())
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--write',action='store_true');a=ap.parse_args()
    for name,c,files in [
        ('processing_plus',(12,1,0),{'fixed':'fixo.obj','hammer':'curso.obj','gauge':'indicador.obj'}),
        ('assembling_plus',(11,2,0),{}),
        ('separating_plus',(2,2,0),{'fixed':'export/fixo.obj','drum':'export/rotor.obj','grain':'export/amostra_peneiramento.obj'}),
        ('mixing_plus',(1,1,1),{'fixed':'modelo/fixos.obj','impeller':'modelo/impulsor.obj','bath':'modelo/liquido.obj'})]:
        scene=Scene(name,(-c[0],c[1],c[2]))
        for key,f in files.items():scene.obj(key,G/name/f)
        if not files:scene.glb(G/name/'modelo/cabecote-montagem.glb')
        scene.output(a.write)
if __name__=='__main__':main()
