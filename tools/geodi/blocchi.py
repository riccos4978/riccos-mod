exec(open('/tmp/geo/cristalli.py').read().split('# stadi:')[0])
import random
def salva_toni(T,R,out,seed):
    rnd=random.Random(seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=T[y][x]
            if 2<v<8 and rnd.random()<0.11: v+=rnd.choice((-1,1))
            im.putpixel((x,y),R[max(0,min(8,v))]+(255,))
    return im
def smeraldo_b():
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            a,b=x%8,y%8; d=min(a,b,7-a,7-b)
            if d==0: v=1 if (a==7 or b==7) else 2               # giunture
            elif d==1: v=7 if (b==1 or a==1) and not (a==6 or b==6) else 3   # gradino esterno
            elif d==2: v=6 if (b==2 or a==2) and not (a==5 or b==5) else 4   # gradino interno
            else: v=5 if (a+b)%5 else 6                          # tavola
            if (a,b) in ((3,3),(2,3)): v=8
            T[y][x]=v
    return T
def zaffiro_b():
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            cx,cy=x-7.5,y-7.5; d=abs(cx)+abs(cy)
            if 7.0<=d<=8.0: v=1
            elif d>8.0:   # angoli: quarti di rombi vicini
                v=3 if cx*cy>0 else 5
                if (cx>0 and cy>0): v=2
            else:
                if cx<0 and cy<0: v=7
                elif cx>=0 and cy<0: v=5
                elif cx<0 and cy>=0: v=4
                else: v=3
                if d<2.2: v=6
                if -4<cx<-1.5 and -4<cy<-1.5 and abs(cx-cy)<1: v=8
            T[y][x]=v
    return T
def citrino_b():
    # facce di cristallo grezzo: regioni irregolari attorno a punti fissi, ripetibili
    P=[(3,3,7),(10,2,4),(14,8,6),(7,8,3),(2,11,5),(10,13,7),(5,15,3),(13,14,4)]
    T=[[0]*16 for _ in range(16)]
    def dist(x,y,px,py):
        dx=min(abs(x-px),16-abs(x-px)); dy=min(abs(y-py),16-abs(y-py)); return dx*dx+dy*dy
    for y in range(16):
        for x in range(16):
            d=sorted((dist(x,y,px,py),i) for i,(px,py,_) in enumerate(P))
            i=d[0][1]; v=P[i][2]
            if d[1][0]-d[0][0]<=3: v=1 if v>=5 else 0                       # spigolo tra due facce
            elif d[1][0]-d[0][0]<=7 and v>=6: v=8            # luce sullo spigolo delle facce chiare
            T[y][x]=v
    return T
def quarzo_b(R):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),R[4]+(255,))
    # noduli ripetibili: disegno anche le copie spostate di 16
    for (cx,cy,rx,ry,sd) in ((4,4,3.6,3.4,1),(12,5,3.4,3.6,2),(8,11,4.2,3.6,3),(0,12,3.2,3.2,4),(16,12,3.2,3.2,4)):
        for ox in (-16,0,16):
            for oy in (-16,0,16):
                m={q for q in ell(cx+ox,cy+oy,0,rx,ry)}
                if m: guida(im,m,R,sd)
    return im
def gemmato(im,R,seed):
    im=im.copy(); rnd=random.Random(seed)
    for (x,y) in ((3,3),(11,4),(6,9),(12,11),(2,12)):
        for (a,b,v) in ((0,0,0),(1,0,0),(0,1,0),(1,1,1),(-1,0,2),(0,-1,2),(2,1,3),(1,2,3)):
            if 0<=x+a<16 and 0<=y+b<16: im.putpixel((x+a,y+b),R[v]+(255,))
    return im
B={'smeraldo':salva_toni(smeraldo_b(),R_SME,'',1),'zaffiro':salva_toni(zaffiro_b(),R_ZAF,'',2),'citrino':salva_toni(citrino_b(),R_CIT,'',3),'quarzo_rosa':quarzo_b(R_QUA)}
RR={'smeraldo':R_SME,'zaffiro':R_ZAF,'citrino':R_CIT,'quarzo_rosa':R_QUA}
for g,im in B.items(): im.save(f'B_{g}_block.png'); gemmato(im,RR[g],5).save(f'B_{g}_budding.png')
