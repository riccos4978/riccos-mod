"""Persiane dei cinque legni nuovi, disegnate nello stile della porta di ciascun legno.
Ogni anta ha la cornice, la linea in mezzo e i pezzi alto/centro/basso che si continuano (le traverse solo in cima e in fondo).
Le facce di lato e di sopra restano quelle dell'atlante attuale; si ridisegnano solo le facce davanti e dietro."""
from PIL import Image, ImageDraw, ImageFont
import random
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
def tavolozza(legno):
    px=list(Image.open(B+legno+'_door_top.png').convert('RGBA').get_flattened_data())+list(Image.open(B+legno+'_door_bottom.png').convert('RGBA').get_flattened_data())
    px=sorted([p[:3] for p in px if p[3]],key=L); pal=[px[min(len(px)-1,int(len(px)*(i+0.5)/9))] for i in range(9)]
    import colorsys
    h,sa,v=colorsys.rgb_to_hsv(*[c/255 for c in px[0]])
    pal[0]=tuple(round(c*255) for c in colorsys.hsv_to_rgb(h,min(1,sa*1.15),v*0.6))   # il tono più scuro: fessure e pupille, più scuro e saturo
    pal[8]=px[-1]   # il più chiaro della porta, per borchie e riflessi
    return pal
# faccia davanti (N) e dietro (S) di ogni pezzo nell'atlante 96x96; le doppie hanno davanti e dietro nella stessa zona
SINGOLE={'normal':[(64,32),(64,48)],'upper':[(32,64),(32,80)],'middle':[(0,64),(0,80)],'lower':[(64,64),(64,80)]}
DOPPIE={'upper':(1,2),'middle':(33,2),'lower':(65,2),'normal':(1,34)}
def base(ruolo):
    """cornice comune: montanti ai lati, linea in mezzo, traverse solo dove l'anta comincia o finisce"""
    g=[[None]*16 for _ in range(16)]
    for y in range(16):
        g[y][0]=2; g[y][1]=6; g[y][14]=3; g[y][15]=1; g[y][7]=1; g[y][8]=5
    if ruolo in ('upper','normal'):
        for x in range(16): g[0][x]=2 if x not in (0,15) else g[0][x]; g[1][x]=6 if 0<x<15 else g[1][x]
        g[0][0]=2; g[0][15]=1
    if ruolo in ('lower','normal'):
        for x in range(1,15): g[14][x]=3; g[15][x]=1
        g[15][0]=1
    return g
def zona(g):
    return [(x,y) for y in range(16) for x in range(16) if g[y][x] is None]
def spirito(ruolo,r):
    # porta delle anime: sbarre chiare a due toni con le fessure nere in mezzo, borchie sulle traverse
    g=base(ruolo)
    for x,y in zona(g):
        lx=(x-2) if x<7 else (x-9)
        g[y][x]=[7,5,0,7,5][lx]
    for x in (2,5,9,12):
        if ruolo in ('upper','normal'): g[1][x]=8
        if ruolo in ('lower','normal'): g[14][x]=8
    return g
def palo(ruolo,r):
    # porta di palo verde: listelli orizzontali con l'ombra sotto
    g=base(ruolo)
    for x,y in zona(g): g[y][x]=[7,6,4,1][y%4]
    return g
def jacaranda(ruolo,r):
    # porta di jacaranda: pannelli incorniciati con il rombo al centro
    g=base(ruolo)
    for x,y in zona(g):
        lx=(x-2) if x<7 else (x-9); ly=y%8
        bordo = ly in (1,6) or lx in (0,4)
        v=3 if bordo else 5
        if ly==1 or lx==0: v=6 if bordo else v
        if ly in (0,7): v=2
        if lx==2 and ly in (3,4): v=1
        if lx in (1,3) and ly in (3,4) or lx==2 and ly in (2,5): v=7
        g[y][x]=v
    return g
def faggio(ruolo,r):
    # porta di faggio: assi verticali con le fughe scure, oblò tondo in alto, traversa diagonale in basso
    g=base(ruolo)
    for x,y in zona(g):
        lx=(x-2) if x<7 else (x-9)
        g[y][x]=[6,5,1,6,4][lx]
        if lx!=2 and r.random()<0.12: g[y][x]-=2          # nodi e venature
    if ruolo in ('upper','normal'):
        for y in range(2,10):
            for x in range(2,14):
                d=((x-7.5)**2+(y-5.5)**2)**0.5
                if x in (7,8):
                    if d<3.0: g[y][x]=4 if x==7 else 3   # la sbarra in mezzo all'oblò
                    continue
                if d<3.0: g[y][x]=0
                elif d<3.9: g[y][x]=7 if (x<7.5 and y<5.5) else 2   # bordo dell'oblò: luce in alto a sinistra
    if ruolo in ('lower','normal'):
        y0=12
        for h in (2,9):
            for i in range(5):
                x=h+i; y=y0-1-i
                if ruolo=='normal' and y<9: continue
                g[y][x]=8; g[y+1][x]=7; g[y+2][x]=0 if y+2<14 else g[y+2][x]
    return g
