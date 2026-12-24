from PIL import Image, ImageDraw, ImageFont
exec(open('fiori_nuovi.py').read().split('\nD={}\n')[0])
righe=["......Q",".....QP","......Px",".....PQ.","......pPx",".....QPw.","......pPx",".....PQw","......mpPx","..l...m.wx","..bl..m","...bl.m...lb","...dbmm..lbd","....dbmmbbd","....OdmmdO","....OOdOO"]
prima=ombreggia(img(righe,DIG))
# solo i 4 pixel in basso a destra: l'ultima campanella finisce pulita, con la bocca chiara sotto
righe[8]=".....QmPQx"
righe[9]="..l..xm"
dopo=ombreggia(img(righe,DIG)); dopo.save('fiore2_A.png')
S=8; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
out=Image.new('RGB',(2*(Wd+60)+20,2*Wd+50),(40,38,48)); d=ImageDraw.Draw(out)
for i,(im,et) in enumerate(((prima,'A, la prima'),(dopo,'A3, con i pixel a sinistra'))):
    x=15+i*(Wd+60); t=im.resize((Wd,Wd),0); out.paste(t,(x,8),t); out.paste(Image.open(V+'grass_block_side.png').convert('RGBA').resize((Wd,Wd),0),(x,8+Wd))
    d.text((x,2*Wd+16),et,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/digitale.png')
