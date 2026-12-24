"""Seconda versione: ogni pianta ha una forma diversa (spiga, cuscino, rosetta, rampicante, fiore singolo, ombrella, campanelle pendenti...)."""
from PIL import Image, ImageDraw, ImageFont
exec(open('colori_mancanti.py').read().split('\nD={}\n')[0])
D={}
# ---------- grigio ----------
# orecchie d'orso: rosetta bassa di foglie pelose e una sola spiga lanosa con puntini rosa
D['grigio|1 orecchie d\'orso']=img([
"",".......L",".......lP",".......lb","......Pl.",".......lb",".......bP","......Pb.",
".......bm",".......lm","..L....bm...L",".lLl...bm..lLl","lLbLl..bm.lLbLl",".lbbLlLbmLlbbd","..ddbbbmmbbdd","....OddddO",],ARG)
# artemisia: ciuffo alto e sfrangiato, rami sottili che salgono storti
D['grigio|2 artemisia']=img([
".....L.....L","....Ll...Ll","..L..l..l..L","..lL.l.Ll.lL","...l.m.l..l","..L.lm.m.l.L","...lmLmm.l","..L.l.mlLm",
"...l.Lmm.l.L","..L.lm.mlLl","...lLmmml.","..lb.mmm.l","...dbmmmbd","....dbmmd","....OdmdO","....OOOO",],ART)
# cineraria: cuscino largo e basso di foglie lobate, bordo frastagliato, senza fiori
D['grigio|3 cineraria']=img([
"","","","","","","","..L.L..L.L..L",
".LlLlLLlLlLLlL.","LlbLlbLlbLlbLlb",".lbmLbmLbmLbmbd","LbmbLmbLmbLmbmd",".dbmbmdbmbmdbd.","..ddmddmddmdd","...OdOOdOOdO","",],ARG)
# ---------- nero ----------
# iris nero: un solo fiore alto, foglie a spada a ventaglio
D['nero|1 iris nero']=img([
"......j",".....jKj","....kKyKk","...KkkykkK","...k.kkk.k","......m","......m",".m....m....m",
".m....m....m","..m...m...m","..m.l.m.l.m","..bm.lmb.mb","...bmlmbmb","...dbmmmbd","....OdmdO","....OOOO",],NER)
# tulipano nero: un unico calice grande al centro, due foglie larghe ai lati
D['nero|2 tulipano nero']=img([
"","","....j.j.j","....KjKjK","....kKkKk","....kkKkk","....kkkkk",".....kkk",
"......m","..L...m...L","..lL..m..Ll","..lbL.m.Lbl","..lbbLmLbbl","...dbbmbbd","....OdmdO","....OOOO",],NER)
# malvarosa nera: spiga altissima, fiori lungo tutto lo stelo
D['nero|3 malvarosa nera']=img([
".......j",".......K","......jKj","......KkK","......kKk","......m.",".....jKj",".....KkKm",
".....kKk","......m.jKj","..l...m.KkK","..lb..m.kKk","...bl.mm..l","...dbmmmlbd","....dbmmbd","....OdmdO",],NER)
# ---------- marrone ----------
# crisantemo bronzo: cespuglio a cupola coperto di fiorellini, senza steli visibili
D['marrone|1 crisantemo bronzo']=img([
"","","","","....E.DE.E","..EDCbDCDmDE",".EDCcmEDcCbDE",".DCbDCcmDCcDE",
"EDcmECbDEmDCcD",".DbDCcmDCbDCd",".lbmDcbmDcmbd","..dbmbmmbmbd","...dbmmmmbd","....dbmmbd","....OdmmdO","....OOOO",],BRO)
# sorgo: erba alta con le pannocchie pesanti che pendono in giù
D['marrone|2 sorgo selvatico']=img([
"....mm.....mm","...m..m...m..m","..m...Dm.m...D","..m...Cc.m...C","..m...cD.m...c","..m...C..m...D","..m......m",".m.......m",
".m...m...m...m","..m..m..m...m","..lm.m..m..m","...lmm.m..m","...dlmmm.lb","....dbmmmbd","....OdmmdO","....OOdOO",],SOR)
# ---------- verde lime ----------
# euforbia: colonne di foglie fitte e in cima una sola grande ombrella verde acido
D['lime|1 euforbia']=img([
"","...H.G.H.G.H","..GHgGHgGHgG","..gGxGgGxGgx","...gm.gm.gm","....m.mm.m",".....mmm","...l.lmm.l.",
"..lbl.mm.lb","...lb.mm.lbl","..lbl.mmlb.","...lbmmmlbl","..lbbmmmmbl","...dbmmmbd","....OdmdO","....OOOO",],LIM)
# alchemilla: cuscino basso di foglie tonde smerlate e una schiuma di fiorellini sopra
D['lime|2 alchemilla']=img([
"","","","","","..H.G..H.GH..G",".GHgHG.GHgHGHg","..gGxg..gGxgG.",
"...m..m..m..m","..lLl.lLl.lLl.",".lLbLllLbLllLbl","lbLbblbLbblbLbb",".dbbdbdbbdbdbbd","..dd.dd.dd.dd","...O.OO.OO.O","",],LIM)
# fiore di tabacco: stelo che si ramifica in alto con trombette che pendono giù
D['lime|3 fiore di tabacco']=img([
"......m","....mm.mm","...m.....m","..m...m...m","..H..m.m..H","..G..H.H..G","..g..G.G..g","..x..g.g..x",
"......x.x","......m","..L...m...L","..lL..m..Ll","..lbL.m.Lbl","...dbLmLbd","....OdmdO","....OOOO",],LIM)
# ---------- verde ----------
# elleboro verde: coppe che si chinano su steli corti, grandi foglie palmate sotto
D['verde|1 elleboro verde']=img([
"","","","","","....m....m","...m.m..m.m","..Gx..mm..xG",
".HGg..m..gGH","..yG..m..Gy",".L.L..m..L.L","lLbLl.m.lLbLl",".lbLbLmLbLbd.","lbdbLbmbLbdbl",".dd.dbmbd.dd","....OdmdO",],GRN)
# orchidea verde: un unico stelo ad arco con i fiori in fila lungo la curva
D['verde|2 orchidea verde']=img([
"","","....mmm","...m...mm","..m......m.H",".m.......HwH",".m.......GxG",".m....H..xy",
".m...HwH","..m..GxG","..m..xy...H.H","..m......HwGwH","...m...L..GxG","..lLl.mlLl.xy",".lbLbbmbLbl",".dbbddmdbbd",],GRN)
# ---------- ciano ----------
# nigella: un solo fiore grande in cima, avvolto da un ciuffo di foglie a filo (linee, non scacchiera)
D['ciano|1 nigella']=img([
"","","....Q.C.Q","...QCkkCQ","..l.CkyC.l","...lQCCQl.","..l..mm..l","...l.m..l",
"..l.lm.l.l","...l.ml.l","..l.lm.l..l","...l.mml.l.","....lmm.l","...dbmmbd","....OdmdO","....OOOO",],CYA)
# convolvolo: rampicante steso a terra, foglie a cuore e trombette rivolte verso di noi
D['ciano|2 convolvolo']=img([
"","","","","","","..QQC",".QCwwCx.....QQC",
".CwywCx...QCwwCx",".QCwwCx...CwywCx","..xCCxml..QCwwCx","...lbm.mlLxCCx","lLlb.mml.lbm.lLl","lbLbmmlbLbmmlbLb",".dbdddbddbddbdd","..O.OO.OO.OO.O",],CYA)
# cicoria: stelo rigido che si spezza a zigzag, fiori sparsi direttamente sui rami
D['ciano|3 cicoria']=img([
"..Q.Q","..QyQ","...m.Q.Q","...m.QyQ","..m...m.Q.Q",".QyQ..m.QyQ",".Q.Q.m...m","...m.m...m",
"....mm..m","....m..m.Q.Q","....m.m..QyQ","....mm...m","..l.m...m","..lbm.mm.lb","...dbmmmbd","....OdmdO",],CYA)
# ---------- azzurro ----------
# nontiscordardimé: tappeto basso e largo di fiorellini a mazzetti
D['azzurro|1 nontiscordardimé']=img([
"","","","","","","","..C.C....C.C",
".CQyQCC.CQyQC.C","..CQCQyQ.CQCQyQ","C.C.CQC.C.CC.QC","QyQmlCmlmQyQm.","lCQlbmlbmlCbmlb",".lbdbdlbdbdbbd.","..dd.dd.dd.dd.","...O.OO.OO.O",],AZZ)
# ---------- blu ----------
# genziana: cuscinetto quasi senza stelo, trombette grandi che guardano in su
D['blu|1 genziana']=img([
"","","","","","","..U.U...U.U","..VwV...VwV",
"..vVv.U.vVv.U.U","..xvx.VwVxvx.VwV","...x.lvVvlx..vVv","..lLl.xvx.lLlxvx",".lLbLl.x.lLbLlx.","lbLbblLlLlbLbbl",".dbbdbbdbbdbbd","..dd.OddOd.dd",],BLU)
# borragine: steli pelosi che si piegano, stelline blu che pendono all'ingiù
D['blu|2 borragine']=img([
"","....mm.....mm","...m..m...m..m","..m...m..m....m","..m..xvx.m..xvx","..m..VVV.m..VVV","..m.UVkVU.m.UVkVU"[:16],"..m...U..m...U",
".m.......m","..m..xvx.m","..m..VVV.m...L","..m.UVkVUm..lLl","..lL..U.m.lLbLl",".lLbLl.mmlbLbbd","lbLbbdbmmbdbbd",".dbd.OdmmdO.dd",],BLU)
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
VB='/home/claude/jar264/assets/minecraft/textures/'
COLORI=[('grigio','gray'),('nero','black'),('marrone','brown'),('lime','lime'),('verde','green'),('ciano','cyan'),('azzurro','light_blue'),('blu','blue')]
gruppi={}
for k,im in D.items():
    c,nome=k.split('|'); gruppi.setdefault(c,[]).append((nome,ombreggia(im)))
RH=2*W+40
out=Image.new('RGB',(150+3*(W+70)+20,len(COLORI)*RH+20),(40,38,48)); d=ImageDraw.Draw(out)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
for r,(c,cv) in enumerate(COLORI):
    y=10+r*RH
    if r%2: d.rectangle((0,y-6,out.width,y+RH-10),fill=(46,44,54))
    out.paste(Image.open(VB+f'block/{cv}_wool.png').convert('RGBA').resize((40,40),0),(12,y+W-20))
    dye=Image.open(VB+f'item/{cv}_dye.png').convert('RGBA').resize((32,32),0); out.paste(dye,(60,y+W-16),dye)
    d.text((12,y+W+26),c,fill=(240,240,240),font=fb)
    for k,(nome,im) in enumerate(gruppi[c]):
        x=150+k*(W+70); t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(grass,(x,y+W))
        d.text((x,y+2*W+4),nome,fill=(255,220,120),font=f)
        im.save(f"colore2_{c}_{nome.split(' ')[0]}.png")
out.save('/home/claude/doc_img/colori_mancanti.png')
