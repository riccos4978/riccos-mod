from PIL import Image, ImageDraw, ImageFont
from spugne import rampa, img
from spugna_item2 import C2
secca=img(C2,rampa((200,150,80)))
# bagnata: stessa forma, toni più scuri e saturi, riflessi d'acqua in alto a sinistra
B=rampa((170,118,58)); B['L']=(206,220,230); B['l']=(170,140,100)
bagn=img(C2,B)
for x,y in ((3,6),(9,5)): bagn.putpixel((x,y),(226,238,246,255))

secca.save('spugna_pulizia_C2_asciutta.png'); bagn.save('spugna_pulizia_C2_bagnata.png')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(W+60)+20,W+60),(40,38,48)); d=ImageDraw.Draw(out)
# terza: bagnata con la barra d'uso come nello slot dell'inventario (a metà)
slot=bagn.copy(); dd=ImageDraw.Draw(slot)
dd.rectangle((2,13,14,14),fill=(0,0,0,255)); dd.rectangle((2,13,8,13),fill=(130,220,40,255))
for i,(n,nome,im) in enumerate((('1','asciutta',secca),('2','bagnata',bagn),('3','bagnata, a metà uso',slot))):
    x=15+i*(W+60); t=im.resize((W,W),0); out.paste(t,(x,8),t)
    d.text((x,W+14),n,fill=(255,220,120),font=f); d.text((x,W+30),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/spugna_pulizia.png')
