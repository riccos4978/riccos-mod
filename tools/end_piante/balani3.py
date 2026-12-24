exec(open('misti2.py').read().split("M={}")[0])
M={}
M['10E balani, filare obliquo']=img(balani([((0,1),GROS),((4,0),MEDIO),((3,4),MEDIO),((6,3),GROS),((7,7),MEDIO),((10,6),GROS),((10,10),MEDIO),((13,9),PICC),((13,12),GROS),((1,9),PICC),((3,13),MEDIO),((12,1),PICC),((7,12),PICC)]),BAL)
M['10F balani, grappolo grande']=img(balani([((4,4),GROS),((8,4),GROS),((6,7),GROS),((3,8),MEDIO),((10,8),MEDIO),((6,11),MEDIO),((2,4),PICC),((12,5),PICC),((9,12),PICC),((1,13),MEDIO),((13,1),MEDIO),((1,0),PICC),((14,13),PICC)]),BAL)
M['10G balani, piccoli sparsi']=img(balani([((1,1),MEDIO),((5,1),PICC),((8,2),MEDIO),((12,1),PICC),((3,5),PICC),((6,5),GROS),((11,5),MEDIO),((14,7),PICC),((1,9),MEDIO),((5,10),PICC),((8,10),MEDIO),((12,10),GROS),((2,13),PICC),((6,13),MEDIO),((10,14),PICC)]),BAL)
from PIL import ImageDraw, ImageFont
W=128
fnt=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14)
pietra=Image.open(V+'stone.png').convert('RGBA').resize((W,W),Image.NEAREST)
out=Image.new('RGB',(4*(W+40)+30,2*W+70),(40,38,48));d=ImageDraw.Draw(out)
tutti={'10D balani, gruppetti più pieni':Image.open('10D.png').convert('RGBA'),**M}
for k,(n,im) in enumerate(tutti.items()):
    x=25+k*(W+40); y=15; t=im.resize((W,W),Image.NEAREST)
    out.paste(pietra,(x,y)); out.paste(t,(x,y),t); out.paste(pietra,(x,y+W)); out.paste(t,(x,y+W),t)
    ac=Image.new('RGBA',(W,W//2),(40,80,190,110)); out.paste(ac,(x,y+W+W//2),ac)
    num,nome=n.split(' ',1)
    d.text((x,y+2*W+6),num+'  '+nome.split(', ')[0],fill=(240,240,240),font=fnt)
    d.text((x,y+2*W+24),nome.split(', ')[1],fill=(190,190,200),font=fnt)
    im.save(num+'.png')
# parete di prova: le quattro mescolate a caso, per vedere se insieme si ripetono
import random; rr=random.Random(5); P=Image.new('RGB',(4*W,2*W))
for by in range(2):
    for bx in range(4):
        P.paste(pietra,(bx*W,by*W)); t=list(tutti.values())[rr.randrange(4)].resize((W,W),Image.NEAREST); P.paste(t,(bx*W,by*W),t)
P=P.resize((2*W,W),Image.NEAREST)
fin=Image.new('RGB',(out.width,out.height+W+40),(40,38,48)); fin.paste(out,(0,0)); fin.paste(P,(25,out.height+5))
ImageDraw.Draw(fin).text((25+2*W+15,out.height+20),"parete con le 4 varianti\nmescolate a caso",fill=(220,220,220),font=fnt)
fin.save('/home/claude/doc_img/balani_varianti.png')
