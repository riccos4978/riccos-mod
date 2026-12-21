"""Set di legno di baobab: copia i file del salice cambiando nome, texture base da Nekomas Fixed (MIT),
texture derivate (falò, ceppo, persiana, credenza, intagliato...) ricolorate dal salice con la palette del baobab."""
import os, re, json, glob, shutil, sys
from PIL import Image
R='/home/claude/riccos-mod/src/main/resources/'
N='/tmp/altre/n/assets/'
SALTA=re.compile(r'weeping_willow|willow_fronds|worldgen|trees_swamp|willow_grande|willow_piccolo')
def nuovo(p): return p.replace('willow','baobab')
# 1) file json con willow nel nome -> copia
for f in glob.glob(R+'**/*willow*',recursive=True):
    if os.path.isdir(f) or f.endswith('.png') or SALTA.search(f) or '/lang/' in f: continue
    d=nuovo(f); os.makedirs(os.path.dirname(d),exist_ok=True)
    t=open(f).read().replace('willow','baobab').replace('Willow','Baobab')
    open(d,'w').write(t)
# 2) liste (tag, block_transformer) che nominano il salice: aggiungo il baobab
for f in glob.glob(R+'data/**/*.json',recursive=True):
    if 'willow' in os.path.basename(f) or 'baobab' in os.path.basename(f) or SALTA.search(f): continue
    t=open(f).read()
    if 'willow' not in t: continue
    j=json.loads(t)
    if isinstance(j,dict) and isinstance(j.get('values'),list):
        v=j['values']
        for x in list(v):
            if isinstance(x,str) and 'willow' in x and 'fronds' not in x and nuovo(x) not in v: v.insert(v.index(x)+1,nuovo(x))
        json.dump(j,open(f,'w'),indent=1)
    elif 'block_transformer' in f:
        # duplico le voci del salice
        s=json.dumps(j)
        def dup(o):
            if isinstance(o,list):
                out=[]
                for e in o:
                    out.append(dup(e))
                    if 'willow' in json.dumps(e): out.append(json.loads(json.dumps(e).replace('willow','baobab')))
                return out
            if isinstance(o,dict): return {k:dup(v) for k,v in o.items()}
            return o
        json.dump(dup(j),open(f,'w'),indent=1)
    else: print('da vedere',f)
# 3) lingue
for L,(a,b) in {'en_us':('Willow','Baobab'),'it_it':('salice','baobab')}.items():
    p=R+f'assets/riccos/lang/{L}.json'; j=json.load(open(p))
    for k,v in list(j.items()):
        if 'willow' in k and 'fronds' not in k and 'weeping' not in k:
            j[nuovo(k)]=v.replace(a,b).replace(a.capitalize(),b.capitalize()).replace('Willow','Baobab').replace('Salice','Baobab')
    json.dump(j,open(p,'w'),indent=2,ensure_ascii=False)
# 4) texture base da Nekomas
NB=N+'nekomasfixed/textures/'; T=R+'assets/riccos/textures/'
base={'block/baobab_log.png':'block/baobab_log.png','block/baobab_log_top.png':'block/baobab_log_top.png','block/stripped_baobab_log.png':'block/stripped_baobab_log.png',
 'block/stripped_baobab_log_top.png':'block/stripped_baobab_log_top.png','block/baobab_planks.png':'block/baobab_planks.png','block/baobab_leaves.png':'block/baobab_leaves.png',
 'block/baobab_sapling.png':'block/baobab_sapling.png','block/baobab_door_top.png':'block/baobab_door_top.png','block/baobab_door_bottom.png':'block/baobab_door_bottom.png',
 'block/baobab_trapdoor.png':'block/baobab_trapdoor.png','block/baobab_shelf.png':'block/baobab_shelf.png','block/baobab_sign.png':'block/baobab_sign.png',
 'block/baobab_hanging_sign.png':'block/baobab_hanging_sign.png','item/baobab_door.png':'item/baobab_door.png','item/baobab_sign.png':'item/baobab_sign.png',
 'item/baobab_hanging_sign.png':'item/baobab_hanging_sign.png','item/baobab_boat.png':'item/baobab_boat.png','item/baobab_chest_boat.png':'item/baobab_chest_boat.png',
 'entity/boat/baobab.png':'entity/boat/baobab.png','entity/chest_boat/baobab.png':'entity/chest_boat/baobab.png'}
for a,b in base.items(): shutil.copy(NB+a,T+b)
M=R+'assets/minecraft/textures/'
shutil.copy(NB+'block/baobab_sign.png',M+'block/baobab_sign.png'); shutil.copy(NB+'block/baobab_hanging_sign.png',M+'block/baobab_hanging_sign.png')
shutil.copy(N+'minecraft/textures/gui/signs/baobab.png',M+'gui/signs/baobab.png'); shutil.copy(N+'minecraft/textures/gui/hanging_signs/baobab.png',M+'gui/hanging_signs/baobab.png')
# 5) texture derivate: ricoloro quelle del salice con la palette del baobab (stessa luminosità relativa)
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def palette(fs):
    px=[]
    for f in fs:
        im=Image.open(f).convert('RGBA'); px+=[p[:3] for p in im.getdata() if p[3]>0]
    return sorted(px,key=lum)
def mappa(src,dst):
    s=[lum(c) for c in src]
    def f(c):
        l=lum(c); import bisect
        q=bisect.bisect_left(s,l)/max(1,len(s)); return dst[min(len(dst)-1,int(q*len(dst)))]
    return f
legnoW=palette([T+'block/willow_planks.png',T+'block/stripped_willow_log.png',T+'block/stripped_willow_log_top.png'])
legnoB=palette([T+'block/baobab_planks.png',T+'block/stripped_baobab_log.png',T+'block/stripped_baobab_log_top.png'])
cortW=palette([T+'block/willow_log.png']); cortB=palette([T+'block/baobab_log.png'])
fl=mappa(legnoW,legnoB); fc=mappa(cortW,cortB)
cortW_set=set(cortW); legW_set=set(legnoW)
fatti=[]
for f in glob.glob(T+'**/*willow*.png',recursive=True):
    d=nuovo(f)
    if os.path.exists(d) or 'painting' in f or 'fronds' in f: continue
    im=Image.open(f).convert('RGBA'); p=im.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            c=p[x,y]
            if c[3]==0: continue
            rgb=c[:3]
            # pixel di corteccia -> corteccia del baobab, il resto -> legno
            dc=min(sum((a-b)**2 for a,b in zip(rgb,k)) for k in cortW_set) if cortW_set else 1e9
            dl=min(sum((a-b)**2 for a,b in zip(rgb,k)) for k in legW_set)
            n=fc(rgb) if dc<dl else fl(rgb)
            # i colori lontani da tutti e due (ferro, fuoco, braci...) restano com'erano
            if min(dc,dl)>1600: n=rgb
            p[x,y]=n+(c[3],)
    os.makedirs(os.path.dirname(d),exist_ok=True); im.save(d); fatti.append(d)
for f in glob.glob(T+'**/*willow*.png.mcmeta',recursive=True):
    if not os.path.exists(nuovo(f)): shutil.copy(f,nuovo(f))
print('\n'.join(x.replace(T,'') for x in fatti))
