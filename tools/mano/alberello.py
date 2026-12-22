from PIL import Image
import colorsys
exec(open('guida.py').read().split('# ---------- salice')[0])
FO=rampa(0.24,6,0.55,0.18,0.22,0.80,caldo=-0.02)   # foglie: verde-argento, chiari spenti
TR=rampa(0.08,5,0.55,0.25,0.18,0.55)                 # tronchetto
g={}
# tronchetto storto con due rami
tronco=[(7,15),(7,14),(8,14),(8,13),(7,12),(7,11),(6,10),(6,9),(7,8),(8,8),(9,7),(5,8),(4,7),(10,6),(3,6)]
for (x,y) in tronco: g[(x,y)]=('T',2)
for (x,y) in ((8,15),(8,12),(7,9),(5,9)): g[(x,y)]=('T',0)       # lato in ombra
for (x,y) in ((7,13),(6,11)): g[(x,y)]=('T',3)
# foglioline strette (x,y,dx,dy,lunghezza) che partono dalle punte dei rami
F=[(9,7,1,1,2),(5,8,-1,1,2),(7,8,1,-1,3),(10,6,0,-1,2),(3,6,0,-1,2),(10,6,1,-1,3),(10,6,1,0,3),(9,5,0,-1,3),(3,6,-1,-1,3),(3,6,-1,0,3),(4,5,0,-1,3),(7,8,0,-1,3),(6,7,-1,-1,2),(8,7,1,-1,2),(6,9,-1,0,2),(8,11,1,0,2)]
for (x,y,dx,dy,n) in F:
    for i in range(n):
        p=(x+dx*(i+1),y+dy*(i+1))
        if 0<=p[0]<16 and 0<=p[1]<16: g[p]=('F',[2,3,5][min(2,i*3//n)] if n==3 else [2,4][i])
# contorno scuro e saturo sotto e a destra delle foglie (guida: secondo scuro in basso)
for (x,y),(k,v) in list(g.items()):
    if k=='F':
        for q in ((x,y+1),(x+1,y+1)):
            if q not in g and q[1]<16 and q[0]%2==q[1]%2: g[q]=('F',1)
im=Image.new('RGBA',(16,16))
for (x,y),(k,v) in g.items(): im.putpixel((x,y),(FO if k=='F' else TR)[v]+(255,))
im.save('G_olive_sapling.png')
