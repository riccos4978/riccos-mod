"""Mosaico di vetro di mare, terza passata: vetro smerigliato (qualche pixel più chiaro dentro le tessere, uno su dieci),
sfumatura più decisa, angolo in basso a destra più scuro, qualche granello di sabbia nelle fughe."""
import sys, random; sys.path.insert(0,'.')
from PIL import Image
import acquamarina_smalto as A, acquamarina_c2 as C
def fai():
    im=C.fai(); m=A.mosaico(); g=lambda x,y:m[y%16][x%16]
    r=random.Random(11)
    for y in range(16):
        for x in range(16):
            c=im.getpixel((x,y))
            if g(x,y)=='0':
                if r.random()<0.07 and (g(x+1,y)!='0' or g(x,y+1)!='0'): im.putpixel((x,y),(120,128,104))   # sabbia nelle fughe
                continue
            if c==(238,252,248): continue
            # sfumatura più decisa: ancora un po' di luce in alto a sinistra e d'ombra in basso a destra
            su=g(x,y-1)=='0' or g(x-1,y)=='0'; giu=g(x,y+1)=='0' or g(x+1,y)=='0'
            if su and not giu: c=C.hsvt(c,ds=-0.03,dv=0.04)
            if giu and (g(x+1,y)=='0' and g(x,y+1)=='0'): c=C.hsvt(c,ds=0.06,dv=-0.12)     # angolo in ombra
            elif giu: c=C.hsvt(c,dv=-0.03)
            # vetro smerigliato: un pixel su dieci un filo più chiaro e meno saturo
            if not su and not giu and r.random()<0.1: c=C.hsvt(c,ds=-0.08,dv=0.06)
            im.putpixel((x,y),c)
    return im
if __name__=='__main__':
    from PIL import ImageDraw, ImageFont
    W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
    opz=[('C migliorata',fai()),('C rifinita (prima)',C.fai())]
    out=Image.new('RGB',(2*(2*W+50)+30,W+80),(40,38,48)); d=ImageDraw.Draw(out)
    for i,(n,im) in enumerate(opz):
        x=30+i*(2*W+50); d.text((x,10),n,font=f,fill=(240,240,240))
        out.paste(im.resize((W,W),0),(x,40)); out.paste(A.girandola(im).resize((W,W),0),(x+W+10,40))
    out.save('/mnt/user-data/outputs/smaltata_acquamarina.png')
