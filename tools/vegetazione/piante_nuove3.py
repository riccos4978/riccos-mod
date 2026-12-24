from PIL import Image, ImageDraw, ImageFont
exec(open('ombre.py').read().split("T={")[0])
S=7; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
v=[('2','aloe in fiore','coarse_dirt'),('3','croco','grass_block_side'),('6','giglio di mare','sand')]
out=Image.new('RGB',(len(v)*2*(Wd+20)+40,2*Wd+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,sotto) in enumerate(v):
    a=Image.open(f'nuova_{n}.png').convert('RGBA')
    b=ombreggia(ombreggia(a)); b.save(f'nuova_{n}_ombre.png')   # due passate in più: più toni verso l'ombra
    for j,(im,et) in enumerate(((a,'prima'),(b,'2 ombre in più'))):
        x=15+(2*i+j)*(Wd+20)+i*20
        t=im.resize((Wd,Wd),0); out.paste(t,(x,8),t); out.paste(Image.open(V+sotto+'.png').convert('RGBA').resize((Wd,Wd),0),(x,8+Wd))
        d.text((x,2*Wd+14),n+('' if j==0 else 'B'),fill=(255,220,120),font=f); d.text((x,2*Wd+30),nome if j==0 else et,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/piante_nuove.png')
