"""Muschio lime per la faggeta: la struttura del muschio vanilla ricolorata con una rampa verde chiaro tendente al lime
(scuri più saturi, chiari meno saturi, come nella guida). Due proposte di tono."""
from PIL import Image, ImageDraw, ImageFont
import colorsys, bisect
V='/home/claude/jar264/assets/minecraft/textures/block/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
def rampa(h,n,ss,sc,v0,v1,caldo=0.0):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
src=Image.open(V+'moss_block.png').convert('RGB')
ls=sorted(L(p) for p in src.get_flattened_data())
def ric(R):
    out=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16):
            l=L(src.getpixel((x,y))); q=(bisect.bisect_left(ls,l)+bisect.bisect_right(ls,l))/2/256
            out.putpixel((x,y),R[min(len(R)-1,int(q*len(R)))])
    return out
A=ric(rampa(0.215,9,0.85,0.45,0.38,0.92,caldo=0.03))   # 1: lime chiaro
B=ric(rampa(0.235,9,0.80,0.40,0.34,0.88,caldo=0.03))   # 2: un po' più verde
A.save('lime_moss_1.png'); B.save('lime_moss_2.png')
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(4*(W+20)+3*(W//3)*3+40,W+50),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate((('muschio vanilla',src),('1 lime chiaro',A),('2 lime più verde',B))):
    x=10+i*(W+20); out.paste(im.resize((W,W),0),(x,10)); d.text((x,W+16),n,fill=(255,220,120) if i else (180,180,180),font=f)
# pavimento misto: erba, muschio vanilla e lime 1 a chiazze
g=Image.open(V+'grass_block_top.png').convert('RGB').crop((0,0,16,16))
gr=Image.new('RGB',(16,16))
for y in range(16):
    for x in range(16):
        v=g.getpixel((x,y))[0]; gr.putpixel((x,y),(int(v*0.55),int(v*0.78),int(v*0.35)))
x0=10+3*(W+20); m=[[0,0,1,1,0],[0,1,1,1,0],[2,1,1,0,0],[2,2,0,0,0],[0,2,0,0,0]]
for yy,row in enumerate(m):
    for xx,c in enumerate(row): out.paste([gr,A,src][c].resize((W//3+6,W//3+6),0) if False else [gr,A,src][c].resize((22,22),0),(x0+xx*22,10+yy*22))
d.text((x0,W+16),'a terra: erba, lime, vanilla',fill=(180,180,180),font=f)
out.save('/home/claude/doc_img/muschio_lime.png')
