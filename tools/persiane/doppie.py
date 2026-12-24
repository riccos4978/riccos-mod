"""Versione doppia delle persiane (due ante strette da 8 pixel nello stesso blocco): faggio, jacaranda, palo verde,
anime, End, olivo, baobab e pioppo. Ogni anta ha la sua cornice; il motivo è quello della persiana singola, rimpicciolito
a 4 pixel di larghezza. Le traverse solo dove l'anta comincia o finisce, così in altezza resta continua."""
from PIL import Image, ImageDraw, ImageFont
import random
src=open('persiane_porte.py').read(); exec(src.split("def base(")[0])   # tavolozza, L, B, SINGOLE, DOPPIE
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def tav_persiana(legno):
    a=Image.open(R+'shutter/'+legno+'_shutter.png').convert('RGBA').crop((64,32,80,48))
    px=sorted([p[:3] for p in a.get_flattened_data() if p[3]],key=L); pal=[px[min(len(px)-1,int(len(px)*(i+0.5)/9))] for i in range(9)]
    # più sfumature: la rampa si allunga verso lo scuro (più saturo) e verso il chiaro (meno saturo), come nella guida
    import colorsys
    def tono(c,kv,ks):
        h,s_,v=colorsys.rgb_to_hsv(*[a/255 for a in c]); return tuple(round(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s_*ks)),max(0,min(1,v*kv))))
    return [tono(pal[0],0.55,1.25),tono(pal[1],0.72,1.15),tono(pal[2],0.86,1.08)]+pal[3:7]+[tono(pal[7],1.06,0.92),tono(pal[8],1.12,0.85)]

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
def anta(ruolo):
    """cornice di un'anta da 8: bordo scuro fuori, montante chiaro a sinistra, ombra a destra"""
    g=[[None]*8 for _ in range(16)]
    for y in range(16): g[y][0]=1; g[y][1]=6; g[y][6]=3; g[y][7]=1
    if ruolo in ('upper','normal'):
        for x in range(1,7): g[0][x]=2; g[1][x]=6
    if ruolo in ('lower','normal'):
        for x in range(1,7): g[14][x]=3; g[15][x]=1
    return g
def vuoti(g): return [(x,y) for y in range(16) for x in range(8) if g[y][x] is None]
def faggio(ruolo,r):
    g=anta(ruolo)
    for x,y in vuoti(g): g[y][x]=[6,5,1,5][x-2] - (2 if x!=4 and r.random()<0.12 else 0)
    if ruolo in ('upper','normal'):               # oblò piccolo
        for y,riga in enumerate(["5225","2002","2002","5227"]):
            for i,c in enumerate(riga): g[3+y][2+i]=int(c) if c!='5' else g[3+y][2+i]
    if ruolo in ('lower','normal'):                # traversa diagonale
        for i in range(4): g[12-i][2+i]=8; g[13-i][2+i]=0
    return g
def jacaranda(ruolo,r):
    g=anta(ruolo)
    for x,y in vuoti(g):
        ly=y%8; v=5
        if ly in (0,7): v=2
        if ly==1: v=6
        if (x,ly) in ((3,3),(4,3),(3,4),(4,4)): v=7
        if (x,ly) in ((3,2),(4,5)): v=3
        g[y][x]=v
    return g
def palo(ruolo,r):
    g=anta(ruolo)
    for x,y in vuoti(g): g[y][x]=[7,6,4,1][y%4]
    return g
def spirito(ruolo,r):
    g=anta(ruolo)
    for x,y in vuoti(g): g[y][x]=[7,0,7,5][x-2]
    for x in (2,4):
        if ruolo in ('upper','normal'): g[1][x]=8
        if ruolo in ('lower','normal'): g[14][x]=8
    return g
def fine(ruolo,r):
    g=anta(ruolo)
    for x,y in vuoti(g): g[y][x]=3 if r.random()<0.7 else r.choice((2,4))
    for y,riga in enumerate(["6006","0880","6006"]):        # un occhio per anta in ogni blocco
        for i,c in enumerate(riga): g[6+y][2+i]=int(c)
    return g
