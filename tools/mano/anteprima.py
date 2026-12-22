import sys
from PIL import Image, ImageDraw, ImageFont
# uso: anteprima.py out.png "nome=percorso" ... (singola texture ripetuta 1x e 3x3)
out=sys.argv[1]; items=[a.split('=',1) for a in sys.argv[2:]]
S=8; W=16*S*3+16*S+40
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',22)
H=len(items)*(16*S*3+50)+10
im=Image.new('RGB',(W,H),(40,40,46)); d=ImageDraw.Draw(im)
for i,(n,p) in enumerate(items):
    t=Image.open(p).convert('RGBA'); t=t.crop((0,0,16,16))
    y=10+i*(16*S*3+50)
    d.text((10,y),f"{i+1}. {n}",fill=(240,240,240),font=font)
    big=t.resize((16*S,16*S),Image.NEAREST)
    im.paste(big,(10,y+34),big)
    tile=Image.new('RGBA',(48,48))
    for a in range(3):
        for b in range(3): tile.paste(t,(a*16,b*16))
    tile=tile.resize((16*S*3//1,16*S*3),Image.NEAREST)
    im.paste(tile,(16*S+30,y+34),tile)
im.save(out)
