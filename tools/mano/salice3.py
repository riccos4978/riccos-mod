from PIL import Image
import sys
import math
G=[list("F..............F") for _ in range(16)]
G[0]=list("F"*16); G[15]=list("F"*16)
V=set()
for y in range(2,14):
    for x in range(2,14):
        # foglia lanceolata lungo la diagonale da (3,12) a (12,3)
        t=((x-3)+(12-y))/18.0          # 0..1 lungo la foglia
        d=((x-3)-(12-y))/1.414         # distanza dalla nervatura
        w=2.6*math.sin(math.pi*min(1,max(0,t)))**0.8
        if 0<=t<=1 and abs(d)<=w: G[y][x]='X'
        if abs(d)<0.5 and 0.08<t<0.95: V.add((x,y))
# picciolo
for (x,y) in ((2,13),(3,12)): G[y][x]='X'
D=[''.join(r) for r in G]
def tono(x,y):
    ch=D[y][x]; X=lambda a,b: 0<=a<16 and 0<=b<16 and D[b][a]=='X'
    if ch=='F':
        if y==0 or x==0: return 'L' if (x+y)%5 else 'l'
        if y==15 or x==15 or y==14 and x>0: return 'O'
        return 'b'
    if ch=='X':
        if (x,y) in V: return 'd'
        if not X(x-1,y) and not X(x,y-1): return 'L'
        if not X(x+1,y) and not X(x,y+1): return 'm'
        return 'l'
    # incavo: ombra proiettata dal rilievo in basso a destra, e dalla cornice in alto/sinistra
    if X(x-1,y) or X(x,y-1): return 'O'
    if y==1 or x==1: return 'O'
    return 'd' if (x*5+y*3)%11 else 'm'
def disegna(P,out):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),P[tono(x,y)]+(255,))
    im.save(out)
SAL={'O':(18,40,14),'d':(30,62,22),'m':(40,78,28),'b':(48,92,34),'l':(62,110,44),'L':(86,132,60)}
disegna(SAL,'C_carved_willow.png')
