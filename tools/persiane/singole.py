"""Persiane attaccate (una a sinistra e una a destra): ogni blocco è un'anta intera da 16 pixel, senza la linea in mezzo,
col disegno grande della porta. La faccia di dietro è lo specchio di quella davanti, così l'anta di destra è lo specchio
di quella di sinistra e le due insieme sono simmetriche. Stesse ombre e sporco delle altre."""
from PIL import Image, ImageDraw, ImageFont
import random
src=open('persiane_porte.py').read(); exec(src.split("def base(")[0])

import colorsys
def _tono(c,kv,ks):
    h,s_,v=colorsys.rgb_to_hsv(*[a/255 for a in c]); return tuple(round(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s_*ks)),max(0,min(1,v*kv))))
def allunga(pal):
    """più sfumature: la rampa si allunga verso lo scuro (più saturo) e verso il chiaro (meno saturo), come nella guida"""
    return [pal[0],_tono(pal[1],0.78,1.15),_tono(pal[2],0.90,1.08)]+pal[3:6]+[_tono(pal[6],1.04,0.95),_tono(pal[7],1.08,0.9),_tono(pal[8],1.0,1.0)]
def sfuma(g,x0,x1,ruolo):
    """luce da sinistra: il pannello è un tono più chiaro vicino al montante di sinistra e un tono più scuro a destra;
    i dettagli (toni 0 e 8) non si toccano"""
    n=x1-x0
    for y in range(16):
        for x in range(x0,x1+1):
            v=g[y][x]
            if v is None or v in (0,8): continue
            if (ruolo in ('upper','normal') and y<2) or (ruolo in ('lower','normal') and y>13): continue
            k=1 if x-x0<n/3 else (-1 if x-x0>2*n/3 else 0)
            g[y][x]=max(1,min(7,v+k))
def cornice(ruolo):
    g=[[None]*16 for _ in range(16)]
    for y in range(16): g[y][0]=2; g[y][1]=6; g[y][14]=3; g[y][15]=1
    if ruolo in ('upper','normal'):
        for x in range(1,15): g[0][x]=2; g[1][x]=6
    if ruolo in ('lower','normal'):
        for x in range(1,15): g[14][x]=3; g[15][x]=1
    return g
def vuoti(g): return [(x,y) for y in range(16) for x in range(16) if g[y][x] is None]
def faggio(ruolo,r):
    g=cornice(ruolo)
    for x,y in vuoti(g):
        g[y][x]=[6,5,4,1][(x-2)%4] - (2 if (x-2)%4!=3 and r.random()<0.12 else 0)
    if ruolo in ('upper','normal'):                      # oblò con la sbarra in mezzo, come sulla porta
        cy=5.5 if ruolo=='upper' else 5
        for y in range(2,11):
            for x in range(2,14):
                d=((x-7.5)**2+(y-cy)**2)**0.5
                if d<3.2: g[y][x]=4 if x==7 else (3 if x==8 else 0)
                elif d<4.1: g[y][x]=7 if (x<7.5 and y<cy) else 2
    if ruolo in ('lower','normal'):                      # traversa orizzontale e diagonale, a Z
        yb=12; ya=yb-8 if ruolo=='lower' else 9
        for x in range(2,14): g[yb][x]=7; g[yb+1][x]=1
        if ruolo=='lower':
            for x in range(2,14): g[ya][x]=7; g[ya+1][x]=1
            for i in range(12):
                x=2+i; y=yb-1-round(i*(yb-ya-2)/11)
                g[y][x]=8; g[y+1][x]=1 if y+1<yb else g[y+1][x]
    return g
def jacaranda(ruolo,r):
    # due pannelli per blocco, ognuno con il rombo al centro come il pannello basso della porta
    g=cornice(ruolo)
    for x,y in vuoti(g):
        ly=y%8; v=5
        if ly==0: v=2
        elif ly==1: v=6
        elif ly==7: v=3
        d=abs(x-7.5)+abs(ly-4)
        if d<1.6: v=8
        elif d<2.6: v=7 if (x<7.5 and ly<4) else 4
        elif d<3.4: v=1
        g[y][x]=v
    return g
def palo(ruolo,r):
    g=cornice(ruolo)
    for x,y in vuoti(g): g[y][x]=[7,6,4,1][y%4]
    return g
def spirito(ruolo,r):
    g=cornice(ruolo)
    for x,y in vuoti(g): g[y][x]=[7,5,0][(x-2)%3]
    for x in (2,5,8,11):
        if ruolo in ('upper','normal'): g[1][x]=8
        if ruolo in ('lower','normal'): g[14][x]=8
    return g
def fine(ruolo,r):
    g=cornice(ruolo)
    for x,y in vuoti(g): g[y][x]=3 if r.random()<0.7 else r.choice((2,4))
    occhio=["  6666  "," 600006 ","60088006"," 600006 ","  6666  "]   # un occhio grande per blocco, come sulla porta
    for dy,riga in enumerate(occhio):
        for dx,c in enumerate(riga):
            if c!=' ': g[5+dy][4+dx]=int(c)
    return g
