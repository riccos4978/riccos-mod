"""Cima della colonna d'ambra disegnata a mano: la sezione del fusto tondo della colonna 2, dentro la stessa cornice.
Il disco è resina a strati irregolari, con un riflesso in alto a sinistra e un pezzetto scuro intrappolato."""
from PIL import Image, ImageDraw, ImageFont
import random, colorsys
def rampa(h,n,ss,sc,v0,v1,caldo=0.02):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
AMB=rampa(0.058,9,0.97,0.62,0.26,0.97,caldo=-0.02)
M=[
"7777777777777776",
"7666666666666653",
"7654444444444433",
"7643335777533323",
"7643577888764323",
"7635788766665323",
"7647876555565423",
"7657865544456423",
"7657654510455423",
"7657655441455323",
"7646554444554323",
"7635655554443323",
"7643455443332323",
"7643333222233323",
"7533333333333332",
"6222222222222221"]
# bordo come il lato della colonna 2: fascia chiara e scanalatura a sinistra/in alto, scanalatura scura e fascia in ombra a destra/in basso
M=[list(r) for r in M]
for i in range(16):
    M[0][i]='7'; M[1][i]='3'; M[14][i]='2'; M[15][i]='3'
    M[i][0]='7'; M[i][1]='3'; M[i][14]='2'; M[i][15]='3'
M[1][0]=M[0][1]='7'; M[0][15]='6'; M[15][0]='6'; M[1][15]='3'; M[15][1]='3'; M[14][1]='3'; M[1][14]='3'; M[15][15]='2'; M[14][14]='2'
M=[''.join(r) for r in M]
assert all(len(r)==16 for r in M) and len(M)==16
r=random.Random(5); im=Image.new('RGB',(16,16))
for y,row in enumerate(M):
    for x,c in enumerate(row):
        v=int(c)
        if 2<=x<=13 and 2<=y<=13 and r.random()<0.10: v+=r.choice((-1,1))   # sporco solo dentro, la cornice resta pulita
        im.putpixel((x,y),AMB[max(0,min(8,v))])
im.save('col_ambra_cima_mano.png')
lato=Image.open('col_ambra_2.png').convert('RGB')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
out=Image.new('RGB',(3*W+60,W+40),(40,38,48)); d=ImageDraw.Draw(out)
out.paste(im.resize((W,W),0),(10,8)); d.text((10,W+14),'cima nuova',fill=(255,220,120),font=f)
out.paste(lato.resize((W,W),0),(W+30,8)); d.text((W+30,W+14),'colonna 2 (lato)',fill=(180,180,180),font=f)
x=2*W+50; out.paste(im.resize((W//2,W//4),0),(x+W//4,8)); 
for j in range(2): out.paste(lato.resize((W//2,W//2),0),(x+W//4,8+W//4+j*(W//2)))
d.text((x,W+14),'in piedi',fill=(180,180,180),font=f)
out.save('/home/claude/doc_img/ambra_cima_mano.png')
