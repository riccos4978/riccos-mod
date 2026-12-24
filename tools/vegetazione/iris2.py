exec(open('piante.py').read().split("D={}")[0])
exec(open('ombre.py').read().split("T={")[0])
IRI2=dict(IRI, s=(96,140,58), S=(132,170,80), t=(62,98,40), e=(40,70,30))
nuovo=img([
"..U",
".UVU......U",
"xVyVx....UVU",
"VxvyvxV.xVyVx",
"v.xvx.vVxvyvxV",
"...S...v.xvx.v",
"...s......S",
"...s.....s",
"..l.s...Ss..l",
"..bls...s..lb",
"..b.st.s..lbt",
"..bl.ts..l.b",
"...bltst.lbt",
"...dbtttbet",
"....Oettd",
"....OOeO",
],IRI2)
o=ombreggia(nuovo); o.save('o_8B.png')
from PIL import ImageDraw, ImageFont
S=8; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(Wd+12)+20,Wd+40),(40,38,48)); d=ImageDraw.Draw(out)
for j,(ii,et) in enumerate(((Image.open('8B.png').convert('RGBA'),'prima'),(ombreggia(Image.open('8B.png').convert('RGBA')),'con le ombre'),(o,'stelo sistemato'))):
    t=ii.resize((Wd,Wd),Image.NEAREST); out.paste(t,(10+j*(Wd+12),5),t); d.text((10+j*(Wd+12),Wd+12),et,fill=(235,235,235),font=f)
out.save('/home/claude/doc_img/iris.png')
