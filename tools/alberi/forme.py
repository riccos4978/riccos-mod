"""4 forme per ciascun albero nuovo. Ogni funzione restituisce {(x,y,z): 'log'|'leaves'}."""
import random, math
def tronco(v,x,z,y0,h):
    for y in range(y0,y0+h): v[(x,y,z)]='log'
def linea(v,a,b):
    (x0,y0,z0),(x1,y1,z1)=a,b; n=max(abs(x1-x0),abs(y1-y0),abs(z1-z0),1)
    prev=None
    for i in range(n+1):
        p=(round(x0+(x1-x0)*i/n),round(y0+(y1-y0)*i/n),round(z0+(z1-z0)*i/n))
        if prev:   # i blocchi si toccano sempre di faccia, mai solo di spigolo
            q=list(prev)
            for ax in (1,0,2):
                if q[ax]!=p[ax]: q[ax]=p[ax]; v.setdefault(tuple(q),'log')
        v[p]='log'; prev=p
def sfera(v,c,r,ry=None,buchi=0.0,seed=0,sopra=True):
    rnd=random.Random(seed); ry=ry or r; cx,cy,cz=c
    for x in range(-int(r)-1,int(r)+2):
        for y in range(-int(ry)-1,int(ry)+2):
            for z in range(-int(r)-1,int(r)+2):
                if (x/r)**2+(y/ry)**2+(z/r)**2<=1 and rnd.random()>=buchi:
                    k=(cx+x,cy+y,cz+z)
                    if k not in v: v[k]='leaves'
def disco(v,c,r,spess=1,seed=0,buchi=0.1):
    rnd=random.Random(seed)
    for x in range(-r,r+1):
        for z in range(-r,r+1):
            if x*x+z*z<=r*r+1:
                for y in range(spess):
                    if rnd.random()>=buchi and (c[0]+x,c[1]+y,c[2]+z) not in v: v[(c[0]+x,c[1]+y,c[2]+z)]='leaves'
def pendenti(v,c,r,seed,n=8,lung=(1,3)):
    rnd=random.Random(seed)
    for _ in range(n):
        a=rnd.random()*6.28; d=rnd.uniform(r*0.5,r)
        x,z=c[0]+round(math.cos(a)*d),c[2]+round(math.sin(a)*d)
        for y in range(rnd.randint(*lung)): v.setdefault((x,c[1]-1-y,z),'leaves')
# ---------------- JACARANDA ----------------
def jac1():  # ombrello: tronco, rami a raggiera, chioma piatta e larga
    v={}; tronco(v,0,0,0,5)
    for dx,dz in ((3,0),(-3,0),(0,3),(0,-3),(2,2),(-2,-2)): linea(v,(0,4,0),(dx,6,dz))
    disco(v,(0,6,0),5,2,1); disco(v,(0,8,0),3,1,2); return v
def jac2():  # a vaso: il tronco si divide in tre rami obliqui, ognuno col suo ciuffo
    v={}; tronco(v,0,0,0,3)
    for dx,dz,s in ((3,1,1),(-2,2,2),(0,-3,3)): linea(v,(0,2,0),(dx,7,dz)); sfera(v,(dx,8,dz),2.6,1.8,0.1,s)
    return v
def jac3():  # a piani: due dischi fioriti uno sopra l'altro
    v={}; tronco(v,0,0,0,9)
    for dx,dz in ((2,0),(-2,0),(0,2),(0,-2)): linea(v,(0,4,0),(dx,5,dz))
    disco(v,(0,5,0),4,1,3,0.15); disco(v,(0,9,0),3,2,4,0.1); return v
def jac4():  # piegato, chioma asimmetrica con grappoli che pendono
    v={}; linea(v,(0,0,0),(0,3,0)); linea(v,(0,3,0),(2,5,1)); linea(v,(2,5,1),(3,7,1))
    sfera(v,(3,8,1),3.6,1.6,0.08,5); pendenti(v,(3,7,1),3.5,6,10,(1,2)); return v
