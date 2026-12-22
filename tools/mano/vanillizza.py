from PIL import Image
import colorsys, random
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def tavolozza(ref, filtro=lambda c: True):
    t=Image.open(ref).convert('RGBA')
    return sorted([t.getpixel((x,y))[:3] for y in range(t.height) for x in range(t.width) if t.getpixel((x,y))[3] and filtro(t.getpixel((x,y))[:3])],key=lum)
def adatta(im, pal, quali=None, tinta=None, seed=0, rumore=0):
    """Ogni pixel (di 'quali') prende il colore di pal con lo stesso rango di luminosità."""
    rnd=random.Random(seed); w,h=im.size
    px=[(x,y) for y in range(h) for x in range(w) if im.getpixel((x,y))[3] and (quali is None or quali(im.getpixel((x,y))[:3]))]
    px.sort(key=lambda p:(lum(im.getpixel(p)[:3]), rnd.random()))
    out=im.copy()
    for i,p in enumerate(px):
        c=pal[min(len(pal)-1,int(i/len(px)*len(pal)))]
        if tinta:
            hh,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c]); h2,s2,_=colorsys.rgb_to_hsv(*[q/255 for q in tinta]); c=tuple(int(q*255) for q in colorsys.hsv_to_rgb(h2,min(1,s*0.6+s2*0.4),v))
        if rumore: k=rnd.randint(-rumore,rumore); c=tuple(max(0,min(255,q+k)) for q in c)
        out.putpixel(p,c+(im.getpixel(p)[3],))
    return out
