"""Ricolora una texture di un colore esistente in uno dei quattro colori nuovi.
Si parte dal colore vanilla più vicino (bordeaux e corallo dal rosso, salvia dal verde, ocra dal giallo): i pixel
colorati spostano tinta, saturazione e luminosità di quanto distano i due colori base; i pixel neutri (legno, ferro,
cornici) restano come sono. Così ogni texture tiene le sue ombre e i suoi dettagli."""
import colorsys
from PIL import Image
BASE={'red':(142,33,33),'green':(73,91,36),'yellow':(240,175,21),'orange':(224,97,0),'purple':(121,42,172),'cyan':(21,119,136),'magenta':(169,48,159),'pink':(213,101,142)}
NUOVI={'bordeaux':((112,26,44),'red'),'coral':((232,108,88),'red'),'sage':((126,148,108),'green'),'ochre':((196,138,44),'yellow'),'lilac':((182,150,212),'purple'),'aquamarine':((92,200,180),'cyan'),
       'forest':((30,70,46),'green'),'cream':((236,226,196),'yellow'),'teal':((16,166,168),'cyan'),'mauve':((170,110,132),'pink')}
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

# terracotta: i colori nuovi partiti dal viola e dal ciano hanno anche una terracotta spenta loro (la terracotta viola
# vanilla tira al rosso, quella ciano al grigio): i pixel con lo stesso "colore" della terracotta di riferimento
# (stessa direzione nel cubo RGB, a qualsiasi luminosità) prendono la tinta spenta del colore nuovo
TERRA_RIF={'purple':(118,70,86),'cyan':(86,91,91),'green':(76,83,42),'yellow':(186,133,35),'pink':(161,78,78)}
TERRA={'lilac':(150,112,150),'aquamarine':(92,138,128),'forest':(46,74,60),'cream':(224,202,160),'teal':(54,112,124),'mauve':(182,136,140)}
# per i colori aggiunti dopo, la terracotta spenta vale solo nei file di terracotta (nome passato da chi chiama):
# il verde e il rosa vanilla hanno il cemento nella stessa "direzione" della terracotta, e altrimenti diventerebbero terracotta
SOLO_TERRACOTTA={'forest','cream','teal','mauve'}
_trasforma_base=trasforma
def trasforma(im,nuovo,nome=''):
    out=_trasforma_base(im,nuovo)
    if nuovo not in TERRA: return out
    if nuovo in SOLO_TERRACOTTA and not ('terracotta' in nome and 'glazed' not in nome): return out
    rif=TERRA_RIF[NUOVI[nuovo][1]]; t=TERRA[nuovo]
    sr=sum(rif); dr=[c/sr for c in rif]
    src=im.convert('RGBA'); ps=src.load(); px=out.load()
    for y in range(out.height):
        for x in range(out.width):
            p=ps[x,y]
            if not p[3] or sum(p[:3])<30: continue
            sp=sum(p[:3]); d=[c/sp for c in p[:3]]
            if max(abs(a-b) for a,b in zip(d,dr))<0.07:
                k=sp/sr; px[x,y]=tuple(max(0,min(255,int(c*k))) for c in t)+(p[3],)
    return out
