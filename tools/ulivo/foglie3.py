"""Foglie d'ulivo dai pezzetti dell'acacia vanilla: stessi ciuffi, ma messi in posti diversi, con la stessa quantità di buchi.
Ogni ciuffo è un gruppo di pixel attaccati; li sposto uno per uno in una nuova posizione libera (la texture si ripete ai bordi)."""
from PIL import Image, ImageDraw, ImageFont
import random
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
R=[(26,38,24),(40,56,34),(58,76,48),(80,98,64),(106,124,86),(136,152,114),(170,182,150),(204,212,190)]
ac=Image.open(V+'acacia_leaves.png').convert('RGBA'); px=ac.load()
ls=[lum(px[x,y]) for y in range(16) for x in range(16) if px[x,y][3]]; lo,hi=min(ls),max(ls)
# ciuffi: gruppi di pixel pieni collegati (8 vicini), separati dai buchi
visti=set(); ciuffi=[]
for y in range(16):
    for x in range(16):
        if px[x,y][3] and (x,y) not in visti:
            g=[]; st=[(x,y)]; visti.add((x,y))
            while st:
                a,b=st.pop(); g.append((a,b))
                for da in (-1,0,1):
                    for db in (-1,0,1):
                        q=(a+da,b+db)
                        if 0<=q[0]<16 and 0<=q[1]<16 and q not in visti and px[q][3]: visti.add(q); st.append(q)
            ciuffi.append(g)
ciuffi.sort(key=len,reverse=True)
def disponi(seme):
    r=random.Random(seme); occ={}
    for g in ciuffi:
        ox=min(p[0] for p in g); oy=min(p[1] for p in g)
        for _ in range(400):
            dx,dy=r.randrange(16),r.randrange(16)
            nuovi=[((p[0]-ox+dx)%16,(p[1]-oy+dy)%16) for p in g]
            # un pixel di buco intorno a ogni ciuffo, così restano staccati come nell'acacia
            if all((q[0]+a)%16*16+(q[1]+b)%16 not in occ for q in nuovi for a in (-1,0,1) for b in (-1,0,1)): break
        else:
            nuovi=[((p[0]-ox+dx)%16,(p[1]-oy+dy)%16) for p in g]
        for p,q in zip(g,nuovi): occ[q[0]*16+q[1]]=px[p]
    im=Image.new('RGBA',(16,16))
    for k,c in occ.items(): im.putpixel((k//16,k%16),R[round((lum(c)-lo)/(hi-lo)*(len(R)-1))]+(255,))
    return im
def buchi(im): return sum(1 for c in im.get_flattened_data() if c[3]<128)/256
prove=[disponi(s) for s in range(40)]
target=buchi(ac)
prove.sort(key=lambda im: abs(buchi(im)-target))
F=prove[0]
O=F.copy()
pieni=[(x,y) for y in range(15) for x in range(15) if all(F.getpixel((x+a,y+b))[3] for a in (0,1) for b in (0,1))]
r=random.Random(3); r.shuffle(pieni); scelti=[]
for p in pieni:
    if all(abs(p[0]-q[0])+abs(p[1]-q[1])>4 for q in scelti): scelti.append(p)
    if len(scelti)==6: break
for i,(x,y) in enumerate(scelti):
    a,b=((92,62,96),(44,26,46)) if i%3 else ((170,176,80),(120,130,46))
    for dx,dy,col in ((0,0,a),(1,0,b),(0,1,b),(1,1,b)): O.putpixel((x+dx,y+dy),col+(255,))
F.save('olive_leaves_C.png'); O.save('fruiting_olive_leaves_C.png')
print('buchi acacia',round(target,2),'nuove',round(buchi(F),2))
B=Image.open('olive_leaves_B.png')
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=[(B,'acacia ricolorata'),(F,'nuova: pezzi spostati'),(O,'nuova, con le olive')]
out=Image.new('RGB',(len(v)*(2*W+24)+20,W+140),(40,38,48)); d=ImageDraw.Draw(out)
for i,(im,et) in enumerate(v):
    x=10+i*(2*W+24); t=im.resize((W,W),0); out.paste((120,166,230),(x,8,x+W,8+W)); out.paste(t,(x,8),t)
    for k in range(4):
        tt=im.resize((W//2,W//2),0); xx=x+W+8+(k%2)*(W//2); yy=8+(k//2)*(W//2); out.paste((120,166,230),(xx,yy,xx+W//2,yy+W//2)); out.paste(tt,(xx,yy),tt)
    d.text((x,W+14),et,fill=(230,230,230),font=f)
out=out.crop((0,0,out.width,W+36)); out.save('/home/claude/doc_img/foglie_ulivo.png')
