"""Ritocchi: steli da 1 pixel, disposizioni diverse, e basi di foglie diverse per ogni pianta."""
from PIL import Image, ImageDraw, ImageFont
exec(open('fiori_nuovi.py').read().split('\nD={}\n')[0])
GAR2=dict(GAR,h=(70,96,82),H=(104,132,116),k=(44,64,54))   # base grigio-verde scura: stessa famiglia delle foglie
D={}
# croco: tre fiori ad altezze diverse, steli sottili, ciuffo di foglie strette a ventaglio
D['3 croco']=img([
"",
"",
"........U.U",
".......VUyUV",
".......vVYVv",
"..U.U..xvyvx",
".VUyUV..xvx",
".vVYVv...m..U.U",
".xvyvx...m.VUyUV",
"..xvx...m..vVYVv",
"..l.m...m..xvyvx",
"..b..m..m.l.xvx",
".l..b.m.m.b.m.l",
"..l..bmmmbmm.b",
"...dbmdmmdmmd",
"....OdOddOO",],CRO)
# giglio di mare: un fiore alto e uno basso piegato, stelo da un pixel, foglie a nastro larghe sulla sabbia
D['6 giglio di mare']=img([
"",
".....W.W.W",
"......wyw",
".....WwywW",
"......qwq",
".......m",
".......m....W.W",
".......m...WwywW",
"..L....m....qwq",
"..lb...m....m",
"...lb..m...m...L",
"t...lb.m...m..lb",
".lb..lbmb.m.lbd",
"..lbblbmmbmbbd",
"..OdmddmmddOO",
"...OOddOdOO",],GIG)
# digitale: campanelle a destra dello stelo, ognuna con la bocca chiara e l'ombra sotto; foglie larghe alla base
D['A digitale']=img([
"......Q",
".....QPx",
"......Pp",
"......mQP",
"......mPpx",
"......mQP",
"......mPpx",
"......mwPp",
"......mQPx",
"......mPpx",
"..lL..m.....",
".lbLl.m..lL",
"..lbbLm.lLbl",
"..dbbmmLbbld",
"...dbbmmbbd",
"....OdmdO",],DIG)
# garofano: base grigio-verde scura invece del verde, più ombre sui fiori, foglie sottili e dritte
D['B garofano selvatico']=img([
"",
"",
"..Q.Q......Q.Q",
".QPQPQ....QPQPQ",
"..PpPp.Q.Q.PpPp",
"...xpxQPQPQ.xpx",
"....G..PpPp..G",
"....g..xpxp..g",
"..G.g....G...g.G",
"..g.g....g..g..g",
"...gG.g..g.g.gG",
"...hg.Gg.g.gGh",
"....hgHgHggHh",
"....khhghhhk",
".....khhhk",
"......kk",],GAR2)
# aquilegia: invariata nei fiori, base nuova con foglie divise a trifoglio
D['C aquilegia']=img([
"",
"..x.....x",
"...x...x",
"..VUV.VUV",
"..vwv.vwv",
"..xyx.xyx",
"...m...m....x",
"...m...m...x",
"....m.m...VUV",
"....m.m...vwv",
".lL..m...mxyx",
"lbLb.m..m",
".bdlbm.m.lLl",
"..d.dbmmlbLbl",
".....Odmdbdb.",
"......OdO.d",],AQU)
# malva: fiori uguali, foglie basse tonde e lobate a destra e sinistra
D['E malva']=img([
"",
"",
"",
"..QP........QP",
".QPsP......QPsP",
".PsxsP.QP..PsxsP",
"..PsP.QPsP..PsP",
"...p..PsxsP..p",
"...m...PsP...m",
"...m....m...m",
"..lLm...m..m",
".lbLbm..m.m.lL",
".lbbd.m.mm.lbLb",
"..dd...mm..bbbd",
".......dmd..dd",
"......OdO",],MAL)
# verbasco: spiga uguale, rosetta di foglie larghe e pelose stesa a terra
D['F verbasco']=img([
"......Y",
".....ZY",
"......Yx",
".....YZy",
"......yY",
".....ZYx",
"......Yy",
".....yZY",
"......Yx",
"......m",
"......m",
"..L...m...L",
".lLl..m..lLl",
"lbLbllmllbLbl",
".dbbbbmbbbbd",
"..OddddddO",],VER)
S=7; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
sotto={'2':'coarse_dirt','6':'sand'}
tutti=[('2','aloe in fiore',Image.open('nuova_2.png').convert('RGBA'))]
for k,im in D.items():
    n,nome=k.split(' ',1); o=ombreggia(im)
    if n=='B': o=ombreggia(o)          # al garofano un'ombra in più
    o.save(f'fiore2_{n}.png'); tutti.append((n,nome,o))
cols=4
out=Image.new('RGB',(cols*(Wd+40)+20,2*(2*Wd+60)),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,nome,im) in enumerate(tutti):
    x=15+(i%cols)*(Wd+40); y=8+(i//cols)*(2*Wd+60)
    t=im.resize((Wd,Wd),0); out.paste(t,(x,y),t); out.paste(Image.open(V+sotto.get(n,'grass_block_side')+'.png').convert('RGBA').resize((Wd,Wd),0),(x,y+Wd))
    d.text((x,y+2*Wd+6),n,fill=(255,220,120),font=f); d.text((x,y+2*Wd+22),nome,fill=(230,230,230),font=f)
out.save('/home/claude/doc_img/piante_nuove.png')
