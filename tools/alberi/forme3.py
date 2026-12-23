"""Anime ed End, da zero: poche foglie, forme leggibili."""
import random, math
from forme import linea
from forme2 import ramo, ciuffo, tronco
def curva(v,pts):
    for a,b in zip(pts,pts[1:]): linea(v,a,b)
# ================= ANIME =================
def fungo_anime(seed):     # come i funghi giganti del Nether: gambo curvo, cappello a cupola, filamenti luminosi che pendono
    rnd=random.Random(seed); v={}
    pts=[(0,0,0),(0,3,0),(1,5,0),(1,8,1)]; curva(v,pts); t=pts[-1]
    for x in range(-3,4):
        for z in range(-3,4):
            d=(x*x+z*z)**0.5
            if d<=3.4:
                h=1 if d>2.4 else 2
                for y in range(h): v.setdefault((t[0]+x,t[1]+1+y-(1 if d>2.4 else 0),t[2]+z),'leaves')
    for x,z in ((-3,0),(3,1),(0,-3),(1,3),(-2,-2),(2,-2)):
        for y in range(rnd.randint(2,4)): v.setdefault((t[0]+x,t[1]-1-y,t[2]+z),'leaves')
    return v
def candelabro(seed):      # il tronco si apre in bracci che salgono dritti, ognuno con una fiamma in cima, come le torce delle anime
    rnd=random.Random(seed); v={}; tronco(v,0,0,4,rnd)
    for dx,dz in ((2,0),(-2,0),(0,2),(0,-2)):
        curva(v,[(0,3,0),(dx,4,dz),(dx,7+rnd.randint(0,2),dz)])
        top=max(y for (x,y,z) in v if x==dx and z==dz)
        for y,r in ((1,1),(2,1),(3,0),(4,0)):
            for x in range(-r,r+1):
                for z in range(-r,r+1):
                    if abs(x)+abs(z)<=r: v.setdefault((dx+x,top+y,dz+z),'leaves')
    v[(0,4,0)]='log'; return v
def ossuto(seed):          # albero secco e contorto, quasi tutto rami, con piccole fiammelle in punta
    rnd=random.Random(seed); v={}
    t=(0,6,0); curva(v,[(0,0,0),(0,2,0),(1,4,0),(0,6,0)])
    punte=[]
    for a in (0.3,1.9,3.5,5.0):
        p=ramo(v,(0,rnd.randint(3,6),0),math.cos(a)*1.1,math.sin(a)*1.1,4,0.5,rnd,0.4); punte.append(p)
        q=ramo(v,p,math.cos(a+0.8)*0.8,math.sin(a+0.8)*0.8,2,0.8,rnd,0.3); punte.append(q)
    for p in punte:
        v.setdefault((p[0],p[1]+1,p[2]),'leaves')
        if rnd.random()<0.5: v.setdefault((p[0],p[1]+2,p[2]),'leaves')
    return v
def salice_spettrale(seed):  # tronco sottile e piegato, chioma piccola, poche ciocche sottili e lunghe che pendono (non un muro)
    rnd=random.Random(seed); v={}
    pts=[(0,0,0),(0,3,0),(1,6,0),(2,8,1)]; curva(v,pts); t=pts[-1]
    ciuffo(v,(t[0],t[1],t[2]),2,1,rnd,0,0.15)
    for a in range(7):
        ang=a/7*6.28+0.3; x,z=t[0]+round(math.cos(ang)*2.8),t[2]+round(math.sin(ang)*2.8)
        for y in range(rnd.randint(3,6)): v.setdefault((x,t[1]-y,z),'leaves')
    return v
