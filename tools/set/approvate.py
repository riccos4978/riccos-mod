"""Tavola di tutte le texture approvate dei set d'ametista e d'ambra, più le due ancora da confermare."""
from PIL import Image, ImageDraw, ImageFont
V='/home/claude/jar264/assets/minecraft/textures/block/'
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
righe=[('ametista',[('1 grezza (vanilla)',V+'amethyst_block.png',0),('2 levigata',  'levcal_ametista_2.png',1),
                    ('3 mattoni','/home/claude/riccos-mod/tools/ametista/A_deepslate_bricks.png',1),('4 colonna','col_ametista_1.png',1),('5 colonna sopra','col_ametista_cima.png',1)]),
       ('ambra',   [('6 grezza (c\'è già)',T+'ambra/amber_block.png',0),('7 levigata','levmix_ambra_C.png',1),
                    ('8 mattoni (già)',T+'ambra/amber_bricks.png',0),('9 colonna','col_ambra_2.png',1),('10 colonna sopra','col_ambra_cima.png',1)]),
       ('da confermare',[('11 olivina levigata','polished_olivine.png',2),('12 cima del porfido','porphyry_pillar_top.png',2)])]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(130+5*(W+40),len(righe)*(W+40)+40),(40,38,48)); d=ImageDraw.Draw(out)
d.text((130,8),'giallo = texture nuova   azzurro = da confermare   grigio = esiste già',fill=(220,220,220),font=f)
col={0:None,1:(255,220,120),2:(120,200,255)}
for r,(nm,v) in enumerate(righe):
    y=34+r*(W+40); d.text((10,y+W//2-8),nm,fill=(255,255,255),font=fb)
    for i,(lab,p,k) in enumerate(v):
        x=130+i*(W+40)
        if col[k]: d.rectangle((x-3,y-3,x+W+2,y+W+2),outline=col[k],width=2)
        out.paste(Image.open(p).convert('RGB').crop((0,0,16,16)).resize((W,W),0),(x,y))
        d.text((x,y+W+6),lab,fill=col[k] or (180,180,180),font=f)
out.save('/home/claude/doc_img/texture_approvate.png')
# muretto di prova: levigata, mattoni e colonne insieme
m=Image.new('RGB',(2*(6*24)+50,4*24+40),(40,38,48)); dm=ImageDraw.Draw(m)
for a,(nm,lev,mat,cs,ct) in enumerate((('ametista','levcal_ametista_2.png','/home/claude/riccos-mod/tools/ametista/A_deepslate_bricks.png','col_ametista_1.png','col_ametista_cima.png'),
                                      ('ambra','levmix_ambra_C.png',T+'ambra/amber_bricks.png','col_ambra_2.png','col_ambra_cima.png'))):
    t=lambda p:Image.open(p).convert('RGB').crop((0,0,16,16)).resize((24,24),0); x0=15+a*(6*24+20)
    for yy in range(4):
        for xx in range(6):
            p=cs if xx in (0,5) else (lev if yy==3 else mat)
            if yy==0 and xx in (0,5): p=ct
            m.paste(t(p),(x0+xx*24,10+yy*24))
    dm.text((x0,10+4*24+6),nm,fill=(230,230,230),font=f)
m.save('/home/claude/doc_img/muretto_prova.png')
