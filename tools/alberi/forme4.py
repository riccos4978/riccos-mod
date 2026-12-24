"""Alberi nuovi vicini ai vanilla: forme semplici, chiome a strati come le querce, rami a gradini, tre misure."""
import random
from render import disegna_
from PIL import Image, ImageDraw, ImageFont
def nuovo(): return {}
def log(v,p): v[p]='log'
def foglia(v,p):
    if p not in v: v[p]='leaves'
def tronco(v,x,z,h,y0=0,largo=False):
    for y in range(y0,y0+h):
        for (a,b) in (((0,0),(1,0),(0,1),(1,1)) if largo else ((0,0),)): log(v,(x+a,y,z+b))
    return (x,y0+h-1,z)
def ramo(v,p,dx,dz,lun,sale=1):
    """Ramo a gradini come quelli dell'acacia: avanza in diagonale e sale di 'sale' ogni passo."""
    x,y,z=p
    for i in range(lun):
        x+=dx; z+=dz; y+=sale if i%max(1,round(1/sale)) ==0 or sale>=1 else 0
        log(v,(x,y,z))
    return (x,y,z)
def blob(v,c,r,h,rng,buchi=0.5):
    """Chioma come la quercia vanilla: strati quadrati, gli angoli tolti a caso, più stretta in cima."""
    cx,cy,cz=c
    for dy in range(h):
        y=cy+dy; rr=r if dy<h-1 else max(1,r-1)
        if dy==0 and h>2: rr=max(1,r-1)
        for x in range(-rr,rr+1):
            for z in range(-rr,rr+1):
                angolo=abs(x)==rr and abs(z)==rr
                if angolo and (rng.random()<buchi or dy==h-1): continue
                if rr>=3 and abs(x)+abs(z)>rr*2-1 and rng.random()<0.6: continue
                foglia(v,(cx+x,y,cz+z))
def palla(v,c,rx,ry,rz,rng,bordo=0.45):
    cx,cy,cz=c
    for x in range(-int(rx)-1,int(rx)+2):
        for y in range(-int(ry)-1,int(ry)+2):
            for z in range(-int(rz)-1,int(rz)+2):
                d=(x/rx)**2+(y/ry)**2+(z/rz)**2
                if d>1.0: continue
                if d>0.62 and rng.random()<bordo: continue
                foglia(v,(cx+x,cy+y,cz+z))
def ombrello(v,c,r,rng):
    """Chioma a ombrello (jacaranda): disco largo sotto, più stretto sopra, qualche foglia che pende."""
    cx,cy,cz=c
    for (dy,rr) in ((0,r),(1,max(1,r-2))):
        for x in range(-rr,rr+1):
            for z in range(-rr,rr+1):
                if x*x+z*z>rr*rr+rr*0.8: continue
                if x*x+z*z>(rr-0.5)**2 and rng.random()<0.35: continue
                foglia(v,(cx+x,cy+dy,cz+z))
    for _ in range(r*2):
        x=rng.randint(-r+1,r-1); z=rng.randint(-r+1,r-1)
        if (cx+x,cy,cz+z) in v and x*x+z*z>=(r-1.5)**2: foglia(v,(cx+x,cy-1,cz+z))
def rado(v,c,r,rng,densita=0.55):
    """Chioma rada (palo verde): poche foglie sparse in una nuvola piatta."""
    cx,cy,cz=c
    for dy in (0,1):
        rr=r-dy
        for x in range(-rr,rr+1):
            for z in range(-rr,rr+1):
                if x*x+z*z<=rr*rr+0.5 and rng.random()<densita: foglia(v,(cx+x,cy+dy,cz+z))
    foglia(v,(cx,cy+1,cz))

def jacaranda(k):
    rng=random.Random(10+k); v=nuovo()
    if k==0:   # piccola: si divide in due rami a V, due ombrelli
        t=tronco(v,0,0,3)
        for (dx,dz) in ((1,0),(-1,1)):
            e=ramo(v,t,dx,dz,3); ombrello(v,(e[0],e[1]+1,e[2]),3,rng)
    elif k==1: # media: tre rami aperti, ombrelli separati
        t=tronco(v,0,0,4)
        for (dx,dz,l) in ((1,0,4),(-1,1,3),(0,-1,4)):
            e=ramo(v,t,dx,dz,l); ombrello(v,(e[0],e[1]+1,e[2]),3,rng)
    elif k==2: # grande: quattro rami lunghi a calice, chioma larga piatta a pezzi
        t=tronco(v,0,0,4)
        for (dx,dz,l) in ((1,1,4),(-1,1,4),(1,-1,3),(-1,-1,4)):
            e=ramo(v,t,dx,dz,l); ombrello(v,(e[0],e[1]+1,e[2]),3,rng)
        ombrello(v,(0,t[1]+5,0),2,rng)
    else:      # alta: due piani, rami che salgono
        t=tronco(v,0,0,5); e=ramo(v,(0,2,0),-1,0,3); ombrello(v,(e[0],e[1]+1,e[2]),3,rng)
        e2=ramo(v,t,1,1,3); ombrello(v,(e2[0],e2[1]+1,e2[2]),3,rng)
        e3=ramo(v,t,0,-1,2); ombrello(v,(e3[0],e3[1]+1,e3[2]),2,rng)
    return v