# ---------------- FAGGIO ----------------
def fag1():  # cupola grande su tronco dritto, con le radici che si allargano
    v={}; tronco(v,0,0,0,7)
    for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)): v[(dx,0,dz)]='log'
    sfera(v,(0,8,0),4.2,3.2,0.05,1); return v
def fag2():  # alto e ovale, da bosco fitto
    v={}; tronco(v,0,0,0,9); sfera(v,(0,10,0),2.8,4.2,0.05,2); return v
def fag3():  # rami bassi e larghi, chioma a ombrello irregolare
    v={}; tronco(v,0,0,0,5)
    for a,b in (((0,3,0),(4,5,1)),((0,4,0),(-4,6,-1)),((0,5,0),(1,8,-3))): linea(v,a,b)
    for c,s in (((4,6,1),3),((-4,7,-1),4),((1,9,-3),5),((0,8,0),6)): sfera(v,c,2.6,1.8,0.1,s)
    return v
def fag4():  # faggio monumentale 2x2
    v={}
    for x in (0,1):
        for z in (0,1): tronco(v,x,z,0,8)
    for dx,dz in ((-1,0),(2,1),(0,-1),(1,2)): v[(dx,0,dz)]='log'
    linea(v,(0,7,0),(-3,9,-2)); linea(v,(1,7,1),(4,9,3))
    sfera(v,(0,10,0),5,3.5,0.06,7); return v
# ---------------- PALO VERDE ----------------
def pal1():  # molti fusti verdi a ventaglio dalla base, foglioline rade
    v={}
    for dx,dz in ((3,0),(-2,2),(1,-3),(-2,-2)): linea(v,(0,0,0),(dx,5,dz)); sfera(v,(dx,6,dz),1.8,1.2,0.35,dx+dz)
    return v
def pal2():  # tronco corto e ombrello rado
    v={}; tronco(v,0,0,0,3)
    for dx,dz in ((2,1),(-2,-1),(1,-2),(-1,2)): linea(v,(0,2,0),(dx,4,dz))
    disco(v,(0,4,0),3,2,9,0.4); return v
def pal3():  # cespuglio-albero basso e largo
    v={}; tronco(v,0,0,0,2); linea(v,(0,1,0),(2,3,1)); linea(v,(0,1,0),(-2,3,-1))
    sfera(v,(0,3,0),3.2,1.5,0.35,11); return v
def pal4():  # fusto inclinato coi rami a zig-zag
    v={}; linea(v,(0,0,0),(1,3,0)); linea(v,(1,3,0),(0,5,1)); linea(v,(0,5,1),(2,7,1)); linea(v,(1,3,0),(3,5,-1))
    for c,s in (((2,8,1),12),((3,6,-1),13),((0,6,1),14)): sfera(v,c,1.7,1.1,0.3,s)
    return v
# ---------------- ANIME (stravaganti) ----------------
def ani1():  # albero-lanterna: tronco storto, lanterne di foglie appese ai rami
    v={}; linea(v,(0,0,0),(0,4,0)); linea(v,(0,4,0),(1,7,1)); linea(v,(1,7,1),(0,9,0))
    for a,b in (((1,7,1),(4,8,1)),((0,6,0),(-3,7,-1)),((0,9,0),(1,10,-3))): linea(v,a,b)
    for (x,y,z) in ((4,8,1),(-3,7,-1),(1,10,-3)):
        v[(x,y-1,z)]='log'; sfera(v,(x,y-3,z),1.2,1.4,0,1)
    sfera(v,(0,11,0),1.5,1,0,2); return v
def ani2():  # fiamma: il tronco si allarga in una chioma a punta, alta e stretta
    v={}; tronco(v,0,0,0,4)
    for y in range(4,14):
        r=max(0,int(3.2*math.sin((y-4)/10*math.pi)*(1-(y-4)/14)))+ (0 if y<12 else 0)
        for x in range(-r,r+1):
            for z in range(-r,r+1):
                if x*x+z*z<=r*r: v.setdefault((x,y,z),'leaves')
    v[(0,14,0)]='leaves'; v[(0,15,0)]='leaves'; return v
