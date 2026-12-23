exec(open('/home/claude/riccos-mod/tools/pietre/pietre.py').read().split("PEZZI=")[0])
import random, os
os.makedirs('/tmp/v3',exist_ok=True); os.chdir('/tmp/v3')
OLI=rampa(0.225,12,0.68,0.34,0.36,0.88,0.05)
SALE=rampa(0.972,12,0.46,0.15,0.66,0.985,-0.012)
POR=rampa(0.895,12,0.70,0.34,0.27,0.76,0.03)
def toni(src,P,seed):
    """struttura di una texture vanilla -> indici di tono (0 scuro .. 11 chiaro)"""
    t=Image.open(V+src+'.png').convert('RGB').crop((0,0,16,16))
    px=[(x,y) for y in range(16) for x in range(16)]
    rnd=random.Random(seed); px.sort(key=lambda p:(lum(t.getpixel(p)),rnd.random()))
    T=[[0]*16 for _ in range(16)]
    for i,(x,y) in enumerate(px): T[y][x]=min(len(P)-1,int(i/256*len(P)))
    return T
def pulisci(T,malta=2,passi=2):
    """toglie i pixel isolati sulle facce dei mattoni: se un pixel stacca di 3+ toni da tutti i vicini prende la mediana"""
    for _ in range(passi):
        N=[r[:] for r in T]
        for y in range(16):
            for x in range(16):
                if T[y][x]<=malta: continue
                v=[T[(y+b)%16][(x+a)%16] for a,b in((1,0),(-1,0),(0,1),(0,-1))]
                facce=[q for q in v if q>malta]
                if len(facce)>=3 and all(abs(T[y][x]-q)>=3 for q in facce):
                    N[y][x]=sorted(facce)[len(facce)//2]
        T=N
    return T
def sporca_facce(T,seed,frac=0.08,malta=2):
    """sporco della guida solo dentro le facce: un pixel prende il tono del vicino, mai la malta"""
    rnd=random.Random(seed); N=[r[:] for r in T]
    for y in range(16):
        for x in range(16):
            if T[y][x]>malta and rnd.random()<frac:
                a,b=rnd.choice(((1,0),(-1,0),(0,1),(0,-1))); q=T[(y+b)%16][(x+a)%16]
                if q>malta and abs(q-T[y][x])<=2: N[y][x]=q
    return N
def img(T,P):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),P[T[y][x]]+(255,))
    return im
for nome,P,s in (('olivina',OLI,4),('sale',SALE,3),('porfido',POR,3)):
    T=toni('tuff_bricks',P,s); T=pulisci(T); T=sporca_facce(T,s)
    img(T,P).save(f'{nome}_mattoni.png')

# --- OLIVINA grezza: granelli vetrosi disegnati uno per uno (punti scelti a mano, granelli attorno) ---
punti=[(1,1),(5,0),(9,2),(13,1),(3,4),(7,5),(11,4),(15,5),(0,8),(5,8),(9,8),(13,8),(2,11),(7,12),(11,11),(15,12),(4,15),(9,15),(13,14),(1,14),(6,2),(10,13)]
tono=[6,8,5,7,9,6,7,5,8,6,9,7,5,8,6,9,7,5,8,6,4,7]
def vicino(x,y):
    best=None
    for i,(a,b) in enumerate(punti):
        dx=min(abs(x-a),16-abs(x-a)); dy=min(abs(y-b),16-abs(y-b)); d=dx*dx+dy*dy*1.2
        if best is None or d<best[0]: best=(d,i)
    return best[1]
R=[[vicino(x,y) for x in range(16)] for y in range(16)]
T=[[tono[R[y][x]] for x in range(16)] for y in range(16)]
for y in range(16):
    for x in range(16):
        c=R[y][x]
        if R[(y+1)%16][x]!=c or R[y][(x+1)%16]!=c: T[y][x]=max(1,tono[c]-3)     # fessura tra i granelli, in ombra
        elif R[(y-1)%16][x]!=c: T[y][x]=min(11,tono[c]+2)                       # bordo alto: 2 toni più chiaro
