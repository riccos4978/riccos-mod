"""Altri fiori, stesso metodo: disegno a mano e una passata di ombre."""
from PIL import Image, ImageDraw, ImageFont
exec(open('piante_nuove2.py').read().split('\nD={}\n')[0])
DIG=dict(VERDE,p=(170,60,120),P=(214,104,164),Q=(240,170,206),x=(110,30,80),w=(250,236,240))
GAR=dict(VERDE,p=(200,50,90),P=(236,96,130),Q=(250,160,180),x=(140,24,60),g=(140,170,150),G=(176,200,180))
AQU=dict(VERDE,v=(98,70,170),V=(140,112,210),U=(200,186,240),x=(64,40,120),w=(244,240,250),y=(240,210,90))
RAN=dict(VERDE,y=(220,170,20),Y=(250,214,50),Z=(254,240,140),x=(160,110,10))
MAL=dict(VERDE,p=(170,80,170),P=(206,124,206),Q=(232,180,232),x=(110,40,120),s=(130,50,140))
VER=dict(VERDE,O=(40,52,36),d=(66,84,58),m=(98,116,84),b=(132,148,110),l=(168,180,140),L=(202,210,178),y=(220,180,30),Y=(250,220,70),x=(160,120,20),Z=(254,240,140))
D={}
D['A digitale']=img(["......Q",".....QP","......Px",".....PQ.","......pPx",".....QPw.","......pPx",".....PQw","......mpPx","..l...m.wx","..bl..m","...bl.m...lb","...dbmm..lbd","....dbmmbbd","....OdmmdO","....OOdOO",],DIG)
D['B garofano selvatico']=img(["","","..Q.Q......Q.Q",".QPQPQ....QPQPQ","..PpPp.Q.Q.PpPp","...xp.QPQPQ.xp","....G..PpPp..G","....g...xp..g","....g....G..g","..G.g....g.g","..gG.g..g.g..G","...gG.g.gg..gG","....gGgGgg.gG","....dgggggg","....OdggdO","....OOdOO",],GAR)
D['C aquilegia']=img(["","..x.....x","...x...x","..VUV.VUV","..vwv.vwv","..xyx.xyx","...m...m....x","...m...m...x","....m.m...VUV","....m.m...vwv","..l..m...mxyx","..bl.m..m.lb","...bdm.m.lbd","....dbmmmbd","....OdmmdO","....OOdOO",],AQU)
D['D ranuncolo']=img(["","","","","","..ZY.......ZY",".YyYy..ZY.YyYy","..yx..YyYy.yx","...m...yx...m","...m...m...m","..l.m..m..m.l","..lb.m.m.m.lb","...bl.mmm.lbd","....dbmmmbd","....OdmmdO","....OOdOO",],RAN)
D['E malva']=img(["","","","..QP........QP",".QPsP......QPsP",".PsxsP.QP..PsxsP","..PsP.QPsP..PsP","...p..PsxsP..p","...m...PsP...m","..lm....m...m.l","..lbm...m..m.lb","...bl.m.m.m.lb","...dbl.mmm.bd","....dbmmmbd","....OdmmdO","....OOdOO",],MAL)
D['F verbasco']=img(["......Y",".....ZY","......Yx",".....YZy","......yY",".....ZYx","......Yy",".....yZY","......Yx","......m","..lL..m..Ll",".lbLl.m.lLbl","..lbbLmLbbl","...dbbmbbd","...OdmmmdO","....OOdOO",],VER)
S=7; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
tutti=[('2','aloe in fiore',Image.open('nuova_2.png'),'coarse_dirt'),('3','croco',Image.open('nuova_3.png'),'grass_block_side'),('6','giglio di mare',Image.open('nuova_6.png'),'sand')]
for k,im in D.items():
    n,nome=k.split(' ',1); im=ombreggia(im); im.save(f'fiore_{n}.png'); tutti.append((n,nome,im,'grass_block_side'))
cols=5
out=Image.new('RGB',(cols*(Wd+40)+20,2*(2*Wd+60)),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im,sotto) in enumerate(tutti):
    x=15+(i%cols)*(Wd+40); y=8+(i//cols)*(2*Wd+60)
    im=im.convert('RGBA'); t=im.resize((Wd,Wd),0); out.paste(t,(x,y),t); out.paste(Image.open(V+sotto+'.png').convert('RGBA').resize((Wd,Wd),0),(x,y+Wd))
    d.text((x,y+2*Wd+6),n,fill=(255,220,120),font=f); d.text((x,y+2*Wd+22),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/piante_nuove.png')
