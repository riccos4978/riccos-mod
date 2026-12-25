"""Verde bosco, crema, turchese (id teal) e malva: colorante, terracotta smaltata (motivo e 4 piazzate)."""
import sys, colorsys, random
sys.path.insert(0,'.')
src=open('coloranti.py').read().split('W=96;')[0]
ns={}; exec(src,ns)
from PIL import Image, ImageDraw, ImageFont
rampa=ns['rampa']
ns['COLORI'].clear()
ns['COLORI'].update({'forest':('verde bosco',rampa(0.40,9,0.85,0.34,0.13,0.68,caldo=0.03)),
                     'cream':('crema',rampa(0.115,9,0.62,0.13,0.40,0.98,caldo=-0.03)),
                     'teal':('turchese',rampa(0.50,9,0.95,0.38,0.24,0.93,caldo=0.02)),
                     'mauve':('malva',rampa(0.935,9,0.60,0.20,0.30,0.88,caldo=-0.02))})
ns['MUCCHI'].update({
'forest':[     # mucchietto con sopra un rametto d'abete
"................",
".......11.......",
"......1781......",
".....176651.....",
"......1761......",
"....1776651.....",
"...117665511111.",
"..1786611766611.",
".178766666655441",
".166655555544321",
"................",
"...111111111111."],
'cream':[      # ciuffo morbido, come panna montata
"................",
"........1.......",
".......181......",
"......17871.....",
".....1766671....",
"....178877661...",
"...17766666551..",
"..1788776655541.",
".17866666555431.",
".16655555444321.",
"................",
"...111111111111."],
'teal':[       # pepite di turchese con le venature scure
"................",
"................",
"......1111......",
".....178871.111.",
"....17628761781.",
"...1766276617661",
"..1786662761641.",
".17866116662541.",
".16627661654431.",
".15542665543321.",
"................",
"...111111111111."],
'mauve':[      # mucchietto con un fiore di malva sopra, petali con le righe
"................",
".....11.11......",
"....1871781.....",
"....17733771....",
".....173371.....",
"....1771177161..",
"...117711171111.",
"..1786676676611.",
".178766666655441",
".166655555544321",
"................",
"...111111111111."]})
ns['MOTIVI'].update({
'forest':[  # abete con i rami a palchi e il tronco; nell'angolo un quarto di corona di aghi che girandola fa un cerchio
"3333333033333333",
"3333330103333333",
"3333301110333333",
"3333011111033333",
"3333301110333333",
"3333011111033333",
"3330111111103333",
"3333011111033333",
"3330111111103333",
"3301111111110333",
"3000000200000033",
"3333330203333330",
"3333330203333301",
"3330002220003011",
"3333333333330112",
"3333333333301122"],
'cream':[  # spighe di grano in diagonale: girandola fanno un rombo
"3333333333333330",
"3333333333333303",
"3333333333300033",
"3333333333012033",
"3333333300110333",
"3333333012103333",
"3333300110120333",
"3333012103110333",
"3300110120003333",
"3012103110333333",
"0110120003333333",
"0110110333333333",
"3000303333333333",
"3333033333333333",
"3330333333333303",
"3303333333333033"],
'teal':[  # maiolica: stella a otto punte con il cuore d'oro, quarti di rosone negli angoli
"2213333003333122",
"2133330110333312",
"1333301111033331",
"3333011221103333",
"3000112222110003",
"3011122332211103",
"3012223333222103",
"0112233333322110",
"0112233333322110",
"3012223333222103",
"3011122332211103",
"3000112222110003",
"3333011221103333",
"1333301111033331",
"2133330110333312",
"2213333003333122"],
'mauve':[  # fiore di malva con i petali a cuore e le righe scure, foglie nell'angolo
"3333333333333333",
"3333300333333333",
"3333011033300333",
"3330101103011033",
"3330110101101033",
"3333010110110333",
"3000001001100333",
"0110110330000003",
"0101101001101103",
"3011010110110103",
"3300110110101033",
"3333010330110333",
"3333300333000322",
"3333333333332223",
"3333333333222023",
"3333333332220233"]})
ns['SMALTO'].update({'forest':[(16,42,28),(46,104,70),(110,76,44),(214,226,200)],
                     'cream':[(150,104,58),(208,164,110),(255,252,240),(238,224,190)],
                     'teal':[(10,70,78),(22,160,164),(206,160,56),(226,240,232)],
                     'mauve':[(84,30,64),(176,106,150),(96,132,78),(236,214,222)]})
ns['SFONDO']['forest']=[(196,214,184),(226,234,212)]
ns['SFONDO']['cream']=[(228,210,172),(246,236,210)]
ns['SFONDO']['teal']=[(208,228,220),(238,246,240)]
ns['SFONDO']['mauve']=[(224,198,210),(244,226,232)]
colorante, motivo, girandola = ns['colorante'], ns['motivo'], ns['girandola']
def hsvt(c,ds=0,dv=0):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c]); return tuple(int(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s+ds)),max(0,min(1,v+dv))))
def smaltata(c):
    """motivo + luce dall'alto a sinistra sui toni pieni, ombra in basso a destra, sporco (un pixel su dieci)"""
    im=motivo(c,ns['SMALTO'][c]); g=[[int(ch) for ch in r] for r in ns['MOTIVI'][c]]; r=random.Random(c+'s'); pal=ns['SMALTO'][c]
    for y in range(16):
        for x in range(16):
            v=g[y][x]
            if v in (1,2):
                su=g[(y-1)%16][x]; sx=g[y][(x-1)%16]; giu=g[(y+1)%16][x]; dx=g[y][(x+1)%16]
                p=im.getpixel((x,y))
                if su==3 or sx==3 or su==0 and sx==0: p=hsvt(p,-0.06,0.08)
                elif giu==0 or dx==0: p=hsvt(p,0.06,-0.10)
                elif r.random()<0.1: p=pal[v^3 if v==1 else 1] if r.random()<0.3 else hsvt(p,-0.04,0.05)
                im.putpixel((x,y),p)
    return im
if __name__=='__main__':
    W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
    out=Image.new('RGB',(150+3*(W+24),4*(W+44)+40),(40,38,48)); d=ImageDraw.Draw(out)
    for i,t in enumerate(['colorante','motivo smaltata','4 piazzate']): d.text((150+i*(W+24),8),t,fill=(200,200,200),font=f)
    n=1
    for r,(c,(nome,_)) in enumerate(ns['COLORI'].items()):
        y=30+r*(W+44); d.text((10,y+W//2-8),nome,fill=(255,255,255),font=fb)
        co=colorante(c); co.save(f'{c}_dye.png')
        bg=Image.new('RGBA',(16,16),(40,38,48,255)); bg.alpha_composite(co); out.paste(bg.convert('RGB').resize((W,W),0),(150,y))
        ms=smaltata(c); ms.save(f'{c}_glazed_terracotta.png')
        out.paste(ms.resize((W,W),0),(150+(W+24),y)); out.paste(girandola(ms).resize((W,W),0),(150+2*(W+24),y))
        for j,lab in enumerate(['colorante','smaltata','piazzate']): d.text((150+j*(W+24),y+W+4),f'{n} {lab}',fill=(255,220,120),font=f); n+=1
    out.save('/mnt/user-data/outputs/coloranti_smaltate_nuove.png')
