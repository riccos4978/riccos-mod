exec(open('/tmp/geo/ultimi.py').read().split('def princess():')[0])
f=open('finale.py').read(); exec(f[f.index('def da_toni('):f.index('def cavita(')])
import math
def esagono():
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            cx,cy=x-7.5,y-7.5
            a=math.atan2(cy,cx); r=math.hypot(cx,cy)
            # distanza "esagonale" (esagono con punte in alto e in basso)
            d=max(abs(cx)*1.0+abs(cy)*0.0, abs(cx)*0.5+abs(cy)*0.866)/0.866*0.75
            if d>7.2: v=3 if (x+y)%2 else 2
            elif d>6.3: v=1
            else:
                k=int(((math.degrees(a)+90)%360)//60)        # 6 facce: 0 = in alto a destra ...
                v=[6,5,3,2,4,7][k]
                if d<2.4: v=6
                if d<1.2: v=8
                if k==5 and 2.8<d<4.8: v=8
            T[y][x]=v
    return T
b=da_toni(esagono(),tinge('amethyst_block',*GEMME['citrino']),5); b.save('U_citrino_block.png')
def cavita(im):
    im=im.copy(); P=sorted([im.getpixel((x,y))[:3] for y in range(16) for x in range(16)],key=lum)
    for (x,y) in ((3,3),(11,4),(6,9),(12,11),(2,12)):
        for (a,bb,k) in ((0,0,0),(1,0,0),(0,1,0),(1,1,3),(-1,0,10),(0,-1,10)):
            if 0<=x+a<16 and 0<=y+bb<16: im.putpixel((x+a,y+bb),P[k]+(255,))
    return im
cavita(b).save('U_citrino_budding.png')
