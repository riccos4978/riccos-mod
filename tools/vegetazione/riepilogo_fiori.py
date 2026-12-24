from PIL import Image, ImageDraw, ImageFont
V='/home/claude/jar264/assets/minecraft/textures/block/'
L=[('1','aloe in fiore','nuova_2.png','coarse_dirt'),('2','croco','fiore2_3.png','grass_block_side'),('3','giglio di mare','fiore2_6.png','sand'),
   ('4','digitale','fiore2_A.png','grass_block_side'),('5','garofano selvatico','fiore2_B.png','grass_block_side'),('6','aquilegia','fiore2_C.png','grass_block_side'),
   ('7','malva','fiore2_E.png','grass_block_side'),('8','verbasco','fiore2_F.png','grass_block_side')]
W=144; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
cols=4
out=Image.new('RGB',(cols*(W+50)+30,2*(2*W+70)+10),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,p,s) in enumerate(L):
    x=20+(i%cols)*(W+50); y=10+(i//cols)*(2*W+70)
    im=Image.open(p).convert('RGBA'); t=im.resize((W,W),0)
    out.paste(t,(x,y),t); out.paste(Image.open(V+s+'.png').convert('RGBA').resize((W,W),0),(x,y+W))
    pic=im.resize((32,32),0); out.paste((52,50,60),(x+W+6,y+W-34,x+W+40,y+W)); out.paste(pic,(x+W+7,y+W-33),pic)
    d.text((x,y+2*W+8),n,fill=(255,220,120),font=fb); d.text((x+22,y+2*W+9),nome,fill=(235,235,235),font=f)
out.save('/home/claude/doc_img/fiori_nuovi.png')