S=[lambda:fungo_anime(51),lambda:candelabro(52),lambda:ossuto(53),lambda:salice_spettrale(54)]
# ================= END =================
def chorus_gigante(seed):  # come la pianta di chorus, ma albero: fusto a segmenti, bracci ad angolo retto, gemme di foglie in punta
    rnd=random.Random(seed); v={}
    def cresci(p,liv,dirs):
        top=(p[0],p[1]+rnd.randint(2,3),p[2]); linea(v,p,top)
        if liv==0:
            for d in ((0,1,0),(1,0,0),(-1,0,0),(0,0,1),(0,0,-1),(0,0,0)): v.setdefault((top[0]+d[0],top[1]+1+d[1],top[2]+d[2]),'leaves')
            return
        coppie=[((1,0),(-1,0)),((0,1),(0,-1))]
        for (dx,dz) in coppie[liv%2]:
            l=2 if liv==1 else 3
            q=(top[0]+dx*l,top[1],top[2]+dz*l); linea(v,top,q); cresci(q,liv-1,dirs)
    d=[(1,0),(-1,0),(0,1),(0,-1)]; tronco(v,0,0,3,rnd); cresci((0,3,0),2,d); return v
def pagoda(seed):          # tronco alto e sottile, tre ombrelli piatti uno sopra l'altro, sempre più piccoli, con le gocce che pendono
    rnd=random.Random(seed); v={}; tronco(v,0,0,13,rnd)
    for y,r in ((5,4),(9,3),(13,2)):
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                if x*x+z*z<=r*r+0.5: v.setdefault((x,y,z),'leaves')
        for x,z in ((r,0),(-r,0),(0,r),(0,-r)): v.setdefault((x,y-1,z),'leaves')
    v[(0,14,0)]='leaves'; return v
def cristalli(seed):       # tronco corto che si spacca in punte dritte che si aprono a ventaglio, piccole gemme in punta
    rnd=random.Random(seed); v={}; tronco(v,0,0,3,rnd)
    for k in range(5):
        a=k/5*6.28+0.3; l=rnd.randint(5,8)
        p=(round(math.cos(a)*l*0.45),3+l,round(math.sin(a)*l*0.45)); linea(v,(0,3,0),p)
        for d in ((0,1,0),(0,2,0)): v.setdefault((p[0],p[1]+d[1],p[2]),'leaves')
    return v
def aureola(seed):         # tronco dritto, un anello di foglie che fluttua staccato attorno alla chioma, sfera in cima
    rnd=random.Random(seed); v={}; tronco(v,0,0,11,rnd)
    ciuffo(v,(0,11,0),2,2,rnd,0,0,False)
    for i in range(48):
        a=i/48*6.28; v.setdefault((round(math.cos(a)*4.4),6,round(math.sin(a)*4.4)),'leaves')
    return v
E=[lambda:chorus_gigante(61),lambda:pagoda(62),lambda:cristalli(63),lambda:aureola(64)]
NOMI={'spirit':['fungo delle anime','candelabro','albero secco','salice spettrale'],'void':['chorus gigante','pagoda','punte di cristallo','aureola']}
# ---------- varianti simili a quelle approvate ----------
def fungo_doppio(seed):     # due gambi curvi dalla stessa base, due cappelli a cupola di altezza diversa
    rnd=random.Random(seed); v={}
    for pts,r in (([(0,0,0),(0,2,0),(-1,4,0),(-2,7,-1)],3),([(0,0,0),(1,3,0),(2,5,1),(2,9,1)],2)):
        curva(v,pts); t=pts[-1]
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                d=(x*x+z*z)**0.5
                if d<=r+0.4:
                    for y in range(1 if d>r-1 else 2): v.setdefault((t[0]+x,t[1]+1+y-(1 if d>r-1 else 0),t[2]+z),'leaves')
        for k in range(4):
            a=rnd.uniform(0,6.28); x,z=t[0]+round(math.cos(a)*r),t[2]+round(math.sin(a)*r)
            for y in range(rnd.randint(2,3)): v.setdefault((x,t[1]-1-y,z),'leaves')
    return v
def salice_alto(seed):      # salice spettrale più alto: tronco che si piega due volte, ciocche lunghe e rade
    rnd=random.Random(seed); v={}
    pts=[(0,0,0),(0,3,0),(-1,6,0),(0,9,1),(1,11,1)]; curva(v,pts); t=pts[-1]
    ciuffo(v,t,2,1,rnd,0,0.15)
    for a in range(6):
        ang=a/6*6.28; x,z=t[0]+round(math.cos(ang)*2.7),t[2]+round(math.sin(ang)*2.7)
        for y in range(rnd.randint(4,8)): v.setdefault((x,t[1]-y,z),'leaves')
    return v
