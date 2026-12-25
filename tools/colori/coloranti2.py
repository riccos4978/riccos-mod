"""Lilla e acqua marina: anteprima di colorante, terracotta smaltata (motivo e 4 piazzate) e qualche blocco ricolorato."""
import sys, colorsys
sys.path.insert(0,'.')
src=open('coloranti.py').read().split('W=96;')[0]
ns={}; exec(src,ns)
from PIL import Image, ImageDraw, ImageFont
from ricolora import trasforma
rampa=ns['rampa']
ns['COLORI'].clear()
ns['COLORI'].update({'lilac':('lilla',rampa(0.76,9,0.62,0.20,0.30,0.96,caldo=0.02)),
                     'aquamarine':('acqua marina',rampa(0.47,9,0.85,0.26,0.26,0.95,caldo=0.03))})
ns['MUCCHI'].update({
'lilac':[      # mucchietto con due spighe di lavanda sopra
"................",
".....1....1.....",
"....171..171....",
"....161..161....",
".....71..171....",
"....1611.161....",
"...11761.17611..",
"..1786677766611.",
".17866765766541.",
".16665555654431.",
"..1544444433211.",
"...111111111111."],
'aquamarine':[ # mucchio a schegge di cristallo, con la luce sulle facce
"................",
"................",
"........1.......",
".......181..1...",
"...1..1871.181..",
"..181.17661.171.",
"..1871766611761.",
".178717665176541",
".167617654765431",
".156655554554321",
"..1544444433211.",
"...111111111111."]})
ns['MOTIVI'].update({
'lilac':[  # rametti di lavanda in diagonale, fiorellini a quattro petali e foglioline negli spazi
"3313333331013313",
"3101333310101333",
"3313323331013233",
"3333233333332333",
"3332333113323333",
"3323331001233313",
"3233331001333101",
"2333333112333313",
"3110333323333333",
"3101033233313333",
"3110332333101333",
"3333323333313333",
"3313233333323333",
"3101333133233333",
"0313333101333233",
"1033333313333323"],
'aquamarine':[  # cristallo esagonale d'acquamarina, banda di vetro in diagonale, piccoli rombi
"3333300000333333",
"3333011110333333",
"3330122221033333",
"3301222222103303",
"3301221122103030",
"3301211112103303",
"3330122221033333",
"3333011110333333",
"3333300000333113",
"3313333333331221",
"3121333333312221",
"3313333333122213",
"3333333331222133",
"0333333312221333",
"1033333122213333",
"2103331222133333"]})
ns['SMALTO'].update({'lilac':[(82,50,116),(150,108,196),(112,142,90),(206,186,228)],
                     'aquamarine':[(16,78,88),(70,176,164),(226,248,242),(140,206,196)]})
ns['SFONDO']['lilac']=[(192,168,220),(220,204,238)]
ns['SFONDO']['aquamarine']=[(124,192,184),(160,220,210)]
colorante, motivo, girandola = ns['colorante'], ns['motivo'], ns['girandola']
V=ns['V']; R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
BLOCCHI=[('lana',V+'block/{r}_wool.png'),('cemento',V+'block/{r}_concrete.png'),('terracotta',V+'block/{r}_terracotta.png'),
         ('vetro',V+'block/{r}_stained_glass.png'),('mattoni di fango',R+'fango/{r}_mud_bricks.png'),('tegole',R+'pietre/{r}_terracotta_shingle.png')]
RIF={'lilac':'purple','aquamarine':'cyan'}
TERRA={'lilac':(150,112,150),'aquamarine':(92,138,128)}   # terracotta: toni spenti come le terracotte vanilla
def terracotta(p,c):
    im=Image.open(p).convert('RGBA'); px=im.load(); t=TERRA[c]
    l=[sum(px[x,y][:3])/3 for y in range(im.height) for x in range(im.width) if px[x,y][3]]; m=sum(l)/len(l)
    for y in range(im.height):
        for x in range(im.width):
            q=px[x,y]
            if not q[3]: continue
            k=(sum(q[:3])/3)/m
            px[x,y]=tuple(max(0,min(255,int(a*k))) for a in t)+(q[3],)
    return im
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
col_n=3+len(BLOCCHI)
out=Image.new('RGB',(150+col_n*(W+24),2*(W+44)+40),(40,38,48)); d=ImageDraw.Draw(out)
for i,t in enumerate(['colorante','motivo smaltata','4 piazzate']+[b for b,_ in BLOCCHI]): d.text((150+i*(W+24),8),t,fill=(200,200,200),font=f)
n=1
import os
for r,(c,(nome,_)) in enumerate(ns['COLORI'].items()):
    y=30+r*(W+44); d.text((10,y+W//2-8),nome,fill=(255,255,255),font=fb)
    co=colorante(c); co.save(f'{c}_dye.png')
    bg=Image.new('RGBA',(16,16),(40,38,48,255)); bg.alpha_composite(co); out.paste(bg.convert('RGB').resize((W,W),0),(150,y))
    ms=motivo(c,ns['SMALTO'][c]); ms.save(f'{c}_glazed_terracotta.png')
    out.paste(ms.resize((W,W),0),(150+(W+24),y)); out.paste(girandola(ms).resize((W,W),0),(150+2*(W+24),y))
    for j,lab in enumerate(['colorante','smaltata','piazzate']): d.text((150+j*(W+24),y+W+4),f'{n} {lab}',fill=(255,220,120),font=f); n+=1
    for k,(b,p) in enumerate(BLOCCHI):
        im=(terracotta(p.format(r=RIF[c]),c) if b in ('terracotta','tegole') else trasforma(Image.open(p.format(r=RIF[c])).convert('RGBA'),c)).crop((0,0,16,16))
        bg=Image.new('RGBA',(16,16),(40,38,48,255)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((W,W),0),(150+(3+k)*(W+24),y))
out.save('/mnt/user-data/outputs/lilla_acquamarina.png')
