"""Verde bosco: scozzese e mosaico di foglie sviluppati meglio."""
import sys, random, colorsys; sys.path.insert(0,'.')
import coloranti3 as C
from smaltata_bosco_prove3 import MOSAICO
from PIL import Image, ImageDraw, ImageFont
def hsv(c,ds=0,dv=0):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c]); return tuple(int(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s+ds)),max(0,min(1,v+dv))))
def mix(a,b,t): return tuple(int(a[i]*(1-t)+b[i]*t) for i in range(3))
def scozzese(fasce,col,seme):
    """fasce: un carattere per riga/colonna (stesso schema nei due versi, simmetrico così in girandola continua).
    Dove due fasce diverse si incrociano il colore è la media, con l'intreccio a saia (diagonale ogni 2 pixel)."""
    r=random.Random(seme); im=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16):
            a,b=col[fasce[y]],col[fasce[x]]
            if fasce[y]==fasce[x]: p=a
            else:
                p=mix(a,b,0.5); p=hsv(p,0.03,0.06) if (x+y)%4<2 else hsv(p,0.05,-0.06)
            if r.random()<0.1: p=hsv(p,-0.03,0.05) if r.random()<0.5 else hsv(p,0.04,-0.05)   # sporco
            im.putpixel((x,y),p)
    return im
def mosaico(grid,colori,seme):
    """tessere separate dalle fughe (0): ogni tessera ha il suo colore, luce in alto a sinistra, ombra in basso a destra,
    venatura sulle tessere grandi, fughe un po' irregolari"""
    r=random.Random(seme); g=[list(x) for x in grid]; reg=[[-1]*16 for _ in range(16)]; n=0; aree=[]
    for y in range(16):
        for x in range(16):
            if g[y][x]!='0' and reg[y][x]<0:
                st=[(x,y)]; reg[y][x]=n; px=[]
                while st:
                    a,b=st.pop(); px.append((a,b))
                    for dx,dy in((1,0),(-1,0),(0,1),(0,-1)):
                        c,d=(a+dx)%16,(b+dy)%16
                        if g[d][c]!='0' and reg[d][c]<0 and g[d][c]==g[b][a]: reg[d][c]=n; st.append((c,d))
                aree.append(px); n+=1
    im=Image.new('RGB',(16,16),(20,30,22))
    for i,px in enumerate(aree):
        base=colori[i%len(colori)]
        xs=sorted(p[0] for p in px); ys=sorted(p[1] for p in px)
        for (x,y) in px:
            p=base
            su=g[(y-1)%16][x]=='0'; sx=g[y][(x-1)%16]=='0'; giu=g[(y+1)%16][x]=='0'; dx=g[y][(x+1)%16]=='0'
            if su or sx: p=hsv(p,-0.08,0.10)
            elif giu or dx: p=hsv(p,0.08,-0.12)
            elif r.random()<0.1: p=hsv(p,-0.04,0.06)
            im.putpixel((x,y),p)
        if len(px)>=14:   # venatura: diagonale scura dal centro della tessera
            cx,cy=xs[len(xs)//2],ys[len(ys)//2]
            for k in (-1,0,1):
                q=(cx+k,cy+k)
                if q in px: im.putpixel(q,hsv(base,0.10,-0.18))
    for y in range(16):
        for x in range(16):
            if g[y][x]=='0' and r.random()<0.12: im.putpixel((x,y),(38,52,34))
    return im
ESTATE=[(46,104,70),(70,128,72),(32,84,56),(98,146,84),(54,116,88)]
AUTUNNO=[(46,104,70),(168,122,52),(70,128,72),(140,74,40),(32,84,56),(190,150,70)]
FAS_A="0000111121111000"; COL_A={'0':(18,44,30),'1':(44,98,64),'2':(150,104,58)}
FAS_B="3001111001111003"; COL_B={'0':(18,44,30),'1':(46,100,66),'3':(208,196,146)}
# mosaico: ogni lettera è una tessera, così il colore lo scelgo io e non dipende dalle fughe
OP=[('1 scozzese caccia',lambda:scozzese(FAS_A,COL_A,'a')),('2 scozzese con riga crema',lambda:scozzese(FAS_B,COL_B,'b')),
    ('3 mosaico estate',lambda:mosaico(MOSAICO,ESTATE,'c')),('4 mosaico autunno',lambda:mosaico(MOSAICO,AUTUNNO,'d'))]
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
    S=96; out=Image.new('RGB',(4*(S+90)+20,2*S+70),(40,38,48)); d=ImageDraw.Draw(out)
    for i,(n,fn) in enumerate(OP):
        m=fn(); m.save(f'/tmp/bosco4_{i+1}.png')
        x=20+i*(S+90); out.paste(m.resize((S,S),0),(x,30)); out.paste(C.girandola(m).resize((S,S),0),(x,S+40)); d.text((x,8),n,font=f,fill=(255,220,120))
    out.save('/mnt/user-data/outputs/smaltata_verde_bosco.png')
