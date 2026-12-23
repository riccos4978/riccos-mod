"""Alberi in stile vanilla 1.20+ / Biomes O' Plenty: rami che si piegano, ciuffi schiacciati e irregolari, foglie pendenti."""
import random, math
from forme import linea
def ramo(v,start,dirx,dirz,lung,salita,rnd,curva=0.35):
    """ramo che sale e si allarga piegandosi un po' a ogni tratto (come il ciliegio)"""
    x,y,z=start; pts=[start]
    for i in range(lung):
        x+=dirx+rnd.uniform(-curva,curva); z+=dirz+rnd.uniform(-curva,curva); y+=salita*(1-i/(lung+1))+0.3
        pts.append((round(x),round(y),round(z)))
    for a,b in zip(pts,pts[1:]): linea(v,a,b)
    return pts[-1]
def ciuffo(v,c,rx,ry,rnd,pendenti=0.0,buchi=0.08,piatto=True):
    """chioma schiacciata con il bordo irregolare; sotto, qualche foglia che pende (ciliegio/jacaranda)"""
    cx,cy,cz=c
    for x in range(-rx-1,rx+2):
        for z in range(-rx-1,rx+2):
            rr=(x*x+z*z)**0.5/(rx+rnd.uniform(-0.6,0.6))
            if rr>1: continue
            alto=max(1,round(ry*(1-rr**2)**0.5+rnd.uniform(-0.4,0.4)))
            basso=0 if piatto else -alto//2
            for y in range(basso,alto):
                if rnd.random()>buchi or rr<0.5: v.setdefault((cx+x,cy+y,cz+z),'leaves')
            if rr>0.6 and rnd.random()<pendenti:
                for k in range(1,rnd.randint(2,3)+1): v.setdefault((cx+x,cy+basso-k,cz+z),'leaves')
def tronco(v,x,z,h,rnd,piega=0):
    y=0; pts=[(x,0,z)]
    for i in range(h):
        if piega and rnd.random()<piega: x+=rnd.choice((-1,1))
        y+=1; pts.append((x,y,z))
    for a,b in zip(pts,pts[1:]): linea(v,a,b)
    return pts[-1]
def radici(v,rnd,n=4):
    for dx,dz in rnd.sample([(1,0),(-1,0),(0,1),(0,-1)],n): v[(dx,0,dz)]='log'
# ================= JACARANDA =================
def jac(seed,rami,lung,rx,pend,piega=0.0,h=5):
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,h,rnd,piega)
    for k in range(rami):
        a=k/rami*6.28+rnd.uniform(-0.4,0.4)
        p=ramo(v,t,math.cos(a)*0.9,math.sin(a)*0.9,lung+rnd.randint(-1,1),0.9,rnd)
        ciuffo(v,(p[0],p[1],p[2]),rx+rnd.randint(-1,0),2,rnd,pend)
    return v
J=[lambda:jac(1,4,3,3,0.35), lambda:jac(2,3,4,3,0.5,0.25,4), lambda:jac(3,5,2,3,0.25,0,6), lambda:jac(4,2,4,4,0.6,0.3,4)]
# ================= FAGGIO =================
def fag(seed,h,rami,rx,ry,grosso=False):
    rnd=random.Random(seed); v={}
    t=tronco(v,0,0,h,rnd)
    if grosso:
        for (x,z) in ((1,0),(0,1),(1,1)): tronco(v,x,z,h-2,rnd)
    radici(v,rnd,3)
    ciuffo(v,(t[0],t[1]-1,t[2]),rx,ry,rnd,0,0.05,False)
    for k in range(rami):
        a=rnd.uniform(0,6.28); y0=rnd.randint(h//2,h-1)
        p=ramo(v,(0,y0,0),math.cos(a),math.sin(a),3,0.6,rnd,0.2)
        ciuffo(v,(p[0],p[1]+1,p[2]),rx-1,ry,rnd,0,0.06,False)
    return v
B=[lambda:fag(11,7,3,4,3), lambda:fag(12,9,2,3,4), lambda:fag(13,6,5,3,2), lambda:fag(14,8,4,5,3,True)]
# ================= PALO VERDE =================
def pal(seed,fusti,lung,rx,basso=False):
    rnd=random.Random(seed); v={}
    for k in range(fusti):
        a=k/fusti*6.28+rnd.uniform(-0.5,0.5)
        p=ramo(v,(0,0,0),math.cos(a)*0.55,math.sin(a)*0.55,lung+rnd.randint(-1,1),0.9 if not basso else 0.5,rnd,0.45)
        ciuffo(v,p,rx,1 if basso else 2,rnd,0,0.55)
    return v
P=[lambda:pal(21,4,5,2), lambda:pal(22,3,6,2), lambda:pal(23,5,4,2,True), lambda:pal(24,2,6,2)]
# ================= ANIME (fantasy) =================
def anime_salice(seed,h,rami):   # albero piangente: la chioma ricade in lunghe ciocche luminose fino a terra
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,h,rnd,0.3)
    for k in range(rami):
        a=k/rami*6.28; p=ramo(v,t,math.cos(a),math.sin(a),3,0.4,rnd,0.3)
        ciuffo(v,p,2,1,rnd,0,0.05)
        for i in range(8):
            ang=rnd.uniform(0,6.28); d=rnd.uniform(1,2.5); x,z=p[0]+round(math.cos(ang)*d),p[2]+round(math.sin(ang)*d)
            for y in range(rnd.randint(3,p[1]-1)): v.setdefault((x,p[1]-1-y,z),'leaves')
    return v
