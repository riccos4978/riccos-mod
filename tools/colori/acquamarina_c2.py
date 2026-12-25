"""Mosaico di vetro di mare, versione rifinita: sfumatura diagonale dentro ogni tessera, tessere leggermente più verdi o più blu,
riflesso solo sulle tessere grandi, fughe con il lato in ombra più scuro."""
import sys, random, colorsys; sys.path.insert(0,'.')
from PIL import Image
import acquamarina_smalto as A
def hsvt(c,dh=0,ds=0,dv=0):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c]); return tuple(int(a*255) for a in colorsys.hsv_to_rgb((h+dh)%1,max(0,min(1,s+ds)),max(0,min(1,v+dv))))
def fai():
    m=A.mosaico(); pal=A.PAL
    r=random.Random(7); pts=[(r.random()*16,r.random()*16,r.choice('1223')) for _ in range(14)]
    def dist(i,x,y): return min(abs(x+.5-pts[i][0]),16-abs(x+.5-pts[i][0]))**2+min(abs(y+.5-pts[i][1]),16-abs(y+.5-pts[i][1]))**2
    tess=[[min(range(len(pts)),key=lambda i:dist(i,x,y)) for x in range(16)] for y in range(16)]
    g=lambda x,y:m[y%16][x%16]
    rr=random.Random(3); tinta={i:rr.choice((-0.025,0,0.025)) for i in range(len(pts))}   # vetri un po' più verdi o più blu
    area={}
    for y in range(16):
        for x in range(16):
            if g(x,y)!='0': area.setdefault(tess[y][x],[]).append((x,y))
    im=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16):
            c=g(x,y)
            if c=='0':
                # fuga: più scura sotto e a destra delle tessere (ombra), un filo più chiara sopra e a sinistra
                col=pal[0]
                if g(x,y-1)!='0' or g(x-1,y)!='0': col=hsvt(pal[0],dv=-0.06)
                elif g(x,y+1)!='0' or g(x+1,y)!='0': col=hsvt(pal[0],dv=0.05)
                im.putpixel((x,y),col); continue
            t=tess[y][x]; base=hsvt(pal[int(c)],dh=tinta[t])
            px=area[t]; x0=min(p[0] for p in px); y0=min(p[1] for p in px); x1=max(p[0] for p in px); y1=max(p[1] for p in px)
            k=((x-x0)/max(1,x1-x0)+(y-y0)/max(1,y1-y0))/2          # 0 in alto a sinistra, 1 in basso a destra
            col=hsvt(base,ds=-0.06+0.12*k,dv=0.08-0.16*k)
            if g(x,y-1)=='0' or g(x-1,y)=='0': col=hsvt(col,ds=-0.06,dv=0.07)
            elif g(x,y+1)=='0' or g(x+1,y)=='0': col=hsvt(col,ds=0.05,dv=-0.08)
            im.putpixel((x,y),col)
    # riflesso: solo sulle tessere grandi, due pixel in diagonale vicino all'angolo in alto a sinistra
    for t,px in area.items():
        if len(px)<14: continue
        dentro=[p for p in px if all(g(p[0]+dx,p[1]+dy)!='0' for dx,dy in ((0,-1),(-1,0),(1,0),(0,1)))]
        if not dentro: continue
        p=min(dentro,key=lambda q:q[0]+q[1])
        im.putpixel(p,(238,252,248))
        q=(p[0]+1,p[1]+1)
        if q in dentro: im.putpixel(q,hsvt(im.getpixel(q),ds=-0.1,dv=0.1))
    return im
if __name__=='__main__':
    sys.path.insert(0,'.')
    import acquamarina_c as B
    from PIL import ImageDraw, ImageFont
    W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
    opz=[('C rifinita',fai()),('C con le sfumature (prima)',B.mosaico_sfumato())]
    out=Image.new('RGB',(2*(2*W+50)+30,W+80),(40,38,48)); d=ImageDraw.Draw(out)
    for i,(n,im) in enumerate(opz):
        x=30+i*(2*W+50); d.text((x,10),n,font=f,fill=(240,240,240))
        out.paste(im.resize((W,W),0),(x,40)); out.paste(A.girandola(im).resize((W,W),0),(x+W+10,40))
    out.save('/mnt/user-data/outputs/smaltata_acquamarina.png')
