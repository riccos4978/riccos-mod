import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from adegua import *
import glob, shutil
O='/tmp/adegua2/'; os.makedirs(O,exist_ok=True)
VIVI={'jacaranda','palo_verde','spirit','void'}
def adegua_vivo(rif,legno,sat=1.12,ombre=1.35):
    """come adegua, ma più saturo e con le ombre più profonde (due toni scuri in più)"""
    R=Image.open(V+rif+'.png').convert('RGBA'); L=Image.open(legno).convert('RGBA')
    hr,sr,vr=media(R); hl,sl,vl=media(L)
    o=Image.new('RGBA',R.size)
    for y in range(R.size[1]):
        for x in range(R.size[0]):
            h,s,v=hsv(R.getpixel((x,y))); dh=((h-hr+0.5)%1)-0.5; dv=v-vr
            if dv<0: dv*=ombre
            nv=min(1,max(0,vl+dv*1.05)); ns=min(1,max(0,sl*sat*(s/sr if sr>0.02 else 1)*(1+(vr-v)*0.9)))
            o.putpixel((x,y),tuple(int(q*255) for q in colorsys.hsv_to_rgb((hl+dh*0.6)%1,ns,nv))+(255,))
    return o
def scurisci(p,k=0.84):
    im=Image.open(p).convert('RGBA'); o=im.copy()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r,g,b,a=im.getpixel((x,y))
            if not a: continue
            h,s,v=hsv((r,g,b)); o.putpixel((x,y),tuple(int(q*255) for q in colorsys.hsv_to_rgb(h,min(1,s*1.08),v*k))+(a,))
    return o
for w in ('jacaranda','beech','palo_verde','spirit','void','willow'):
    src=M+f'{w}_planks.png'
    im=adegua_vivo('poplar_planks',src) if w in VIVI else adegua('poplar_planks',src)
    im.save(O+f'{w}_planks.png')
# faggio: tutto il set di legno un po' più scuro (non foglie e alberello)
R='/home/claude/riccos-mod/src/main/resources/assets/'
fag=[p for p in glob.glob(R+'**/*beech*.png',recursive=True) if 'leaves' not in p and 'sapling' not in p]
os.makedirs(O+'beech_set',exist_ok=True)
for p in fag:
    im=scurisci(O+'beech_planks.png') if p.endswith('/beech_planks.png') else scurisci(p)
    im.save(O+'beech_set/'+p.replace(R,'').replace('/','__'))
print(len(fag))
