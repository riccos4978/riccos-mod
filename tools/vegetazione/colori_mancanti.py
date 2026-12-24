"""Piante per i colori con meno di 4 varianti. Stesso metodo: disegno a mano, una passata di ombre, basi diverse."""
from PIL import Image, ImageDraw, ImageFont
exec(open('fiori_nuovi.py').read().split('\nD={}\n')[0])
def V2(**k):
    """VERDE con dei colori in più."""
    return dict(VERDE,**k)
ARG=dict(VERDE,O=(52,56,52),d=(84,90,84),m=(118,124,116),b=(150,156,148),l=(184,188,180),L=(214,216,210),p=(150,110,150),P=(186,150,186))
ART=dict(VERDE,O=(48,58,50),d=(80,92,82),m=(112,124,112),b=(146,156,142),l=(178,186,172),L=(206,212,200),y=(190,180,110))
NER=dict(VERDE,k=(24,16,30),K=(46,32,58),j=(78,58,96),y=(220,180,60))
BRO=dict(VERDE,c=(110,58,24),C=(150,86,36),D=(188,124,56),E=(218,166,94),y=(230,200,90))
SOR=dict(VERDE,O=(52,46,26),d=(84,76,40),m=(118,108,58),b=(150,138,78),l=(182,170,104),c=(104,52,24),C=(146,80,36),D=(184,118,54))
LIM=dict(VERDE,g=(140,170,20),G=(184,210,40),H=(220,236,110),x=(96,120,10))
GRN=dict(VERDE,O=(18,40,20),g=(50,110,50),G=(80,150,70),H=(130,190,110),x=(30,70,34),y=(200,200,90),w=(220,236,200))
CYA=dict(VERDE,c=(20,130,150),C=(40,176,190),Q=(130,220,226),x=(10,80,100),k=(30,50,60),w=(230,248,248),y=(240,220,110))
AZZ=dict(VERDE,c=(70,140,220),C=(110,176,240),Q=(180,214,250),y=(250,220,80),x=(40,90,170))
BLU=dict(VERDE,v=(30,56,170),V=(52,92,212),U=(120,156,236),x=(18,30,110),w=(220,226,240),k=(20,20,40))
D={}
# ---------- grigio ----------
D['grigio|1 orecchie d\'orso']=img([
"","","","......P","......p",".....Pp","......m.","......m",
"..L...m...L","..lL..m..Ll",".lbLl.m.lLb","..lbbLmLlbl.","..ldbLmLbdl","..dbbmmmbbd","...OdmmmdO","....OOOO",],ARG)
D['grigio|2 artemisia']=img([
"","","","...L....L","..lLl..lLl...L","...l....l..lLl","..l.m..m.l..l","...lm..m..lm",
"..L.m.m.L.m","..lL.mm.lLm..L",".l.lbmm.lb.llL","..lbmbmmbmlb","...dbmmmmbd","...OdmmmdO","....OOdOO","",],ART)
D['grigio|3 cineraria']=img([
"","","","","..y.y....y.y",".yy.yy..yy.yy","..lL.Ll.lL.Ll",".lLlbLllLlbLl",
"lLbLlbLlLbLlb",".lbLbLbmLbLb",".dlbLbmmbLbd","..dbbmmmmbd.","...dbmmmbd","...OdmmmdO","....OOOO","",],ART)
# ---------- nero ----------
D['nero|1 iris nero']=img([
"","......j",".....jKj","....kKyKk","...KkkykkK","...k.kkk.k","......m","......m",
"..l...m...l","..b...m..lb","..bl..m..bd","...b..m.lb","...bl.m.bd","...dbmmmbd","....OdmdO","....OOOO",],NER)
D['nero|2 tulipano nero']=img([
"","","","...j.j......j.j","...KjK......KjK","...kKk..j.j.kKk","...kkk..KjK.kkk","....m...kKk..m",
"....m...kkk..m","..l.m....m..m.l","..lbm....m..mlb","...bml...m.mbd","...dbml..mmbd","....dbmmmbd","....OdmmdO","....OOdOO",],NER)
D['nero|3 malvarosa nera']=img([
".......j",".......K","......jKj","......KkK","......kKk","......m.",".....jKj",".....KkKm",
".....kKk","......m.jKj","..l...m.KkK","..lb..m.kKk","...bl.mm..l","...dbmmmlbd","....dbmmbd","....OdmdO",],NER)
# ---------- marrone ----------
D['marrone|1 crisantemo bronzo']=img([
"","","","..E.E.....E.E",".EDCDE...EDCDE","..DCcCD.D.DCcCD",".EDCcDE.EDCcDE","..DCD.....DCD",
"...m.......m","...m...E.E.m","..lm..EDCDEm","..lb.m.DCcD.lb","...bl.m.DC..lb","...dbmmm..mbd","....dbmmmmbd","....OddOddO",],BRO)
D['marrone|2 sorgo selvatico']=img([
"....C.....C","...DCc...DCc....","...CcD...CcD","....c.C...c.C","....m.DCc.m.DCc","....m.CcD.m.CcD","....m..c..m..c","....m..m..m..m",
"...m...m.m...m","..lm...mm..lm","..lbm..m..lb","...bl.mm.lb","...dblmmlbd","....dbmmbd","....OdmdO","....OOOO",],SOR)
# ---------- verde lime ----------
D['lime|1 euforbia']=img([
"","","...GH...HG","..GgHG.GHgG","..gGxG.GxGg","...gm...mg","..GH.m.m.HG",".GgHGmmGHgG",
".gGxG.m.GxGg","..g.m.m.m.g","..lm..m..m.l","..lbm.m.m.lb","...bdmmmmbd","....dbmmmbd","....OdmmdO","....OOdOO",],LIM)
D['lime|2 alchemilla']=img([
"","","","...H.G.H..H.G.H","..GHGgHG.GHGgHG","...gGxG...gGxG","....m.......m","....m..H.G..m",
"....m.GHGgHm","..L..m.gGxG.L",".lLl.m..m..lLl","lbLblm..m.lbLbl",".dbbdmmmmbdbbd","..d.dbmmmbd.d","....OdmmdO","....OOOO",],LIM)
D['lime|3 fiore di tabacco']=img([
"","","..H...H.......","..GH.HG...H...H","...GgG....GH.HG","..H.x.H....GgG","...m......H.x.H","...m.......m",
"...m.......m","..lm..H..H.m","..lbm.GHHG.m.l","...bl.GgG.m.lb","...dbm.x.m.lbd","....dbmmmmbd","....OdmmdO","....OOdOO",],LIM)
# ---------- verde ----------
D['verde|1 elleboro verde']=img([
"","","","..H.G......H.G",".HGgGx....HGgGx","..GyyG.....GyyG","..xGGx.....xGGx","...xm.......xm",
"....m.......m","..L..m.....m..L",".lLl..m...m..lLl","lbLbl.m.m..lbLbl",".dbbd.mmm..dbbd","..ddbmmmmmbdd","....OdmmmdO","....OOOOO",],GRN)
D['verde|2 orchidea verde']=img([
"","","...H.H","..HwGwH","...GxG....H.H","...xyx...HwGwH","....m.....GxG","....m.....xyx",
"....m......m","...m.......m","..L..m...m..L",".lLl..m.m..lLl","lbLbl.mm..lbLbl",".dbbd.mm..dbbd","..ddbmmmmbdd","...OdmmmdO",],GRN)
# ---------- ciano ----------
D['ciano|1 nigella']=img([
"","","..Q.Q.....Q.Q",".QCkCQ...QCkCQ","..CkkC.Q.QCkkC",".QCkCQQCkCQkCQ","..Q.QCkkCkQ.Q","...m..QCkCQ.m",
"...m...Q.Q..m","..L.m...m..m.L","..lL.m..m.m.lL",".l.lb.m.mm.lb.",".....bmmmmb","...l.dbmmbd.l","....OdmmdO","....OOdOO",],CYA)
D['ciano|2 convolvolo']=img([
"","","..QQC......QQC",".QCwwCx...QCwwCx",".CwywCx...CwywCx",".QCwwCx...QCwwCx","..xCCx.....xCCx","...lm......lm",
"..l..m....m..l","..lbm.m..m.lb","...b.m.mm..b","..lbl.m.m.lb.","...dblmmmlbd","....dbmmmbd","....OdmmdO","....OOdOO",],CYA)
D['ciano|3 cicoria']=img([
"","..Q.Q","..QCQ...Q.Q",".QCyCQ..QCQ","..QCQ..QCyCQ","..Q.Q...QCQ.Q.Q","...m....Q.Q.QCQ","...m....m..QCyCQ",
"....m....m..QCQ","....m...m....m","..l..m..m...m",".lb...m.m..m..l","..lb..mmm.m.lb","...dbmmmmmmbd","....OdmmmdO","....OOdOO",],CYA)
# ---------- azzurro ----------
D['azzurro|1 nontiscordardimé']=img([
"","","......C.C","..C.CCQyQC","CQyQC.CQC.C.C","..CQC.C.CCQyQC","..C.C..m..CQC","...m...m..C.C",
"...m...m...m","...m...m..m","..l.m..m..m.l","..lbm.m.m.mlb","...bl.mmm.lb","...dbmmmmbd","....OdmmdO","....OOdOO",],AZZ)
# ---------- blu ----------
D['blu|1 genziana']=img([
"","","","..U.U.....U.U","..VwV.....VwV","..vVv.....vVv","..xvx.U.U.xvx","...x..VwV..x",
"...m..vVv..m","...m..xvx..m","..lm...x..m.l","..bml..m.m.lb","...bdlmmm.lbd","....dbmmmbd","....OdmmdO","....OOdOO",],BLU)
D['blu|2 borragine']=img([
"","","...U......U","..UVkVU..UVkVU","...VVV....VVV","...xvx....xvx","....m..U...m","....m.UVkVUm",
"..L..m.VVV.m","..lL.m.xvx.m..L",".lbLl.m.m.m..lLl","lbLbblm.m.m.lbLb",".dbbbdmmmm.lbbd","..ddbbmmmmbbd","....OdmmmmdO","....OOdddOO",],BLU)
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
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
        im.save(f"colore_{c}_{nome.split(' ')[0]}.png")
out.save('/home/claude/doc_img/colori_mancanti.png'); print(out.size)
