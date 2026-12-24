"""Quinto giro: papavero e giglio pallidi (grigio), tulipano lime, gladiolo e calla verdi, primula ciano."""
from PIL import Image, ImageDraw, ImageFont
exec(open('colori_mancanti3.py').read().split('\nD={}\n')[0])
POP=dict(PAL,w=(196,194,192),W=(226,224,222),X=(246,246,244),q=(150,148,150),k=(40,38,44),y=(120,110,90))
GIL=dict(PAL,w=(196,196,192),W=(228,228,224),X=(248,248,246),q=(150,150,150),y=(170,150,110))
GLA=dict(VERDE,O=(18,40,22),g=(80,140,60),G=(120,180,90),H=(176,220,140),x=(46,96,40))
CAL=dict(VERDE,O=(18,40,22),g=(90,150,70),G=(140,196,110),H=(200,232,170),x=(50,104,48),y=(232,208,90))
PRI=dict(VERDE,c=(20,130,150),C=(50,180,196),Q=(140,224,230),y=(244,214,80),x=(12,90,106))
D={}
# papavero pallido: due fiori a coppa grigio-bianchi con il cuore scuro, petali larghi e sgualciti
D['grigio|1 papavero pallido']=img([
"","","..W.X.......","..wWXW......W.X",".qwWkWX....wWXW",".qwkkkW...qwWkWX","..qwWw....qwkkkW","...m.......qwWw",
"...m........m","...m........m","..lm.....L..m","..lb.m..lLlm.","...bl.m.lbml","...dbl.mlbmd","....dbmmmbd","....OdmmdO",],POP)
# giglio pallido: una sola grande trombetta bianco-grigia che guarda di lato, stelo dritto, foglie lunghe
D['grigio|2 giglio pallido']=img([
"","","........X","......XWwX","....XWWwwq.","...XWwwwyy","....qWwwwq","......qwq.",
".......m","......m","..L...m","..lL..m...L","...lb.m..lb","...dbLm.lbd","....dbmmbd","....OdmdO",],GIL)
# gladiolo verde: spiga alta di fiori arricciati tutti da un lato, foglie a spada
D['verde|1 gladiolo verde']=img([
".......H","......HG",".......Gx","......HGgH","......GgHx",".......mxG","......HGgm","......GgHx",
".......mx","..L....m.....L","..lL...m....lL","...lb..m...lb","...lbL.m..lbd","....dbLmLlbd","....OdbmbdO",".....OdmdO",],GLA)
# calla verde: una spata a imbuto aperta con lo spadice giallo, foglie a freccia
D['verde|2 calla verde']=img([
"","","........H","......HGHg",".....HGgyg",".....GgyGx",".....xGgGx","......xGx",
"......m","..L....m","..lL...m..L","..lbL..m.Ll","...lbL.mLbl","....dbLmbd","....OdmmdO","....OOdOO",],CAL)
# primula ciano: rosetta bassa di foglie rugose e un mazzetto di fiori col cuore giallo, quasi senza stelo
D['ciano|2 primula ciano']=img([
"","","","","","","....C.C..C.C","...CQyQCCQyQC",
"....CQC.CQCC.C","..C.C.CQyQCQyQ","..lL.l.CQC.CQC",".lLbLlL.m.lLl.","lLbLbbLlmlLbLl",".dbbdbbdbbdbbd","..ddOddOddOdd","",],PRI)
import colorsys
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
voci=[(k,ombreggia(im)) for k,im in D.items()]
TL=tulipano(None,[(70,90,10),(130,160,20),(180,210,40),(222,240,120)]); voci.insert(2,('lime|1 tulipano lime',TL))
S=7; W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
VB='/home/claude/jar264/assets/minecraft/textures/'
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
grass=Image.open(VB+'block/grass_block_side.png').convert('RGBA').resize((W,W),0)
out=Image.new('RGB',(len(voci)*(W+60)+20,2*W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,im) in enumerate(voci):
    c,nome=k.split('|'); x=15+i*(W+60); y=10
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(pale if c=='grigio' else grass,(x,y+W))
    d.text((x,y+2*W+4),c,fill=(170,170,180),font=f); d.text((x,y+2*W+20),nome,fill=(255,220,120),font=f)
    im.save(f"colore5_{c}_{nome.split(' ')[0]}.png")
out.save('/home/claude/doc_img/colori_mancanti_5.png')
