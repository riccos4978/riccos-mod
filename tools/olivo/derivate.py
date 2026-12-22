import glob,os,bisect
from PIL import Image
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
M='/home/claude/riccos-mod/src/main/resources/assets/minecraft/textures/'
O='/tmp/olivo/out/'; D=O+'derivate/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def palette(fs):
    # colori distinti (non pesati per quanti pixel): così la scala resta piena, dal contorno al riflesso
    px=set()
    for f in fs: px|={p[:3] for p in Image.open(f).convert('RGBA').getdata() if p[3]>0}
    return sorted(px,key=lum)
def mappa(src,dst):
    s=[lum(c) for c in src]
    return lambda c: dst[min(len(dst)-1,int(bisect.bisect_left(s,lum(c))/max(1,len(s))*len(dst)))]
lW=palette([T+'block/willow_planks.png',T+'block/stripped_willow_log.png',T+'block/stripped_willow_log_top.png'])
lO=palette([O+'olive_planks.png'])
cW=palette([T+'block/willow_log.png']); cO=palette([O+'olive_log.png'])
fl=mappa(lW,lO); fc=mappa(cW,cO); cWs=set(cW); lWs=set(lW)
fatti=[]
fonti=glob.glob(T+'**/*willow*.png',recursive=True)+glob.glob(M+'**/*willow*.png',recursive=True)
for f in fonti:
    n=os.path.basename(f)
    if any(k in f for k in ('painting','fronds','weeping')): continue
    # quelle che hai già disegnato tu non le rifaccio
    rel=f.replace(T,'').replace(M,'minecraft/')
    base=rel.replace('willow','olive')
    if 'carved' in base or base.endswith(('block/olive_planks.png','block/olive_log.png','block/olive_log_top.png','block/stripped_olive_log.png','block/stripped_olive_log_top.png','block/olive_leaves.png','block/olive_sapling.png','block/olive_door_top.png','block/olive_door_bottom.png','block/olive_trapdoor.png','item/olive_door.png','item/olive_boat.png','item/olive_sign.png','item/olive_hanging_sign.png')): continue
    im=Image.open(f).convert('RGBA'); p=im.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            c=p[x,y]
            if c[3]==0: continue
            rgb=c[:3]
            dc=min(sum((a-b)**2 for a,b in zip(rgb,k)) for k in cWs); dl=min(sum((a-b)**2 for a,b in zip(rgb,k)) for k in lWs)
            nn=rgb if min(dc,dl)>1600 and 'hanging_signs' not in f else (fc(rgb) if dc<dl else fl(rgb))
            p[x,y]=nn+(c[3],)
    d=D+base; os.makedirs(os.path.dirname(d),exist_ok=True); im.save(d); fatti.append(base)
print(len(fatti)); print('\n'.join(sorted(fatti)))
