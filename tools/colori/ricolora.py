"""Ricolora una texture di un colore esistente in uno dei quattro colori nuovi.
Si parte dal colore vanilla più vicino (bordeaux e corallo dal rosso, salvia dal verde, ocra dal giallo): i pixel
colorati spostano tinta, saturazione e luminosità di quanto distano i due colori base; i pixel neutri (legno, ferro,
cornici) restano come sono. Così ogni texture tiene le sue ombre e i suoi dettagli."""
import colorsys
from PIL import Image
BASE={'red':(142,33,33),'green':(73,91,36),'yellow':(240,175,21),'orange':(224,97,0)}
NUOVI={'bordeaux':((112,26,44),'red'),'coral':((232,108,88),'red'),'sage':((126,148,108),'green'),'ochre':((196,138,44),'yellow')}
def hsv(c): return colorsys.rgb_to_hsv(*[a/255 for a in c[:3]])
def trasforma(im,nuovo):
    target,rif=NUOVI[nuovo]; hr,sr,vr=hsv(BASE[rif]); ht,st,vt=hsv(target)
    out=im.convert('RGBA').copy(); px=out.load()
    for y in range(out.height):
        for x in range(out.width):
            p=px[x,y]
            if not p[3]: continue
            h,s,v=hsv(p)
            dh=min(abs(h-hr),1-abs(h-hr))
            if s<0.18 or dh>0.09: continue          # neutro o di un altro colore: resta
            h2=(h+(ht-hr))%1; s2=max(0,min(1,s*st/max(sr,0.01))); v2=max(0,min(1,v*vt/max(vr,0.01)))
            r,g,b=colorsys.hsv_to_rgb(h2,s2,v2); px[x,y]=(int(r*255),int(g*255),int(b*255),p[3])
    return out
