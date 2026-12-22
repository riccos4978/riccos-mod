from PIL import Image
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def rimappa(forma,colori,out):
    f=Image.open(forma).convert('RGBA'); c=Image.open(colori).convert('RGBA').crop((0,0,16,16))
    fc=sorted({f.getpixel((x,y))[:3] for x in range(16) for y in range(16) if f.getpixel((x,y))[3]},key=lum)
    cs=sorted([c.getpixel((x,y))[:3] for x in range(16) for y in range(16) if c.getpixel((x,y))[3]],key=lum)
    n=len(fc); pal={fc[i]: cs[int((i+0.5)/n*(len(cs)-1))] for i in range(n)}
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            p=f.getpixel((x,y))
            if p[3]: im.putpixel((x,y),pal[p[:3]]+(255,))
    im.save(out)
import sys
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
for n in ('olive_leaves','fruiting_olive_leaves','olive_log','olive_log_top','stripped_olive_log','stripped_olive_log_top'):
    rimappa(f'/tmp/mano/{n}.png',B+n+'.png',f'/tmp/mano/B_{n}.png')

def pal_da(colori,fc,zona):
    c=Image.open(colori).convert('RGBA').crop((0,0,16,16))
    cs=sorted([c.getpixel((x,y))[:3] for x in range(16) for y in range(16) if c.getpixel((x,y))[3] and zona(x,y)],key=lum)
    n=len(fc); return {fc[i]: cs[int(i/(max(1,n-1))*(len(cs)-1)*0.97+len(cs)*0.015)] for i in range(n)}
def rimappa2(forma,colori,out,bordo=False):
    f=Image.open(forma).convert('RGBA')
    dentro=lambda x,y: 1<x<14 and 1<y<14
    fuori=lambda x,y: x in(0,15) or y in(0,15)
    fi=sorted({f.getpixel((x,y))[:3] for x in range(16) for y in range(16) if f.getpixel((x,y))[3] and (not bordo or not fuori(x,y))},key=lum)
    Pi=pal_da(colori,fi,dentro if bordo else (lambda x,y:True))
    if bordo:
        fb=sorted({f.getpixel((x,y))[:3] for x in range(16) for y in range(16) if fuori(x,y)},key=lum); Pb=pal_da(colori,fb,fuori)
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            p=f.getpixel((x,y))
            if p[3]: im.putpixel((x,y),((Pb if bordo and fuori(x,y) else Pi)[p[:3]])+(255,))
    im.save(out)
for n,b in (('olive_leaves',0),('fruiting_olive_leaves',0),('olive_log_top',1),('stripped_olive_log_top',1)):
    rimappa2(f'/tmp/mano/{n}.png',B+n+'.png',f'/tmp/mano/B_{n}.png',b)
