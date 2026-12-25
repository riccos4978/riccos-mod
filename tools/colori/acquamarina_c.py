"""Smaltata acqua marina, mosaico di vetro di mare con le sfumature: ogni tessera ha il bordo chiaro in alto a sinistra,
l'ombra in basso a destra e un riflesso; le fughe sono scure."""
import sys, random, colorsys; sys.path.insert(0,'.')
from PIL import Image
import acquamarina_smalto as A
def tono(c,dv,ds=0):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c]); return tuple(int(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s+ds)),max(0,min(1,v+dv))))
def mosaico_sfumato():
    m=A.mosaico(); pal=A.PAL
    r=random.Random(7); pts=[(r.random()*16,r.random()*16,r.choice('1223')) for _ in range(14)]
    def tessera(x,y):
        return min(range(len(pts)),key=lambda i:min(abs(x+.5-pts[i][0]),16-abs(x+.5-pts[i][0]))**2+min(abs(y+.5-pts[i][1]),16-abs(y+.5-pts[i][1]))**2)
    im=Image.new('RGB',(16,16)); g=lambda x,y:m[y%16][x%16]
    visti=set()
    for y in range(16):
        for x in range(16):
            c=g(x,y)
            if c=='0':
                # fuga: un po' più chiara dove tocca il vetro chiaro, come la luce che passa
                im.putpixel((x,y),pal[0] if '3' not in (g(x+1,y),g(x,y+1)) else tono(pal[0],0.06)); continue
            base=pal[int(c)]
            col=base
            if g(x,y-1)=='0' or g(x-1,y)=='0': col=tono(base,0.10,-0.08)      # luce sul bordo alto e sinistro
            elif g(x,y+1)=='0' or g(x+1,y)=='0': col=tono(base,-0.14,0.06)    # ombra sul bordo basso e destro
            t=tessera(x,y)
            if t not in visti and g(x,y-1)!='0' and g(x-1,y)!='0' and g(x+1,y)!='0' and g(x,y+1)!='0':
                col=(240,252,248); visti.add(t)                                 # un riflesso per tessera
            im.putpixel((x,y),col)
    return im
if __name__=='__main__':
    from PIL import ImageDraw, ImageFont
    W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
    opz=[('C con le sfumature',mosaico_sfumato()),('C prima',A.da_mappa(A.mosaico()))]
    out=Image.new('RGB',(2*(2*W+50)+30,W+80),(40,38,48)); d=ImageDraw.Draw(out)
    for i,(n,im) in enumerate(opz):
        x=30+i*(2*W+50); d.text((x,10),n,font=f,fill=(240,240,240))
        out.paste(im.resize((W,W),0),(x,40)); out.paste(A.girandola(im).resize((W,W),0),(x+W+10,40))
    out.save('/mnt/user-data/outputs/smaltata_acquamarina.png')
