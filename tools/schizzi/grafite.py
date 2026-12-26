"""Disegni del ricettario: l'icona colorata così com'è, ma con i toni della grafite della versione B
(più scuro il colore, più calcata la matita; i chiari restano carta). Nient'altro."""
from PIL import Image, ImageDraw, ImageFont
I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
GRAFITE=(58,54,50)
def grafite(png):
    src=Image.open(png).convert('RGBA').crop((0,0,16,16)); out=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            p=src.getpixel((x,y))
            if not p[3]: continue
            l=(0.3*p[0]+0.59*p[1]+0.11*p[2])/255
            l=max(0,min(1,(l-0.12)*1.25))
            al=int(max(0,0.97-l)*235)
            if al>14: out.putpixel((x,y),GRAFITE+(min(235,al),))
    return out
if __name__=='__main__':
    L=['zuppa_pesce','risotto_zucca','spezzatino_montone','polpette_salsa','manzo_umido','zuppa_zucca','te_camomilla','fd/ratatouille','pollo_arrosto','torta_fragole']
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=112; carta=(236,226,196)
    out=Image.new('RGB',(20+len(L)*(S+12),2*(S+10)+40),(46,46,52)); d=ImageDraw.Draw(out)
    for i,n in enumerate(L):
        x=20+i*(S+12)
        for k,im in enumerate([Image.open(I+n+'.png').convert('RGBA').crop((0,0,16,16)),grafite(I+n+'.png')]):
            bg=Image.new('RGBA',(16,16),carta+(255,)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((S,S),0),(x,10+k*(S+10)))
        d.text((x,2*(S+10)+14),f'{i+1} {n.split("/")[-1].replace("_"," ")}',font=f,fill=(230,230,230))
    out.save('/mnt/user-data/outputs/ricettario_disegni.png')
