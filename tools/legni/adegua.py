"""Assi sulla struttura di luci/ombre di pioppo o quercia pallida, tenendo il colore medio di ogni legno."""
from PIL import Image
import colorsys, os
V='/home/claude/jar264/assets/minecraft/textures/block/'; M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def hsv(c): return colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
def media(im):
    px=[hsv(c) for c in im.getdata() if c[3]]; n=len(px)
    return [sum(p[i] for p in px)/n for i in range(3)]
def adegua(rif,legno):
    R=Image.open(V+rif+'.png').convert('RGBA'); L=Image.open(legno).convert('RGBA')
    hr,sr,vr=media(R); hl,sl,vl=media(L)
    o=Image.new('RGBA',R.size)
    for y in range(R.size[1]):
        for x in range(R.size[0]):
            h,s,v=hsv(R.getpixel((x,y)))
            dh=((h-hr+0.5)%1)-0.5
            # guida: dove il riferimento scurisce, la saturazione sale; dove schiarisce, scende
            nv=min(1,max(0,vl+(v-vr)*1.05))
            ns=min(1,max(0,sl*(s/sr if sr>0.02 else 1)*(1+(vr-v)*0.8)))
            o.putpixel((x,y),tuple(int(q*255) for q in colorsys.hsv_to_rgb((hl+dh*0.6)%1,ns,nv))+(255,))
    return o
if __name__=='__main__':
    os.makedirs('/tmp/adegua',exist_ok=True)
    for w in ('jacaranda','beech','palo_verde','spirit','void','willow'):
        for rif in ('poplar_planks','pale_oak_planks'):
            adegua(rif,M+f'{w}_planks.png').save(f'/tmp/adegua/{w}_{rif.split("_")[0]}.png')
