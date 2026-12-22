from PIL import Image
import colorsys, random, math
def rampa(h,n,ss,sc,v0,v1,caldo=0.02):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
def sporca(T,p=0.12,seed=3):
    r=random.Random(seed); 
    return [[max(0,min(8,v+(r.choice((-1,1)) if r.random()<p else 0))) for v in row] for row in T]
def salva(T,R,out,mask=None):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            if T[y][x] is not None: im.putpixel((x,y),R[T[y][x]]+(255,))
    im.save(out)
# ---------- salice intagliato: foglia ----------
VERDE=rampa(0.30,9,0.78,0.38,0.16,0.62,caldo=-0.03)
T=[[0]*16 for _ in range(16)]
foglia=set(); vena=set()
for y in range(16):
    for x in range(16):
        t=((x-3)+(12-y))/18.0; d=((x-3)-(12-y))/1.414
        w=2.6*math.sin(math.pi*min(1,max(0,t)))**0.8
        if 2<=x<=13 and 2<=y<=13 and 0<=t<=1 and abs(d)<=w: foglia.add((x,y))
        if abs(d)<0.5 and 0.08<t<0.95: vena.add((x,y))
foglia|={(2,13),(3,12)}
F=lambda x,y:(x,y) in foglia
for y in range(16):
    for x in range(16):
        if x==0 or y==0: v=6 if (x+y)%4 else 7          # contorno alto/sinistro: 2 chiari
        elif x==15 or y==15: v=0                          # contorno basso/destro: scuro
        elif x==1 or y==1: v=5 if not(x==14 or y==14) else 3
        elif x==14 or y==14: v=1                          # secondo scuro in basso
        elif F(x,y):
            d=((x-3)-(12-y))/1.414                        # >0 lato in basso a destra
            v=round(6.3-0.9*d)
            bordo=not(F(x-1,y) and F(x+1,y) and F(x,y-1) and F(x,y+1))
            if bordo: v=8 if (not F(x-1,y) or not F(x,y-1)) else 1   # luce sul bordo alto, contorno scuro sotto
            if (x,y) in vena: v=3
            if (x+1,y+1) in vena and (x,y) not in vena: v=min(v+1,8)
        else:
            v=2 if (x*7+y*3)%5 else 1                     # fondo incassato
            if F(x-1,y) or F(x,y-1) or F(x-1,y-1): v=1    # ombra proiettata
            if x==2 or y==2: v=min(v,2)
        T[y][x]=max(0,min(8,v))
salva(sporca(T,0.10),VERDE,'D_carved_willow.png')
# ---------- cime senza crepa ----------
exec(open('cima2.py').read().split("    # crepa radiale")[0])
for cort,out in ((True,'D_olive_log_top.png'),(False,'D_stripped_olive_log_top.png')):
    im=Image.new('RGBA',(16,16)); random.seed(7)
    for y in range(16):
        for x in range(16):
            i=idx[y][x]; bordo=x in(0,15) or y in(0,15)
            if bordo: c=(CORT if cort else LEGNO[2:6])[min(3,i)]
            else:
                j=i+(random.choice((-1,1)) if random.random()<0.12 else 0); c=LEGNO[max(0,min(8,j))]
            im.putpixel((x,y),c+(255,))
    im.save(out)
# ---------- corteccia: stessa forma, rampa della guida + sporco ----------
b=Image.open('B_olive_log.png').convert('RGB')
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
cs=sorted({b.getpixel((x,y)) for x in range(16) for y in range(16)},key=lum)
GR=rampa(0.09,9,0.38,0.12,0.16,0.66)
T=[[round(cs.index(b.getpixel((x,y)))*8/(len(cs)-1)) for x in range(16)] for y in range(16)]
salva(sporca(T,0.10,5),GR,'D_olive_log.png')
