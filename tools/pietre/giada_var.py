exec(open('/tmp/pietre/giada_mano2.py').read().split('# fondo a chiazze')[0])
import random, math
# A: grana di pietra a gruppetti, disegnata con una lista di gruppi di 2-3 pixel
rnd=random.Random(7)
T=[[3]*16 for _ in range(16)]
gruppi=[]
for _ in range(34):
    x,y=rnd.randrange(16),rnd.randrange(16); v=rnd.choice((1,2,2,4,4,5))
    forma=rnd.choice(([(0,0),(1,0)],[(0,0),(0,1)],[(0,0),(1,0),(0,1)],[(0,0),(1,0),(1,1)],[(0,0)]))
    for a,b in forma: T[(y+b)%16][(x+a)%16]=v
for (x,y) in [(4,9),(5,8),(6,8),(7,7),(8,7)]:
    T[y][x]=5; T[y+1][x]=min(T[y+1][x],2)
disegna(T,'giada_0A.png',8,0.08)
# B: bande ondulate (nefrite in sezione), ripetibili
T=[[0]*16 for _ in range(16)]
for y in range(16):
    for x in range(16):
        b=(y+1.6*math.sin(x/16*2*math.pi)+0.8*math.sin(x/16*4*math.pi+1))%16
        v=[3,3,4,4,5,4,3,2,2,3,3,4,3,2,1,2][int(b)]
        T[y][x]=v
for (x,y) in [(3,4),(9,11),(13,2),(6,14)]: T[y][x]=1
disegna(T,'giada_0B.png',9,0.10)
from PIL import ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
S=180; W=Image.new('RGB',(3*(S+20)+10,S+44),(40,40,46)); d=ImageDraw.Draw(W)
for j,(n,f) in enumerate((('attuale','giada_0.png'),('A. grana di pietra','giada_0A.png'),('B. a bande','giada_0B.png'))):
    x=10+j*(S+20); d.text((x,6),n,fill=(230,230,230),font=fo)
    t=Image.open(f); tile=Image.new('RGBA',(32,32))
    for a in (0,16):
        for b in (0,16): tile.paste(t,(a,b))
    W.paste(tile.resize((S,S),Image.NEAREST),(x,30))
W.save('/mnt/user-data/outputs/giada_grezza.png')
