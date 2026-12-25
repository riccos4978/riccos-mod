"""Tre idee nuove per la terracotta smaltata acqua marina."""
import sys, math, random; sys.path.insert(0,'.')
from PIL import Image, ImageDraw, ImageFont
PAL=[(16,78,88),(46,150,146),(120,214,198),(214,240,232)]   # 0 scuro, 1 medio, 2 chiaro, 3 schiuma
def da_mappa(m,pal=PAL):
    im=Image.new('RGB',(16,16))
    for y,r in enumerate(m):
        assert len(r)==16,(y,len(r))
        for x,c in enumerate(r): im.putpixel((x,y),pal[int(c)])
    return im
# A: onde a squame (seigaiha): archi concentrici, una fila sì e una no spostata di mezzo arco
def seigaiha():
    m=[]
    for y in range(16):
        r=''
        for x in range(16):
            best=None
            for cy in (4,8,12,16,20):
                off=4 if (cy//4)%2 else 0
                for cx in range(-8,32,8):
                    d=math.hypot(x+0.5-(cx+off),y+0.5-cy)
                    if y+0.5<=cy and d<=4.6 and (best is None or cy>best[0]): best=(cy,d)
            d=best[1] if best else 9
            r+='0' if d>3.8 else '3' if d>2.9 else '1' if d>1.9 else '2' if d>0.9 else '1'
        m.append(r)
    return m
# B: stella marina e conchiglia sulla sabbia bagnata, con bollicine
STELLA=[
"2222222222222222",
"2222230222222222",
"2222203022222222",
"2222203022222232",
"2000303030002323",
"2033031303302232",
"2203311133022222",
"2220311130222222",
"2203130313022222",
"2030302030302222",
"2303022203030222",
"2222222222222222",
"2223222220000222",
"2232322203333022",
"2223222031313302",
"2222222013131310"]
# C: mosaico di vetro di mare: tessere irregolari di tre toni con le fughe scure
def mosaico():
    r=random.Random(7); pts=[(r.random()*16,r.random()*16,r.choice('1223')) for _ in range(14)]
    m=[]
    for y in range(16):
        s=''
        for x in range(16):
            ds=sorted(((min(abs(x+.5-px),16-abs(x+.5-px))**2+min(abs(y+.5-py),16-abs(y+.5-py))**2)**.5,c) for px,py,c in pts)
            s+='0' if ds[1][0]-ds[0][0]<0.9 else ds[0][1]
        m.append(s)
    return m
def girandola(t):
    o=Image.new('RGB',(32,32)); o.paste(t,(0,0)); o.paste(t.rotate(-90),(16,0)); o.paste(t.rotate(90),(0,16)); o.paste(t.rotate(180),(16,16)); return o
opz=[('A Onde a squame',da_mappa(seigaiha())),('B Stella marina e conchiglia',da_mappa(STELLA)),('C Mosaico di vetro di mare',da_mappa(mosaico()))]
if __name__=='__main__':
    W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
    out=Image.new('RGB',(3*(2*W+50)+30,W+80),(40,38,48)); d=ImageDraw.Draw(out)
    for i,(n,im) in enumerate(opz):
        x=30+i*(2*W+50); d.text((x,10),n,font=f,fill=(240,240,240))
        out.paste(im.resize((W,W),0),(x,40)); out.paste(girandola(im).resize((W,W),0),(x+W+10,40))
        im.save(f'/tmp/aq_{i}.png')
    out.save('/mnt/user-data/outputs/smaltata_acquamarina.png')
