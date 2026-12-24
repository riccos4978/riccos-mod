"""Più ombre e sfumature sulle piante: bordo destro/basso in ombra, bordo sinistro/alto in luce,
base più scura, un tono in più dove c'è tanta pianta intorno. Gli scuri diventano più saturi, i chiari meno (guida)."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
def sposta(c,dv):
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c[:3]])
    if dv<0: s=min(1,s*(1-dv*0.9)); v=max(0,v*(1+dv))
    else: s=max(0,s*(1-dv*0.5)); v=min(1,v+(1-v)*dv)
    return tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,s,v))+(c[3],)
def ombreggia(im, alto=False):
    W,H=im.size; px=im.load(); out=im.copy(); po=out.load()
    pieno=lambda x,y: 0<=x<W and 0<=y<H and px[x,y][3]>0
    for y in range(H):
        for x in range(W):
            c=px[x,y]
            if c[3]==0: continue
            dv=0
            if not pieno(x+1,y) or not pieno(x,y+1): dv-=0.16      # lato in ombra
            if not pieno(x-1,y) or not pieno(x,y-1): dv+=0.10      # lato in luce
            vic=sum(pieno(x+a,y+b) for a in (-1,0,1) for b in (-1,0,1))-1
            if vic>=7: dv-=0.08                                     # dentro al ciuffo: occlusione
            dv-=0.22*max(0,(y/H)-0.55)                              # verso terra più scuro
            if (x+y)%2==0 and -0.2<dv<-0.05: dv-=0.04               # mezza sfumatura a scacchi sui passaggi
            po[x,y]=sposta(c,dv)
    return out
T={'ocotillo (sopra e sotto)':('1A.png',True),'agave':('2A.png',False),'agave fiorita':('2B.png',False),'ciclamino':('4A.png',False),'cisto':('6A.png',False),'iris':('8B.png',False)}
S=7; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(len(T)*(2*Wd+30)+10,2*Wd+44),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,(fn,alto)) in enumerate(T.items()):
    im=Image.open(fn).convert('RGBA'); nuovo=ombreggia(im)
    nuovo.save('o_'+fn)
    x=10+k*(2*Wd+30)
    for j,ii in enumerate((im,nuovo)):
        h=2*Wd if alto else Wd
        t=ii.resize((Wd,h),Image.NEAREST); out.paste(t,(x+j*(Wd+6),5+(0 if alto else Wd)),t)
    d.text((x,2*Wd+12),n,fill=(240,240,240),font=f); d.text((x,2*Wd+27),'prima           con le ombre',fill=(185,185,195),font=f)
out.save('/home/claude/doc_img/ombre_piante.png')
