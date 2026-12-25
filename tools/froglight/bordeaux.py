import sys; sys.path.insert(0,'.')
import froglight as F, colorsys, numpy as np, math
from PIL import Image, ImageDraw, ImageFont
def ricolora2(src,bordo,centro):
    """bordo = colore dei bordi scuri, centro = colore della parte che fa luce; in mezzo sfuma secondo la luminosità"""
    a=np.array(Image.open(src).convert('RGBA')).astype(float)/255
    lum=a[:,:,:3].mean(axis=2); m=a[:,:,3]>0
    lo,hi=np.percentile(lum[m],5),np.percentile(lum[m],95)
    b=np.array(bordo)/255; c=np.array(centro)/255; out=a.copy()
    for y in range(a.shape[0]):
        for x in range(a.shape[1]):
            if not m[y,x]: continue
            t=min(1,max(0,(lum[y,x]-lo)/max(0.01,hi-lo)))
            w=t**1.8; out[y,x,:3]=b*(1-w)+c*w
    return Image.fromarray((out*255).astype(np.uint8),'RGBA')
src=F.FONTE['bordeaux']
opz={'A vino, centro rosa':((92,12,36),(226,130,150)),'B vino, centro caldo':((84,10,30),(236,150,120)),'C acceso':((130,18,52),(246,116,146))}
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
    S=96; out=Image.new('RGB',(4*(2*S+40)+30,S+70),(40,40,46)); d=ImageDraw.Draw(out)
    voci=[('prima',{l:F.ricolora(src.format(l),F.OBIETTIVO['bordeaux']) for l in ('side','top')})]+[(n,{l:ricolora2(src.format(l),*v) for l in ('side','top')}) for n,v in opz.items()]
    for i,(n,t) in enumerate(voci):
        x=30+i*(2*S+40); d.text((x,10),n,font=f,fill=(240,240,240))
        for j,l in enumerate(('side','top')): out.paste(t[l].convert('RGB').resize((S,S),0),(x+j*(S+4),36))
    out.save('/mnt/user-data/outputs/luce_di_rana_bordeaux.png')
