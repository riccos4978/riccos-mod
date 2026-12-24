"""Persiana d'olivo: il pezzo in alto ha due traverse (righe 4-5 e 13-14), quello in basso una sola (10-11).
Copio la traversa 13-14 del pezzo alto nelle righe 1-2 del pezzo basso, così le due estremità dell'anta sono uguali."""
from PIL import Image
P='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/shutter/olive_shutter.png'
a=Image.open(P).convert('RGBA'); prima=a.copy()
for (ux,uy),(lx,ly) in (((32,64),(64,64)),((32,80),(64,80)),((1,2),(65,2))):
    for dy,sy in ((1,13),(2,14)):
        for x in range(16): a.putpixel((lx+x,ly+dy),prima.getpixel((ux+x,uy+sy)))
a.save('/home/claude/riccos-mod/tools/persiane/olive_shutter.png')
from PIL import ImageDraw, ImageFont
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); H=64
out=Image.new('RGBA',(2*H+40,3*H+40),(40,38,48,255)); d=ImageDraw.Draw(out)
for k,im in enumerate((prima,a)):
    for j,(x,y) in enumerate(((32,64),(0,64),(64,64))):
        t=im.crop((x,y,x+16,y+16)).resize((H,H),0); out.paste(t,(10+k*(H+20),10+j*H),t)
d.text((10,3*H+16),'prima',fill=(180,180,180),font=f); d.text((H+30,3*H+16),'dopo',fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/olivo_persiana.png')
