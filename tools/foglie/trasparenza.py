"""Più buchi nelle foglie di faggio e di jacaranda (come la quercia vanilla, circa un terzo).
Si tolgono i pixel più scuri che stanno già vicino a un buco, così i buchi si allargano tra i ciuffi invece di bucare le foglie a caso."""
from PIL import Image, ImageDraw, ImageFont
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def bucherella(nome, obiettivo=0.30):
    im=Image.open(T+nome+'.png').convert('RGBA'); px=im.load()
    pieno=lambda x,y: px[x%16,y%16][3]>=128   # la texture si ripete: i bordi si toccano con il blocco vicino
    while sum(1 for y in range(16) for x in range(16) if not pieno(x,y))/256 < obiettivo:
        cand=[(lum(px[x,y]),x,y) for y in range(16) for x in range(16) if pieno(x,y)
              and any(not pieno(x+a,y+b) for a,b in ((1,0),(-1,0),(0,1),(0,-1)))]
        cand.sort(); _,x,y=cand[0]; px[x,y]=(0,0,0,0)
    return im
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(4*(W+16)+20,2*W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,n in enumerate(('beech_leaves','jacaranda_leaves')):
    nuovo=bucherella(n); nuovo.save(n+'.png')
    for j,(im,et) in enumerate(((Image.open(T+n+'.png').convert('RGBA'),'prima'),(nuovo,'dopo'))):
        x=10+(2*i+j)*(W+16)
        # sfondo cielo, come le vedi in gioco
        out.paste((120,166,230),(x,8,x+W,8+W)); t=im.resize((W,W),0); out.paste(t,(x,8),t)
        for k in range(4):
            tt=im.resize((W//2,W//2),0); xx=x+(k%2)*(W//2); yy=W+16+(k//2)*(W//4)
        d.text((x,W+14),f"{n.split('_')[0]} {et}",fill=(230,230,230),font=f)
out=out.crop((0,0,out.width,W+36)); out.save('/home/claude/doc_img/foglie_trasparenza.png')
