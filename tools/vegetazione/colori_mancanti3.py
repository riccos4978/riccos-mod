"""Terzo giro: grigi per il bosco pallido, tulipani vanilla ricolorati, e i colori da rifare."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
exec(open('colori_mancanti.py').read().split('\nD={}\n')[0])
# muschio pallido del bosco pallido (vanilla): grigio-verde spento
PAL=dict(O=(48,52,48),d=(70,76,70),m=(92,98,90),b=(116,122,112),l=(142,148,136),L=(170,176,164))
FAN=dict(PAL,w=(226,226,222),W=(246,246,242),q=(186,184,184),k=(120,116,122))
LIC=dict(O=(54,58,56),d=(82,88,84),m=(110,116,110),b=(138,144,136),l=(166,170,162),L=(196,198,190),y=(150,128,110))
CAM=dict(PAL,p=(132,122,140),P=(166,156,174),Q=(200,192,206),x=(92,84,100))
COS=dict(VERDE,c=(70,26,20),C=(102,44,32),D=(136,70,50),E=(170,104,80),y=(90,60,30))
ZIN=dict(VERDE,g=(150,180,20),G=(190,216,50),H=(226,240,120),x=(100,130,10),y=(220,180,40))
MOL=dict(VERDE,g=(140,180,40),G=(176,212,70),H=(214,236,140),x=(90,130,30),w=(236,240,220))
AMA=dict(VERDE,O=(20,44,22),g=(54,112,44),G=(86,150,62),H=(130,186,96),x=(32,76,30))
ROV=dict(VERDE,O=(18,42,24),g=(70,130,70),G=(110,170,96),H=(160,206,140),x=(40,92,46))
AST=dict(VERDE,c=(20,130,150),C=(50,180,196),Q=(140,224,230),y=(240,200,60),Y=(252,230,120))
GIA=dict(VERDE,c=(16,112,128),C=(36,160,176),Q=(110,210,220),x=(8,70,86),w=(220,246,248))
D={}
# ---------- grigio (bosco pallido) ----------
# pipa fantasma: steli pallidi senza foglie, ognuno con un fiore chinato; sbuca dal muschio pallido
D['grigio|1 pipa fantasma']=img([
"","","","...qW.....Wq","..qwW.....Wwq","..kq..qW...qk","..q..qwW....q","..W..kq.Wq..W",
"..w..q.qwW..w","..w..W.k.q..w","..q..w..q.W.q","..w..w..W.w.w","..W.lw.lw.wlW","..lbmlbmlbmlb",".ldbmdbmdbmbd","..OdOOdOOdOO",],FAN)
# lichene a cespuglio: rametti grigi ramificati come piccole corna, con le punte brune
D['grigio|2 lichene a cespuglio']=img([
"","","","","","","...y...y..y","..L.L.L.L.L.y",
"...l..l.l..L.L","..L.l.lLl.l.l","...lLlmlLlLl",".L.lmlmlmlml.L","..lmbmbmbmbml","..dbmdbmdbmbd","..OdOdOdOdOdO","",],LIC)
# campanula pallida: stelo alto e curvo, campanelle grigio-lilla che pendono, foglie di muschio pallido
D['grigio|3 campanula pallida']=img([
"......mm",".....m..m","....m....m","....m.....P","....m....QPp","...P.....Pxp","..QPp.....x","..Pxp..m",
"...x...m","......m","..L...m","..lL..m...L","..lbL.m..Lbl","...dbLmLbbd","....OdmdO","....OOOO",],CAM)
# ---------- marrone ----------
# cosmo cioccolato: fiori singoli bruno scuro su steli lunghissimi e sottili, foglie a filo in basso
D['marrone|2 cosmo cioccolato']=img([
"..E.D","..DCcD.....E.D",".EDyCE.....DCcD","..DCD.....EDyCE","...m.......DCD","...m........m","...m...E.D..m","...m...DCcD.m",
"...m..EDyCEm","...m...DCD.m","...m....m..m","..lLm...m.m.l","..lbLm..mm.lb","...dbLmmmlbd","....OdmmdO","....OOOO",],COS)
# ---------- verde lime ----------
# zinnia lime: un unico fiore grande e piatto, a più giri di petali, su uno stelo solo
D['lime|2 zinnia']=img([
"","","...H.G.H.G","..HGgHGgHG.","..GgHxyGgHG.","..HGgxyxHgG","..GgHGxGgH","...G.gHg.G",
"......m","......m","..L...m...L","..lL..m..Ll","..lbL.m.Lbl","...dbLmLbd","....OdmdO","....OOOO",],ZIN)
# campane d'Irlanda: spiga alta e dritta piena di coppette verde lime, ognuna con il cuore bianco
D['lime|3 campane d\'Irlanda']=img([
"......H",".....HGg","......w","....HGgxH","....GwxGg","......m","....HGgHG","....GwmwG",
"....xGgx","......m","...HGgHGg","...GwmmwG","...xGgGgx","...dbmmmbd","....OdmdO","....OOOO",],MOL)
# ---------- verde ----------
# amaranto verde: cespuglio con lunghe code di fiori verdi che ricadono di lato
D['verde|1 amaranto verde']=img([
"","","...GH......HG","..gGHG....GHGg","..xg.G...G.gx","..g..g...g..g","..x..gG.Gg..x","..g...m.m...g",
"..x..m.m.m..x","..g..lbm.l..g","..x.lbmlbml.x",".l.lbmbmbml.l","..lbmbmmbmbl","...dbmmmmbd","....OdmmdO","....OOdOO",],AMA)
# rosa verde: cespuglietto con due rose a bocciolo verdi, petali stretti a spirale
D['verde|2 rosa verde']=img([
"","","..HG.......HG",".HGgH.....HGgH",".GgxgG...GgxgG","..GxgG....GxgG","...gx......gx","...m...HG...m",
"...m..HGgH..m","..lm..GgxG.m.l","..lbm..gx.m.lb","...bl.lmm..lb","...dblmmmlbd","....dbmmmbd","....OdmmdO","....OOdOO",],ROV)
# ---------- ciano ----------
# aster ciano: cespuglietto a cuscino pieno di margheritine ciano col cuore giallo
D['ciano|1 aster']=img([
"","","","","..C.C...C.C..C",".CQyQC.CQyQCCQC","..CQC.C.CQC.CyC",".C.C.CQyQC.C.QC","..m.l.CQC.l.m.","..lmbl.m.lbml","...lbmlmlbml","..lbmbmmbmbl","...dbmmmmbd","....dbmmbd","....OdmdO","....OOOO",],AST)
# giacinto ciano: spiga corta e fitta di campanelle, foglie larghe e carnose alla base
D['ciano|3 giacinto']=img([
"","","......Q",".....QCw","....QCcCQ","....CcwcC","....wCcCw","....QCcCQ",
"....CcwcC","....xCcCx",".....xcx","..L...m...L","..lL..m..Ll","..lbL.m.Lbl","...dbLmLbd","....OdmdO",],GIA)
# ---------- tulipani dalla sagoma vanilla, ricolorati ----------
def tulipano(base, scuri):
    """Prende il tulipano rosso vanilla e ricolora solo il fiore, gli stessi toni ma con un'altra rampa."""
    im=Image.open('/home/claude/jar264/assets/minecraft/textures/block/red_tulip.png').convert('RGBA'); px=im.load()
    pts=[]
    for y in range(16):
        for x in range(16):
            c=px[x,y]
            if not c[3]: continue
            h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
            if not (0.17<h<0.5 and s>0.2): pts.append((x,y))
    ls=[sum(px[p][:3]) for p in pts]; lo,hi=min(ls),max(ls)
    for p,l in zip(pts,ls):
        i=round((l-lo)/(hi-lo)*(len(scuri)-1)); px[p]=scuri[i]+(255,)
    return im
TUL={}
TUL['nero|2 tulipano nero']=tulipano(None,[(14,10,20),(30,20,40),(50,36,64),(80,62,98)])
TUL['blu|1 tulipano blu']=tulipano(None,[(14,24,90),(28,50,160),(52,92,212),(120,156,236)])
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
VB='/home/claude/jar264/assets/minecraft/textures/'
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
voci=[(k,ombreggia(im)) for k,im in D.items()]+list(TUL.items())
ordine=['grigio','nero','marrone','lime','verde','ciano','blu']
voci.sort(key=lambda kv: ordine.index(kv[0].split('|')[0]))
cols=4; RH=2*W+44
out=Image.new('RGB',(cols*(W+70)+20,((len(voci)+cols-1)//cols)*RH+20),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(voci):
    c,nome=k.split('|'); x=15+(i%cols)*(W+70); y=10+(i//cols)*RH
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(pale if c=='grigio' else grass,(x,y+W))
    d.text((x,y+2*W+4),c,fill=(170,170,180),font=f); d.text((x,y+2*W+20),nome,fill=(255,220,120),font=f)
    im.save(f"colore3_{c}_{nome.split(' ')[0]}.png")
out.save('/home/claude/doc_img/colori_mancanti_3.png')
