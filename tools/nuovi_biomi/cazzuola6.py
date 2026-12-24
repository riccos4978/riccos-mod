from PIL import Image, ImageDraw, ImageFont
from cazzuola2 import P
from disegni import img
AB4=Image.open('cazzuola_AB4.png')
# AB5: come la AB4, ma la punta sale di un pixel e il bordo alto si incurva: non più a bandierina
AB5=img([
"",
"..............O",
".............OLO",
"...........OOLbO",
"..........OLLlbO",
"........OOLLlbbO",
".......OLLLLlbmO",
".......OLLLlbbmO",
"........OLlbbmO",
"......GgObbmdO",
".....1G..OmdO",
"....161...OO",
"...1641",
"..16431",
"..1431",
"...11",],P)
AB5.save('cazzuola_AB5.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=(('AB4','prima',AB4),('AB5','punta più alta, bordo curvo',AB5))
out=Image.new('RGB',(2*(W+130)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    x=15+i*(W+130); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    s=im.resize((32,32),0); out.paste(s,(x+W+10,8+W-32),s)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/randomizzatore.png')
