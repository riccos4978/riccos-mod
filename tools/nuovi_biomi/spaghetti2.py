from PIL import Image, ImageDraw, ImageFont
from spaghetti import S, piatto, A as A1
# fili lunghi e continui: ogni filo è una corsa chiara (Q→P) che si chiude in ombra (p), separata da un solco (o)
D=piatto([
"","","","",
".....QQPPp",
"...QPPppoQQPp",
"..QPpoQQPPpoPp",
"..PpQQPPpaAoQPp",
".oQPPpoQQPPpoPp",
".PPpoQAaPpoQQPp",
"..pPPppPPPPPpp",
"","","","","",],0)
# E: come la D, con un nido avvolto in cima (il giro della forchetta)
E=piatto([
"","","",
"......QPPp",
".....QpooPp",
"...QPPpQPpoQPp",
"..QPpoPPPpoQPp",
"..PpQQPPpaAoQPp",
".oQPPpoQQPPpoPp",
".PPpoQAaPpoQQPp",
"..pPPppPPPPPpp",
"","","","","",],0)
for im,dots in ((D,((11,8),)),(E,((11,8),))):
    for x,y in dots: im.putpixel((x,y),S['g']+(255,))
D.save('spaghetti_D.png'); E.save('spaghetti_E.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=(('A','prima prova',A1),('D','fili lunghi',D),('E','fili lunghi col nido',E))
out=Image.new('RGB',(3*(W+80)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    x=15+i*(W+80); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    s=im.resize((32,32),0); out.paste(s,(x+W+8,8+W-32),s)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/spaghetti.png')
