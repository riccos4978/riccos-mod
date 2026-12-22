from PIL import Image
import colorsys, random
V=Image.open('/home/claude/jar264/assets/minecraft/textures/block/oak_log_top.png').convert('RGB')
cs=sorted({V.getpixel((x,y)) for x in range(16) for y in range(16)},key=sum)
idx=[[cs.index(V.getpixel((x,y))) for x in range(16)] for y in range(16)]
def rampa(h,n,sat_scuro,sat_chiaro,v0,v1):
    # guida: scuri più saturi, chiari meno saturi
    out=[]
    for i in range(n):
        t=i/(n-1); s=sat_scuro+(sat_chiaro-sat_scuro)*t; v=v0+(v1-v0)*t; hh=h+0.02*(1-t)  # scuri leggermente più caldi
        out.append(tuple(int(c*255) for c in colorsys.hsv_to_rgb(hh,s,v)))
    return out
LEGNO=rampa(0.085,9,0.62,0.26,0.34,0.90)
CORT =rampa(0.10,4,0.30,0.14,0.18,0.52)
random.seed(7)
def fai(cort,out):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            i=idx[y][x]; bordo=x in(0,15) or y in(0,15)
            if bordo:
                c=(CORT if cort else LEGNO[2:6])[min(3,i)]
            else:
                # sporco: a volte il tono sborda in quello vicino
                j=i+(random.choice((-1,1)) if random.random()<0.12 else 0)
                c=LEGNO[max(0,min(8,j))]
            im.putpixel((x,y),c+(255,))
    # crepa radiale dal centro, scura e satura
    for (x,y) in ((8,6),(9,5),(10,4),(10,3)): im.putpixel((x,y),LEGNO[0]+(255,))
    im.save(out)
fai(True,'C_olive_log_top.png'); fai(False,'C_stripped_olive_log_top.png')
print(LEGNO)
