"""Disegni a matita dei piatti per le pagine del ricettario: dall'icona 16x16 a un disegno 32x32 su trasparente
(si vede la carta del libro sotto). Contorno a matita con qualche interruzione, tratteggio in diagonale
nelle parti scure (incrociato in quelle più scure), le parti chiare restano carta."""
import random, colorsys
from PIL import Image, ImageDraw, ImageFont
I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
GRAFITE=(62,58,54)
def lum(p): return (0.3*p[0]+0.59*p[1]+0.11*p[2])/255
def schizzo(png, seme=0):
    r=random.Random(seme)
    src=Image.open(png).convert('RGBA').crop((0,0,16,16)).resize((32,32),Image.NEAREST)
    m=lambda x,y: 0<=x<32 and 0<=y<32 and src.getpixel((x,y))[3]>0
    out=Image.new('RGBA',(32,32))
    def matita(x,y,a): 
        a=max(0,min(255,int(a*r.uniform(0.75,1.0)))); 
        if a: out.putpixel((x,y),GRAFITE+(max(a,out.getpixel((x,y))[3]),))
    for y in range(32):
        for x in range(32):
            if not m(x,y): continue
            bordo=any(not m(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1)))
            if bordo:
                if r.random()>0.08: matita(x,y,235)          # contorno, ogni tanto la matita salta
                continue
            l=lum(src.getpixel((x,y)))
            # bordi interni fra colori molto diversi: una riga leggera, come i dettagli disegnati
            if any(m(x+dx,y+dy) and abs(lum(src.getpixel((x+dx,y+dy)))-l)>0.25 for dx,dy in((1,0),(0,1))): matita(x,y,190); continue
            if l<0.55: matita(x,y,int(70*(0.55-l)/0.55)+18)                     # sfumato leggero, come la matita passata di piatto
            if l<0.45 and (x+y+(1 if r.random()<0.15 else 0))%3==0: matita(x,y,130)   # tratteggio, un po' storto
            if l<0.25 and (x-y)%3==0: matita(x,y,140)                         # incrociato solo nelle ombre più scure
    return out
if __name__=='__main__':
    import os
    L=['zuppa_pesce','risotto_zucca','spezzatino_montone','polpette_salsa','manzo_umido','zuppa_zucca','te_camomilla','fd/ratatouille','pollo_arrosto','torta_fragole']
    L=[n for n in L if os.path.exists(I+n+'.png')]
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=128; carta=(236,226,196)
    out=Image.new('RGB',(20+len(L)*(S+16),2*S+60),(46,46,52)); d=ImageDraw.Draw(out)
    for i,n in enumerate(L):
        x=20+i*(S+16)
        ic=Image.open(I+n+'.png').convert('RGBA').crop((0,0,16,16)); bg=Image.new('RGBA',(16,16),carta+(255,)); bg.alpha_composite(ic)
        out.paste(bg.convert('RGB').resize((S,S),0),(x,10))
        sk=schizzo(I+n+'.png',i); bg=Image.new('RGBA',(32,32),carta+(255,)); bg.alpha_composite(sk)
        out.paste(bg.convert('RGB').resize((S,S),0),(x,S+20))
        d.text((x,2*S+28),f'{i+1} {n.split("/")[-1].replace("_"," ")}',font=f,fill=(255,220,120))
    out.save('/mnt/user-data/outputs/ricettario_disegni.png')
