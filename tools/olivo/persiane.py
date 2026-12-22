"""Persiane dell'olivo con un disegno diverso: lamelle solo in alto, traverso, pannello pieno incassato in basso."""
from PIL import Image
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
O='/tmp/olivo/out/derivate/'
L={'O':(94,64,40),'d':(138,102,68),'m':(171,135,95),'b':(195,162,122),'l':(213,185,146),'L':(230,210,176)}
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def componenti(src,idx):
    """zone delle lamelle nel salice: i pixel più scuri dentro le cornici"""
    w,h=src.size; px=src.load()
    cols=sorted({px[x,y][:3] for y in range(h) for x in range(w) if px[x,y][3]},key=lum)
    soglia=lum(cols[idx])
    scuro=lambda x,y: px[x,y][3] and lum(px[x,y][:3])<=soglia
    visto=set(); zone=[]
    for y in range(h):
        for x in range(w):
            if (x,y) in visto or not scuro(x,y): continue
            st=[(x,y)]; z=[]; visto.add((x,y))
            while st:
                a,b=st.pop(); z.append((a,b))
                for c,d in ((a+1,b),(a-1,b),(a,b+1),(a,b-1)):
                    if 0<=c<w and 0<=d<h and (c,d) not in visto and scuro(c,d): visto.add((c,d)); st.append((c,d))
            if len(z)>=12: zone.append(z)
    return zone
def ridisegna(nome,idx):
    src=Image.open(T+nome.replace('olive','willow')).convert('RGBA')
    out=Image.open(O+nome).convert('RGBA'); p=out.load()
    for z in componenti(src,idx):
        xs=[a for a,_ in z]; ys=[b for _,b in z]; x0,x1,y0,y1=min(xs),max(xs),min(ys),max(ys)
        H=y1-y0+1; taglio=y0+int(H*0.55) if H>=8 else y1+1
        zs=set(z)
        for (x,y) in z:
            if y<taglio-1:
                # lamelle inclinate: riga chiara sopra (luce), riga scura sotto (ombra), come dice la guida
                k=(y-y0)%2; c='l' if k==0 else 'd'
                if x==x0 and k==1: c='O'
            elif y==taglio-1: c='b'          # traverso
            else:
                # pannello incassato: ombra in alto e a sinistra, luce in basso e a destra
                if y==taglio or x==x0: c='O' if (y==taglio and x==x0) else 'd'
                elif y==y1 or x==x1: c='l'
                else: c='m' if (x+y)%5 else 'b'
            p[x,y]=L[c]+(255,)
    out.save(O+nome); return out
a=ridisegna('block/shutter/olive_shutter.png',6); b=ridisegna('item/shutter/olive_shutter.png',1)
