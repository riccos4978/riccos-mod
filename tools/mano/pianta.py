from PIL import Image
import math, random, colorsys
exec(open('/tmp/fico/disegna.py').read().split('# 1. pala')[0])
def ell(cx,cy,ang,rx,ry):
    a=math.radians(ang); c,sn=math.cos(a),math.sin(a)
    return {(x,y) for y in range(16) for x in range(16)
            if (((x-cx)*c+(y-cy)*sn)/rx)**2+((-(x-cx)*sn+(y-cy)*c)/ry)**2<=1}
FOG=rampa(0.30,9,0.85,0.35,0.16,0.72,caldo=-0.03)
STELO=[(52,86,30),(78,116,44)]
ROSSO=[tuple(int(c*255) for c in colorsys.hsv_to_rgb((0.955+0.06*i/8)%1,0.92-0.35*i/8,0.30+0.66*i/8)) for i in range(9)]
def stelo(im,x0,y0,x1,y1):
    n=max(abs(x1-x0),abs(y1-y0))
    for i in range(n+1):
        x=round(x0+(x1-x0)*i/n); y=round(y0+(y1-y0)*i/n); im.putpixel((x,y),STELO[i%2]+(255,))
def foglia3(im,cx,cy,sc,seed):   # foglia a tre lobi seghettati
    for k,(dx,dy,ang) in enumerate(((0,-1.6*sc,0),(-1.5*sc,-0.2*sc,-50),(1.5*sc,-0.2*sc,50))):
        m=ell(cx+dx,cy+dy,ang,1.35*sc,1.7*sc)
        m={p for p in m if (p[0]+p[1]+k)%5 or len(m)<6}         # seghettatura sul bordo
        ombreggia(im,m,FOG,cx+dx,cy+dy,1.35*sc,1.7*sc,seed=seed+k)
def fiore(im,x,y):
    for (a,b) in ((0,-1),(-1,0),(1,0),(0,1)): im.putpixel((x+a,y+b),(242,240,228,255))
    im.putpixel((x+1,y+1),(196,192,176,255)); im.putpixel((x,y),(236,196,60,255))
def fragola(im,x,y):   # fragolina che pende: 3x4
    P=[(0,0,7),(1,0,6),(2,0,5),(0,1,6),(1,1,5),(2,1,3),(0,2,4),(1,2,3),(2,2,1),(1,3,1)]
    for (a,b,v) in P: im.putpixel((x+a,y+b),ROSSO[v]+(255,))
    im.putpixel((x+1,y+1),(246,226,120,255)); im.putpixel((x,y+2),(236,206,96,255))
    for a in (0,1,2): im.putpixel((x+a,y-1),(70,120,40,255))
def stadio(n,out):
    im=Image.new('RGBA',(16,16))
    if n==0:
        stelo(im,8,15,7,12); stelo(im,8,15,10,13); foglia3(im,7,11,0.8,1)
    else:
        stelo(im,8,15,4,9 if n>1 else 10); stelo(im,8,15,12,9 if n>1 else 10); stelo(im,8,15,8,7 if n>1 else 9)
        if n>=2: stelo(im,8,15,2,12); stelo(im,8,15,14,12)
        foglia3(im,4,8 if n>1 else 9,1.0,2); foglia3(im,12,8 if n>1 else 9,1.0,5); foglia3(im,8,5 if n>1 else 7,1.05,8)
        if n==2:
            for (x,y) in ((2,11),(13,11),(8,11)): fiore(im,x,y)
        if n==3:
            for (x,y) in ((1,11),(12,11),(6,11),(9,12)): fragola(im,x,y)
    im.save(out)
for n in range(4): stadio(n,f'stadio{n}.png')
# oggetto: due fragole a cono
it=Image.new('RGBA',(16,16))
FORMA=[".XXXX.","XXXXXX","XXXXXX","XXXXXX",".XXXX.",".XXXX.","..XX.."]
def fragolona(x0,y0,seed):
    m={(x0+i,y0+j) for j,r in enumerate(FORMA) for i,c in enumerate(r) if c=='X'}
    ombreggia(it,m,ROSSO,x0+2.5,y0+2.8,3.0,3.8,seed=seed)
    for (x,y) in sorted(m):
        if (x*3+y*5+seed)%6==0 and (x,y-1) in m and (x,y+1) in m and (x+1,y) in m: it.putpixel((x,y),(248,226,118,255))
    for i,c in enumerate([(62,118,40),(96,152,56),(62,118,40),(96,152,56)]): it.putpixel((x0+1+i,y0-1),c+(255,))
    it.putpixel((x0+2,y0-2),(62,100,36,255)); it.putpixel((x0+3,y0-2),(96,152,56,255)); it.putpixel((x0,y0),(96,152,56,255)); it.putpixel((x0+5,y0),(62,118,40,255))
fragolona(8,3,2); fragolona(2,7,1)
it.save('fragole.png')