def ani3():  # costole: rami ad arco come una gabbia toracica, ciuffi luminosi in cima
    v={}; tronco(v,0,0,0,8)
    for (dx,dz) in ((1,0),(-1,0),(0,1),(0,-1),(1,1),(-1,-1),(1,-1),(-1,1)):
        prev=None
        for i in range(9):
            y=1+i; r=3.2*math.sin(i/8*math.pi); p=(round(dx*r),y,round(dz*r))
            if prev: linea(v,prev,p)
            prev=p
    sfera(v,(0,9,0),1.6,1.2,0,3)
    for (x,z) in ((3,0),(-3,0),(0,3),(0,-3)): v[(x,5,z)]='leaves'
    return v
def ani4():  # spirale: il tronco gira su se stesso salendo, con un ciuffo che fuma in cima
    v={}
    pts=[(round(math.cos(y*0.7)*2),y,round(math.sin(y*0.7)*2)) for y in range(12)]
    for a,b in zip(pts,pts[1:]): linea(v,a,b)
    sfera(v,(pts[-1][0],13,pts[-1][2]),2.2,1.6,0.1,4)
    for y in (15,16,18): v[(pts[-1][0],y,pts[-1][2])]='leaves'
    return v
# ---------------- END (stravaganti) ----------------
def end1():  # isole sospese: chiome staccate che galleggiano sopra il tronco
    v={}; tronco(v,0,0,0,6); sfera(v,(0,7,0),2,1.2,0,1)
    sfera(v,(3,10,1),1.6,1,0,2); sfera(v,(-2,12,-2),1.4,0.9,0,3); sfera(v,(1,14,-1),1.1,0.8,0,4); return v
def end2():  # cristallo: tronco dritto, rami dritti come punte di cristallo con le stelle in cima
    v={}; tronco(v,0,0,0,10)
    for a,b in (((0,4,0),(3,8,0)),((0,5,0),(-3,9,1)),((0,6,0),(1,10,3)),((0,7,0),(0,11,-3))):
        linea(v,a,b); sfera(v,b,1,1,0,1)
    sfera(v,(0,11,0),1.3,1.6,0,2); return v
def end3():  # come il chorus: rami ad angolo retto con le palle di foglie alle punte
    v={}; tronco(v,0,0,0,4)
    for y in range(4,5): pass
    for a,b in (((0,3,0),(3,3,0)),((3,3,0),(3,7,0)),((0,4,0),(0,4,-3)),((0,4,-3),(0,9,-3)),((0,4,0),(0,8,0)),((0,6,0),(-3,6,0)),((-3,6,0),(-3,10,0))):
        linea(v,a,b)
    for c in ((3,8,0),(0,10,-3),(0,9,0),(-3,11,0)): sfera(v,c,1.3,1.1,0,5)
    return v
def end4():  # anello: un'aureola di foglie attorno al tronco a metà altezza e una sfera in cima
    v={}; tronco(v,0,0,0,11)
    for i in range(40):
        a=i/40*6.28; v.setdefault((round(math.cos(a)*4),6,round(math.sin(a)*4)),'leaves')
    for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)): linea(v,(0,6,0),(dx*3,6,dz*3))
    sfera(v,(0,12,0),2,2,0,6); return v
ALBERI={'jacaranda':[jac1,jac2,jac3,jac4],'beech':[fag1,fag2,fag3,fag4],'palo_verde':[pal1,pal2,pal3,pal4],'spirit':[ani1,ani2,ani3,ani4],'void':[end1,end2,end3,end4]}
NOMI={'jacaranda':['ombrello','a vaso','a piani','piegato coi grappoli'],'beech':['cupola','alto e ovale','rami larghi','monumentale 2x2'],
      'palo_verde':['fusti a ventaglio','ombrello rado','basso e largo','zig-zag'],'spirit':['lanterne appese','fiamma','costole','spirale'],
      'void':['isole sospese','cristallo','come il chorus','anello']}
