"""Cime dei tronchi: il bordo esterno prende i colori della corteccia (o del legno scortecciato per i tronchi scortecciati),
come nei tronchi vanilla. L'interno ad anelli resta com'è."""
from PIL import Image, ImageDraw, ImageFont
from collections import Counter
import random
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def tavolozza(p):
    im=Image.open(p).convert('RGB').crop((0,0,16,16))
    # i colori più usati: così le scintille luminose (spirito, vuoto) non finiscono nel bordo
    return sorted([c for c,_ in Counter(im.get_flattened_data()).most_common(8)],key=lum)
def anello(x,y): return x in (0,15) or y in (0,15)
def sistema(top,lato,seme):
    im=Image.open(top).convert('RGBA'); px=im.load(); pal=tavolozza(lato); r=random.Random(seme)
    # bordo: 1 pixel tutto intorno, più qualche pixel del secondo giro (lo "sporco" della guida, circa uno su quattro)
    pts=[(x,y) for y in range(16) for x in range(16) if anello(x,y) or ((x in (1,14) or y in (1,14)) and r.random()<0.25)]
    ls=[lum(px[p]) for p in pts]; lo,hi=min(ls),max(ls)
    for p,l in zip(pts,ls):
        x,y=p; t=(l-lo)/max(1,hi-lo)
        # luce da in alto a sinistra: bordo alto e sinistro un tono più chiaro, basso e destro un tono più scuro
        k=round(t*(len(pal)-1)) + (1 if (y==0 or x==0) else -1 if (y==15 or x==15) else 0)
        px[p]=pal[max(0,min(len(pal)-1,k))]+(255,)
    return im
legni=['baobab','beech','charcoal','jacaranda','olive','palm','palo_verde','spirit','void','willow']
S=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11)
out=Image.new('RGB',(len(legni)*(3*S+24)+10,2*(S+24)+10),(40,38,48)); d=ImageDraw.Draw(out)
import os
for i,l in enumerate(legni):
    x=10+i*(3*S+24)
    for r,pre in enumerate(('','stripped_')):
        y=8+r*(S+24); top=T+f'{pre}{l}_log_top.png'; lato=T+f'{pre}{l}_log.png'
        if not os.path.exists(top): continue
        nuovo=sistema(top,lato,i*2+r); nuovo.save(f'{pre}{l}_log_top.png')
        for j,im in enumerate((Image.open(lato),Image.open(top),nuovo)):
            out.paste(im.convert('RGB').crop((0,0,16,16)).resize((S,S),0),(x+j*(S+2),y))
        d.text((x,y+S+4),(pre+l)+'  lato / prima / dopo',fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/cime_tronchi.png')
