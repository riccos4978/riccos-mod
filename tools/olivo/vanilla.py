"""Set dell'ulivo rifatto ricolorando le texture vanilla con scale di colore lunghe (tante sfumature, guida di Riccardo:
scuri più saturi e un po' più caldi, chiari meno saturi)."""
import colorsys,os,random
from PIL import Image
V='/home/claude/jar264/assets/minecraft/textures/'
O='/tmp/olivo2/out/'; os.makedirs(O,exist_ok=True)
lum=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
def hsv(c): return colorsys.rgb_to_hsv(*[v/255 for v in c])
def scala(scuro,chiaro):
    """t 0..1 -> colore: tinta, saturazione e valore interpolati (gli scuri restano più saturi)"""
    h0,s0,v0=hsv(scuro); h1,s1,v1=hsv(chiaro)
    def f(t):
        t=max(0,min(1,t))
        h=h0+(h1-h0)*t; s=s0+(s1-s0)*(t**0.8); v=v0+(v1-v0)*t
        return tuple(int(round(x*255)) for x in colorsys.hsv_to_rgb(h,s,v))
    return f
LEGNO=scala((86,54,30),(238,214,168))      # legno d'ulivo chiaro, venature calde
CORTECCIA=scala((44,40,33),(176,170,148))   # corteccia grigio-argento, scuri più caldi
FOGLIE=scala((30,48,30),(188,204,160))      # verde argentato
def ricolora(src,f,out,maschera=None,lmin=None,lmax=None):
    im=Image.open(V+src).convert('RGBA'); p=im.load(); W,H=im.size
    cols=sorted({p[x,y][:3] for y in range(H) for x in range(W) if p[x,y][3]},key=lum)
    if maschera: cols=[c for c in cols if maschera(c)]
    L=[lum(c) for c in cols]; a=min(L) if lmin is None else lmin; b=max(L) if lmax is None else lmax
    sp=SPAN.get(f,(0,1))
    for y in range(H):
        for x in range(W):
            c=p[x,y]
            if not c[3] or (maschera and not maschera(c[:3])): continue
            t=(lum(c[:3])-a)/max(1,b-a); p[x,y]=f(sp[0]+(sp[1]-sp[0])*t)+(c[3],)
    os.makedirs(os.path.dirname(O+out),exist_ok=True); im.save(O+out); return im
SPAN={}
SPAN_F=None
grigio=lambda c: hsv(c)[1]<0.16           # ferro, chiodi: restano com'è
legno_m=lambda c: not grigio(c)
ricolora('block/oak_planks.png',LEGNO,'block/olive_planks.png',lmin=38,lmax=190)
ricolora('block/stripped_oak_log.png',LEGNO,'block/stripped_olive_log.png')
ricolora('block/stripped_oak_log_top.png',LEGNO,'block/stripped_olive_log_top.png',lmin=38,lmax=190)
ricolora('block/oak_log.png',CORTECCIA,'block/olive_log.png')
# cima del tronco: anelli col legno, bordo di corteccia
top=Image.open(V+'block/oak_log_top.png').convert('RGBA'); tp=top.load()
ref=Image.open(V+'block/oak_log.png').convert('RGBA'); corte={c[:3] for c in ref.getdata()}
cl=sorted({tp[x,y][:3] for y in range(16) for x in range(16)},key=lum)
lc=[lum(c) for c in cl if c in corte] or [0,1]; lw=[lum(c) for c in cl if c not in corte]
for y in range(16):
    for x in range(16):
        c=tp[x,y][:3]
        if c in corte: tp[x,y]=CORTECCIA((lum(c)-min(lc))/max(1,max(lc)-min(lc)))+(255,)
        else: tp[x,y]=LEGNO((lum(c)-min(lw))/max(1,max(lw)-min(lw)))+(255,)
top.save(O+'block/olive_log_top.png')
# foglie: le vanilla sono grigie (le colora il bioma), qui le coloro io col verde argentato
SPAN[FOGLIE]=(0.12,0.78)
ricolora('block/oak_leaves.png',FOGLIE,'block/olive_leaves.png')
# foglie con le olive: olive nere e verdi 2x2 (luce in alto a sinistra, scuro in basso a destra)
fl=Image.open(O+'block/olive_leaves.png').convert('RGBA'); q=fl.load()
NERA={'h':(150,118,160),'b':(92,52,100),'o':(46,24,54)}; VERDE={'h':(206,212,130),'b':(152,162,72),'o':(92,102,36)}
for x0,y0,P in [(1,2,NERA),(6,0,VERDE),(11,3,NERA),(3,8,VERDE),(8,6,NERA),(13,9,NERA),(1,13,NERA),(9,12,VERDE),(5,4,NERA)]:
    for dy,row in enumerate(['hb','bo']):
        for dx,ch in enumerate(row): q[(x0+dx)%16,(y0+dy)%16]=P[ch]+(255,)
fl.save(O+'block/fruiting_olive_leaves.png')
# alberello: quello della quercia, foglie argentate e stelo di corteccia
sap=Image.open(V+'block/oak_sapling.png').convert('RGBA'); sp=sap.load()
cs=sorted({sp[x,y][:3] for y in range(16) for x in range(16) if sp[x,y][3]},key=lum)
verde=lambda c: c[1]>c[0]+8
lv=[lum(c) for c in cs if verde(c)]; lt=[lum(c) for c in cs if not verde(c)]
for y in range(16):
    for x in range(16):
        c=sp[x,y]
        if not c[3]: continue
        if verde(c[:3]): sp[x,y]=FOGLIE((lum(c[:3])-min(lv))/max(1,max(lv)-min(lv))*0.9+0.08)+(c[3],)
        else: sp[x,y]=CORTECCIA((lum(c[:3])-min(lt))/max(1,max(lt)-min(lt))*0.8)+(c[3],)
sap.save(O+'block/olive_sapling.png')
# porte, botola, cartelli, barche, mensola: le vanilla della quercia (ferro escluso)
for a,b in [('block/oak_door_top.png','block/olive_door_top.png'),('block/oak_door_bottom.png','block/olive_door_bottom.png'),
            ('block/oak_trapdoor.png','block/olive_trapdoor.png'),('item/oak_door.png','item/olive_door.png'),
            ('item/oak_sign.png','item/olive_sign.png'),('item/oak_hanging_sign.png','item/olive_hanging_sign.png'),
            ('item/oak_boat.png','item/olive_boat.png'),('item/oak_chest_boat.png','item/olive_chest_boat.png'),
            ('block/oak_shelf.png','block/olive_shelf.png'),
            ('block/oak_sign.png','minecraft/block/olive_sign.png'),('block/oak_hanging_sign.png','minecraft/block/olive_hanging_sign.png'),
            ('gui/signs/oak.png','minecraft/gui/signs/olive.png'),('gui/hanging_signs/oak.png','minecraft/gui/hanging_signs/olive.png'),
            ('entity/boat/oak.png','entity/boat/olive.png'),('entity/chest_boat/oak.png','entity/chest_boat/olive.png')]:
    ricolora(a,LEGNO,b,maschera=legno_m,lmin=38,lmax=190)
print('ok')
