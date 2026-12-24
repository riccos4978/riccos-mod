"""Seconda strada per l'ulivo: la struttura delle foglie d'acacia vanilla (foglioline piccole), ricolorata con la rampa verde-argento dell'ulivo."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
# rampa: scuri più saturi e verdi, chiari quasi argento (guida)
R=[(26,38,24),(40,56,34),(58,76,48),(80,98,64),(106,124,86),(136,152,114),(170,182,150),(204,212,190)]
def ricolora(nome):
    im=Image.open(V+nome+'.png').convert('RGBA').crop((0,0,16,16)); px=im.load()
    ls=[lum(px[x,y]) for y in range(16) for x in range(16) if px[x,y][3]]; lo,hi=min(ls),max(ls)
    for y in range(16):
        for x in range(16):
            if px[x,y][3]: px[x,y]=R[round((lum(px[x,y])-lo)/(hi-lo)*(len(R)-1))]+(255,)
    return im
B=ricolora('acacia_leaves')
O=B.copy()
for (x,y,c) in ((2,1,'v'),(11,2,'g'),(6,5,'v'),(13,8,'v'),(1,10,'g'),(8,11,'v'),(4,13,'v')):
    a,b=((92,62,96),(44,26,46)) if c=='v' else ((170,176,80),(120,130,46))
    for dx,dy,col in ((0,0,a),(1,0,b),(0,1,b),(1,1,b)): O.putpixel((x+dx,y+dy),col+(255,))
B.save('olive_leaves_B.png'); O.save('fruiting_olive_leaves_B.png')
A=Image.open('olive_leaves.png'); AO=Image.open('fruiting_olive_leaves.png')
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=[(Image.open(T+'olive_leaves.png'),'prima'),(A,'A, a mano'),(B,'B, struttura acacia'),(Image.open(T+'fruiting_olive_leaves.png'),'con olive, prima'),(AO,'A con olive'),(O,'B con olive')]
out=Image.new('RGB',(len(v)*(W+14)+20,W+150),(40,38,48)); d=ImageDraw.Draw(out)
for i,(im,et) in enumerate(v):
    x=10+i*(W+14); t=im.convert('RGBA').resize((W,W),0); out.paste((30,30,36),(x,8,x+W,8+W)); out.paste(t,(x,8),t); d.text((x,W+12),et,fill=(230,230,230),font=f)
    # due per due, per vedere la ripetizione
    for k in range(4):
        tt=im.convert('RGBA').resize((40,40),0); xx=x+(k%2)*40; yy=W+32+(k//2)*40; out.paste((30,30,36),(xx,yy,xx+40,yy+40)); out.paste(tt,(xx,yy),tt)
out.save('/home/claude/doc_img/foglie_ulivo.png')
