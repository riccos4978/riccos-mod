"""Nylium del vuoto: sopra più scuro, e il lato con la frangia irregolare come il nylium vanilla (sagoma presa dal warped nylium)."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'; V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def scurisci(c,k):
    # scuri più saturi (guida)
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c[:3]]); return tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,min(1,s*(1+0.3*k)),v*(1-k)))
top=Image.open(T+'void_nylium.png').convert('RGB')
nuovo_top=Image.new('RGB',(16,16))
for y in range(16):
    for x in range(16): nuovo_top.putpixel((x,y),scurisci(top.getpixel((x,y)),0.28))
pal=sorted(set(nuovo_top.get_flattened_data()),key=lum)
ws=Image.open(V+'warped_nylium_side.png').convert('RGB'); es=Image.open(V+'end_stone.png').convert('RGB')
def e_nylium(c):
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c]); return 0.38<h<0.6
ls=[lum(ws.getpixel((x,y))) for y in range(16) for x in range(16) if e_nylium(ws.getpixel((x,y)))]; lo,hi=min(ls),max(ls)
side=Image.new('RGB',(16,16))
for y in range(16):
    for x in range(16):
        c=ws.getpixel((x,y))
        if e_nylium(c):
            t=(lum(c)-lo)/(hi-lo); side.putpixel((x,y),pal[round(t*(len(pal)-1))])
        else:
            e=es.getpixel((x,y))
            # sotto la frangia l'end stone è in ombra (secondo tono scuro)
            sopra=y>0 and e_nylium(ws.getpixel((x,y-1)))
            side.putpixel((x,y),scurisci(e,0.32) if sopra else e)
nuovo_top.save('void_nylium.png'); side.save('void_nylium_side.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=[(top,'sopra, prima'),(nuovo_top,'sopra, nuovo'),(Image.open(T+'void_nylium_side.png').convert('RGB'),'lato, prima'),(side,'lato, nuovo')]
out=Image.new('RGB',(len(v)*(W+16)+150,W+40),(40,38,48)); d=ImageDraw.Draw(out)
for i,(im,et) in enumerate(v):
    x=10+i*(W+16); out.paste(im.resize((W,W),0),(x,8)); d.text((x,W+14),et,fill=(230,230,230),font=f)
# un blocco in prospettiva con il lato nuovo, per vedere come sta
x0=10+len(v)*(W+16); s=48
tile=Image.new('RGB',(2*s,2*s+s//2),(40,38,48))
out.save('/home/claude/doc_img/nylium_vuoto.png')
