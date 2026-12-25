"""Regali di Natale: chest di rame (4 stadi), ender chest e scatole di shulker incartate come pacchetti.
Le chest partono dalla chest di Natale vanilla, con la carta ricolorata nel colore del rame/dell'ender;
le shulker partono dalla loro texture con un nastro e un fiocco sopra."""
import colorsys, numpy as np
from PIL import Image
C='/home/claude/jar264/assets/minecraft/textures/entity/chest/'
SH='/home/claude/jar264/assets/minecraft/textures/entity/shulker/'
def media(p):
    a=np.array(Image.open(p).convert('RGBA')).reshape(-1,4); a=a[a[:,3]>0][:,:3]
    l=a.mean(axis=1); a=a[(l>np.percentile(l,40))&(l<np.percentile(l,90))]
    return a.mean(axis=0)/255
def carta(im, rgb, nastro=None):
    """ricolora la carta rossa nel colore rgb (stessa luce), e se serve il nastro giallo nel colore nastro"""
    a=np.array(im.convert('RGBA')).astype(float)/255
    th,ts,tv=colorsys.rgb_to_hsv(*rgb)
    rif_v=0.62
    for y in range(a.shape[0]):
        for x in range(a.shape[1]):
            r,g,b,al=a[y,x]
            if al==0: continue
            h,s,v=colorsys.rgb_to_hsv(r,g,b)
            if s>0.35 and (h<0.05 or h>0.93):   # carta rossa
                nv=min(1,v*tv/rif_v); ns=min(1,ts*(0.85+0.3*(1-v)))
                a[y,x,:3]=colorsys.hsv_to_rgb(th,ns,nv)
            elif nastro is not None and s>0.2 and 0.08<h<0.2:  # nastro giallo
                nh,ns2,nv2=colorsys.rgb_to_hsv(*nastro)
                a[y,x,:3]=colorsys.hsv_to_rgb(nh,ns2,min(1,v*nv2/0.95))
    return Image.fromarray((a*255).astype(np.uint8),'RGBA')
STADI={'copper':'copper','copper_exposed':'copper_exposed','copper_weathered':'copper_weathered','copper_oxidized':'copper_oxidized'}
def chest_regali():
    out={}
    for st in STADI:
        rgb=media(C+st+'.png')
        for suf in ('','_left','_right'):
            out[f'christmas_{st}{suf}']=carta(Image.open(C+f'christmas{suf}.png'),rgb)
    # ender: carta verde-petrolio scuro dell'ender, nastro viola
    out['christmas_ender']=carta(Image.open(C+'christmas.png'),(0.10,0.36,0.34),nastro=(0.62,0.36,0.86))
    return out
# ---- shulker: nastro a croce sul coperchio e sui fianchi, fiocco sopra ----
def nastro_per(colore):
    return (0.85,0.14,0.14) if colore in ('yellow','orange','ochre','lime') else (0.98,0.80,0.20)
def shulker_regalo(colore, src):
    im=Image.open(src).convert('RGBA'); a=np.array(im).astype(float)/255
    nr=np.array(nastro_per(colore)); scuro=nr*0.62; chiaro=np.minimum(1,nr*1.18+0.05)
    def metti(x,y,c):
        if a[y,x,3]>0: a[y,x,:3]=c
    # coperchio: sopra (16..31, 0..15) croce; fianchi (righe 16..27) e base (righe 44..51) banda verticale al centro di ogni lato
    for y in range(0,16):
        metti(23,y,chiaro); metti(24,y,nr)
    for x in range(16,32):
        metti(x,7,chiaro); metti(x,8,nr)
    for lato in range(4):
        cx=lato*16+7
        for y in list(range(16,28))+list(range(44,52)):
            metti(cx,y,chiaro if lato<2 else nr); metti(cx+1,y,nr if lato<2 else scuro)
    # fiocco al centro del coperchio
    for (x,y,c) in [(21,6,nr),(22,5,chiaro),(22,6,chiaro),(22,7,nr),(25,5,chiaro),(25,6,chiaro),(25,7,nr),(26,6,scuro),(23,7,scuro),(24,7,scuro),(23,8,scuro),(24,8,scuro)]:
        metti(x,y,c)
    return Image.fromarray((a*255).astype(np.uint8),'RGBA')
COLORI=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']
NUOVI=['bordeaux','coral','sage','ochre','lilac','aquamarine','forest','cream','teal','mauve']
def shulker_regali():
    out={'shulker_gift':shulker_regalo('', SH+'shulker.png')}
    for c in COLORI: out[f'shulker_gift_{c}']=shulker_regalo(c, SH+f'shulker_{c}.png')
    for c in NUOVI: out[f'shulker_gift_{c}']=shulker_regalo(c, f'/home/claude/riccos-mod/src/main/resources/assets/minecraft/textures/entity/shulker/shulker_{c}.png')
    return out
