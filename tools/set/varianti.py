"""Varianti mancanti dei materiali grezzi: olivina levigata, ambra levigata e colonna d'ambra.
Forma presa dalla giada levigata e dalla colonna di giada della mod, colori presi dal blocco grezzo di ciascun materiale."""
from PIL import Image, ImageDraw, ImageFont
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def tavolozza(p): return sorted(set(Image.open(T+p).convert('RGB').crop((0,0,16,16)).get_flattened_data()),key=lum)
def trasferisci(forma,colori):
    f=Image.open(T+forma).convert('RGB'); pal=tavolozza(colori)
    ls=[lum(c) for c in f.get_flattened_data()]; lo,hi=min(ls),max(ls); out=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16): out.putpixel((x,y),pal[round((lum(f.getpixel((x,y)))-lo)/(hi-lo)*(len(pal)-1))])
    return out
nuovi={'polished_olivine':trasferisci('pietre/polished_jade.png','pietre/olivine.png'),
       'polished_amber':trasferisci('pietre/polished_jade.png','ambra/amber_block.png'),
       'amber_pillar_side':trasferisci('pilastri/jade_pillar_side.png','ambra/amber_block.png'),
       'amber_pillar_top':trasferisci('pilastri/jade_pillar_top.png','ambra/amber_block.png')}
for n,im in nuovi.items(): im.save(n+'.png')
righe=[('giada',[('grezza','pietre/jade.png'),('levigata','pietre/polished_jade.png'),('mattoni','pietre/jade_bricks.png'),('colonna','pilastri/jade_pillar_side.png')]),
       ('olivina',[('grezza','pietre/olivine.png'),('levigata','*polished_olivine'),('mattoni','pietre/olivine_bricks.png'),('colonna','pilastri/olivine_pillar_side.png')]),
       ('ambra',[('grezza','ambra/amber_block.png'),('levigata','*polished_amber'),('mattoni','ambra/amber_bricks.png'),('colonna','*amber_pillar_side')])]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(90+4*(W+14),len(righe)*(W+34)+10),(40,38,48)); d=ImageDraw.Draw(out)
import os
for r,(mat,v) in enumerate(righe):
    y=8+r*(W+34); d.text((10,y+W//2-8),mat,fill=(255,255,255),font=fb)
    for i,(n,p) in enumerate(v):
        x=90+i*(W+14)
        im=nuovi[p[1:]] if p.startswith('*') else Image.open(T+p).convert('RGB')
        if p.startswith('*'): d.rectangle((x-3,y-3,x+W+2,y+W+2),outline=(255,220,120),width=2)
        out.paste(im.resize((W,W),0),(x,y)); d.text((x,y+W+6),n+(' (nuova)' if p.startswith('*') else ''),fill=(255,220,120) if p.startswith('*') else (230,230,230),font=f)
out.save('/home/claude/doc_img/varianti_materiali.png')
