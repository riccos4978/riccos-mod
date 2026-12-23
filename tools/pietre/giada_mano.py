exec(open('/tmp/pietre/pietre.py').read().split("PEZZI=")[0])
import random
P=[GIADA[i] for i in (1,3,5,6,8,10)]          # 6 toni: 0 scuro ... 5 chiaro
def disegna(T,out,seed,sporco=0.10):
    rnd=random.Random(seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=T[y][x]
            if 0<v<5 and rnd.random()<sporco: v+=rnd.choice((-1,1))
            im.putpixel((x,y),P[v]+(255,))
    im.save(out)
# ---- grezza: macchie disegnate a mano + vene chiare ----
T=[[3]*16 for _ in range(16)]
macchie_scure=[(2,1),(3,1),(2,2),(9,0),(10,0),(10,1),(13,4),(14,4),(14,5),(5,6),(6,6),(5,7),(11,9),(12,9),(12,10),(1,11),(2,11),(2,12),(7,13),(8,13),(8,14),(14,13),(15,13),(15,14),(0,7)]
macchie_medie=[(4,3),(5,3),(11,3),(1,5),(8,8),(9,8),(3,9),(13,12),(6,11),(10,14),(15,9),(7,3)]
chiare=[(6,1),(7,1),(12,6),(13,7),(3,14),(4,14),(10,11),(0,3),(9,5)]
for (x,y) in macchie_scure: T[y][x]=1
for (x,y) in macchie_medie: T[y][x]=2
for (x,y) in chiare: T[y][x]=4
# il pixel sotto-destra di ogni macchia scura è ancora più scuro (profondità)
for (x,y) in macchie_scure[::3]: T[(y+1)%16][(x+1)%16]=0
# vene chiare in diagonale con l'ombra sotto
vena1=[(0,10),(1,9),(2,9),(3,8),(4,7),(5,7),(6,6),(7,5),(8,5),(9,4),(10,3),(11,3),(12,2),(13,1),(14,1),(15,0)]
vena2=[(6,15),(7,14),(8,14),(9,13),(10,12),(11,12),(12,11)]
for v in (vena1,vena2):
    for (x,y) in v:
        T[y][x]=5
        sy=(y+1)%16
        if T[sy][x]>=3: T[sy][x]=2
disegna(T,'giada_0.png',1)
# ---- levigata: cornice + interno più morbido, una vena ----
T=[[3]*16 for _ in range(16)]
for (x,y) in macchie_scure[::2]: T[y][x]=2
for (x,y) in chiare: T[y][x]=4
for (x,y) in vena1[3:13]: T[y][x]=4
for i in range(16):
    T[0][i]=5; T[i][0]=5 if i<15 else 3      # luce in alto e a sinistra
    T[15][i]=1; T[i][15]=1 if i>0 else 3     # ombra in basso e a destra
    if 0<i<15: T[1][i]=max(T[1][i],4); T[14][i]=min(T[14][i],2)
disegna(T,'giada_1.png',2,0.07)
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
