"""Gemme nuove per i geodi e le caverne di cristallo: rubino, topazio, acquamarina, opale.
Struttura presa dallo zaffiro della mod (blocco, germogliante, tre gemme, grappolo, frammento) e ricolorata
con una rampa per gemma: scuri più saturi, chiari meno saturi, la luce resta dove era nello zaffiro."""
from PIL import Image, ImageDraw, ImageFont
import colorsys, bisect
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
def rampa(h,n,ss,sc,v0,v1,caldo=0.0):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
GEMME={'ruby':('rubino',rampa(0.985,12,0.95,0.38,0.20,1.0,caldo=-0.02)),
       'topaz':('topazio',rampa(0.085,12,1.0,0.45,0.42,1.0,caldo=-0.03)),
       'aquamarine':('acquamarina',rampa(0.49,12,0.85,0.25,0.22,1.0,caldo=0.03)),
       'opal':('opale',rampa(0.62,12,0.30,0.06,0.45,1.0,caldo=0.30))}   # opale: quasi bianco, i toni scuri virano al lilla
PEZZI=[('block','{g}_block','block/sapphire_block'),('germogliante','budding_{g}','block/budding_sapphire'),
       ('gemma piccola','small_{g}_bud','block/small_sapphire_bud'),('gemma media','medium_{g}_bud','block/medium_sapphire_bud'),
       ('gemma grande','large_{g}_bud','block/large_sapphire_bud'),('grappolo','{g}_cluster','block/sapphire_cluster'),('frammento','{g}_shard','item/sapphire_shard')]
def ric(path,R):
    im=Image.open(T+path+'.png').convert('RGBA'); px=im.load()
    ls=sorted(L(px[x,y][:3]) for y in range(im.height) for x in range(im.width) if px[x,y][3])
    out=im.copy(); q=out.load()
    for y in range(im.height):
        for x in range(im.width):
            p=px[x,y]
            if p[3]:
                l=L(p[:3]); k=(bisect.bisect_left(ls,l)+bisect.bisect_right(ls,l))/2/len(ls)
                q[x,y]=R[min(len(R)-1,int(k*len(R)))]+(p[3],)
    return out
W=80; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(130+len(PEZZI)*(W+16),(len(GEMME)+1)*(W+34)+10),(40,38,48)); d=ImageDraw.Draw(out)
righe=[('zaffiro (c\'è già)',None)]+[(v[0],k) for k,v in GEMME.items()]
n=1
for r,(nome,g) in enumerate(righe):
    y=8+r*(W+34); d.text((10,y+W//2-8),nome,fill=(255,255,255) if g else (170,170,170),font=fb)
    for i,(lab,fn,src) in enumerate(PEZZI):
        im=Image.open(T+src+'.png').convert('RGBA') if g is None else ric(src,GEMME[g][1])
        if g: im.save(fn.format(g=g)+'.png')
        x=130+i*(W+16); bg=Image.new('RGBA',im.size,(40,38,48,255)); bg.alpha_composite(im)
        out.paste(bg.convert('RGB').resize((W,W),0),(x,y))
        d.text((x,y+W+4),(f'{n} ' if g else '')+lab,fill=(255,220,120) if g else (170,170,170),font=f); n+=1 if g else 0
out.save('/home/claude/doc_img/gemme_nuove.png')
