from PIL import Image, ImageDraw, ImageFont
import colorsys
from spugne import rampa, img
from spugne2 import forma, col
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
# morta: come i coralli morti, grigio caldo; ogni colore ne tiene appena una traccia
def morta(c):
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c])
    g=colorsys.hsv_to_rgb(h,0.10,0.62)
    base=tuple(round((0.75*a+0.25*b)*255) for a,b in zip((0.56,0.53,0.50),g))
    return rampa(base)
sab=Image.open('/home/claude/jar264/assets/minecraft/textures/block/sand.png').convert('RGBA')
coral=Image.open('/home/claude/jar264/assets/minecraft/textures/block/dead_tube_coral.png').convert('RGBA')
out=Image.new('RGB',(len(col)*(W+24)+W+50,2*(W+40)+40),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,c) in enumerate(col):
    viva=Image.open(f'spugna_tubi_{n}.png').convert('RGBA'); m=img(forma,morta(c)); m.save(f'spugna_morta_{n}.png')
    x=15+i*(W+24)
    for r,(im,et) in enumerate(((viva,nome),(m,'morta'))):
        y=8+r*(W+40); out.paste((52,50,60),(x,y,x+W,y+W)); t=im.resize((W,W),0); out.paste(t,(x,y),t)
        d.text((x,y+W+4),f'{n}{"" if r==0 else "M"}',fill=(255,220,120),font=f); d.text((x,y+W+18),et,fill=(230,230,230),font=f)
x=15+len(col)*(W+24)+10; y=8+W+40
out.paste((52,50,60),(x,y,x+W,y+W)); t=coral.resize((W,W),0); out.paste(t,(x,y),t)
d.text((x,y+W+4),'rif.',fill=(255,220,120),font=f); d.text((x,y+W+18),'corallo morto',fill=(170,170,170),font=f)
out.save('/home/claude/doc_img/spugne_morte.png')