def pagoda_due(seed):       # pagoda bassa e larga: due ombrelli
    v={}; rnd=random.Random(seed); tronco(v,0,0,9,rnd)
    for y,r in ((5,4),(9,3)):
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                if x*x+z*z<=r*r+0.5: v.setdefault((x,y,z),'leaves')
        for x,z in ((r,0),(-r,0),(0,r),(0,-r)): v.setdefault((x,y-1,z),'leaves')
    v[(0,10,0)]='leaves'; return v
def pagoda_alta(seed):      # pagoda alta: quattro ombrelli che si stringono
    v={}; rnd=random.Random(seed); tronco(v,0,0,16,rnd)
    for y,r in ((5,4),(9,3),(12,3),(16,2)):
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                if x*x+z*z<=r*r+0.5: v.setdefault((x,y,z),'leaves')
        for x,z in ((r,0),(-r,0),(0,r),(0,-r)): v.setdefault((x,y-1,z),'leaves')
    v[(0,17,0)]='leaves'; return v
def pagoda_storta(seed):    # pagoda col tronco che si piega: gli ombrelli si spostano di lato salendo
    v={}; rnd=random.Random(seed)
    curva(v,[(0,0,0),(0,4,0),(1,7,0),(2,10,1),(2,13,1)])
    for c,r in (((0,5,0),4),((1,9,0),3),((2,13,1),2)):
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                if x*x+z*z<=r*r+0.5: v.setdefault((c[0]+x,c[1],c[2]+z),'leaves')
        for x,z in ((r,0),(-r,0),(0,r),(0,-r)): v.setdefault((c[0]+x,c[1]-1,c[2]+z),'leaves')
    v[(2,14,1)]='leaves'; return v
S2=[lambda:fungo_anime(51),lambda:salice_spettrale(54),lambda:fungo_doppio(55),lambda:salice_alto(56)]
E2=[lambda:pagoda(62),lambda:pagoda_due(65),lambda:pagoda_alta(66),lambda:pagoda_storta(67)]
NOMI2={'spirit':['fungo (approvato)','salice spettrale (approvato)','fungo doppio (nuovo)','salice alto (nuovo)'],'void':['pagoda (approvata)','pagoda bassa (nuova)','pagoda alta (nuova)','pagoda storta (nuova)']}
def cap(v,t,r,rnd,pend=4,lmin=2,lmax=4):
    for x in range(-r,r+1):
        for z in range(-r,r+1):
            d=(x*x+z*z)**0.5
            if d<=r+0.4:
                for y in range(1 if d>r-1 else 2): v.setdefault((t[0]+x,t[1]+1+y-(1 if d>r-1 else 0),t[2]+z),'leaves')
    for k in range(pend):
        a=k/pend*6.28+rnd.uniform(-0.3,0.3); x,z=t[0]+round(math.cos(a)*r),t[2]+round(math.sin(a)*r)
        for y in range(rnd.randint(lmin,lmax)): v.setdefault((x,t[1]-1-y,z),'leaves')
def fungo_piani(seed):      # gambo alto e curvo, un cappellino a metà e il cappello grande in cima
    rnd=random.Random(seed); v={}
    curva(v,[(0,0,0),(0,4,0),(1,7,0),(1,11,1)])
    cap(v,(0,5,0),2,rnd,3,1,2); cap(v,(1,11,1),3,rnd,6,2,4); return v
def fungo_piangente(seed):  # cappello a cupola da cui ricadono ciocche lunghe e rade, come il salice
    rnd=random.Random(seed); v={}
    curva(v,[(0,0,0),(0,3,0),(-1,6,0),(-1,9,-1)]); t=(-1,9,-1)
    cap(v,t,3,rnd,0)
    for a in range(9):
        ang=a/9*6.28; x,z=t[0]+round(math.cos(ang)*3.3),t[2]+round(math.sin(ang)*3.3)
        for y in range(rnd.randint(3,7)): v.setdefault((x,t[1]-y,z),'leaves')
    return v
