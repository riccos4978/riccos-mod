"""Colonne d'ametista e d'ambra con la stessa tecnica dei mattoni: struttura di una colonna esistente
(vanilla o della mod) ricolorata con la rampa del materiale. Levigate: quella A d'ametista e quella d'ambra dalla giada levigata."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
V='/home/claude/jar264/assets/minecraft/textures/block/'
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def rampa(h,n,v0,v1,s0,s1):
    return [tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,s0+(s1-s0)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
RA=rampa(0.76,9,0.22,0.86,0.78,0.30)
PAMB=sorted(set(Image.open(T+'ambra/amber_block.png').convert('RGB').crop((0,0,16,16)).get_flattened_data()),key=lum)
def ric(path,R):
    im=Image.open(path).convert('RGB').crop((0,0,16,16)); px=im.load()
    ls=[lum(px[x,y]) for y in range(16) for x in range(16)]; lo,hi=min(ls),max(ls)
    for y in range(16):
        for x in range(16): px[x,y]=R[round((lum(px[x,y])-lo)/(hi-lo)*(len(R)-1))]
    return im
strutture=[('1 purpur',V+'purpur_pillar_side.png',V+'purpur_pillar_top.png'),
           ('2 olivina',T+'pilastri/olivine_pillar_side.png',T+'pilastri/olivine_pillar_top.png'),
           ('3 porfido',T+'pilastri/porphyry_pillar_side.png',T+'pilastri/porphyry_pillar_top.png'),
           ('4 basalto lev.',V+'polished_basalt_side.png',V+'polished_basalt_top.png')]
mat=[('ametista',RA,'/home/claude/riccos-mod/tools/ametista/A_polished_deepslate.png','/home/claude/riccos-mod/tools/ametista/A_deepslate_bricks.png'),
     ('ambra',PAMB,'polished_amber.png',T+'ambra/amber_bricks.png')]
W=88; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
cols=2+len(strutture)
out=Image.new('RGB',(100+cols*(W+16),len(mat)*(2*W+46)+10),(40,38,48)); d=ImageDraw.Draw(out)
for r,(nm,R,lev,mat_) in enumerate(mat):
    y=8+r*(2*W+46); d.text((10,y+W-8),nm,fill=(255,255,255),font=fb)
    for i,(n,p) in enumerate((('levigata',lev),('mattoni',mat_))):
        x=100+i*(W+16); out.paste(Image.open(p).convert('RGB').resize((W,W),0),(x,y)); d.text((x,y+W+4),n,fill=(200,200,200),font=f)
    for j,(n,s,t) in enumerate(strutture):
        x=100+(2+j)*(W+16); sd=ric(s,R); tp=ric(t,R); sd.save(f'{nm}_col{j+1}_side.png'); tp.save(f'{nm}_col{j+1}_top.png')
        out.paste(sd.resize((W,W),0),(x,y)); out.paste(tp.resize((W,W),0),(x,y+W+20))
        d.text((x,y+W+4),n,fill=(255,220,120),font=f); d.text((x,y+2*W+22),'sopra',fill=(200,200,200),font=f)
out.save('/home/claude/doc_img/colonne_ametista_ambra.png')
