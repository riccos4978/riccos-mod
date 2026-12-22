from PIL import Image
import colorsys, random, math
exec(open('/tmp/mano/guida.py').read().split('# ---------- salice')[0])
def ombreggia(im,mask,R,cx,cy,rx,ry,seed=1,luce=(-0.6,-0.8)):
    """mask: set di pixel; R: rampa 0..8. Luce da in alto a sinistra; contorno scuro saturo; contorno alto chiaro."""
    rnd=random.Random(seed)
    for (x,y) in mask:
        nx=(x-cx)/rx; ny=(y-cy)/ry
        d=math.hypot(nx,ny); dot=(nx*luce[0]+ny*luce[1])
        v=4.6+2.6*dot*min(1,d*1.2)-1.2*d
        bordo=any((x+a,y+b) not in mask for a,b in ((1,0),(-1,0),(0,1),(0,-1)))
        if bordo:
            sopra=(x,y-1) not in mask or (x-1,y) not in mask
            v=7 if sopra and dot>0.1 else (0 if dot<-0.2 else 1)
        dentro_alto=not bordo and ((x,y-2) not in mask or (x-2,y) not in mask) and dot>0.2
        if dentro_alto: v=max(v,6)
        if not bordo and ((x,y+2) not in mask) and dot<0: v=min(v,2)
        if rnd.random()<0.16 and not bordo: v+=rnd.choice((-1,1))
        im.putpixel((x,y),R[max(0,min(8,round(v)))]+(255,))
def ovale(cx,cy,rx,ry):
    return {(x,y) for y in range(16) for x in range(16) if ((x-cx)/rx)**2+((y-cy)/ry)**2<=1.0}
VERDE=rampa(0.27,9,0.80,0.30,0.18,0.78,caldo=-0.04)
GIALLO=[(250,236,170),(214,190,110),(120,96,40)]   # areola: punta chiara, spine, base scura
# 1. pala
pala=ovale(7.5,8.2,6.6,7.4)
im=Image.new('RGBA',(16,16)); ombreggia(im,pala,VERDE,7.5,8.2,6.6,7.4)
AR=[(5,3),(10,4),(3,7),(8,7),(12,8),(5,11),(10,12),(7,14)]
def areole(im):
    for (x,y) in AR:
        im.putpixel((x,y),GIALLO[1]+(255,)); im.putpixel((x,y+1),GIALLO[2]+(255,))
        if (x+y)%2: im.putpixel((x-1,y-1),GIALLO[0]+(255,))
        else: im.putpixel((x+1,y-1),GIALLO[0]+(255,))
areole(im); im.save('pala.png')
# 2. pala con frutti: fichi in cima sul bordo
FR=[tuple(int(c*255) for c in colorsys.hsv_to_rgb((0.93+0.14*i/8)%1,0.85-0.40*i/8,0.26+0.70*i/8)) for i in range(9)]   # dal viola-rosso all'arancio chiaro
im2=im.copy()
for (cx,cy) in ((3.5,2.6),(8,1.2),(12.5,2.8)):
    m=ovale(cx,cy+0.8,1.5,2.0)
    ombreggia(im2,m,FR,cx,cy+0.8,1.5,2.0,seed=int(cx))
    im2.putpixel((int(cx),max(0,int(cy)-1)),(90,40,20,255))  # corona del frutto
im2.save('pala_frutti.png')
# 3. fico d'India (oggetto)
f=Image.new('RGBA',(16,16)); m=ovale(7.5,8.8,5.0,6.2); ombreggia(f,m,FR,7.5,8.8,5.0,6.2,seed=3)
for (x,y) in ((5,6),(9,5),(7,9),(10,10),(5,11),(8,13)): f.putpixel((x,y),(240,214,150,255)); f.putpixel((x,y+1),(120,50,40,255))
for x in (6,7,8,9): f.putpixel((x,2),(110,60,30,255))       # corona in cima
f.putpixel((7,1),(80,40,20,255)); f.putpixel((8,1),(140,80,40,255))
f.save('fico_d_india.png')
# 4. rosa del deserto: coppe di gesso come petali visti di fronte
GE=rampa(0.07,9,0.55,0.12,0.28,0.97,caldo=0.02)
r=Image.new('RGBA',(16,16)); rnd=random.Random(2)
def coppa(cx,cy,rx,ry):
    for y in range(16):
        for x in range(16):
            u=(x-cx)/rx; w=(y-cy)/ry
            if u*u+w*w>1: continue
            bordo=(u*u+w*w>0.55)
            incavo=(u*u+(w+0.1)**2/0.45<0.35)
            if bordo: v=8 if (w<-0.2 and u<0.3) else (6 if w<0 else 2)
            elif incavo: v=3 if w<-0.2 else 4          # dentro la coppa: ombra in alto, più chiaro in fondo
            else: v=6-round(2.0*(w+0.3))
            if (x-cx)**2/(rx*rx)+(y-cy)**2/(ry*ry)>0.86 and w>0.2: v=0
            if rnd.random()<0.12: v+=rnd.choice((-1,1))
            r.putpixel((x,y),GE[max(0,min(8,v))]+(255,))
for (cx,cy,rx,ry) in [(4.0,5.5,2.6,2.8),(8.0,4.2,2.8,3.0),(12.0,5.5,2.6,2.8),   # fila dietro
                      (5.6,8.6,3.0,3.0),(10.4,8.6,3.0,3.0),                    # fila in mezzo
                      (3.2,11.4,2.6,2.4),(8.0,11.6,3.2,2.8),(12.8,11.4,2.6,2.4)]: # fila davanti
    coppa(cx,cy,rx,ry)
# base scura sotto
for x in range(2,14): 
    if r.getpixel((x,14))[3]==0: r.putpixel((x,14),GE[1]+(255,))
r.save('rosa_del_deserto.png')
