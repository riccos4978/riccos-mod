"""Lanterna delle anime: stessa forma della lanterna marina, ma con i colori e i materiali della valle delle anime."""
from PIL import Image, ImageDraw, ImageFont
exec(open('colori_mancanti9.py').read().split('\n# lanterna delle anime')[0])
# steli color osso e terra delle anime, bulbi con la fiamma ciano delle anime e un nocciolo scuro in mezzo (un po' strani)
SOU2=dict(O=(34,24,20),d=(58,44,36),m=(92,76,62),b=(130,114,96),l=(170,156,132),L=(206,196,174),
          c=(0,120,130),C=(30,190,200),Q=(130,236,240),W=(226,255,255),x=(10,60,70),k=(20,14,12))
forma=[
"....mm.....mm","...m..m...m..m","..m....m.m....m","..m....m.m....m","..m...QW.m...QW","..m..QCkC.m.QCkC","..m..cCQC.m.cCQC","..m...cx..m..cx",
"..m.......m","..m...mm..m","L.lm.m..m.m.lL","lb.lbm.lbm.lbl",".lbLbllbLbmlbd","lbLbdbmbmbLbdb",".dbdblmmmldbd.","..OdOdbmbdOdO",]
lan=img(forma,SOU2)
luce=Image.new('RGBA',(16,16))
for y in range(16):
    for x in range(16):
        c=lan.getpixel((x,y))
        if c[3] and c[:3] in (SOU2['c'],SOU2['C'],SOU2['Q'],SOU2['W']): luce.putpixel((x,y),c)
L=ombreggia(lan); L.save('lanterna_anime.png'); luce.save('lanterna_anime_luce.png')
prima=Image.open('colore8_ciano_B.png').convert('RGBA')
W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
soul=Image.open(VB+'block/soul_soil.png').convert('RGBA').resize((W,W),0)
out=Image.new('RGB',(2*(W+80)+20,2*W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(nome,im,sotto,sf) in enumerate((('lanterna marina (prima)',prima,grass,(40,38,48)),('lanterna delle anime',L,soul,(30,20,22)))):
    x=15+i*(W+80); y=12
    d.rectangle((x-8,y-8,x+W+8,y+2*W+8),fill=sf)
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(sotto,(x,y+W))
    d.text((x,y+2*W+14),nome,fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/lanterna_anime.png')
