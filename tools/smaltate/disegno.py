"""Terracotte smaltate disegnate a mano: ogni motivo è messo pezzo per pezzo (cerchi, foglie, linee) su una griglia 16x16.
Il centro del motivo grande è l'angolo in basso a destra: messe 2x2 ruotate (come in gioco) formano il disegno intero.
Poi la guida: contorno più scuro e saturo, luce da in alto a sinistra, ~10% di sporco."""
import random, colorsys, math
from PIL import Image
def rampa(h,n,ss,sc,v0,v1,caldo=0.02):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
class Tela:
    def __init__(s,fondo): s.g=[[fondo]*16 for _ in range(16)]   # ogni cella: (strato, tono) ; strato = nome della rampa
    def p(s,x,y,v):
        if 0<=x<16 and 0<=y<16: s.g[y][x]=v
    def disco(s,cx,cy,r,v):
        for y in range(16):
            for x in range(16):
                if (x+0.5-cx)**2+(y+0.5-cy)**2<=r*r: s.g[y][x]=v
    def anello(s,cx,cy,r0,r1,v):
        for y in range(16):
            for x in range(16):
                d=math.hypot(x+0.5-cx,y+0.5-cy)
                if r0<=d<=r1: s.g[y][x]=v
    def poli(s,pts,v):
        for y in range(16):
            for x in range(16):
                px,py=x+0.5,y+0.5; c=False; j=len(pts)-1
                for i in range(len(pts)):
                    xi,yi=pts[i]; xj,yj=pts[j]
                    if (yi>py)!=(yj>py) and px<(xj-xi)*(py-yi)/(yj-yi+1e-9)+xi: c=not c
                    j=i
                if c: s.g[y][x]=v
    def linea(s,x0,y0,x1,y1,v):
        n=int(max(abs(x1-x0),abs(y1-y0)))+1
        for i in range(n+1):
            t=i/max(1,n); s.p(int(round(x0+(x1-x0)*t)),int(round(y0+(y1-y0)*t)),v)
def colora(t,R,seme=1,sporco=0.10):
    """R: nome -> rampa (scuro->chiaro). Ogni zona prende il tono medio della sua rampa; il bordo verso un'altra zona
    va al tono più scuro (contorno), la luce viene da in alto a sinistra: +1 sui pixel con una zona diversa a destra/sotto? no:
    più chiaro dove il vicino in alto a sinistra è della stessa zona e quello in basso a destra no."""
    r=random.Random(seme); im=Image.new('RGBA',(16,16)); g=t.g
    def z(x,y): return g[y%16][x%16]
    for y in range(16):
        for x in range(16):
            k=g[y][x]; ram=R[k]; n=len(ram); i=n//2
            vicini=[z(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1))]
            if k!='fondo' and any(v!=k and v=='fondo' for v in vicini): i=0              # contorno scuro verso il fondo
            elif any(v!=k for v in vicini):
                # luce da in alto a sinistra: bordo in alto/sinistra chiaro, in basso/destra scuro
                if z(x-1,y)!=k or z(x,y-1)!=k: i=min(n-1,i+1)
                if z(x+1,y)!=k or z(x,y+1)!=k: i=max(1,i-1)
            else:
                if r.random()<sporco: i=max(1,min(n-1,i+r.choice((-1,1))))
            im.putpixel((x,y),ram[i]+(255,))
    return im
def griglia(t):
    q=Image.new('RGBA',(32,32)); q.paste(t,(0,0)); q.paste(t.rotate(-90),(16,0)); q.paste(t.rotate(90),(0,16)); q.paste(t.rotate(180),(16,16)); return q
