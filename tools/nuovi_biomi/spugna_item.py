from PIL import Image, ImageDraw, ImageFont
from spugne import rampa, img
A=rampa((196,128,72)); Aw=rampa((150,96,56))  # asciutta / bagnata più scura
Aw['L']=(214,226,236); Aw['l']=(176,140,104)    # riflesso d'acqua sul bagnato
# A: pezzo squadrato tipo spugna da cucina, con i buchi
pezzo=[
"","","","","...lLLLLLLLlb","..lLlbLlLbLlbm","..lbhbbbhbbbmd","..Lbbblbbhbmmd",
"..lbhbbbbbbmmd","..lbbbhbbhbmdd","..bbbbbbbbmmdd","..bhbmbhbmmddO","..OddddddddddO","...OOOOOOOOOO","","",]
# B: tondeggiante, come un pezzo strappato dalla spugna di mare
tondo=[
"","","","","......lLLb","....lLlbLlbm","...lLbhbbhbmd","..lLbbbbbbbmd",
"..lbhbbhbbhmmd","..lbbbbbbbbmmd","..bbhbbhbbmmdd","...bbbbbbmmddO","...OdmddmddOO","....OOddOOO","","",]
V={'A pezzo':pezzo,'B tondo':tondo}
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(4*(W+40)+20,W+56),(40,38,48)); d=ImageDraw.Draw(out); i=0
for k,r in V.items():
    for stato,P in (('asciutta',A),('bagnata',Aw)):
        im=img(r,P)
        if stato=='bagnata':  # qualche goccia sotto
            for x,y in ((5,14),(9,15)): im.putpixel((x,y),(120,160,210,255))
        im.save(f'spugna_pulizia_{k[0]}_{stato}.png')
        x=15+i*(W+40); t=im.resize((W,W),0); out.paste(t,(x,8),t)
        d.text((x,W+14),f'{k[0]}{"1" if stato=="asciutta" else "2"}',fill=(255,220,120),font=f)
        d.text((x,W+30),f'{k[2:]}, {stato}',fill=(230,230,230),font=f); i+=1
out.save('/home/claude/doc_img/spugna_pulizia.png')
