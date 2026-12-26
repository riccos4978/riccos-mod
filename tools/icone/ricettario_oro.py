"""Ricettario verde: tre modi di mettere l'oro al posto dell'etichetta."""
import sys; sys.path.insert(0,'.')
from PIL import Image, ImageDraw, ImageFont
base=Image.open('/tmp/n4_ricettario.png').convert('RGBA')
VERDE_COP=(91,140,104)
# tolgo l'etichetta: i pixel d'oro tornano verde copertina
for y in range(16):
    for x in range(16):
        p=base.getpixel((x,y))
        if p[3] and p[0]>150 and p[1]>110 and p[2]<110: base.putpixel((x,y),VERDE_COP+(255,))
ORO=[(140,98,30),(206,158,46),(250,220,104)]
def con(punti):
    im=base.copy()
    for x,y,t in punti: im.putpixel((x,y),ORO[t]+(255,))
    return im
OP={
 'A cantonali agli angoli': con([(8,1,2),(9,1,1),(8,2,1),(1,5,2),(1,6,1),(2,5,1),(14,6,1),(15,6,0),(13,6,1),(7,9,1),(8,9,0),(7,8,1)]),
 'B due righe d\'oro': con([(4,4,2),(5,4,1),(6,5,1),(7,5,1),(8,6,1),(9,6,1),(10,7,0),(6,3,2),(7,3,1),(8,4,1),(9,4,1),(10,5,1),(11,5,1),(12,6,0)]),
 'C fermaglio sul taglio': con([(12,7,2),(13,7,1),(13,8,1),(12,8,1),(13,9,0)]),
}
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
S=112; out=Image.new('RGB',(3*(S+60)+20,S+50),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(OP.items()):
    im.save(f'/tmp/ric_{n[0]}.png'); x=20+i*(S+60)
    bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((S,S),0),(x,10))
    d.text((x,S+18),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/ricettario_oro.png')
