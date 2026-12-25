"""Prove dei colori candidati: concrete e terracotta ricolorate da quella vanilla più vicina (scala per canale, così il rumore resta),
messe accanto ai 22 colori che ci sono già."""
import numpy as np
from PIL import Image, ImageDraw, ImageFont
V='/home/claude/jar264/assets/minecraft/textures/block/'
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
VAN=['white','light_gray','gray','black','brown','red','orange','yellow','lime','green','cyan','light_blue','blue','purple','magenta','pink']
MOD=['ochre','bordeaux','coral','sage','aquamarine','lilac']
NOMI={'white':'bianco','light_gray':'grigio ch.','gray':'grigio','black':'nero','brown':'marrone','red':'rosso','orange':'arancione','yellow':'giallo','lime':'lime','green':'verde','cyan':'ciano','light_blue':'azzurro','blue':'blu','purple':'viola','magenta':'magenta','pink':'rosa','ochre':'ocra','bordeaux':'bordeaux','coral':'corallo','sage':'salvia','aquamarine':'acqua m.','lilac':'lilla'}
# nome, partenza vanilla, colore concrete, colore terracotta
NUOVI=[('1 sabbia','white',(214,196,160),(176,140,104)),
       ('2 blu notte','blue',(26,32,66),(48,44,66)),
       ('3 ruggine','orange',(150,64,28),(132,66,40)),
       ('4 v. bosco','green',(30,70,46),(58,74,52)),
       ('5 malva','pink',(170,110,132),(146,96,104)),
       ('6 ardesia','gray',(78,90,104),(86,88,96)),
       ('7 senape','yellow',(200,160,40),(170,124,46)),
       ('8 turchese','cyan',(24,160,160),(70,118,114)),
       ('9 crema','white',(236,226,196),(212,182,150))]
def apri(p): return np.array(Image.open(p).convert('RGB')).astype(float)
def ricolora(src,target):
    a=apri(src); L=a.mean(2,keepdims=True); k=L/L.mean()   # solo le variazioni di luce della vanilla
    return Image.fromarray(np.clip(np.array(target)*k,0,255).astype(np.uint8))
def tex(c,t):
    p=(V if c in VAN else M)+f'{c}_{t}.png'; return Image.open(p).convert('RGB')
F=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
FB=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
S=56; G=6; W=80
def riga(d,out,y,voci,titolo):
    d.text((20,y),titolo,font=FB,fill=(240,240,240)); y+=24
    for i,(n,co,te) in enumerate(voci):
        x=20+i*W
        out.paste(co.resize((S,S),0),(x,y)); out.paste(te.resize((S,S),0),(x,y+S+G))
        d.text((x,y+2*S+G+4),n,font=F,fill=(220,220,220))
    return y+2*S+G+30
esist=[(NOMI[c],tex(c,'concrete'),tex(c,'terracotta')) for c in VAN+MOD]
prove=[(n,ricolora(V+f'{s}_concrete.png',cc),ricolora(V+f'{s}_terracotta.png',tc)) for n,s,cc,tc in NUOVI]
ord_t=['white','light_gray','gray','black','brown','ochre','red','bordeaux','orange','coral','yellow','lime','green','sage','cyan','aquamarine','light_blue','blue','purple','lilac','magenta','pink']
esist=[next(e for e in esist if e[0]==NOMI[c]) for c in ord_t]
out=Image.new('RGB',(20+11*W+20, 3*(2*S+G+54)+70+(2*S+G+54)),(40,40,46)); d=ImageDraw.Draw(out)
y=10
y=riga(d,out,y,esist[:11],'Colori che ci sono già (sopra concrete, sotto terracotta)')
y=riga(d,out,y,esist[11:],'')
y=riga(d,out,y+10,prove,'Prove colori nuovi')
out=out.crop((0,0,out.width,y))
out.save('/mnt/user-data/outputs/prove_colori.png')
# tutti mescolati in un muro, per vedere se stanno insieme
tutti=[e for e in esist]+prove
muro=Image.new('RGB',(len(tutti)*32,64))
for i,(n,co,te) in enumerate(tutti): muro.paste(co.resize((32,32),0),(i*32,0)); muro.paste(te.resize((32,32),0),(i*32,32))
muro.save('/tmp/muro.png')
