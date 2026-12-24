"""Quarto giro: pipa fantasma e carlina (grigio), sedum (lime), ortensia e rosa verde (verde)."""
from PIL import Image, ImageDraw, ImageFont
exec(open('colori_mancanti3.py').read().split('\nD={}\n')[0])
FAN2=dict(O=(70,72,72),d=(110,112,112),m=(150,152,152),b=(186,188,186),l=(214,216,212),L=(240,240,236),k=(90,90,98),p=(130,126,136))
CRL=dict(PAL,w=(214,212,206),W=(240,238,232),q=(170,168,164),y=(178,150,96),Y=(208,184,120))
SED=dict(VERDE,O=(30,56,28),d=(56,92,40),m=(88,130,56),b=(120,162,70),l=(156,192,92),L=(196,222,130),H=(228,244,120),G=(196,222,60),g=(150,180,30))
ORT=dict(VERDE,O=(16,40,22),g=(84,140,74),G=(124,180,104),H=(176,218,150),x=(50,100,52),w=(214,236,200))
ROS=dict(VERDE,O=(16,40,22),g=(76,138,72),G=(116,176,98),H=(166,212,140),x=(42,94,48),k=(26,66,34))
D={}
# pipa fantasma: tre steli carnosi bianchi, larghi due pixel, con la testa a campanella piegata in giù e le scaglie sullo stelo
D['grigio|1 pipa fantasma']=img([
"","","...LlL","..LlbbL.....LlL","..lbmbd....LlbbL","..dmdkd....lbmbd","...L.k.LlL.dmdkd","...lb..lbbL.L.k",
"...lb..bmbd.lb","...lbd.dmdk.lb","...lb..L.k.lbd","...lbd.lb..lb","...lb..lbdlbd","..pdbmplbdbmp","..OdmdOdmdmdO","...OOOOOOOO",],FAN2)
# carlina: stella d'argento piatta, quasi a terra, con il cuore dorato e le foglie spinose intorno
D['grigio|2 carlina']=img([
"","","","","","","","...W..w..W",
"....WwqwW.","..wWqYyqWw.","W.qwYyYwqwW","..wWqyYqWw..","...WwqwqW...","l.bWbmWbmbl.l",".lbmdbmdbmbl.","..OdOdOOdOdO",],CRL)
# sedum: tappeto basso di foglioline carnose con mazzetti di stelline verde lime sopra
D['lime|2 sedum']=img([
"","","","","","","","..H.G.....HGH",
".GHgHG..H.GgGH","..gGgH.HGHgG.","..mlm.GgGg.ml.",".lLmLlLmLlLmLl","lLbLbLbLbLbLbL",".dbdbdbdbdbdbd","..OdOdOdOdOdO","",],SED)
# ortensia verde: cespuglio con due grosse palle di fiorellini verdi, foglie larghe
D['verde|1 ortensia verde']=img([
"","","...HGH.....","..HGHGHG...HGH",".HGwGgHGx.HGHGHG",".GgHGgHGx.HGwGgHG"[:16],".xGgGxgx.GgHGgHGx"[:16],"..xGxgx..xGgGxgx",
"...l.m.....xGxgx","..lLm.m...l.m.l",".lLbLmlm.lLbm.Ll",".lbbLbmmlbLbbLbl","..dbbmmmmbbbbd","...dbmmmmbbd","....OdmmdO","....OOOO",],ORT)
# rosa verde: una rosa sola e piena, petali a spirale, gambo con le spine e due foglie
D['verde|2 rosa verde']=img([
"","","....HGH","...HGgHG","..HGkgGHG","..GgHkxgG","..xGgGgGx","...xGgGx",
"....xkx","..L..m","..lL.mk..L","..lbLm..Ll","...dbm.Lbl","....km.bd","....OmdO","....OOO",],ROS)
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
VB='/home/claude/jar264/assets/minecraft/textures/'
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
voci=[(k,ombreggia(im)) for k,im in D.items()]
out=Image.new('RGB',(len(voci)*(W+70)+20,2*W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(voci):
    c,nome=k.split('|'); x=15+i*(W+70); y=10
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(pale if c=='grigio' else grass,(x,y+W))
    d.text((x,y+2*W+4),c,fill=(170,170,180),font=f); d.text((x,y+2*W+20),nome,fill=(255,220,120),font=f)
    im.save(f"colore4_{c}_{nome.split(' ')[0]}.png")
out.save('/home/claude/doc_img/colori_mancanti_4.png')
