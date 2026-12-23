exec(open('/tmp/pietre/pietre.py').read().split("PEZZI=")[0])
import random
P=[GIADA[i] for i in (1,3,5,6,8,10)]
def disegna(T,out,seed,sporco=0.10):
    rnd=random.Random(seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=T[y][x]
            if 0<v<5 and rnd.random()<sporco: v+=rnd.choice((-1,1))
            im.putpixel((x,y),P[v]+(255,))
    im.save(out)
# fondo a chiazze larghe, disegnato riga per riga (toni 1..4)
F=["3332233344333222",
   "3322223344433222",
   "3222233344333322",
   "3322333443333332",
   "4333334443322333",
   "4433333433222233",
   "4443332333222333",
   "3443322233322334",
   "3333222233333344",
   "2333322333444344",
   "2233333334444433",
   "2223333344443332",
   "3222334443333222",
   "3322333433332222",
   "3332233333322233",
   "3333223334333223"]
T=[[int(c) for c in r] for r in F]
# macchie scure piccole (inclusioni), con il pixel sotto più scuro
for (x,y) in [(3,2),(10,1),(13,5),(6,7),(12,10),(2,12),(8,14),(15,8)]:
    T[y][x]=1; T[(y+1)%16][x]=0 if T[(y+1)%16][x]<=2 else 1
# due vene chiare corte e storte, con l'ombra sotto
for vena in ([(2,9),(3,8),(4,8),(5,7),(6,7),(7,6),(8,5)], [(9,13),(10,12),(11,12),(12,11),(12,10),(13,9)]):
    for (x,y) in vena:
        T[y][x]=5
        if T[y+1][x]>=2: T[y+1][x]=2
disegna(T,'giada_0.png',3)
# levigata: stesse chiazze ammorbidite (meno contrasto), una vena, cornice
L=[[min(4,max(2,v)) for v in r] for r in [[int(c) for c in r] for r in F]]
for (x,y) in [(4,8),(5,7),(6,7),(7,6)]: L[y][x]=4
for i in range(16):
    L[0][i]=5; L[i][0]=5
    L[15][i]=1; L[i][15]=1
    if 0<i<15: L[1][i]=max(L[1][i],4); L[i][1]=max(L[i][1],4); L[14][i]=min(L[14][i],2); L[i][14]=min(L[i][14],2)
L[0][15]=3; L[15][0]=3
disegna(L,'giada_1.png',4,0.06)
from PIL import ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
P2=[('1. grezza (nuova)',0),('2. levigata (nuova)',1),('3. mattoni',2),('4. colonna (lato)',5),('5. colonna (cima)',6)]
S=130; W=Image.new('RGB',(5*(S+14)+10,S+40),(40,40,46)); d=ImageDraw.Draw(W)
for j,(n,k) in enumerate(P2):
    x=10+j*(S+14); d.text((x,6),n,fill=(230,230,230),font=fo)
    t=Image.open(f'giada_{k}.png'); tile=Image.new('RGBA',(32,32))
    for a in (0,16):
        for b in (0,16): tile.paste(t,(a,b))
    W.paste(tile.resize((S,S),Image.NEAREST),(x,28))
W.save('/mnt/user-data/outputs/giada.png')
