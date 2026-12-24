"""Foglie d'ulivo nuove: foglioline strette e appuntite, verde-grigio sopra e argento sotto, con i buchi tra i rametti come le foglie vanilla.
Disegnate a mano: ogni foglia è un trattino di 2-3 pixel in diagonale, la luce viene da in alto a sinistra."""
from PIL import Image, ImageDraw, ImageFont
P={'.':None,'O':(30,40,28),'d':(48,62,42),'m':(70,88,58),'b':(96,114,78),'l':(132,148,110),'L':(176,188,160),'s':(196,204,186),'t':(78,64,46)}
righe=[
"mbLsl.dmblLbd.lb",
"dmblbmOdmlsbmdbm",
"Od.dmbdbmb.dOdmd",
"lbsLmd.Odmbls.lb",
"bmlbOdlbLbmbmdbm",
"d.dmdbmsLmdOd.Od",
"sLbmd.dmlbm.lbLs",
"lbmbOdl.bmdbmbml",
"bmdOdbsLmd.dOdbm",
"Od.lbmlbOdlbLs.d",
"lsLbmdbmd.bmblbm",
"bmlbOd.dmbsLmdOd",
"dbmd.lbLbmlbOd.l",
"lb.dmbmsbmd.dlbm",
"bmLsbOd.dOdlsLbd",
"mdbmlbmlbmbmlbmO",]
def img(r,extra={}):
    pal=dict(P,**extra); im=Image.new('RGBA',(16,16))
    for y,row in enumerate(r):
        for x,ch in enumerate(row):
            if pal.get(ch): im.putpixel((x,y),pal[ch]+(255,))
    return im
foglie=img(righe)
# con le olive: qualche oliva nera-viola e qualcuna ancora verde, ognuna di 2 pixel con il riflesso in alto a sinistra
OL={'v':(44,26,46),'V':(92,62,96),'g':(120,130,46),'G':(170,176,80)}
con=[list(r) for r in righe]
for (x,y,c) in ((2,1,'v'),(11,2,'g'),(6,5,'v'),(13,8,'v'),(1,10,'g'),(8,11,'v'),(4,13,'v')):
    a,b=('V','v') if c=='v' else ('G','g')
    # oliva di 2x2: riflesso in alto a sinistra, il resto scuro
    con[y][x]=a; con[y][x+1]=b; con[y+1][x]=b; con[y+1][x+1]=b
olive=img([''.join(r) for r in con],OL)
foglie.save('olive_leaves.png'); olive.save('fruiting_olive_leaves.png')
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(4*(W+16)+3*48+40,W+40),(40,38,48)); d=ImageDraw.Draw(out)
for i,(im,et) in enumerate(((Image.open(T+'olive_leaves.png'),'foglie, prima'),(foglie,'foglie, nuove'),(Image.open(T+'fruiting_olive_leaves.png'),'con olive, prima'),(olive,'con olive, nuove'))):
    x=10+i*(W+16); t=im.convert('RGBA').resize((W,W),0); out.paste((30,30,36),(x,8,x+W,8+W)); out.paste(t,(x,8),t); d.text((x,W+14),et,fill=(230,230,230),font=f)
# tre blocchi affiancati per vedere se la ripetizione si nota
x=10+4*(W+16)
for k in range(3):
    t=foglie.resize((48,48),0); out.paste((30,30,36),(x+k*48,8+40,x+k*48+48,8+88)); out.paste(t,(x+k*48,8+40),t)
d.text((x,W+14),'tre blocchi vicini',fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/foglie_ulivo.png')
