"""Le terracotte smaltate nuove piazzate in quattro disposizioni, come si fanno con quelle vanilla:
1 tutte girate uguali, 2 a girandola (2x2 ruotate di 90 gradi), 3 a righe alterne girate di mezzo giro, 4 a scacchiera tra due versi."""
from PIL import Image, ImageDraw, ImageFont
N=4; T=16
def rot(t,k): return t.rotate(-90*k)
def disp(t,modo):
    o=Image.new('RGB',(N*T,N*T))
    for y in range(N):
        for x in range(N):
            if modo==0: k=0
            elif modo==1: k=[[0,1],[3,2]][y%2][x%2]
            elif modo==2: k=0 if y%2==0 else 2
            else: k=0 if (x+y)%2==0 else 1
            o.paste(rot(t,k),(x*T,y*T))
    return o
NOMI={'bordeaux':'bordeaux','coral':'corallo','sage':'salvia','ochre':'ocra'}
MODI=['1 tutte uguali','2 girandola','3 righe alterne','4 scacchiera']
S=160; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(110+4*(S+14),30+4*(S+14)),(40,38,48)); d=ImageDraw.Draw(out)
for i,m in enumerate(MODI): d.text((110+i*(S+14),8),m,fill=(200,200,200),font=f)
for r,(c,nome) in enumerate(NOMI.items()):
    t=Image.open(f'{c}_glazed_terracotta.png').convert('RGB'); y=28+r*(S+14)
    d.text((10,y+S//2-8),nome,fill=(255,255,255),font=fb)
    for i in range(4): out.paste(disp(t,i).resize((S,S),0),(110+i*(S+14),y))
out.save('/home/claude/doc_img/smaltate_disposizioni.png')
