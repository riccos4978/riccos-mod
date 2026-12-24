from PIL import Image, ImageDraw, ImageFont
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
W=96
sez=[('Fondali',[('1','riccio di mare','v2_4B.png'),('2','polpa di riccio','sea_urchin_roe.png')]+
      [(f'{2+i}',f'spugna {n}',f'spugna_tubi_{i}.png') for i,n in enumerate(['gialla','arancione','rossa','viola','azzurra','rosa','verde'],1)]),
     ('Montagna',[('10','rododendro','v2_6B.png')]),
     ('Strumenti',[('11','spugna che pulisce','spugna_pulizia_C2_asciutta.png'),('12','spugna bagnata','spugna_pulizia_C2_bagnata.png'),('13','cazzuola','cazzuola_AB6.png')])]
cols=9; rh=W+50
out=Image.new('RGB',(cols*(W+22)+20,sum(30+rh*((len(v)+cols-1)//cols) for _,v in sez)+10),(40,38,48)); d=ImageDraw.Draw(out)
y=8
for titolo,v in sez:
    d.text((12,y),titolo,fill=(255,255,255),font=fb); y+=28
    for k,(n,nome,p) in enumerate(v):
        x=12+(k%cols)*(W+22); yy=y+(k//cols)*rh
        out.paste((52,50,60),(x,yy,x+W,yy+W))
        t=Image.open(p).convert('RGBA').resize((W,W),0); out.paste(t,(x,yy),t)
        d.text((x,yy+W+4),n,fill=(255,220,120),font=f); d.text((x,yy+W+20),nome,fill=(230,230,230),font=f)
    y+=rh*((len(v)+cols-1)//cols)
out.save('/home/claude/doc_img/riepilogo_texture.png')
