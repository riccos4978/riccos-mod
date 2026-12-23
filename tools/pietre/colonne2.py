exec(open('/home/claude/riccos-mod/tools/pietre/pietre.py').read().split("PEZZI=")[0])
import random, os
os.makedirs('/tmp/col2',exist_ok=True); os.chdir('/tmp/col2')
SALE=rampa(0.972,12,0.46,0.15,0.66,0.985,-0.012)
POR=rampa(0.895,12,0.70,0.34,0.27,0.76,0.03)
S=[SALE[i] for i in (0,2,3,4,5,6,7,8,9,10,11)]   # toni 0..10
Q=[POR[i] for i in (0,1,2,3,4,5,6,7,8,10,11)]    # toni 0..10
def disegna(T,P,seed,sporco=0.07,fissi=()):
    rnd=random.Random(seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=max(0,min(10,int(T[y][x])))
            if (x,y) not in fissi and 0<v<10 and rnd.random()<sporco: v+=rnd.choice((-1,1))
            im.putpixel((x,y),P[v]+(255,))
    return im
def cornice(T,a=10,b=8,c=3,d=1):
    for i in range(16):
        T[0][i]=a; T[i][0]=a; T[15][i]=d; T[i][15]=d
        if 0<i<15: T[1][i]=b; T[i][1]=b; T[14][i]=c; T[i][14]=c
    T[0][15]=5; T[15][0]=5
    return {(x,y) for x in range(16) for y in range(16) if x in(0,15) or y in(0,15)}
# cerchio a mano (sezione della colonna): righe -> da x a x
SPAN={2:(5,10),3:(4,11),4:(3,12),5:(2,13),6:(2,13),7:(2,13),8:(2,13),9:(2,13),10:(2,13),11:(3,12),12:(4,11),13:(5,10)}
def dentro(x,y): return y in SPAN and SPAN[y][0]<=x<=SPAN[y][1]
def bordo(x,y): return dentro(x,y) and not all(dentro(x+a,y+b) for a,b in((1,0),(-1,0),(0,1),(0,-1)))
def cima_tonda(fondo,anello_luce,anello_ombra,centro,macchie):
    T=[[fondo]*16 for _ in range(16)]; f=cornice(T)
    for y in range(16):
        for x in range(16):
            if dentro(x,y):
                T[y][x]=centro
                if bordo(x,y): T[y][x]=anello_luce if x+y<15 else anello_ombra
            elif fondo and (dentro(x-1,y) or dentro(x,y-1)) and x+y>15 and 1<x<14 and 1<y<14: T[y][x]=fondo-2  # ombra portata attorno
    for x,y,dv in macchie: T[y][x]+=dv
    return T,f

# ===== PORFIDO =====
cil=[0,1,1,1,0,0,0,0,0,-1,-1,-1,-2,-2,-3,-4]   # ombra del cilindro: luce da sinistra
# A: fusto liscio, solo un sottile collarino in cima (niente botte)
T=[[6+cil[x] for x in range(16)] for y in range(16)]
for x in range(16): T[0][x]=8+cil[x]; T[1][x]=4+cil[x]
for x,y,d in [(3,4,-2),(8,6,-2),(11,9,-1),(5,11,-2),(9,13,-2),(6,8,1),(12,4,-1),(2,9,1)]: T[y][x]+=d
disegna(T,Q,1).save('pA_lato.png')
T,f=cima_tonda(5,9,2,6,[(7,6,-2),(9,9,-2),(6,10,-1),(10,6,1)])
disegna(T,Q,2,0.05,f).save('pA_cima.png')
# B: scanalato (dorico): 4 scanalature larghe, costola chiara, interno in ombra a sinistra e luce a destra
sc=[9,4,5,7]
T=[[sc[x%4]+cil[x] for x in range(16)] for y in range(16)]
disegna(T,Q,3,0.05).save('pB_lato.png')
T,f=cima_tonda(5,9,2,6,[])
for y in range(16):   # le scanalature si vedono come dentelli sul bordo del cerchio
    for x in range(16):
        if bordo(x,y) and (x+y)%3==0: T[y][x]=4
disegna(T,Q,4,0.04,f).save('pB_cima.png')
# C: tortile (come le colonne del baldacchino di San Pietro): spirale diagonale
sp=[9,8,7,6,4,3,4,6]
T=[[sp[(x+y)%8]+cil[x] for x in range(16)] for y in range(16)]
disegna(T,Q,5,0.05).save('pC_lato.png')
T,f=cima_tonda(5,9,2,6,[])
for y in range(16):
    for x in range(16):
        if dentro(x,y) and not bordo(x,y) and (x-y)%5==0: T[y][x]=4   # la torsione vista da sopra
disegna(T,Q,6,0.04,f).save('pC_cima.png')

# ===== SALE =====
# A: strati spessi (3 banchi), giunti storti a mano, bordi verticali
banco=[9,8,8,7,2,  7,7,6,6,6,1,  8,8,7,7,3]
T=[[banco[y]]*16 for y in range(16)]
for x,y,v in [(3,4,7),(4,4,7),(5,3,2),(9,4,6),(10,5,2),(11,5,2),(6,10,6),(7,9,1),(12,10,6),(13,11,1),(2,15,7),(8,15,7),(9,14,3)]: T[y][x]=v
for y in range(16): T[y][0]=10; T[y][1]+=1; T[y][14]-=2; T[y][15]=0
disegna(T,S,7,0.06,{(x,y) for x in(0,15) for y in range(16)}).save('sA_lato.png')
T=[[7]*16 for _ in range(16)]; f=cornice(T)
for y in range(3,13):            # tre banchi visti da sopra: blocco tagliato
    for x in range(3,13): T[y][x]=[8,8,7,7,6,6,7,7,8,8][y-3]
for i in range(3,13): T[2][i]=4; T[i][2]=4; T[13][i]=9; T[i][13]=9
disegna(T,S,8,0.06,f).save('sA_cima.png')
# B: colonna di cristalli: cubi di alite impilati, sfalsati come un mucchio
T=[[5]*16 for _ in range(16)]
def cubo(ox,oy,w,h):
    for y in range(h):
        for x in range(w):
            v=7
            if y==0 or x==0: v=10
            elif y==1 or x==1: v=9
            if y==h-1 or x==w-1: v=2
            T[(oy+y)%16][(ox+x)%16]=v
cubo(0,0,8,8); cubo(8,0,8,6); cubo(8,6,8,10); cubo(0,8,8,8)
disegna(T,S,9,0.05).save('sB_lato.png')
T=[[5]*16 for _ in range(16)]
cubo(0,0,9,9); cubo(9,0,7,7); cubo(9,7,7,9); cubo(0,9,9,7)
disegna(T,S,10,0.05).save('sB_cima.png')
# C: lesene: due fasce lisce chiare ai lati, al centro un pannello incassato con la grana del sale grezzo
grezzo=Image.open('/tmp/sale/sale_0.png').convert('RGB')
inv={c:i for i,c in enumerate(SALE)}
T=[[0]*16 for _ in range(16)]
for y in range(16):
    for x in range(16):
        g=inv.get(grezzo.getpixel((x,y)),8)
        T[y][x]=max(3,min(7,g-3))                       # pannello: grana smorzata e più scura
    T[y][0]=10; T[y][1]=9; T[y][2]=8; T[y][3]=2         # lesena sinistra (luce) + ombra sul pannello
    T[y][12]=9; T[y][13]=8; T[y][14]=6; T[y][15]=1      # lesena destra
disegna(T,S,11,0.05,{(x,y) for x in(0,3,12,15) for y in range(16)}).save('sC_lato.png')
T=[[8]*16 for _ in range(16)]; f=cornice(T)
for y in range(4,12):
    for x in range(4,12): T[y][x]=max(3,min(7,inv.get(grezzo.getpixel((x,y)),8)-3))
for i in range(4,12): T[3][i]=2; T[i][3]=2; T[12][i]=9; T[i][12]=9
disegna(T,S,12,0.05,f).save('sC_cima.png')

from PIL import ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
F2=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
Z=120; G=16
voci=[('SALE',[('1. strati (lato)','sA_lato'),('1. strati (cima)','sA_cima'),('2. cristalli (lato)','sB_lato'),('2. cristalli (cima)','sB_cima'),('3. lesene (lato)','sC_lato'),('3. lesene (cima)','sC_cima')]),
      ('PORFIDO',[('4. liscia (lato)','pA_lato'),('4. liscia (cima)','pA_cima'),('5. scanalata (lato)','pB_lato'),('5. scanalata (cima)','pB_cima'),('6. tortile (lato)','pC_lato'),('6. tortile (cima)','pC_cima')])]
W=Image.new('RGB',(6*(Z+G+14)+10,2*(Z*2+80)),(40,40,46)); d=ImageDraw.Draw(W)
for r,(nome,it) in enumerate(voci):
    y0=10+r*(Z*2+80); d.text((10,y0),nome,fill=(255,255,255),font=F2)
    for j,(n,f) in enumerate(it):
        x=10+j*(Z+G+14)+(12 if j%2 else 0); d.text((x,y0+24),n,fill=(230,230,230),font=fo)
        t=Image.open(f+'.png')
        if 'lato' in f:   # colonna alta 2 blocchi, come in gioco
            col=Image.new('RGBA',(16,32)); col.paste(t,(0,0)); col.paste(t,(0,16))
            W.paste(col.resize((Z//2,Z),Image.NEAREST),(x+Z//4,y0+44))
            W.paste(col.resize((Z//2,Z),Image.NEAREST),(x+Z//4,y0+44+Z))
        else:
            W.paste(t.resize((Z,Z),Image.NEAREST),(x,y0+44+Z//2))
W.save('/mnt/user-data/outputs/colonne_proposte.png')