def faggio(k):
    rng=random.Random(20+k); v=nuovo()
    if k==0:   # piccolo: tronco dritto, chioma tonda
        t=tronco(v,0,0,5); palla(v,(0,5,0),2.6,2.4,2.6,rng)
    elif k==1: # medio: alto e ovale, rami che escono dalla chioma
        t=tronco(v,0,0,9); ramo(v,(0,4,0),1,0,1); ramo(v,(0,5,0),-1,1,1)
        palla(v,(0,8,0),3.2,4.2,3.2,rng)
    elif k==2: # grande: tronco 2x2, cupola larga e un po' schiacciata, rami grossi
        t=tronco(v,0,0,9,largo=True)
        for (sx,sz,dx,dz) in ((0,0,-1,-1),(1,0,1,-1),(0,1,-1,1),(1,1,1,1)): ramo(v,(sx,5,sz),dx,dz,2)
        palla(v,(0,9,1),5.2,3.6,5.2,rng,0.5); palla(v,(2,11,0),3,2.4,3,rng)
    else:      # a più gruppi: rami lunghi, tre palle di foglie a altezze diverse
        t=tronco(v,0,0,8)
        for (dx,dz,l,r,y0) in ((1,0,3,2.6,4),(-1,1,2,2.4,5),(0,-1,2,2.2,6)):
            e=ramo(v,(0,y0,0),dx,dz,l); palla(v,(e[0],e[1]+1,e[2]),r,2.0,r,rng)
        palla(v,(0,9,0),3,2.6,3,rng)
    return v
def paloverde(k):
    rng=random.Random(30+k); v=nuovo()
    if k==0:   # cespuglioso: tre fusti bassi che si aprono
        log(v,(0,0,0))
        for (dx,dz) in ((1,0),(-1,1),(0,-1)):
            e=ramo(v,(0,0,0),dx,dz,2); rado(v,(e[0],e[1]+1,e[2]),2,rng,0.45)
    elif k==1: # piccolo albero: tronco corto, quattro rami sottili
        t=tronco(v,0,0,3)
        for (dx,dz,l) in ((1,0,3),(-1,0,2),(0,1,2),(0,-1,3)):
            e=ramo(v,t,dx,dz,l); rado(v,(e[0],e[1]+1,e[2]),2,rng,0.45)
    elif k==2: # largo e basso, chioma piatta e rada
        t=tronco(v,0,0,2)
        for (dx,dz,l) in ((1,1,3),(-1,1,3),(1,-1,2),(-1,-1,3)):
            e=ramo(v,t,dx,dz,l,1); rado(v,(e[0],e[1]+1,e[2]),3,rng,0.45)
    else:      # inclinato dal vento: tutto da una parte
        t=tronco(v,0,0,2); e=ramo(v,t,1,0,3); e2=ramo(v,(1,2,0),1,1,2)
        rado(v,(e[0],e[1]+1,e[2]),3,rng,0.5); rado(v,(e2[0],e2[1]+1,e2[2]),2,rng)
    return v
nomi={'jacaranda':['piccola a V','tre ombrelli','grande a calice','alta a due piani'],'beech':['piccolo','alto e ovale','grande 2x2','a più gruppi'],'palo_verde':['cespuglioso','piccolo','largo e basso','inclinato']}
fun={'jacaranda':jacaranda,'beech':faggio,'palo_verde':paloverde}
it={'jacaranda':'J','beech':'F','palo_verde':'P'}
SC=0.9; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
righe=[]
for w in fun:
    imgs=[]
    for k in range(4):
        im=disegna_(fun[w](k),w); im=im.crop(im.getbbox()); im=im.resize((int(im.size[0]*SC),int(im.size[1]*SC)),Image.NEAREST); imgs.append(im)
    righe.append((w,imgs))
CW=300; RH=max(max(i.size[1] for i in im) for _,im in righe)+50
out=Image.new('RGB',(4*CW+20,len(righe)*RH+10),(232,236,240)); d=ImageDraw.Draw(out)
# omino di riferimento alto 2 blocchi (H=14px per blocco *SC)
for r,(w,imgs) in enumerate(righe):
    for k,im in enumerate(imgs):
        x=10+k*CW+(CW-im.size[0])//2; y=r*RH+RH-40-im.size[1]
        out.paste(im,(x,y),im)
        d.text((10+k*CW+8,r*RH+RH-34),f"{it[w]}{k+1}  {nomi[w][k]}",fill=(30,30,30),font=f)
    hpx=int(2*14*SC*1.0)
    d.rectangle([4,r*RH+RH-40-hpx,8,r*RH+RH-40],fill=(200,60,60))
out.save('/home/claude/doc_img/alberi_nuovi.png'); print(out.size)
