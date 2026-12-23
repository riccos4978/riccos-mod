import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from varianti2 import *
V3='/tmp/varianti3/'; os.makedirs(V3,exist_ok=True)
LIL=LILLA['a']
def ombre(im):
    """ombre della guida sugli sprite: sotto e a destra più scuro e più saturo, sopra un filo più chiaro"""
    o=im.copy(); W,H=im.size
    a=lambda x,y: 0<=x<W and 0<=y<H and im.getpixel((x,y))[3]>0
    for y in range(H):
        for x in range(W):
            c=im.getpixel((x,y))
            if not c[3]: continue
            h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
            if c[:3] in (NUCLEO,STELLA): continue
            if not a(x,y+1): s,v=min(1,s*1.2),v*0.72
            elif not a(x+1,y): s,v=min(1,s*1.12),v*0.84
            elif not a(x,y-1): v=min(1,v*1.10); s*=0.92
            o.putpixel((x,y),tuple(int(q*255) for q in colorsys.hsv_to_rgb(h,s,v))+(c[3],))
    return o
# 1) foglie di jacaranda: struttura del ciliegio rimescolata a fasce (ogni fascia spostata), più grappoli di fiorellini a trombetta
base=specchio(sposta(vt('cherry_leaves'),5,3)); m=Image.new('RGBA',(16,16))
for y in range(16):
    dx=[0,6,11,3][y//4]
    for x in range(16): m.putpixel(((x+dx)%16,y),base.getpixel((x,y)))
jf=rimappa(m,lambda x,y,c:VERDE_J if verde(c) else LIL,1)
for cx,cy in ((2,1),(10,5),(5,10),(13,12)):          # grappoli: fiorellini a campanella che pendono
    put(jf,[(cx,cy),(cx+1,cy),(cx,cy+1),(cx+1,cy+1),(cx+2,cy+1)],LIL[-2]); put(jf,[(cx,cy+2),(cx+2,cy+2)],LIL[2]); put(jf,[(cx+1,cy)],LIL[-1])
jf.save(V3+'jac_foglie.png')
# 2) alberello di jacaranda nuovo: tronchetto che si piega, foglie da felce (la jacaranda le ha così) e un grappolo lilla che pende
JA=["....99.999.99...",
    "..97997977979799",
    "....9779.9777...",
    ".....97..e.97...",
    "...2.2..e..2.2..",
    "..2323.de.2323..",
    "...2.2.d...2.2..",
    ".......d........",
    "...2.2.d.2.2....",
    "..2323.dd2323...",
    "...2.2..d.2.2...",
    "........d.......",
    "........dc......",
    ".........d......",
    "........dc......",
    ".......ddcc....."]
def tj(c):
    if c=='9': return LIL[-2]
    if c=='7': return LIL[2]
    return None
im=Image.new('RGBA',(16,16)); GF=palette('azalea_leaves',95,0.9,1.0)
for y,r in enumerate(JA):
    for x,c in enumerate(r):
        if c=='.': continue
        if c in '97': col=LIL[-1] if (c=='9' and (y==0 or JA[y-1][x]=='.')) else (LIL[-3] if c=='9' else LIL[3])
        elif c in '23': col=GF[2] if c=='2' else GF[-2]
        else: col=TR_J['cdef'.index(c)+2]
        im.putpixel((x,y),col+(255,))
ombre(im).save(V3+'jac_alberello.png')
# 3) palo verde: tanti steli verdi sottili che si aprono a ventaglio dalla base, foglioline a coppie, fiori gialli in punta
PV=["..g.....g....g..",
    "..f..g..f...gf..",
    "...f.f..f..f.f..",
    ".4.f.f.4f.f4.f..",
    "..f..f..f.f...f.",
    ".4f..4f.f.f4..f4",
    "...f..f.f.f..f..",
    "....f.f.ff..f...",
    "..4..ffff.f.....",
    "......fff...4...",
    ".......ff.......",
    ".......fe.......",
    ".......fe.......",
    "......ffee......",
    "................",
    "................"]
pv=Image.new('RGBA',(16,16)); TP=palette('azalea_leaves',85,1.2,1.05); STP=palette('bamboo_stalk',88,1.0,1.05)
for y,r in enumerate(PV):
    for x,c in enumerate(r):
        if c=='.': continue
        col={'g':GIALLO[1],'f':STP[-3] if x%2 else STP[-2],'e':STP[2],'4':TP[-2]}[c]
        pv.putpixel((x,y+2),col+(255,))
ombre(pv).save(V3+'palo_alberello.png')
# 4) foglie anime più trasparenti
an=rimappa(colora_foglie(foglie2('soul'),'soul'),lambda x,y,q:P_ANIME,12); put(an,[(2,2),(7,2),(12,2),(3,7),(9,8)],NUCLEO)
bucati(an,0.20,2).save(V3+'anime_foglie.png')
# 5) ombre su tutti gli alberelli scelti
ombre(Image.open(V2+'faggio_alberello.png').convert('RGBA')).save(V3+'faggio_alberello.png')
ombre(Image.open(V2+'anime_alberello.png').convert('RGBA')).save(V3+'anime_alberello.png')
# 6) End 7.2 ritoccato: tre punte di cristallo di altezze diverse con le facce chiare/scure, base a monticello
E2=["......s.........",
    "......7.........",
    ".....s76........",
    ".....675....s...",
    ".....675...s7...",
    "..s..574...76...",
    "..7..463..675...",
    ".s76.463..564...",
    ".675.352..453...",
    ".564.c2c..3c....",
    "..43cbcbc.cb....",
    "...cbbcbbbc.....",
    "....bbbcbb......",
    "......bbc.......",
    ".....bbbcc......",
    "....bb...cc....."]
ombre(da_testo_p(E2,P_ENDF,TR_E)).save(V3+'end_alberello.png')
# 7) porta End 8.3 (indaco): sotto quattro pannelli incassati con un rombo luminoso ciascuno, al posto del chorus
C=porta_end2()
rett(C,2,15,13,29,3)
for (x0,y0) in ((2,15),(8,15),(2,22),(8,22)):
    rilievo(C,x0,y0,x0+5,y0+6,2,True)
    cx,cy=x0+2,y0+3
    for x,y in [(cx,cy-1),(cx+1,cy-1),(cx-1,cy),(cx+2,cy),(cx,cy+1),(cx+1,cy+1)]: C[y][x]=6
    C[cy][cx]='*'; C[cy][cx+1]=5
P8=TONI['c']
ombre_porta=rimappa(colora(C,'end'),lambda x,y,q:[STELLA] if q==STELLA else P8,44)
ombre_porta.save(V3+'end_porta.png')