def fine(ruolo,r):
    # porta dell'End: blu scuro puntinato, con l'occhio in ogni metà
    g=base(ruolo)
    for x,y in zona(g): g[y][x]=3 if r.random()<0.7 else r.choice((2,4))
    occhio=[" 666 ","60006","00800","60006"," 666 "]
    if True:
        for h in (2,9):
            for dy,riga in enumerate(occhio):
                for dx,c in enumerate(riga):
                    if c!=' ': g[5+dy][h+dx]=int(c)
    return g
DISEGNI={'spirit':spirito,'palo_verde':palo,'jacaranda':jacaranda,'beech':faggio,'void':fine}
def disegna(legno):
    pal=tavolozza(legno); r=random.Random(legno)
    atl=Image.open(B+'shutter/'+legno+'_shutter.png').convert('RGBA')
    pezzi={}
    for ruolo in ('upper','middle','lower','normal'):
        g=DISEGNI[legno](ruolo,r); im=Image.new('RGBA',(16,16))
        for y in range(16):
            for x in (2,9):
                if 1<y<14 or ruolo=='middle': g[y][x]=max(0,g[y][x]-2) if g[y][x]>2 else g[y][x]
            for x in (3,10):
                if 1<y<14 or ruolo=='middle': g[y][x]=max(1,g[y][x]-1) if g[y][x]>2 else g[y][x]
            for x in (6,13):
                if 1<y<14 or ruolo=='middle': g[y][x]=max(1,g[y][x]-2) if g[y][x]>2 else g[y][x]
        # in fondo all'anta l'ombra della traversa bassa sale di una riga
        if ruolo in ('lower','normal'):
            for x in range(2,14):
                if x not in (7,8) and g[13][x]>2: g[13][x]-=2
        if ruolo in ('upper','normal'):
            for x in range(2,14):
                if x not in (7,8) and g[2][x]>2: g[2][x]-=2
                if x not in (7,8) and g[3][x]>3: g[3][x]-=1
        for y in range(16):
            for x in range(16):
                v=g[y][x]
                if 1<x<14 and x not in (7,8) and v>0 and r.random()<0.10: v=max(1,min(8,v+r.choice((-1,1))))   # sporco
                im.putpixel((x,y),pal[v]+(255,))
        pezzi[ruolo]=im
        n,s=SINGOLE[ruolo]; atl.paste(im,n); atl.paste(im.transpose(Image.FLIP_LEFT_RIGHT),s)
        atl.paste(im,DOPPIE[ruolo])
    return atl,pezzi
nomi={'beech':'faggio','jacaranda':'jacaranda','palo_verde':'palo verde','spirit':'anime','void':'End'}
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
Z=10; H=16*Z//2
out=Image.new('RGBA',(10+5*(3*H+50),3*H+70),(40,38,48,255)); d=ImageDraw.Draw(out)
for i,l in enumerate(nomi):
    atl,p=disegna(l); atl.save(f'{l}_shutter.png'); x=10+i*(3*H+50)
    porta=Image.new('RGBA',(16,32)); porta.paste(Image.open(B+l+'_door_top.png').convert('RGBA'),(0,0)); porta.paste(Image.open(B+l+'_door_bottom.png').convert('RGBA'),(0,16))
    pz=porta.resize((H,2*H),0); out.paste(pz,(x,10),pz)
    for j,ruolo in enumerate(('upper','middle','lower')):
        t=p[ruolo].resize((H,H),0); out.paste(t,(x+H+10,10+j*H),t)
    t=p['normal'].resize((H,H),0); out.paste(t,(x+2*H+20,10),t)
    d.text((x,10+3*H+8),f'{i+1} {nomi[l]}',fill=(255,220,120),font=f)
    d.text((x,10+3*H+26),'porta, anta di 3, anta da 1',fill=(170,170,170),font=f)
out.save('/home/claude/doc_img/persiane_porte.png')
