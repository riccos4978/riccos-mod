"""Terza passata: fico d'India e carne secca di adesso con le ombre; citrino, quarzo rosa e ricettario in stile vanilla."""
import colorsys, sys
sys.path.insert(0,'.')
from vanilla import apri, lum, hsv, VI, R
from base import rampa
from PIL import Image, ImageDraw, ImageFont
def toni(im): return sorted({im.getpixel((x,y))[:3] for x in range(16) for y in range(16) if im.getpixel((x,y))[3]>0},key=lum)
def ombre(im, forza=1):
    """Luce in alto a sinistra: il pixel col vuoto (o un tono più scuro) sopra/a sinistra sale di un tono,
    quello col vuoto sotto/a destra scende di un tono, e la seconda fila in basso a destra scende ancora un po'."""
    out=im.copy(); a=lambda x,y: 0<=x<16 and 0<=y<16 and im.getpixel((x,y))[3]>0
    for y in range(16):
        for x in range(16):
            if not a(x,y): continue
            p=im.getpixel((x,y))
            bordo_alto=not a(x,y-1) or not a(x-1,y); bordo_basso=not a(x,y+1) or not a(x+1,y)
            vicino_basso=not a(x+1,y+2) or not a(x+2,y+1)
            if bordo_alto and not bordo_basso: q=hsv(p,-0.06*forza,0.12*forza)
            elif bordo_basso: q=hsv(p,0.10*forza,-0.16*forza)
            elif vicino_basso: q=hsv(p,0.05*forza,-0.08*forza)
            else: continue
            out.putpixel((x,y),q+(p[3],))
    return out
OUT={}
OUT['prickly_pear']=ombre(apri(R+'item/prickly_pear.png'))
OUT['carne_secca']=ombre(apri(R+'item/carne_secca.png'),0.7)
def ricolora_rampa(im, ram):
    cs=toni(im); m={c:ram[round(i*(len(ram)-1)/max(1,len(cs)-1))] for i,c in enumerate(cs)}
    out=im.copy()
    for y in range(16):
        for x in range(16):
            p=im.getpixel((x,y))
            if p[3]: out.putpixel((x,y),m[p[:3]]+(p[3],))
    return out
# citrino: punta di cristallo come l'ametista vanilla, rampa gialla luminosa (i toni scuri più saturi e caldi)
OUT['citrine_shard']=ricolora_rampa(apri(VI+'amethyst_shard.png'),rampa(0.14,9,1.0,0.28,0.48,1.0,caldo=-0.045))
# quarzo rosa: è un quarzo, quindi la forma del quarzo del Nether vanilla, rosa tenue
OUT['rose_quartz_shard']=ricolora_rampa(apri(VI+'quartz.png'),rampa(0.94,9,0.60,0.12,0.45,1.0,caldo=-0.02))
# ricettario: il libro vanilla con la copertina verde scuro di stoffa, il cucchiaio d'oro in rilievo e il nastrino rosso
lib=apri(VI+'book.png'); cop=[c for c in toni(lib) if colorsys.rgb_to_hsv(*[v/255 for v in c])[1]>0.3]
VERDE=rampa(0.38,len(cop),0.70,0.35,0.16,0.55)
m={c:VERDE[i] for i,c in enumerate(cop)}
ric=lib.copy()
for y in range(16):
    for x in range(16):
        p=lib.getpixel((x,y))
        if p[3] and p[:3] in m: ric.putpixel((x,y),m[p[:3]]+(255,))
ORO=[(140,98,30),(212,164,48),(252,224,110)]
for (x,y,t) in [(8,4,2),(9,5,1),(8,5,1),(7,6,1),(6,7,0),(5,8,0)]: ric.putpixel((x,y),ORO[t]+(255,))   # cucchiaio inclinato sulla copertina
for (x,y,t) in [(11,9,1),(11,10,0),(12,11,0)]: ric.putpixel((x,y),[(150,30,36),(196,48,52),(230,90,90)][t]+(255,))   # nastrino
OUT['ricettario']=ric
if __name__=='__main__':
    for k,v in OUT.items(): v.save(f'/tmp/n4_{k}.png')
    L=[("fico d'India",'prickly_pear'),('carne secca','carne_secca'),('citrino','citrine_shard'),('quarzo rosa','rose_quartz_shard'),('ricettario','ricettario')]
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=80; W=S*2+40
    out=Image.new('RGB',(20+5*W,S+60),(46,46,52)); d=ImageDraw.Draw(out)
    for i,(n,t) in enumerate(L):
        x=20+i*W
        for j,im in enumerate([apri(R+'item/'+t+'.png'),OUT[t]]):
            bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((S,S),0),(x+j*(S+6),10))
        d.text((x,S+16),f'{i+1} {n}',font=f,fill=(255,220,120)); d.text((x,S+32),'in gioco → nuova',font=f,fill=(170,170,170))
    out.save('/mnt/user-data/outputs/icone_nuove.png')

# --- ritocchi chiesti dopo ---
def sfuma(im):
    """sfumatura in diagonale sui verdi: più chiaro in alto a sinistra, più scuro e saturo in basso a destra,
    più una seconda luce sul bordo alto di ogni pala"""
    out=im.copy()
    for y in range(16):
        for x in range(16):
            p=im.getpixel((x,y))
            if not p[3]: continue
            h,s,v=colorsys.rgb_to_hsv(*[c/255 for c in p[:3]])
            if 0.15<h<0.45 and s>0.3:   # solo il verde delle pale, non fichi e spine
                t=(x+y)/30-0.5
                q=hsv(p,0.10*t,-0.16*t)
                if y>0 and im.getpixel((x,y-1))[3]==0: q=hsv(q,-0.05,0.08)
                out.putpixel((x,y),q+(p[3],))
    return out
OUT['prickly_pear']=ombre(sfuma(apri(R+'item/prickly_pear.png')))
# ricettario verde con l'etichetta d'oro del ricettario di prima al posto del cucchiaio
ric=lib.copy()
for y in range(16):
    for x in range(16):
        p=lib.getpixel((x,y))
        if p[3] and p[:3] in m: ric.putpixel((x,y),m[p[:3]]+(255,))
vecchio=apri(R+'item/ricettario.png')
for y in range(16):
    for x in range(16):
        p=vecchio.getpixel((x,y))
        if p[3] and p[0]>150 and p[1]>110 and p[2]<110: ric.putpixel((x,y),p)
for (x,y,t) in [(11,9,1),(11,10,0),(12,11,0)]: ric.putpixel((x,y),[(150,30,36),(196,48,52),(230,90,90)][t]+(255,))
OUT['ricettario']=ric
for k,v in OUT.items(): v.save(f'/tmp/n4_{k}.png')
L=[("fico d'India",'prickly_pear'),('ricettario','ricettario')]
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
S=96; W=S*2+40
out=Image.new('RGB',(20+2*W,S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,t) in enumerate(L):
    x=20+i*W
    for j,im in enumerate([apri(R+'item/'+t+'.png'),OUT[t]]):
        bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((S,S),0),(x+j*(S+6),10))
    d.text((x,S+16),f'{i+1} {n}',font=f,fill=(255,220,120)); d.text((x,S+32),'in gioco → nuova',font=f,fill=(170,170,170))
out.save('/mnt/user-data/outputs/icone_nuove.png')
