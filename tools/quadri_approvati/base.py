from PIL import Image, ImageDraw, ImageFilter
import random, math
random.seed(11)
K=8
def grad(d,w,h,stops,y0=0,y1=None,x0=0,x1=None):
    y1=h if y1 is None else y1; x1=w if x1 is None else x1
    for y in range(int(y0),int(y1)):
        t=(y-y0)/max(1,(y1-y0-1))
        for i in range(len(stops)-1):
            a,b=stops[i],stops[i+1]
            if a[0]<=t<=b[0]:
                u=(t-a[0])/max(1e-6,b[0]-a[0]); c=tuple(int(a[1][k]+(b[1][k]-a[1][k])*u) for k in range(3)); break
        d.line([(x0,y),(x1,y)],fill=c)
def tela(w,h): B=Image.new('RGB',(w*K,h*K)); return B,ImageDraw.Draw(B)
def R(d,x0,y0,x1,y1,c): d.rectangle([x0*K,y0*K,x1*K-1,y1*K-1],fill=c)
def E(d,x0,y0,x1,y1,c): d.ellipse([x0*K,y0*K,x1*K,y1*K],fill=c)
def bagliore(B,cx,cy,r,col,forza=0.55):
    g=Image.new('RGB',B.size,(0,0,0)); dg=ImageDraw.Draw(g)
    for i in range(12,0,-1):
        rr=r*K*i/12; a=forza*(1-i/12)**1.4
        dg.ellipse([cx*K-rr,cy*K-rr,cx*K+rr,cy*K+rr],fill=tuple(int(c*a) for c in col))
    return Image.fromarray(__import__('numpy').minimum(255,__import__('numpy').array(B).astype(int)+__import__('numpy').array(g.filter(ImageFilter.GaussianBlur(r*K/4))).astype(int)).astype('uint8'))
def finisci(B,w,h,rum=6,sf=1.0):
    im=B.filter(ImageFilter.GaussianBlur(sf)).resize((w,h),Image.BOX).convert('RGB'); px=im.load()
    for y in range(h):
        for x in range(w):
            r,g,b=px[x,y]; n=random.randint(-rum,rum); px[x,y]=(max(0,min(255,r+n)),max(0,min(255,g+n)),max(0,min(255,b+n)))
    return im
def cornice(im):
    w,h=im.size; px=im.load(); L=[(74,40,18),(66,36,16),(58,31,14),(80,46,22),(62,34,15)]
    for x in range(w): px[x,0]=random.choice(L); px[x,h-1]=random.choice(L)
    for y in range(h): px[0,y]=random.choice(L); px[w-1,y]=random.choice(L)
    return im
def P(im,pts,c):
    px=im.load()
    for x,y in pts:
        if 0<x<im.size[0]-1 and 0<y<im.size[1]-1: px[x,y]=c
def rect(im,x0,y0,x1,y1,c):
    P(im,[(x,y) for x in range(x0,x1+1) for y in range(y0,y1+1)],c)
def scur(c,f): return tuple(max(0,min(255,int(v*f))) for v in c)

def barattolo(im,x,y,fill,coperchio=(176,96,62),alto=6,largo=4):
    # vetro, coperchio di rame, contenuto
    rect(im,x,y,x+largo-1,y,scur(coperchio,1.1)); rect(im,x,y+1,x+largo-1,y+1,scur(coperchio,0.8))
    rect(im,x,y+2,x+largo-1,y+alto-1,(150,190,204))
    rect(im,x+1,y+3,x+largo-1,y+alto-1,fill); rect(im,x+largo-1,y+3,x+largo-1,y+alto-1,scur(fill,0.7))
    P(im,[(x,y+3),(x,y+4)],(214,236,240))

def barattoloD(d,x,y,fill,alto=6,largo=4,coperchio=(176,96,62)):
    R(d,x-0.2,y,x+largo+0.2,y+0.7,scur(coperchio,1.15)); R(d,x-0.2,y+0.7,x+largo+0.2,y+1.4,scur(coperchio,0.8))
    R(d,x,y+1.4,x+largo,y+alto,(160,196,208))
    R(d,x+0.5,y+2.6,x+largo-0.2,y+alto-0.3,fill); R(d,x+largo*0.65,y+2.6,x+largo-0.2,y+alto-0.3,scur(fill,0.72))
    R(d,x+0.5,y+2.6,x+largo-0.2,y+3.2,scur(fill,1.25))
    R(d,x+0.3,y+2,x+0.9,y+4.4,(224,240,244))
ROSSO=(176,28,48); VIOLA=(70,40,120); MIELE=(236,170,40); MELA=(220,190,140)

