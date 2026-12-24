"""Più ombre sulle persiane dei legni della mod già disegnate (palma, baobab, salice, pioppo, carbonizzato).
Luce da in alto a sinistra: un pixel che sta sotto o a destra di un pixel più chiaro (il bordo di un rilievo) diventa più scuro
e un po' più saturo. Si toccano solo le facce davanti e dietro; la forma resta identica."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/shutter/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
FACCE=[(64,32),(64,48),(32,64),(32,80),(0,64),(0,80),(64,64),(64,80),(1,2),(33,2),(65,2),(1,34)]
def scurisci(c,k=0.80):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c[:3]]); return tuple(round(a*255) for a in colorsys.hsv_to_rgb(h,min(1,s*1.12),v*k))+(c[3],)
def ombre(legno):
    a=Image.open(B+legno+'_shutter.png').convert('RGBA'); px=a.load(); nuovo=a.copy(); q=nuovo.load()
    for x0,y0 in FACCE:
        for y in range(1,16):
            for x in range(1,16):
                p=px[x0+x,y0+y]
                if not p[3]: continue
                su=px[x0+x,y0+y-1]; sx=px[x0+x-1,y0+y]
                if (su[3] and L(su)>L(p)+18) or (sx[3] and L(sx)>L(p)+18): q[x0+x,y0+y]=scurisci(p)
    return a,nuovo
S={'upper':(32,64),'middle':(0,64),'lower':(64,64),'normal':(64,32)}
ns=['palm','baobab','willow','poplar','charcoal']; nomi=['palma','baobab','salice','pioppo','carbonizzato']
Z=6; H=16*Z; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGBA',(10+len(ns)*(2*H+40),3*H+50),(40,38,48,255)); d=ImageDraw.Draw(out)
for i,n in enumerate(ns):
    prima,dopo=ombre(n); dopo.save(n+'_shutter.png'); x=10+i*(2*H+40)
    for k,im in enumerate((prima,dopo)):
        for j,r in enumerate(('upper','middle','lower')):
            t=im.crop(S[r]+(S[r][0]+16,S[r][1]+16)).resize((H,H),0); out.paste(t,(x+k*(H+10),10+j*H),t)
    d.text((x,3*H+18),f'{i+1} {nomi[i]}: prima | dopo',fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/persiane_ombre.png')