def olivo(ruolo,r):
    # come la singola: bacchette verticali e due traverse a ogni estremità dell'anta
    g=anta(ruolo)
    for x,y in vuoti(g): g[y][x]=[5,2,5,2][x-2]
    righe={'upper':(4,13),'normal':(4,10),'middle':(),'lower':(1,10)}[ruolo]
    for y0 in righe:
        for x in range(2,6): g[y0][x]=7; g[y0+1][x]=3
    return g
def baobab(ruolo,r):
    # pannello con la traversa diagonale, uno per blocco come nella singola
    g=anta(ruolo)
    for x,y in vuoti(g): g[y][x]=4
    for x in range(2,6):
        if ruolo in ('upper','middle'): g[2][x]=2
        g[13 if ruolo!='lower' else 12][x]=6
    for i in range(8):
        x=2+i//2; y=11-i
        if 1<y<14: g[y][x]=7; g[y+1][x]=2 if g[y+1][x] not in (6,) else g[y+1][x]
    return g
def pioppo(ruolo,r):
    # spina di pesce: righe diagonali che salgono a sinistra e scendono a destra della metà
    g=anta(ruolo)
    for x,y in vuoti(g):
        k=(y+(x-2)) if x<4 else (y-(x-2))
        g[y][x]=[7,6,4,2][k%4]
    return g
DIS={'beech':faggio,'jacaranda':jacaranda,'palo_verde':palo,'spirit':spirito,'void':fine}   # olivo, baobab e pioppo: da soli vanno già bene
NUOVI=('beech','jacaranda','palo_verde','spirit','void')
def doppia(legno):
    pal=(tavolozza(legno) if legno=='void' else allunga(tavolozza(legno))) if legno in NUOVI else tav_persiana(legno); r=random.Random(legno+'2')
    atl=Image.open((legno+'_shutter.png') if legno in NUOVI or legno=='olive' else R+'shutter/'+legno+'_shutter.png').convert('RGBA')
    facce={}
    for ruolo in ('upper','middle','lower','normal'):
        g=DIS[legno](ruolo,r)
        if legno in NUOVI and legno!='void': sfuma(g,2,5,ruolo)
        # ombre: il montante sinistro e la traversa alta fanno ombra sul pannello, a destra il pannello scende verso l'ombra;
        # il montante sinistro sfuma dal chiaro in alto al medio in basso dell'anta
        for y in range(16):
            dentro = 1<y<14 or ruolo=='middle' or (ruolo=='upper' and y>1) or (ruolo=='lower' and y<14)
            if dentro:
                for x,k in ((2,2),(3,1),(5,1)):
                    if g[y][x]>2: g[y][x]-=k
        if ruolo in ('upper','normal'):
            for x in range(2,6):
                if g[2][x]>2: g[2][x]-=2
                if g[3][x]>3: g[3][x]-=1
        if ruolo in ('lower','normal'):
            for x in range(2,6):
                if g[13][x]>2: g[13][x]-=1
        for y in range(16):
            g[y][1]=7 if (ruolo in ('upper','normal') and y<4) else (5 if (ruolo in ('lower','normal') and y>11) else 6)
            if ruolo in ('upper','normal') and y==0: g[y][1]=2
        im=Image.new('RGBA',(16,16))
        for y in range(16):
            for x in range(8):
                v=g[y][x]
                if 1<x<6 and v>0 and r.random()<0.14: v=max(1,min(8,v+r.choice((-1,1))))
                im.putpixel((x,y),pal[max(0,min(8,v))]+(255,)); im.putpixel((x+8,y),pal[max(0,min(8,v))]+(255,))
        atl.paste(im,DOPPIE[ruolo]); facce[ruolo]=im
    atl.save(legno+'_shutter.png'); return facce
nomi={'beech':'faggio','jacaranda':'jacaranda','palo_verde':'palo verde','spirit':'anime','void':'End'}
H=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGBA',(10+len(DIS)*(2*H+34),3*H+50),(40,38,48,255)); d=ImageDraw.Draw(out)
for i,l in enumerate(DIS):
    fc=doppia(l); x=10+i*(2*H+34)
    for j,ruolo in enumerate(('upper','middle','lower')):
        t=fc[ruolo].resize((H,H),0); out.paste(t,(x,10+j*H),t)
    t=fc['normal'].resize((H,H),0); out.paste(t,(x+H+10,10),t)
    d.text((x,3*H+18),f'{i+1} {nomi[l]}',fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/persiane_doppie.png')
