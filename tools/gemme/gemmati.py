"""Blocchi gemmati nuovi: la texture del blocco di gemma attuale, con il disegno dei 'germogli' preso dall'ametista gemmata vanilla."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
V='/home/claude/jar264/assets/minecraft/textures/block/'
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
am=Image.open(V+'amethyst_block.png').convert('RGB'); bu=Image.open(V+'budding_amethyst.png').convert('RGB')
def gemmato(g):
    blk=Image.open(T+f'{g}_block.png').convert('RGB')
    pal=sorted(set(blk.getdata()),key=lum)
    # due toni più scuri e saturi in fondo alla rampa, per i buchi dei germogli (la guida: scuri più saturi)
    def scuro(c,k):
        h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c]); return tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,min(1,s*(1+0.25*k)),v*(1-0.22*k)))
    pal=[scuro(pal[0],2),scuro(pal[0],1)]+pal
    out=blk.copy()
    for y in range(16):
        for x in range(16):
            dl=lum(bu.getpixel((x,y)))-lum(am.getpixel((x,y)))
            if abs(dl)<6: continue
            t=lum(blk.getpixel((x,y)))+dl*1.1
            out.putpixel((x,y),min(pal,key=lambda c:abs(lum(c)-t)))
    return out
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
G=['rose_quartz','citrine','sapphire']
out=Image.new('RGB',(4*(W+16)+20,3*(W+30)+10),(40,38,48)); d=ImageDraw.Draw(out)
for r,g in enumerate(G):
    y=8+r*(W+30); n=gemmato(g); n.save(f'budding_{g}.png')
    for c,(im,et) in enumerate(((Image.open(T+f'{g}_block.png'),'blocco (attuale)'),(Image.open(T+f'budding_{g}.png'),'gemmato (vecchio)'),(n,'gemmato (nuovo)'),(bu,'ametista gemmata vanilla'))):
        x=10+c*(W+16); out.paste(im.convert('RGB').resize((W,W),0),(x,y)); d.text((x,y+W+4),et,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/gemmati.png')
