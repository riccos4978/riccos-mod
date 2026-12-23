from PIL import Image
import math, random
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def pal(ref):
    r=Image.open(ref).convert('RGBA'); P=sorted([r.getpixel((x,y))[:3] for y in range(16) for x in range(16) if r.getpixel((x,y))[3]],key=lum)
    return [P[int(q*(len(P)-1))] for q in (0.0,0.07,0.2,0.33,0.46,0.58,0.7,0.82,0.92,1.0)]
def scrivi(T,P):
    out=Image.new('RGBA',(16,16))
    for (x,y),v in T.items(): out.putpixel((x,y),P[max(0,min(9,v))]+(255,))
    return out
def contorno(T):
    for (x,y) in list(T):
        vic=[(x+1,y),(x-1,y),(x,y+1),(x,y-1)]
        if any(q not in T for q in vic):
            sotto=(x,y+1) not in T or (x+1,y) not in T
            T[(x,y)]=0 if sotto else min(T[(x,y)],2) if T[(x,y)]<8 else T[(x,y)]
    return T
def luccichio(T,x,y):
    for (a,b),v in (((0,0),9),((1,0),8),((-1,0),8),((0,1),8),((0,-1),8)):
        if (x+a,y+b) in T: T[(x+a,y+b)]=v
def prisma(L,w,ang,punta_alta,punta_bassa,rotto_basso,seed):
    rnd=random.Random(seed); a=math.radians(ang); dx,dy=math.cos(a),-math.sin(a); px,py=-dy,dx
    T={}; cx,cy=7.5,8
    jag=[rnd.uniform(-1.0,1.0) for _ in range(9)]
    for y in range(16):
        for x in range(16):
            vx,vy=x+0.5-cx,y+0.5-cy; al=vx*dx+vy*dy; ac=vx*px+vy*py; t=al+L/2
            if t<0 or t>L: continue
            hw=w/2
            if t>L-punta_alta: hw*=(L-t)/punta_alta
            if not rotto_basso and t<punta_bassa: hw*=t/punta_bassa
            if abs(ac)>hw+0.05: continue
            u=ac/(w/2)
            if rotto_basso and t<1.6+jag[int((u+1)*4)%9]: continue          # rottura frastagliata
            v=7 if u<-0.3 else (5 if u<0.3 else 3)
            if t>L-punta_alta: v={7:8,5:6,3:4}[v]                            # punta: tre facce
            if rotto_basso and t<3.2+jag[int((u+1)*4)%9]: v=8 if u<0.3 else 6   # faccia della rottura, chiara
            if -0.5<u<-0.3 and L*0.3<t<L*0.75: v=9 if int(t)%3==0 else 8      # striscia di riflesso
            T[(x,y)]=v
    return T
# zaffiro: lungo, due punte, rotto in basso
Z=contorno(prisma(15,5.0,45,4.5,4.5,True,1)); luccichio(Z,10,5)
scrivi(Z,pal('R_zaffiro_cluster.png')).save('R_zaffiro_shard.png')
# citrino: corto e tozzo, punta a tre facce, base spezzata
C=contorno(prisma(11.5,7.0,45,4.2,2,True,2)); luccichio(C,9,6)
scrivi(C,pal('R_citrino_cluster.png')).save('R_citrino_shard.png')
# quarzo rosa: scheggia tonda divisa da uno spigolo diagonale, un lato rotto
rnd=random.Random(3); Q={}
for y in range(16):
    for x in range(16):
        dx,dy=(x-7.5)/5.6,(y-8.3)/6.2
        if dx*dx+dy*dy>1: continue
        if x+y>19+rnd.uniform(-0.8,0.8): continue                         # lato rotto in basso a destra
        spig=(x-y)                                                          # spigolo diagonale
        v=6 if spig<-1 else (3 if spig>1 else 5)
        if x+y>16.5: v=7
        if dx*dx+dy*dy>0.7 and spig<-1: v=7
        Q[(x,y)]=v
Q=contorno(Q); luccichio(Q,6,5)
scrivi(Q,pal('R_quarzo_rosa_cluster.png')).save('R_quarzo_rosa_shard.png')
