"""Cima della colonna di porfido: stessa forma, solo il disco interno (i pixel di tono 5) prende le ombre.
Disco in rilievo, luce da in alto a sinistra: chiaro in alto a sinistra, scuro in basso a destra, un po' di sporco."""
from PIL import Image, ImageDraw, ImageFont
import random
P='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/pilastri/porphyry_pillar_top.png'
im=Image.open(P).convert('RGB'); L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
cs=sorted(set(im.get_flattened_data()),key=L); r=random.Random(4)
nuovo=im.copy()
disco=[(x,y) for y in range(16) for x in range(16) if cs.index(im.getpixel((x,y)))==5]
lo=min(x+y for x,y in disco); hi=max(x+y for x,y in disco)
for y in range(16):
    for x in range(16):
        if cs.index(im.getpixel((x,y)))==5:
            t=2*(x+y-lo)/(hi-lo)-1         # -1 in alto a sinistra, +1 in basso a destra
            v=round(5.0-3.0*t)     # da 8 a 2
            if r.random()<0.10: v+=r.choice((-1,1))
            nuovo.putpixel((x,y),cs[max(1,min(8,v))])
nuovo.save('porphyry_pillar_top.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
out=Image.new('RGB',(2*W+40,W+34),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,t) in enumerate((('1 prima',im),('2 nuova',nuovo))):
    out.paste(t.resize((W,W),0),(10+i*(W+20),8)); d.text((10+i*(W+20),W+12),n,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/porfido_cima.png')
