"""Ricolora la struttura di una texture vanilla con una rampa della guida, più lo sporco."""
from PIL import Image, ImageDraw, ImageFont
import random, sys
sys.path.insert(0,'../mano')
exec(open('../mano/guida.py').read().split('# ----------')[0])
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def struttura(nome):
    im=Image.open(V+nome+'.png').convert('RGB').crop((0,0,16,16))
    cs=sorted({im.getpixel((x,y)) for x in range(16) for y in range(16)},key=lum)
    # livelli 0-8 per luminosità (non per rango): mantiene i contrasti veri del disegno
    l0,l1=lum(cs[0]),lum(cs[-1])
    return [[round((lum(im.getpixel((x,y)))-l0)/(l1-l0)*8) for x in range(16)] for y in range(16)]
def fai(base,R,seed,p=0.10,extra=None):
    T=sporca(struttura(base),p,seed)
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),R[T[y][x]]+(255,))
    if extra: extra(im,T)
    return im
def bagliore(col,soglia):
    def f(im,T):
        for y in range(16):
            for x in range(16):
                if T[y][x]>=soglia: im.putpixel((x,y),col+(255,))
    return f
J=rampa(0.06,9,0.42,0.14,0.17,0.62)
FAG=rampa(0.08,9,0.16,0.05,0.24,0.70)
PV=rampa(0.21,9,0.72,0.34,0.22,0.80,caldo=0.03)
AN=rampa(0.56,9,0.38,0.10,0.13,0.62)
EN=rampa(0.71,9,0.58,0.26,0.10,0.48)
PO=rampa(0.94,9,0.58,0.22,0.20,0.70,caldo=0.03)
CI=rampa(0.15,9,0.70,0.22,0.55,0.98,caldo=-0.035)
ZA=rampa(0.61,9,0.82,0.28,0.26,0.96)
D=[
('1A','corteccia jacaranda','a scaglie (abete)',fai('spruce_log',J,1)),
('1B','corteccia jacaranda','fessurata (quercia scura)',fai('dark_oak_log',J,2)),
('2A','corteccia faggio','liscia coi segni (betulla)',fai('birch_log',FAG,3)),
('2B','corteccia faggio','liscia (quercia pallida)',fai('pale_oak_log',FAG,4)),
('3A','corteccia palo verde','liscia a bande (ciliegio)',fai('cherry_log',PV,5)),
('3B','corteccia palo verde','venata (acacia)',fai('acacia_log',PV,6)),
('4A','corteccia anime','venata (stelo cremisi)',fai('crimson_stem',AN,7)),
('4B','corteccia anime','venata con bagliori',fai('crimson_stem',AN,8,extra=bagliore((110,220,232),8))),
('5A','corteccia End','fibrosa (stelo distorto)',fai('warped_stem',EN,9)),
('5B','corteccia End','fessurata (mangrovia)',fai('mangrove_log',EN,10)),
('6A','porfido','granuloso (granito)',fai('granite',PO,11)),
('6B','porfido','a cristalli (diorite)',fai('diorite',PO,12)),
('7A','porfido levigato','granito levigato',fai('polished_granite',PO,13,p=0.06)),
('7B','porfido levigato','diorite levigata',fai('polished_diorite',PO,14,p=0.06)),
('8A','mattoni di porfido','mattoni di pietra',fai('stone_bricks',PO,15)),
('8B','mattoni di porfido','mattoni di fango',fai('mud_bricks',PO,16)),
('9A','citrino (blocco)','sfaccettato (ametista)',fai('amethyst_block',CI,17,p=0.06)),
('9B','citrino (blocco)','a lastre (quarzo)',fai('quartz_block_side',CI,18,p=0.06)),
('10A','zaffiro (blocco)','sfaccettato (ametista)',fai('amethyst_block',ZA,19,p=0.06)),
('10B','zaffiro (blocco)','a lastre (quarzo)',fai('quartz_block_side',ZA,20,p=0.06)),
]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
cols=4; rows=5
out=Image.new('RGB',(cols*(2*W+30)+20,rows*(W+52)+10),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=15+(k%cols)*(2*W+30); y=10+(k//cols)*(W+52)
    out.paste(im.resize((W,W),Image.NEAREST),(x,y))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    out.paste(t.resize((W,W),Image.NEAREST),(x+W+4,y))
    d.text((x,y+W+4),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,y+W+20),sub,fill=(185,185,195),font=f)
    im.save(n+'.png')
out.save('/home/claude/doc_img/rifatte.png')
