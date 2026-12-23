exec(open('/home/claude/riccos-mod/tools/pietre/pietre.py').read().split("PEZZI=")[0])
import random, os
os.makedirs('/tmp/col3',exist_ok=True); os.chdir('/tmp/col3')
SALE=rampa(0.972,12,0.46,0.15,0.66,0.985,-0.012)
POR=rampa(0.895,12,0.70,0.34,0.27,0.76,0.03)
def disegna(T,P,seed,sporco=0.07):
    rnd=random.Random(seed); im=Image.new('RGBA',(16,16)); n=len(P)-1
    for y in range(16):
        for x in range(16):
            v=max(0,min(n,int(T[y][x])))
            if 0<v<n and rnd.random()<sporco: v+=rnd.choice((-1,1))
            im.putpixel((x,y),P[v]+(255,))
    return im
def zone(M,toni):
    """Blocchi irregolari disegnati a mano: bordo alto +2 toni, sinistro +1, basso = secondo scuro, destro scuro."""
    R=[list(r) for r in M]; T=[[toni[R[y][x]] for x in range(16)] for y in range(16)]
    for y in range(16):
        for x in range(16):
            c=R[y][x]
            su=R[(y-1)%16][x]!=c; giu=R[(y+1)%16][x]!=c; sx=R[y][(x-1)%16]!=c; dx=R[y][(x+1)%16]!=c
            if giu: T[y][x]=1
            elif dx: T[y][x]=2
            elif su: T[y][x]=toni[c]+2
            elif sx: T[y][x]=toni[c]+1
    return T
S=[SALE[i] for i in range(12)]
# SALE lato: zolle di salgemma irregolari impilate (niente righe, niente cornice)
ML=["AAAAABBBBBBBCCCA",
    "AAAAABBBBBBBCCCA",
    "AAAAABBBBBBCCCCA",
    "AAAABBBBBBBCCCCA",
    "DDDDBBBBBBBCCCCD",
    "DDDDDDDBBBEEEEED",
    "DDDDDDDEEEEEEEED",
    "DDDDDDDEEEEEEEED",
    "DDDDDDEEEEEEEEED",
    "FFFDDDEEEEEEEEEF",
    "FFFFFFFFGGGEEEEF",
    "FFFFFFFFGGGGGFFF",
    "FFFFFFFGGGGGGGFF",
    "AAFFFFFGGGGGGGAA",
    "AAAAAAAGGGGGGGAA",
    "AAAAAAAAGGGGGCAA"]
T=zone(ML,{'A':8,'B':6,'C':9,'D':7,'E':5,'F':8,'G':6})
disegna(T,S,1,0.08).save('sale_lato.png')
# SALE cima: massa spezzata a gradini, come si rompe il salgemma (sfaldatura cubica)
MC=["AAABBBBCCCCCDDDD",
    "AAABBBBCCCCCDDDD",
    "AAABBBBCCCCCDDDD",
    "EEEEBBBCCCFFFFDD",
    "EEEEBBBGGGFFFFDD",
    "EEEEHHHGGGFFFFII",
    "EEEEHHHGGGGGIIII",
    "JJJJHHHGGGGGIIII",
    "JJJJHHHHKKKKIIII",
    "JJJJJLLLKKKKMMMM",
    "NNNJJLLLKKKKMMMM",
    "NNNNNLLLLOOOMMMM",
    "NNNNNPPPPOOOMMMM",
    "QQQNNPPPPOOOORRR",
    "QQQQQPPPPOOOORRR",
    "QQQQQPPPPSSSSRRR"]
toni=dict(zip("ABCDEFGHIJKLMNOPQRS",[8,6,9,7,6,8,5,7,8,6,9,5,7,8,6,7,9,6,8]))
disegna(zone(MC,toni),S,2,0.06).save('sale_cima.png')

# PORFIDO lato: blocco di porfido con un giunto storto e scheggiato, grana fine e grossi cristalli di feldspato
Q=[POR[i] for i in range(12)]
rnd=random.Random(7)
T=[[5+rnd.choice((0,0,0,1,-1)) for x in range(16)] for y in range(16)]
giunto=[6,6,7,7,7,8,8,8,7,7,6,6,6,5,5,6]     # altezza del giunto colonna per colonna, a mano
for x in range(16):
    g=giunto[x]; T[g][x]=1; T[g+1][x]=8          # fessura scura, sotto il bordo che prende luce
    if x in (3,4,11): T[g-1][x]=2                # scheggiature
for (x,y,w,h) in [(2,1,2,1),(8,2,1,2),(12,1,2,1),(5,4,2,1),(1,11,2,2),(7,11,2,1),(11,13,2,2),(13,9,1,1),(4,14,1,1)]:
    for j in range(h):
        for i in range(w): T[y+j][x+i]=8+(1 if j==0 else 0)
    T[y+h][x]=3
disegna(T,Q,3,0.05).save('porfido_lato.png')
# cima: sezione ottagonale con le otto facce tagliate a scalpello, luce da in alto a sinistra
O=["0000044444400000",
   "0001444444440000",
   "0014455555544200",
   "0145555555555420",
   "1455555555555542",
   "4555555555555552",
   "4555555555555552",
   "4555555555555552",
   "4555555555555552",
   "4555555555555552",
   "4555555555555552",
   "1255555555555520",
   "0125555555555200",
   "0012555555552000",
   "0001222222220000",
   "0000022222200000"]
T=[[int(c) for c in r] for r in O]
for y in range(16):
    for x in range(16):
        v=T[y][x]
        if v==0: T[y][x]=1 if x+y<15 else 0
        elif v==4: T[y][x]=9
        elif v==2: T[y][x]=2
        elif v==1: T[y][x]=7
        else: T[y][x]=5+rnd.choice((0,0,1,-1))
for (x,y,w,h) in [(4,4,2,1),(9,3,1,2),(6,8,2,2),(11,9,2,1),(3,10,1,1),(8,12,2,1)]:
    for j in range(h):
        for i in range(w): T[y+j][x+i]=8+(1 if j==0 else 0)
    T[y+h][x]=3
disegna(T,Q,4,0.04).save('porfido_cima.png')
