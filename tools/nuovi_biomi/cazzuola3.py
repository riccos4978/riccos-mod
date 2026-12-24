from PIL import Image, ImageDraw, ImageFont
from cazzuola2 import P, A, B
from disegni import img
# AB1: larga come la A, ma con i fianchi curvi della B e la punta tonda
AB1=img([
"",
".............OO",
"..........OOLLO",
"........OOLLLbO",
".......OLLLLlbO",
"......OLLLLlbbO",
".....OLLLLlbbmO",
".....OLLLlbbbmO",
"......OLlbbbmdO",
"....GgOObbmmdO",
"...1Gg..OOmdO",
"..161.....OO",
".1641",
"16431",
"1431",
".11",],P)
# AB2: come la AB1 ma un po' più stretta e con il collo più corto
AB2=img([
"",
"..............O",
"............OOLO",
"..........OOLLbO",
".........OLLLlbO",
"........OLLLlbbO",
".......OLLLlbbmO",
".......OLLlbbmdO",
"........OLbbmdO",
"......GgObmmdO",
".....1G..OOdO",
"....161....O",
"...1641",
"..16431",
"..1431",
"...11",],P)
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=(('A','prima',A),('AB1','via di mezzo, larga',AB1),('AB2','via di mezzo, stretta',AB2),('B','prima',B))
out=Image.new('RGB',(4*(W+50)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    im.save(f'cazzuola_{n}.png')
    x=15+i*(W+50); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/randomizzatore.png')
