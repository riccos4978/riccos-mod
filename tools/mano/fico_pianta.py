from PIL import Image
import math, random, colorsys
exec(open('disegna.py').read().split('# 1. pala')[0])
def ell(cx,cy,ang,rx,ry):
    a=math.radians(ang); c,sn=math.cos(a),math.sin(a)
    return {(x,y) for y in range(16) for x in range(16)
            if (((x-cx)*c+(y-cy)*sn)/rx)**2+((-(x-cx)*sn+(y-cy)*c)/ry)**2<=1}
FR=[tuple(int(c*255) for c in colorsys.hsv_to_rgb((0.93+0.14*i/8)%1,0.85-0.40*i/8,0.26+0.70*i/8)) for i in range(9)]
def areole(im,m,seed):
    r=random.Random(seed); pts=sorted(m)
    for (x,y) in r.sample(pts,max(1,len(pts)//9)):
        if (x,y-1) in m and (x+1,y) in m and (x,y+1) in m: im.putpixel((x,y),(236,220,150,255)); im.putpixel((x,y+1),(110,92,40,255))
def pianta(pale,frutti,out):
    im=Image.new('RGBA',(16,16))
    for i,(cx,cy,ang,rx,ry) in enumerate(pale):
        m=ell(cx,cy,ang,rx,ry); ombreggia(im,m,VERDE,cx,cy,rx,ry,seed=i); areole(im,m,i+7)
    for i,(cx,cy) in enumerate(frutti):
        m=ell(cx,cy,0,1.4,1.8); ombreggia(im,m,FR,cx,cy,1.4,1.8,seed=20+i)
        im.putpixel((round(cx),round(cy-1.8)),(90,40,20,255))
    im.save(out)
# stadio 0: una pala piccola
pianta([(8,12,8,2.2,3.0)],[],'fico_0.png')
# stadio 1: pala alla base + due pale sopra
pianta([(7.5,11.5,0,3.0,4.0),(4.6,6.2,-28,2.2,3.0),(10.8,6.0,26,2.3,3.1)],[],'fico_1.png')
# stadio 2: più grande, pale in alto
P2=[(7.5,12.0,0,3.2,3.9),(4.0,7.6,-30,2.3,3.1),(11.2,7.3,28,2.4,3.2),(6.4,3.4,-12,1.9,2.5),(10.8,2.6,18,1.7,2.3)]
pianta(P2,[],'fico_2.png')
# stadio 3: con i frutti sui bordi delle pale in alto
pianta(P2,[(2.6,4.6),(13.2,4.2),(6.0,0.9),(9.0,0.6)],'fico_3.png')
# ---------- rosa del deserto come grappolo (stile ametista) ----------
GE=rampa(0.04,9,0.55,0.16,0.28,0.90,caldo=0.03)
def grappolo(lame,out,base=True):
    im=Image.new('RGBA',(16,16))
    for i,(ang,lun,lar,dist) in enumerate(lame):
        a=math.radians(ang-90); cx=8+math.cos(a)*dist; cy=15+math.sin(a)*dist
        m=ell(cx,cy,ang-90,lun,lar)
        m={p for p in m if p[1]<=15}
        ombreggia(im,m,GE,cx,cy,lun,lar,seed=i)
        # nervatura: riga chiara lungo la lamella (cristallo a lastre)

    if base:
        for x in range(4,12): 
            if im.getpixel((x,15))[3]==0 or x%3==0: im.putpixel((x,15),GE[1]+(255,))
    im.save(out)
grappolo([(-40,3.6,2.4,7.0),(40,3.6,2.4,7.0),(0,3.8,2.6,9.0),(-68,3.2,2.2,4.4),(68,3.2,2.2,4.4),(-20,3.4,2.4,5.2),(20,3.4,2.4,5.2),(0,3.0,2.4,3.0)],'rosa_del_deserto.png')
grappolo([(-35,2.6,2.0,3.4),(35,2.6,2.0,3.4),(0,2.8,2.2,4.4)],'rosa_piccola.png')
