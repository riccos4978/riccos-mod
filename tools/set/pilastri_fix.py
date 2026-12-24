"""Colonna di ardesia: le tre doghe diventano larghe uguali (4 pixel) con le scanalature a 0, 5, 10, 15.
Colonna d'olivina: un bordino di un pixel, più scuro e più saturo, chiaro a sinistra/in alto e scuro a destra/in basso."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
P='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/pilastri/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
ds=Image.open(P+'deepslate_pillar_side.png').convert('RGB'); prima_ds=ds.copy()
cols=[0,1,2,3,4,5,6,7,8,13,9,10,11,12,14,15]   # colonne vecchie, nell'ordine nuovo
nuovo=Image.new('RGB',(16,16))
for x,c in enumerate(cols):
    for y in range(16): nuovo.putpixel((x,y),ds.getpixel((c,y)))
nuovo.save('/home/claude/riccos-mod/tools/set/deepslate_pillar_side.png')
def bordino(im,alto=True):
    pal=sorted(set(im.get_flattened_data()),key=L); scuro=pal[0]
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in scuro])
    sc=tuple(round(a*255) for a in colorsys.hsv_to_rgb(h,min(1,s*1.15),v*0.80))    # contorno più scuro e saturo
    ch=pal[0]                                                                # lato in luce: un tono scuro ma non il più scuro
    out=im.copy()
    for i in range(16):
        out.putpixel((0,i),ch); out.putpixel((15,i),sc)
        if alto: out.putpixel((i,0),ch); out.putpixel((i,15),sc)
    if alto: out.putpixel((15,0),pal[1]); out.putpixel((0,15),pal[1])
    return out
os_=Image.open(P+'olivine_pillar_side.png').convert('RGB'); ot=Image.open(P+'olivine_pillar_top.png').convert('RGB')
os2=bordino(os_,alto=False); ot2=bordino(ot,alto=True)
os2.save('/home/claude/riccos-mod/tools/set/olivine_pillar_side.png'); ot2.save('/home/claude/riccos-mod/tools/set/olivine_pillar_top.png')
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
voci=[('1 ardesia prima',prima_ds),('2 ardesia nuova',nuovo),('3 olivina lato prima',os_),('4 olivina lato nuova',os2),('5 olivina sopra prima',ot),('6 olivina sopra nuova',ot2)]
out=Image.new('RGB',(len(voci)*(W+26)+10,W+3*(W//3)+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(voci):
    x=10+i*(W+26); out.paste(im.resize((W,W),0),(x,8)); d.text((x,W+12),n,fill=(255,220,120) if 'nuova' in n else (180,180,180),font=f)
    if 'sopra' not in n:
        for j in range(3): out.paste(im.resize((W//3,W//3),0),(x+W//3,W+32+j*(W//3)))
out.save('/home/claude/doc_img/pilastri_fix.png')
