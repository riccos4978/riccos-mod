from PIL import Image, ImageDraw, ImageFont
from cazzuola2 import P
from cazzuola3 import AB1, AB2
from disegni import img
# AB3: lama larga della AB1, collo corto della AB2, ombra sul fianco destro più sottile
AB3=img([
"",
".............OO",
"...........OOLLO",
".........OOLLLbO",
"........OLLLLlbO",
".......OLLLLlbbO",
"......OLLLLlbbbO",
"......OLLLlbbbmO",
".......OLlbbbmO",
".....GgObbbmdO",
"....1G..OOmdO",
"...161....OO",
"..1641",
".16431",
".1431",
"..11",
],P)
AB3.save('cazzuola_AB3.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=(('AB1','larga',AB1),('AB2','stretta',AB2),('AB3','unione: lama AB1, collo AB2',AB3))
out=Image.new('RGB',(3*(W+90)+20,W+90),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    x=15+i*(W+90); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    # anche a grandezza vera, come nello slot
    s=im.resize((32,32),0); out.paste(s,(x+W+10,8+W-32),s)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/randomizzatore.png')
