from PIL import Image, ImageDraw, ImageFont
import os
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',12)
F2=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
O='/tmp/legni/'
NOMI=[('jacaranda','A. Jacaranda'),('beech','B. Faggio'),('palo_verde','C. Palo verde'),('soul','D. Anime'),('end','E. End'),('palm','F. Palma'),('baobab','G. Baobab')]
COL=[('intagliato','carved'),('intagl. cima','carved_top'),('credenza','cabinet_front'),('cred. aperta','cabinet_front_open'),('cred. lato','cabinet_side'),('cred. sopra','cabinet_top'),('persiana','shutter'),('mensola','shelf')]
S=80;G=16;LW=170
W=Image.new('RGB',(LW+len(COL)*(S+G)+10,36+len(NOMI)*(S+30)),(40,40,46)); d=ImageDraw.Draw(W)
for j,(n,_) in enumerate(COL): d.text((LW+j*(S+G),10),f'{j+1}. {n}',fill=(230,230,230),font=fo)
for r,(k,nome) in enumerate(NOMI):
    y=32+r*(S+30); d.text((10,y+S//2-8),nome,fill=(255,255,255),font=F2)
    for j,(_,f) in enumerate(COL):
        p=f'{O}{k}/{f}.png'; x=LW+j*(S+G)
        if not os.path.exists(p): d.text((x+10,y+S//2),'(già fatta)' if f=='shutter' else '—',fill=(150,150,150),font=fo); continue
        t=Image.open(p).convert('RGBA')
        if f=='shutter': t=t.crop((64,32,80,64)); im=t.resize((S//2,S),Image.NEAREST); W.paste(im,(x+S//4,y),im); continue
        if f=='shelf': t=t.crop((0,0,16,16))
        im=t.resize((S,S),Image.NEAREST); W.paste(im,(x,y),im)
W.save('/mnt/user-data/outputs/legni_mobili.png')
