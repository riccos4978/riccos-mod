"""Terzo giro di fiori, stesso metodo: disegno a mano, una passata di ombre, basi di foglie diverse."""
from PIL import Image, ImageDraw, ImageFont
exec(open('fiori_nuovi.py').read().split('\nD={}\n')[0])
CAR=dict(VERDE,O=(36,54,44),d=(60,84,70),m=(90,116,98),b=(122,148,126),l=(156,180,158),L=(196,214,196),p=(130,60,150),P=(170,96,190),Q=(206,150,222),x=(84,36,100))
ECH=dict(VERDE,p=(196,84,130),P=(226,124,164),Q=(244,170,200),c=(150,80,30),C=(196,120,40))
CAL=dict(VERDE,o=(214,110,20),R=(240,150,30),S=(252,196,80),c=(130,60,20))
MAR=dict(VERDE,p=(170,70,120),P=(206,112,160),Q=(232,164,198),x=(110,30,70),k=(80,20,50))
FRI=dict(VERDE,p=(130,50,90),P=(176,92,130),Q=(220,170,196),x=(80,24,56))
NIG=dict(VERDE,v=(80,120,200),V=(120,160,226),U=(186,210,244),x=(40,70,140),k=(60,60,90))
D={}
# cardo: palla viola spinosa su un calice verde-grigio, foglie grigie dentellate
D['A cardo']=img([
"",
"...Q.P.....Q.P",
"..QPPPp...QPPPp",
"..PPpPx...PPpPx",
"...pxx.....pxx",
"..lbmb.....lbmb",
"..bmbd.....bmbd",
"...m...L....m",
"...m..LlL...m",
"L..m...m...m..L",
"lb.m.L.m.L.m.lb",
".blbmlbmblbmlb",
"..lbmbmmmbmbd",
"l.dbmdmmdmdb.l",
".l.dOdmmdOd.l",
"....O.dd.O",],CAR)
# echinacea: cono arancio-bruno con i petali rosa che pendono in giù
D['B echinacea']=img([
"",
"",
"...cC.......cC",
"..CcCc.....CcCc",
".QPccPQ...QPccPQ",
".P.pp.P...P.pp.P",
"Q..m..Q...Q.m..Q",
"...m.........m",
"...m...cC...m",
"..m...CcCc..m",
"..m..QPccPQ.m",
".lm..P.mm.P.m.l",
"..lb...m..m.lb",
"...bl..m.m.lb",
"...dbl.mm.bd",
"....dbmmbd",],ECH)
# calendula: fiore arancio pieno a più giri di petali, foglie lunghe e morbide
D['C calendula']=img([
"",
"",
"",
"..S.S......S.S",
".SRSRS....SRSRS",
"..RocoR..RocoR",
".SRcccRS.SRcccR",
"..oRoR....oRoR",
"...m.......m",
"...m.......m",
"..lbm....lbm",
".lbbm.m.lbm..l",
"..dbm.mlbbm.lb",
"...dbmmmmbmbd",
"....dbmmmmbd",
"....OddOddO",],CAL)
# giglio martagone: fiori a turbante con i petali arricciati all'indietro, che pendono dallo stelo
D['D giglio martagone']=img([
"......m",
".....mm",
"....m..m",
"...m....m",
"..Q.Q..Q.Q",
"..PQP..PQP",
"..xpx..xpx",
"...k....k",
"......m",
"......m",
".l.l..m.l.l",
"..lb..m.lb",
".l.bl.m.b.l",
"..l.bmmmb.l",
"....dbmbd",
"....OdmdO",],MAR)
# fritillaria: campanella a scacchi che pende da uno stelo curvo, foglie sottili come erba
D['E fritillaria']=img([
"",
"....mm",
"...m..m......mm",
"..m....m....m..m",
"..m....PQ..m...m",
".PQ....QP..m..PQ",
".QP....pQ..m..QP",
".pQ....xp..m..pQ",
".xp........m..xp",
"..m.....m..m",
"..m.....m.m",
"..lm...m..m..l",
"...lm..m.m..lb",
"...blm.mm.lb",
"....dbmmmbd",
"....Odmmd",],FRI)
# nigella: fiore azzurro a stella con il cuore scuro, avvolto da foglie sottilissime a ciuffo
D['F nigella']=img([
"",
"",
"..U.U.....U.U",
".UVxVU...UVxVU",
"..VkV.U.U.VkV",
".UVxVU.UVxVU..",
"..l.lb.VkV.lb.l",
".l.lbm.VxV.bml.",
"..l.b.l.m.lb.l",
".l.l.lbmlbm.l",
"..l..lbmmb.l",
".l.l..bmmb..l",
"..l.lbmmmbl.",
"...l.dbmbd.l",
"....OdmdO",
"....OOdOO",],NIG)
S=7; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',16)
V='/home/claude/jar264/assets/minecraft/textures/block/'
W=144; cols=3
out=Image.new('RGB',(cols*(W+50)+30,2*(2*W+70)+10),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(D.items()):
    n,nome=k.split(' ',1); im=ombreggia(im); im.save(f'fiore3_{n}.png')
    x=20+(i%cols)*(W+50); y=10+(i//cols)*(2*W+70)
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(Image.open(V+'grass_block_side.png').convert('RGBA').resize((W,W),0),(x,y+W))
    pic=im.resize((32,32),0); out.paste((52,50,60),(x+W+6,y+W-34,x+W+40,y+W)); out.paste(pic,(x+W+7,y+W-33),pic)
    d.text((x,y+2*W+8),n,fill=(255,220,120),font=fb); d.text((x+22,y+2*W+9),nome,fill=(235,235,235),font=f)
out.save('/home/claude/doc_img/fiori_nuovi_3.png')
