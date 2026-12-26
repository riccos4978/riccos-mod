"""Icone a mano: ogni carattere della griglia è un tono di una rampa (a..i = rampa 1, A..I = rampa 2, 0..8 = rampa 3),
'.' è trasparente. Poi sporco come dice la guida: circa un pixel interno su dieci prende il tono accanto."""
import sys, random, colorsys
def rampa(h,n,ss,sc,v0,v1,caldo=0.02):
    # la stessa di tools/mano/guida.py: scuri più saturi, chiari meno saturi
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
from PIL import Image
def tono(ch):
    if 'a'<=ch<='i': return 0,ord(ch)-97
    if 'A'<=ch<='I': return 1,ord(ch)-65
    if '0'<=ch<='8': return 2,ord(ch)-48
    return None
def disegna(G,R,sporco=0.10,seme=1):
    assert len(G)==16 and all(len(r)==16 for r in G), [len(r) for r in G]
    r=random.Random(seme); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            t=tono(G[y][x])
            if t is None: continue
            k,i=t
            dentro=all(0<=x+dx<16 and 0<=y+dy<16 and G[y+dy][x+dx]!='.' and tono(G[y+dy][x+dx])[0]==k for dx,dy in((1,0),(-1,0),(0,1),(0,-1)))
            if dentro and i>0 and r.random()<sporco: i=max(1,min(len(R[k])-1,i+r.choice((-1,1))))
            im.putpixel((x,y),R[k][i]+(255,))
    return im
