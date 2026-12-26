"""Disegni a matita, seconda versione: sagoma arrotondata (niente scalini da 2 pixel), contorno pulito e un po'
più marcato in basso a destra, dettagli solo dove il colore cambia tanto, tratteggio a righe regolari nelle ombre."""
import random
from PIL import Image, ImageDraw, ImageFont, ImageFilter
I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
GRAFITE=(58,54,50)
def schizzo(png, seme=0, N=32):
    r=random.Random(seme)
    src=Image.open(png).convert('RGBA').crop((0,0,16,16))
    big=src.resize((N*2,N*2),Image.NEAREST)
    # sagoma arrotondata: alfa sfocata e ritagliata, poi riportata a N
    a=big.split()[3].filter(ImageFilter.GaussianBlur(2.2)).point(lambda v:255 if v>110 else 0).resize((N,N),Image.LANCZOS).point(lambda v:255 if v>127 else 0)
    L=big.convert('L').filter(ImageFilter.GaussianBlur(1.6)).resize((N,N),Image.LANCZOS)
    ed=big.convert('L').filter(ImageFilter.GaussianBlur(0.8)).filter(ImageFilter.FIND_EDGES).resize((N,N),Image.LANCZOS)
    m=lambda x,y: 0<=x<N and 0<=y<N and a.getpixel((x,y))>0
    out=Image.new('RGBA',(N,N))
    def matita(x,y,al):
        al=int(al*r.uniform(0.85,1.0))
        if al>out.getpixel((x,y))[3]: out.putpixel((x,y),GRAFITE+(al,))
    for y in range(N):
        for x in range(N):
            if not m(x,y): continue
            if any(not m(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1))):
                pesante=not m(x+1,y) or not m(x,y+1)              # la linea è più calcata dalla parte dell'ombra
                matita(x,y,240 if pesante else 190); continue
            l=L.getpixel((x,y))/255
            e=ed.getpixel((x,y))
            if e>32: matita(x,y,min(210,80+e*2)); continue
            if l<0.42 and (x+y)%3==0: matita(x,y,120)
            if l<0.24 and (x-y)%3==0: matita(x,y,120)
    return out
if __name__=='__main__':
    import os
    L=['zuppa_pesce','risotto_zucca','spezzatino_montone','polpette_salsa','manzo_umido','zuppa_zucca','te_camomilla','fd/ratatouille','pollo_arrosto','torta_fragole']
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