def olivo(ruolo,r):
    # anta intera: quattro bacchette verticali e due traverse a ogni estremità, come la persiana da sola
    g=cornice(ruolo)
    for x,y in vuoti(g): g[y][x]=[5,5,2][(x-2)%3]
    righe={'upper':(4,13),'normal':(4,10),'middle':(),'lower':(1,10)}[ruolo]
    for y0 in righe:
        for x in range(2,14): g[y0][x]=7; g[y0+1][x]=2
    return g
def baobab(ruolo,r):
    # un pannello per blocco con la traversa diagonale, come la persiana da sola
    g=cornice(ruolo)
    for x,y in vuoti(g): g[y][x]=4
    for x in range(2,14):
        if ruolo in ('upper','middle','normal') and g[2][x] is not None: pass
        g[2][x]=6 if ruolo in ('middle','lower') else g[2][x]
        g[13][x]=2 if ruolo in ('upper','middle') else g[13][x]
    for i in range(12):
        x=2+i; y=12-round(i*9/11)
        g[y][x]=7; g[y+1][x]=2
    return g
def pioppo(ruolo,r):
    # spina di pesce su tutta l'anta: le righe salgono verso il centro
    g=cornice(ruolo)
    for x,y in vuoti(g):
        k=y+(x-2) if x<8 else y-(x-13)
        g[y][x]=[7,6,4,2][k%4]
    return g
DIS={'beech':faggio,'jacaranda':jacaranda,'palo_verde':palo,'spirit':spirito,'void':fine,'olive':olivo,'baobab':baobab,'poplar':pioppo}
VECCHI=('olive','baobab','poplar')
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def tav_persiana(legno):
    a=Image.open(R+'shutter/'+legno+'_shutter.png').convert('RGBA').crop((64,32,80,48))
    px=sorted([p[:3] for p in a.get_flattened_data() if p[3]],key=L); return [px[min(len(px)-1,int(len(px)*(i+0.5)/9))] for i in range(9)]
def singole(legno):
    if legno in VECCHI: pal=allunga(tav_persiana(legno))
    else: pal=tavolozza(legno) if legno=='void' else allunga(tavolozza(legno))
    r=random.Random(legno+'s')
    atl=Image.open(legno+'_shutter.png' if legno not in ('baobab','poplar') else R+'shutter/'+legno+'_shutter.png').convert('RGBA'); facce={}
    for ruolo in ('upper','middle','lower','normal'):
        g=DIS[legno](ruolo,r)
        if legno!='void':
            sfuma(g,3,12,ruolo)
            for y in range(16): g[y][1]=7 if (ruolo in ('upper','normal') and y<5) else (5 if (ruolo in ('lower','normal') and y>10) else 6)
            if ruolo in ('upper','normal'): g[0][1]=2
        for y in range(16):                               # ombre: montante sinistro e lato destro
            dentro = 1<y<14 or ruolo=='middle' or (ruolo=='upper' and y>1) or (ruolo=='lower' and y<14)
            if dentro:
                for x,k in ((2,2),(3,1),(13,2),(12,1)):
                    if g[y][x]>2: g[y][x]-=k
        if ruolo in ('upper','normal'):
            for x in range(2,14):
                if g[2][x]>2: g[2][x]-=2
                if g[3][x]>3: g[3][x]-=1
        if ruolo in ('lower','normal'):
            for x in range(2,14):
                if g[13][x]>2: g[13][x]-=1
        im=Image.new('RGBA',(16,16))
        for y in range(16):
            for x in range(16):
                v=g[y][x]
                if 1<x<14 and v>0 and r.random()<0.12: v=max(1,min(8,v+r.choice((-1,1))))
                im.putpixel((x,y),pal[max(0,min(8,v))]+(255,))
        n,s=SINGOLE[ruolo]; atl.paste(im,n); atl.paste(im.transpose(Image.FLIP_LEFT_RIGHT),s); facce[ruolo]=im
    atl.save(legno+'_shutter.png'); return facce
nomi={'beech':'faggio','jacaranda':'jacaranda','palo_verde':'palo verde','spirit':'anime','void':'End','olive':'olivo','baobab':'baobab','poplar':'pioppo'}
H=80; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGBA',(10+8*(4*H+50),3*H+50),(40,38,48,255)); d=ImageDraw.Draw(out)
for i,l in enumerate(nomi):
    fc=singole(l); x=10+i*(4*H+50)
    for j,ruolo in enumerate(('upper','middle','lower')):
        t=fc[ruolo].resize((H,H),0); out.paste(t,(x,10+j*H),t)
        t2=fc[ruolo].transpose(Image.FLIP_LEFT_RIGHT).resize((H,H),0); out.paste(t2,(x+H,10+j*H),t2)
    t=fc['normal'].resize((H,H),0); out.paste(t,(x+2*H+20,10),t); t2=fc['normal'].transpose(Image.FLIP_LEFT_RIGHT).resize((H,H),0); out.paste(t2,(x+3*H+20,10),t2)
    d.text((x,3*H+18),f'{i+1} {nomi[l]}: coppia alta 3 e coppia da 1',fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/persiane_coppia.png')
