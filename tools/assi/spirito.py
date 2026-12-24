"""Assi delle anime con la stessa struttura delle altre assi (quelle di quercia vanilla), ricolorate con i colori azzurri che avevano già."""
from PIL import Image, ImageDraw, ImageFont
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
vecchia=Image.open(T+'spirit_planks.png').convert('RGB')
import colorsys
# rampa più ampia, con gli stessi salti di luce delle assi di jacaranda: scuri più saturi, chiari meno (guida)
def media(im): px=list(im.get_flattened_data()); return tuple(sum(p[k] for p in px)/len(px)/255 for k in range(3))
h,s0,v0=colorsys.rgb_to_hsv(*media(vecchia))
jac=sorted(set(Image.open(T+'jacaranda_planks.png').convert('RGB').get_flattened_data()),key=lum)
vj=[colorsys.rgb_to_hsv(*[x/255 for x in c])[2] for c in jac]; mj=sum(vj)/len(vj)
pal=[tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,min(1,s0*(1.35-0.6*(v/mj-0.6))),min(1,v0*v/mj))) for v in vj]
# stessa identica struttura delle assi di jacaranda, girata sul colore azzurro delle anime
jacim=Image.open(T+'jacaranda_planks.png').convert('RGB')
mjac=colorsys.rgb_to_hsv(*media(jacim))
nuova=Image.new('RGB',(16,16))
for y in range(16):
    for x in range(16):
        hh,ss,vv=colorsys.rgb_to_hsv(*[q/255 for q in jacim.getpixel((x,y))])
        nuova.putpixel((x,y),tuple(round(q*255) for q in colorsys.hsv_to_rgb(h,min(1,ss*s0/mjac[1]),min(1,vv*v0/mjac[2]))))
nuova.save('spirit_planks.png')
ns=[(Image.open(V+'warped_planks.png'),'warped'),(vecchia,'anime, prima'),(nuova,'anime, nuove'),(Image.open(T+'void_planks.png'),'End'),(Image.open(T+'jacaranda_planks.png'),'jacaranda')]
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(len(ns)*(W+6)+10,W+30),(40,38,48)); d=ImageDraw.Draw(out)
for i,(im,et) in enumerate(ns):
    out.paste(im.convert('RGB').resize((W,W),0),(5+i*(W+6),5)); d.text((5+i*(W+6),W+10),et,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/assi_anime.png')
