"""Set da costruzione d'ametista: levigata, mattoni, mattoni piccoli, colonna, cesellata.
Le forme vengono dai blocchi vanilla (ardesia profonda levigata, mattoni di pietra, colonna di quarzo, ardesia cesellata),
ricolorate con una rampa viola: scuri più saturi, chiari meno saturi, luce da in alto a sinistra."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def rampa(h,n,v0,v1,s0,s1):
    return [tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,s0+(s1-s0)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
# A: i viola dell'ametista vanilla; B: più scuro e profondo, vicino al cemento viola
RA=rampa(0.76,9,0.22,0.86,0.78,0.30)
RB=rampa(0.75,9,0.16,0.70,0.85,0.40)
def ricolora(nome,R,crop=True):
    im=Image.open(V+nome+'.png').convert('RGBA')
    if crop: im=im.crop((0,0,16,16))
    px=im.load(); ls=[lum(px[x,y]) for y in range(16) for x in range(16) if px[x,y][3]]; lo,hi=min(ls),max(ls)
    for y in range(16):
        for x in range(16):
            if px[x,y][3]: px[x,y]=R[round((lum(px[x,y])-lo)/(hi-lo)*(len(R)-1))]+(255,)
    return im
pezzi=[('levigata','polished_deepslate'),('mattoni','deepslate_bricks'),('mattoni piccoli','deepslate_tiles'),('colonna','quartz_pillar_side'),('colonna sopra','quartz_pillar_top'),('cesellata','chiseled_deepslate')]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
rif=[(V+'purple_concrete.png','cemento viola'),(V+'amethyst_block.png','blocco d\'ametista')]
out=Image.new('RGB',(len(pezzi)*(W+12)+2*(W+12)+30,2*(W+44)+20),(40,38,48)); d=ImageDraw.Draw(out)
for r,(R,et) in enumerate(((RA,'A  colori dell\'ametista'),(RB,'B  più scuro, come il cemento viola'))):
    y=8+r*(W+44); d.text((10,y),et,fill=(255,220,120),font=fb)
    for i,(n,v) in enumerate(pezzi):
        im=ricolora(v,R); im.save(f'{"AB"[r]}_{v}.png'); x=10+i*(W+12)
        out.paste(im.convert('RGB').resize((W,W),0),(x,y+20)); d.text((x,y+W+24),n,fill=(230,230,230),font=f)
for k,(p,n) in enumerate(rif):
    x=10+(len(pezzi)+k)*(W+12)+10; y=8+20
    out.paste(Image.open(p).convert('RGB').resize((W,W),0),(x,y)); d.text((x,y+W+4),n,fill=(170,170,180),font=f)
out.save('/home/claude/doc_img/ametista_set.png')
# un pezzo di muro 4x3 per vedere la ripetizione, A e B
muro=Image.new('RGB',(2*4*32+30,3*32+30),(40,38,48)); dm=ImageDraw.Draw(muro)
for r in range(2):
    t=Image.open(f'{"AB"[r]}_deepslate_bricks.png').convert('RGB').resize((32,32),0)
    for yy in range(3):
        for xx in range(4): muro.paste(t,(10+r*(4*32+10)+xx*32,10+yy*32))
    dm.text((10+r*(4*32+10),3*32+14),f'muro di mattoni {"AB"[r]}',fill=(230,230,230),font=f)
muro.save('/home/claude/doc_img/ametista_muro.png')
