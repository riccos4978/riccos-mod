from PIL import Image, ImageDraw, ImageFont
import colorsys
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
base=Image.open(M+'palo_verde_leaves.png').convert('RGBA')
Y=[(150,104,20),(214,160,30),(242,200,52),(255,232,120)]   # ombra, base, luce, riflesso
def fiore(im,x,y,forma):
    # piccoli grappoli: luce in alto a sinistra, ombra in basso a destra
    pts={'croce':[(0,-1,2),(-1,0,2),(0,0,3),(1,0,1),(0,1,0)],
         'tre':[(0,0,3),(1,0,2),(0,1,1),(1,1,0)],
         'uno':[(0,0,2),(1,1,0)],
         'grappolo':[(0,0,3),(1,0,2),(-1,1,2),(0,1,1),(1,1,1),(0,2,0)]}[forma]
    for (a,b,t) in pts:
        X,Yy=(x+a)%16,(y+b)%16
        if im.getpixel((X,Yy))[3]>0 or t<2: im.putpixel((X,Yy),Y[t]+(255,))
def versione(lista):
    im=base.copy()
    for (x,y,f) in lista: fiore(im,x,y,f)
    return im
A=versione([(2,2,'croce'),(9,1,'tre'),(13,5,'uno'),(5,7,'grappolo'),(11,9,'croce'),(1,12,'tre'),(7,13,'uno'),(14,13,'tre')])
B=versione([(3,1,'grappolo'),(10,3,'grappolo'),(1,8,'croce'),(7,8,'grappolo'),(13,10,'croce'),(4,13,'grappolo'),(11,14,'tre')])
A.save('palo_verde_flowering_leaves_A.png'); B.save('palo_verde_flowering_leaves_B.png')
S=8; W=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
out=Image.new('RGB',(3*(2*W+30)+20,W+50),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,im) in enumerate((('foglie di adesso',base),('A  fiori sparsi',A),('B  grappoli più fitti',B))):
    x=15+k*(2*W+30)
    out.paste(im.resize((W,W),Image.NEAREST),(x,10),im.resize((W,W),Image.NEAREST))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    t=t.resize((W,W),Image.NEAREST); out.paste(t,(x+W+6,10),t)
    d.text((x,W+18),n,fill=(240,240,240),font=f)
out.save('/home/claude/doc_img/foglie_fiorite.png')
