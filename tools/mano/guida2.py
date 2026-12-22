from PIL import Image
import colorsys, random, math
def rampa(h,n=9,ss=0.85,sc=0.30,v0=0.16,v1=0.92,caldo=0.03):
    # guida: scuri più saturi, chiari meno saturi; la tinta scivola un po' verso il caldo negli scuri
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1, ss+(sc-ss)*i/(n-1), v0+(v1-v0)*i/(n-1))) for i in range(n)]
def ell(cx,cy,ang,rx,ry):
    a=math.radians(ang); c,s=math.cos(a),math.sin(a)
    return {(x,y) for y in range(16) for x in range(16) if (((x-cx)*c+(y-cy)*s)/rx)**2+((-(x-cx)*s+(y-cy)*c)/ry)**2<=1}
def guida(im,mask,R,seed=0):
    """R: 9 toni. 0 secondo scuro (contorno basso), 1 contorno, 2-3 contorno alto (2 chiari), 3..7 interno, 8 riflesso."""
    rnd=random.Random(seed)
    xs=[x for x,_ in mask]; ys=[y for _,y in mask]
    cx=(min(xs)+max(xs))/2; cy=(min(ys)+max(ys))/2; rx=max(1,(max(xs)-min(xs))/2); ry=max(1,(max(ys)-min(ys))/2)
    out={}
    for (x,y) in mask:
        su=(x,y-1) not in mask; giu=(x,y+1) not in mask; sx=(x-1,y) not in mask; dx=(x+1,y) not in mask
        if su or giu or sx or dx:
            if giu or (dx and not su): v=0                        # contorno basso / destro: secondo scuro
            elif su or sx: v=3 if (x+y)%2 else 2                  # contorno alto: 2 toni più chiari
            else: v=1
        else:
            nx=(x-cx)/rx; ny=(y-cy)/ry
            l=-(0.6*nx+0.8*ny)                                    # luce da in alto a sinistra
            v=5+round(1.6*l)
            if (x-(cx-rx*0.45))**2/(rx*0.25+0.5)**2+(y-(cy-ry*0.5))**2/(ry*0.2+0.5)**2<=1: v=8   # riflesso
            v=max(3,min(8,v))
        out[(x,y)]=v
    # sporco: qualche pixel interno prende il tono del vicino
    for (x,y),v in list(out.items()):
        if v>=3 and v<8 and rnd.random()<0.13:
            vic=[out[q] for q in ((x+1,y),(x-1,y),(x,y+1),(x,y-1)) if q in out and out[q]>=3]
            if vic: out[(x,y)]=rnd.choice(vic)
    for (x,y),v in out.items(): im.putpixel((x,y),R[v]+(255,))
    return out