for (x,y) in [(6,1),(12,3),(3,9),(10,7),(14,10),(8,13),(1,6)]: T[y][x]=11          # riflessi vetrosi, a mano
T=sporca_facce(T,9,0.08,1)
img(T,OLI).save('olivina_grezza.png')

# --- COLONNA a bugnato (pilastro con conci smussati alternati lunghi/corti, come gli spigoli dei palazzi) ---
def concio(T,x0,y0,w,h,base):
    for y in range(h):
        for x in range(w):
            v=base
            if y==0 or x==0: v=base+3
            elif y==1 or x==1: v=base+2
            if y==h-1 or x==w-1: v=1
            elif y==h-2 or x==w-2: v=base-2
            T[(y0+y)%16][(x0+x)%16]=v
def colonna_lato(P,seed,base=6):
    T=[[2]*16 for _ in range(16)]
    concio(T,0,0,16,8,base)          # concio lungo: tutta la larghezza
    concio(T,2,8,12,8,base-1)        # concio corto, rientrato: si vede la malta ai lati
    for y in range(8,16):
        for x in (0,1,14,15): T[y][x]=[3,2,1,0][(0,1,14,15).index(x)]
    T=sporca_facce(T,seed,0.07,2)
    return img(T,P)
def colonna_cima(P,seed,base=6):
    T=[[2]*16 for _ in range(16)]
    concio(T,0,0,16,16,base)
    for i in range(4,12):                          # croce incisa leggera al centro, segno dello scalpellino
        T[8][i]=base-2; T[i][8]=base-2; T[9][i]=base+1; T[i][9]=base+1
    T=sporca_facce(T,seed,0.06,2)
    return img(T,P)
colonna_lato(OLI,21).save('olivina_col_lato.png'); colonna_cima(OLI,22).save('olivina_col_cima.png')

# --- COLONNA con tralcio a rilievo (le foglie salgono lungo il fusto) ---
def foglia(T,cx,cy,verso):
    # foglia 4x2 a mano: punta verso l'esterno, luce in alto a sinistra, ombra sotto
    forma=[(0,0),(1,0),(2,0),(-1,1),(0,1),(1,1),(2,1),(3,1)] if verso>0 else [(0,0),(-1,0),(-2,0),(1,1),(0,1),(-1,1),(-2,1),(-3,1)]
    for dx,dy in forma: T[(cy+dy)%16][(cx+dx)%16]=9 if dy==0 else 7
    for dx,dy in forma:
        if dy==1: T[(cy+2)%16][(cx+dx)%16]=min(T[(cy+2)%16][(cx+dx)%16],3)
def colonna_tralcio(P,seed):
    rnd=random.Random(seed)
    T=[[5+rnd.choice((0,0,0,1,-1)) for x in range(16)] for y in range(16)]
    stelo=[7,7,8,8,8,7,7,6,6,6,7,7,8,8,8,7]
    for y,x in enumerate(stelo): T[y][x]=8; T[y][x+1]=3
    foglia(T,9,2,1); foglia(T,5,6,-1); foglia(T,10,10,1); foglia(T,4,13,-1)
    for y in range(16): T[y][0]=min(T[y][0]+1,11); T[y][15]=max(T[y][15]-2,1)
    return img(sporca_facce(T,seed,0.05,3),P)
def rosone(P,seed):
    rnd=random.Random(seed)
    M=["5555555555555555",
       "5555555555555555",
       "5555556996555555",
       "5555569999655555",
       "5555569887655555",
       "5556556776553655",
       "5569965773699955",
       "5699998b8899987 ".replace(' ','5'),
       "5698876b8677763 ".replace(' ','5'),
       "5567765776655355",
       "5555355773553555",
       "5555569887655555",
       "5555569777635555",
       "5555556666355555",
       "5555555333555555",
       "5555555555555555"]
    T=[[int(c,16) for c in r] for r in M]
    for y in range(16):
        for x in range(16):
            if T[y][x]==5: T[y][x]=5+rnd.choice((0,0,1,-1))
    return img(sporca_facce(T,seed,0.04,3),P)
colonna_tralcio(OLI,31).save('olivina_col_lato.png'); rosone(OLI,32).save('olivina_col_cima.png')
