from PIL import Image, ImageDraw, ImageFont
from disegni import img
from spugne import rampa
F=rampa((178,182,190)); L=rampa((148,100,58))
P={}
for k,v in F.items(): P[k]=v
for k,v in L.items(): P[{'O':'1','h':'2','d':'3','m':'4','b':'5','l':'6','L':'7'}[k]]=v
P['g']=(96,92,96); P['G']=(140,136,140)   # ghiera di ferro scuro
# A: vista dall'alto, lama a rombo verso l'alto a destra, manico in basso a sinistra
A=img([
"",
"..............O",
"............OOLO",
"..........OOLLbO",
"........OOLLLlbO",
"......OOLLLLlbmO",
".....OLLLLLlbbmO",
"......OLLlbbbmdO",
".......OLbbbmmdO",
".....Gg.ObbmmdO",
"....1Gg..ObmddO",
"...161....OmdO",
"..1641.....OdO",
".16431......O",
".1431",
"..11",],P)
# B: lama a goccia (più tonda), collo piegato visibile
B=img([
"",
"...........OOO",
".........OOLLbO",
"........OLLLlbO",
".......OLLlbbmO",
".......OLlbbbmO",
"......OLlbbbmdO",
"......OLbbbmdO",
".......ObmmdO",
".....OOOdddO",
"....Og..OOO",
"...1G",
"..164",
".1641",
".1431",
"..11",],P)
# C: di profilo come la cazzuola appoggiata: lama piatta in basso, collo a gomito, manico in alto
C=img([
"",
"",
"",
"",
"..........1777",
".........166554",
"........G1654431",
".......Gg.13331",
".......g",
"......Og",
"..OOOOOOOO",
".OLLLLLLlbbO",
"OLLLlbbbbbmmO",
".OOmmmmmmdddO",
"...OOOOOOOOO",
"",],P)
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(W+60)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate((('A','lama a triangolo',A),('B','lama a goccia',B),('C','di profilo',C))):
    im.save(f'cazzuola_{n}.png')
    x=15+i*(W+60); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/randomizzatore.png')
