from PIL import Image, ImageDraw, ImageFont
from disegni import img
from spugne import rampa
AB5=Image.open('cazzuola_AB5.png')
# metallo e legno più scuri; la luce resta solo sul bordo in alto a sinistra
F=rampa((146,150,160)); L=rampa((118,78,44))
P=dict(F)
for k,v in L.items(): P[{'O':'1','h':'2','d':'3','m':'4','b':'5','l':'6','L':'7'}[k]]=v
P['g']=(78,74,80); P['G']=(112,108,114)
AB6=img([
"",
"..............O",
".............OLO",
"...........OOLbO",
"..........OLlbbO",
"........OOLlbbmO",
".......OLlbbbmdO",
".......OlbbbmmdO",
"........Obbmmd O".replace(' ','O'),
"......GgOmmddO",
".....1G..OddO",
"....161...OO",
"...1541",
"..15431",
"..1431",
"...11",],P)
AB6.save('cazzuola_AB6.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
v=(('AB5','prima',AB5),('AB6','più scura, ombre sistemate',AB6))
out=Image.new('RGB',(2*(W+130)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(v):
    x=15+i*(W+130); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    s=im.resize((32,32),0); out.paste(s,(x+W+10,8+W-32),s)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/randomizzatore.png')
