from PIL import Image
import sys
G=[list("F..............F") for _ in range(16)]
G[0]=list("F"*16); G[15]=list("F"*16)
for x in range(2,14): G[2][x]='X'
G[3][2]='X'; G[3][13]='X'
for (sx,n,ph) in ((3,9,0),(7,11,1),(11,8,0)):
    for k in range(n):
        y=3+k
        if y>13: break
        G[y][sx]='X'
        if k>0 and k%2==0:
            lato=-1 if (k//2+ph)%2 else 1
            G[y][sx+lato]='X'
    G[min(13,3+n)][sx]='X'
D=[''.join(r) for r in G]
print('\n'.join(D))
def tono(x,y):
    ch=D[y][x]; X=lambda a,b: 0<=a<16 and 0<=b<16 and D[b][a]=='X'
    if ch=='F':
        if y==0 or x==0: return 'L' if (x+y)%5 else 'l'
        if y==15 or x==15 or y==14 and x>0: return 'O'
        return 'b'
    if ch=='X':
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
disegna(SAL,'carved_willow.png')
