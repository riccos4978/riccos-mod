from PIL import Image, ImageDraw, ImageFont
import sys
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',12)
F2=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',15)
NOMI={'jacaranda':'JACARANDA (viola)','beech':'FAGGIO (grigio)','palo_verde':'PALO VERDE (lime)','soul':'ANIME (azzurro)','end':"END (blu)"}
COL=[('assi','planks'),('tronco','log'),('cima','log_top'),('scortecc.','stripped_log'),('cima scort.','stripped_log_top'),('foglie','leaves'),('alberello','sapling'),('porta','door'),('botola','trapdoor')]
S=84;G=22;LW=200
W=Image.new('RGB',(LW+len(COL)*(S+G)+10, 40+len(NOMI)*(S*2//1+28)),(40,40,46)); d=ImageDraw.Draw(W)
for j,(n,_) in enumerate(COL): d.text((LW+j*(S+G),10),f'{j+1}. {n}',fill=(230,230,230),font=fo)
k=0
for r,(leg,nome) in enumerate(NOMI.items()):
    y=34+r*(S*2+28); d.text((10,y+S-10),f'{chr(65+r)}. {nome}',fill=(255,255,255),font=F2)
    for j,(_,f) in enumerate(COL):
        x=LW+j*(S+G)
        if f=='door':
            a=Image.open(f'/tmp/legni/{leg}/door_top.png'); b=Image.open(f'/tmp/legni/{leg}/door_bottom.png')
            p=Image.new('RGBA',(16,32)); p.paste(a,(0,0)); p.paste(b,(0,16)); W.paste(p.resize((S,S*2),Image.NEAREST),(x,y),p.resize((S,S*2),Image.NEAREST))
            continue
        t=Image.open(f'/tmp/legni/{leg}/{f}.png').convert('RGBA')
        if f in ('sapling',):
            W.paste(t.resize((S,S),Image.NEAREST),(x,y+S//2),t.resize((S,S),Image.NEAREST)); continue
        if f in ('trapdoor','leaves'):
            W.paste(t.resize((S,S),Image.NEAREST),(x,y+S//2),t.resize((S,S),Image.NEAREST)); continue
        # blocchi: 2 in verticale, come in gioco
        p=Image.new('RGBA',(16,32)); p.paste(t,(0,0)); p.paste(t,(0,16))
        W.paste(p.resize((S,S*2),Image.NEAREST),(x,y))
W.save(sys.argv[1] if len(sys.argv)>1 else '/mnt/user-data/outputs/legni_base.png')
