"""Mattoni di sale, lapislazzuli e olivina sulla struttura dei mattoni di zolfo vanilla.
Ogni pixel prende il tono del materiale che sta nella stessa posizione in classifica di chiarezza (vedi persiane.py),
con la tavolozza presa dai mattoni attuali di ciascun materiale."""
from PIL import Image, ImageDraw, ImageFont
import bisect
V='/home/claude/jar264/assets/minecraft/textures/block/'
P='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/pietre/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
def ricolora(src,ref):
    im=Image.open(src).convert('RGB').crop((0,0,16,16)); px=im.load()
    pal=sorted(Image.open(ref).convert('RGB').crop((0,0,16,16)).get_flattened_data(),key=L)
    ls=sorted(L(px[x,y]) for y in range(16) for x in range(16))
    out=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16):
            l=L(px[x,y]); q=(bisect.bisect_left(ls,l)+bisect.bisect_right(ls,l))/2/256
            out.putpixel((x,y),pal[min(255,int(q*256))])
    return out
MAT=[('sale','salt_bricks'),('lapislazzuli','lapis_bricks'),('olivina','olivine_bricks')]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(130+3*(W+30),3*(W+36)+10),(40,38,48)); d=ImageDraw.Draw(out)
for r,(nm,n) in enumerate(MAT):
    nuovo=ricolora(V+'sulfur_bricks.png',P+n+'.png'); nuovo.save(f'/home/claude/riccos-mod/tools/set/{n}.png')
    y=8+r*(W+36); d.text((10,y+W//2-8),nm,fill=(255,255,255),font=fb)
    for i,(lab,im) in enumerate((('prima',Image.open(P+n+'.png').convert('RGB')),('nuovi',nuovo))):
        x=130+i*(W+30); out.paste(im.resize((W,W),0),(x,y)); d.text((x,y+W+4),f'{2*r+i+1} {lab}',fill=(255,220,120) if i else (180,180,180),font=f)
    t=nuovo.resize((W//3,W//3),0); x=130+2*(W+30)
    for a in range(3):
        for b in range(3): out.paste(t,(x+a*(W//3),y+b*(W//3)))
out.save('/home/claude/doc_img/mattoni_zolfo.png')