def anime_fiamma(seed):           # tronco che si torce e si apre in lingue di fuoco che salgono
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,5,rnd,0.4)
    for k in range(5):
        a=k/5*6.28; p=ramo(v,t,math.cos(a)*0.8,math.sin(a)*0.8,2,1.2,rnd,0.3)
        h=rnd.randint(3,5)
        for y in range(h):
            r=1 if y<h-1 else 0
            for x in range(-r,r+1):
                for z in range(-r,r+1):
                    if abs(x)+abs(z)<=r: v.setdefault((p[0]+x,p[1]+y,p[2]+z),'leaves')
    return v
def anime_arco(seed):             # due tronchi che si incurvano e si uniscono ad arco, chioma appesa sotto l'arco
    rnd=random.Random(seed); v={}
    pts=[(round(4*math.cos(i/12*math.pi)),round(7*math.sin(i/12*math.pi)),0) for i in range(13)]
    for a,b in zip(pts,pts[1:]): linea(v,a,b)
    ciuffo(v,(0,7,0),3,2,rnd,0,0.05)
    for x in range(-2,3):
        for z in (-1,0,1):
            for y in range(rnd.randint(1,3)): v.setdefault((x,6-y,z),'leaves')
    return v
def anime_lampioni(seed):         # tronco storto coi rami che finiscono in bulbi luminosi che pendono, come lampioni
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,6,rnd,0.3)
    for k in range(4):
        a=k/4*6.28+0.4; p=ramo(v,(t[0],t[1]-rnd.randint(0,2),t[2]),math.cos(a)*1.1,math.sin(a)*1.1,3,0.5,rnd,0.2)
        v[(p[0],p[1]-1,p[2])]='log'
        ciuffo(v,(p[0],p[1]-4,p[2]),1,3,rnd,0,0,True)
    ciuffo(v,t,2,2,rnd,0,0.1)
    return v
S=[lambda:anime_salice(31,7,4), lambda:anime_fiamma(32), lambda:anime_arco(33), lambda:anime_lampioni(34)]
# ================= END (fantasy) =================
def end_ombrello(seed):           # tronco altissimo e sottile, ombrello piatto in cima con frange che pendono (alieno)
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,11,rnd,0.15)
    ciuffo(v,t,5,1,rnd,0.5,0.05)
    return v
def end_ramificato(seed):         # come il chorus ma vivo: rami a gomito che salgono, ciuffi tondi sulle punte
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,4,rnd)
    def cresci(p,liv):
        if liv==0: ciuffo(v,p,2,2,rnd,0,0.05,False); return
        for _ in range(2):
            a=rnd.choice((0,1.57,3.14,4.71)); l=rnd.randint(2,3)
            q=(p[0]+round(math.cos(a)*l),p[1],p[2]+round(math.sin(a)*l)); linea(v,p,q)
            r=(q[0],q[1]+rnd.randint(2,3),q[2]); linea(v,q,r); cresci(r,liv-1)
    cresci(t,2); return v
def end_sospeso(seed):            # tronco che finisce in punta; sopra, isole di foglie che galleggiano a spirale
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,7,rnd,0.2)
    ciuffo(v,t,2,2,rnd,0.3,0.05)
    for k in range(4):
        a=k*1.7; ciuffo(v,(round(math.cos(a)*3),t[1]+3+k*2,round(math.sin(a)*3)),1+(k<2),1,rnd,0,0)
    return v
def end_cristalli(seed):          # tronco spezzato in più punte che si allargano come un cristallo, ciuffi piccoli
    rnd=random.Random(seed); v={}; t=tronco(v,0,0,3,rnd)
    for k in range(5):
        a=k/5*6.28; p=ramo(v,t,math.cos(a)*0.5,math.sin(a)*0.5,6+rnd.randint(-1,2),1.3,rnd,0.1)
        ciuffo(v,p,1,2,rnd,0,0,False)
    return v
E=[lambda:end_ombrello(41), lambda:end_ramificato(42), lambda:end_sospeso(43), lambda:end_cristalli(44)]
ALBERI={'jacaranda':J,'beech':B,'palo_verde':P,'spirit':S,'void':E}
NOMI={'jacaranda':['quattro rami','tre rami storti','cinque rami bassi','due rami lunghi'],'beech':['cupola','alto','rami a piani','monumentale 2x2'],
      'palo_verde':['quattro fusti','tre fusti alti','cespuglio largo','due fusti'],'spirit':['piangente','lingue di fuoco','arco','lampioni'],
      'void':['ombrello alieno','rami a gomito','isole a spirale','punte di cristallo']}
