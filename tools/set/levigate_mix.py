"""Levigate: mix delle sette texture vanilla levigate (andesite, diorite, granito, tufo, pietranera, pietra liscia, ardesia).
Ogni texture diventa una mappa di toni 0-1, poi le mappe vengono combinate; il risultato si equalizza e si ricolora con la rampa."""
from PIL import Image, ImageDraw, ImageFont
import colorsys, random
V='/home/claude/jar264/assets/minecraft/textures/block/'
def rampa(h,n,ss,sc,v0,v1,caldo=0.02):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
AME=rampa(0.765,9,0.80,0.32,0.20,0.88,caldo=-0.02)
AMB=rampa(0.058,9,0.97,0.62,0.26,0.97,caldo=-0.02)
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
lev=['polished_andesite','polished_diorite','polished_granite','polished_tuff','polished_blackstone','smooth_stone','polished_deepslate']
def mappa(n):
    im=Image.open(V+n+'.png').convert('RGB').crop((0,0,16,16)); v=[[L(im.getpixel((x,y))) for x in range(16)] for y in range(16)]
    lo=min(map(min,v)); hi=max(map(max,v)); return [[(a-lo)/(hi-lo) for a in r] for r in v]
M={n:mappa(n) for n in lev}
def equalizza(m):
    """i toni si spalmano su tutta la rampa, così il mix non viene grigio e piatto"""
    flat=sorted(a for r in m for a in r); return [[flat.index(a)/255 for a in r] for r in m]
def media(nomi,pesi=None):
    pesi=pesi or [1]*len(nomi); s=sum(pesi)
    return [[sum(p*M[n][y][x] for n,p in zip(nomi,pesi))/s for x in range(16)] for y in range(16)]
# A: tutte e sette insieme
A=equalizza(media(lev))
# B: cornice dell'ardesia, dentro la media delle altre
B=equalizza(media(lev,[1,1,1,1,1,1,4]))
# C: cornice smussata di pietra liscia e andesite, interno mosso da tufo e granito
C=equalizza(media(lev,[2,1,2,3,1,2,1]))
def calma(m,k=0.6):
    """l'interno si avvicina ai toni medi, il bordo smussato resta forte"""
    return [[a if x in (0,15) or y in (0,15) else 0.5+(a-0.5)*k for x,a in enumerate(r)] for y,r in enumerate(m)]
A,B,C=calma(A),calma(B),calma(C)
def colora(m,R,taglio=(0.04,0.16,0.30,0.46,0.62,0.76,0.88,0.96)):
    im=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),R[sum(m[y][x]>t for t in taglio)])
    return im
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
mix=[('A tutte uguali',A),('B più ardesia',B),('C più tufo e granito',C)]
out=Image.new('RGB',(110+3*(W+14)+3*(W+14),2*(W+34)+40),(40,38,48)); d=ImageDraw.Draw(out)
d.text((110,6),'blocco singolo',fill=(255,220,120),font=fb); d.text((110+3*(W+14),6),'pavimento 3x3',fill=(255,220,120),font=fb)
for r,(nm,R) in enumerate((('ametista',AME),('ambra',AMB))):
    y=30+r*(W+34); d.text((10,y+W//2-8),nm,fill=(255,255,255),font=fb)
    for i,(lab,m) in enumerate(mix):
        im=colora(m,R); im.save(f'levmix_{nm}_{"ABC"[i]}.png')
        x=110+i*(W+14); out.paste(im.resize((W,W),0),(x,y)); d.text((x,y+W+4),lab,fill=(230,230,230),font=f)
        t=im.resize((W//3,W//3),0); x2=110+(3+i)*(W+14)
        for a in range(3):
            for b in range(3): out.paste(t,(x2+a*(W//3),y+b*(W//3)))
        d.text((x2,y+W+4),'ABC'[i],fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/levigate_mix.png')
