"""Pannello di terracotta azzurra rifatto: stessa struttura del pannello ciano, con i colori della terracotta azzurra vanilla
(i pannelli degli altri colori sono fatti così, quello azzurro aveva più contrasto e un altro disegno)."""
from PIL import Image, ImageDraw, ImageFont
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def media(im): px=list(im.get_flattened_data()); return tuple(sum(p[k] for p in px)/len(px) for k in range(3))
rif=Image.open(T+'cyan_terracotta_panel.png').convert('RGB'); mr=media(rif); lr=lum(mr)
lb=media(Image.open(V+'light_blue_terracotta.png').convert('RGB'))
nuovo=Image.new('RGB',(16,16))
for y in range(16):
    for x in range(16):
        k=lum(rif.getpixel((x,y)))/lr
        nuovo.putpixel((x,y),tuple(max(0,min(255,round(c*k))) for c in lb))
nuovo.save('light_blue_terracotta_panel.png')
cols=['green','cyan','light_blue','blue','purple']
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(len(cols)*(W+4)+10,2*W+50),(40,38,48)); d=ImageDraw.Draw(out)
for r,et in enumerate(('prima','dopo')):
    for i,c in enumerate(cols):
        im=nuovo if (c=='light_blue' and r==1) else Image.open(T+f'{c}_terracotta_panel.png').convert('RGB')
        # ruotato come nella foto (pannelli in orizzontale)
        out.paste(im.rotate(90).resize((W,W),0),(5+i*(W+4),5+r*(W+22)))
    d.text((5,5+r*(W+22)+W+3),et+':  verde, ciano, AZZURRO, blu, viola',fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/pannello_azzurro.png')
