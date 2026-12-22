import sys,math,random; sys.path.insert(0,'/tmp/mang')
from render import *; import render
T='riccos:block/'
def cubo(top,side):
    return {'textures':{'t':top,'s':side},'elements':[{'from':[0,0,0],'to':[16,16,16],'faces':{'up':{'texture':'#t'},'north':{'texture':'#s'},'south':{'texture':'#s'},'east':{'texture':'#s'},'west':{'texture':'#s'}}}]}
LOG=cubo(T+'olive_log_top',T+'olive_log'); WOOD=cubo(T+'olive_log',T+'olive_log'); LEAF=cubo(T+'olive_leaves',T+'olive_leaves'); GRASS=cubo('minecraft:block/moss_block','minecraft:block/dirt')
LOGX=cubo(T+'olive_log',T+'olive_log')
def albero(seed):
    r=random.Random(seed); B={}
    h=4+r.randint(0,2); vecchio=r.randint(0,4)<2
    for d in [(1,0),(-1,0),(0,1),(0,-1)]:
        if r.randint(0,2)==0: continue
        q=(d[0],0,d[1])
        if vecchio and d in ((1,0),(0,1)): q=(2*d[0],0,2*d[1])
        B[q]='w'
    m=[0,0,0]; tors=r.choice([(1,0),(-1,0),(0,1),(0,-1)])
    for i in range(h):
        if vecchio and i<2:
            for dx,dz in ((0,0),(1,0),(0,1),(1,1)): B[(m[0]+dx,m[1],m[2]+dz)]='w'
        elif i==h//2 and r.random()<.5:
            B[tuple(m)]='w'; m[0]+=tors[0]; m[2]+=tors[1]; B[tuple(m)]='w'
        else: B[tuple(m)]='l'
        m[1]+=1
    cima=(m[0],m[1]-1,m[2]); B[cima]='w'; att=[(cima[0],cima[1]+1,cima[2])]
    globals()['cima']=cima
    n=3+r.randint(0,2); p0=r.random()*math.pi*2
    for k in range(n):
        a=p0+k*math.pi*2/n+(r.random()-.5)*.6; dx,dz=math.cos(a),math.sin(a); L=2+r.randint(0,2)
        b=list(cima)
        fx,fz=b[0]+.5,b[2]+.5
        for i in range(L):
            fx+=dx; fz+=dz; ny=b[1]+(1 if r.random()<.6 else 0); b=[math.floor(fx),ny,math.floor(fz)]
            B.setdefault(tuple(b),'w' if i%2 else 'x')
            B[tuple(b)]='w' if i%2 else 'x'
        att.append((b[0],b[1]+1,b[2]))
    for p in att:
        for i,rr in enumerate([2,3,3,2]):
            dy=i
            for dx in range(-rr,rr+1):
                for dz in range(-rr,rr+1):
                    d=dx*dx+dz*dz
                    if d>rr*rr+.6: continue
                    if d>(rr-1)**2+.5 and r.random()<.35: continue
                    q=(p[0]+dx,p[1]+dy,p[2]+dz)
                    if q not in B and q[1]>=cima[1]: B[q]='f'
    return B
def parti(B):
    pass
def parti(B):
    out=[]
    xs=[k[0] for k in B]; zs=[k[2] for k in B]
    for x in range(min(xs)-1,max(xs)+2):
        for z in range(min(zs)-1,max(zs)+2): out.append((GRASS,(x,-1,z)))
    for (x,y,z),t in B.items(): out.append(({'l':LOG,'w':WOOD,'x':LOGX,'f':LEAF}[t],(x,y,z)))
    return out
celle=[(scena(parti(albero(s)),18),f'ulivo {i+1}') for i,s in enumerate([3,7,11,19])]
tavola(celle,4,'Ulivo nuovo: 4 alberi generati con lo stesso codice della mod','/tmp/Ulivo nuovo.png')
