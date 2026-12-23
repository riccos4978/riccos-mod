exec(open('/home/claude/riccos-mod/tools/pietre/pietre.py').read().split("PEZZI=")[0])
import random, os
os.chdir('/tmp/porfido')
SALE=rampa(0.972,12,0.46,0.15,0.66,0.985,-0.012)
POR=rampa(0.895,12,0.70,0.34,0.27,0.76,0.03)
def sporca(im,seed,frac=0.06):
    rnd=random.Random(seed); o=im.copy()
    for y in range(16):
        for x in range(16):
            if rnd.random()<frac:
                dx,dy=rnd.choice(((1,0),(-1,0),(0,1),(0,-1)))
                o.putpixel((x,y),im.getpixel(((x+dx)%16,(y+dy)%16)))
    return o
def disegna(T,P,seed,sporco=0.08,blocca=lambda x,y:False):
    rnd=random.Random(seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=int(T[y][x])
            if not blocca(x,y) and 0<v<len(P)-1 and rnd.random()<sporco: v+=rnd.choice((-1,1))
            im.putpixel((x,y),P[v]+(255,))
    return im
# porfido levigato e mattoni, senza cristalli
adatta('polished_granite',POR[3:11],2).save('por_1.png')
sporca(adatta('tuff_bricks',POR,3),3).save('por_2.png')

# --- colonna di SALE: lato a strati orizzontali (salgemma), bordi verticali ---
S=[SALE[i] for i in (0,2,3,5,6,7,9,10,11)]   # toni 0..8
banda=[7,6,5,2,6,5,7,6,2,4,6,5,6,2,5,7]      # tono degli strati riga per riga (3/4 = giunti scuri)
T=[[banda[y]]*16 for y in range(16)]
# giunti un po' storti, messi a mano
for (x,y,v) in [(4,3,6),(5,3,6),(9,2,4),(10,2,4),(7,8,5),(8,8,5),(11,9,3),(12,9,3),(3,13,5),(4,12,3),(9,13,5),(10,14,3)]: T[y][x]=v
for y in range(16):
    T[y][0]=8; T[y][1]=min(8,T[y][1]+1)        # bordo sinistro chiaro (luce da sinistra)
    T[y][14]=max(0,T[y][14]-2); T[y][15]=0     # bordo destro scuro, secondo tono scuro
disegna(T,S,21,0.07,lambda x,y:x in (0,15)).save('sale_col_lato.png')
# cima: cornice + quattro cubetti di alite
C=[[5]*16 for _ in range(16)]
for i in range(16):
    C[0][i]=8; C[i][0]=8; C[15][i]=0; C[i][15]=0
    if 0<i<15: C[1][i]=7; C[i][1]=7; C[14][i]=2; C[i][14]=2
C[0][15]=4; C[15][0]=4
for (ox,oy) in ((2,2),(8,2),(2,8),(8,8)):
    for y in range(6):
        for x in range(6):
            v=5
            if y==0 or x==0: v=7
            if y==5 or x==5: v=2
            if (x,y) in ((0,5),(5,0)): v=4
            if (x,y)==(1,1): v=8
            C[oy+y][ox+x]=v
disegna(C,S,22,0.05,lambda x,y:x in(0,15) or y in(0,15)).save('sale_col_cima.png')

# --- colonna di PORFIDO: fusto liscio alla romana, collarino in alto e toro in basso ---
Q=[POR[i] for i in (0,2,3,4,5,6,7,8,10,11)]  # toni 0..9
fusto=[3,7,8,8,7,7,6,6,5,5,5,4,4,3,2,0]     # luce da sinistra, ombra a destra (cilindro)
T=[[fusto[x] for x in range(16)] for y in range(16)]
for x in range(16):
    T[0][x]=min(9,fusto[x]+2); T[1][x]=min(9,fusto[x]+1); T[2][x]=max(0,fusto[x]-2)    # collarino e ombra sotto
    T[13][x]=min(9,fusto[x]+1); T[14][x]=min(9,fusto[x]+2); T[15][x]=max(0,fusto[x]-3) # toro e base
# venatura del porfido sul fusto: macchie scure e qualche punto chiaro, a mano
for (x,y,d) in [(3,5,-2),(4,5,-1),(9,4,-2),(6,8,-2),(7,9,-1),(11,7,-2),(2,10,-2),(8,11,-2),(12,11,-1),(5,6,1),(10,9,1),(4,12,1)]:
    T[y][x]=max(0,min(9,T[y][x]+d))
disegna(T,Q,31,0.06,lambda x,y:y in(0,15)).save('por_col_lato.png')
# cima: cornice quadrata + sezione tonda della colonna, disegnata a mano
M=["9888888888888883",
   "8655555555555542",
   "8555577777555542",
   "8557766666633542",
   "8576655555563542",
   "8576555555556342",
   "8765555555555632",
   "8765555555555632",
   "8765555555555632",
   "8765555555555332",
   "8576555555553342",
   "8576555555553342",
   "8557633333333542",
   "8555533333355542",
   "8544444444444432",
   "3222222222222220"]
T=[[int(c) for c in r] for r in M]
for (x,y,d) in [(6,6,-2),(9,8,-2),(7,10,-1),(10,5,-1),(5,9,1)]: T[y][x]+=d
disegna(T,Q,32,0.05,lambda x,y:x in(0,15) or y in(0,15)).save('por_col_cima.png')
