"""Fondali, grotta dei cristalli e montagna: piante e cristalli visti di lato, luce da in alto a sinistra."""
from PIL import Image, ImageDraw, ImageFont
def img(righe,pal,h=16):
    im=Image.new('RGBA',(16,h)); assert len(righe)==h,(len(righe),h)
    for y,r in enumerate(righe):
        assert len(r)<=16,(y,r)
        for x,ch in enumerate(r.ljust(16,'.')):
            if ch!='.': im.putpixel((x,y),pal[ch]+(255,))
    return im
POS={'O':(18,42,28),'d':(32,68,40),'m':(50,96,52),'b':(72,124,64),'l':(102,150,82),'L':(138,174,106),'t':(126,112,62),'T':(160,146,90)}
SPU={'O':(104,38,10),'d':(156,68,20),'m':(200,102,32),'b':(230,138,52),'l':(244,174,86),'L':(252,208,132),'h':(66,22,8)}
RIC={'O':(18,8,24),'d':(38,18,50),'m':(62,32,78),'b':(90,52,106),'l':(124,84,140),'L':(160,124,172)}
ROD={'O':(16,40,24),'d':(28,62,34),'m':(42,86,44),'b':(62,112,56),'l':(90,140,74),'p':(150,30,96),'P':(206,62,142),'q':(236,122,186),'Q':(250,180,214),'y':(236,214,120)}
def gem(c):  # rampa di un cristallo: scuri più saturi, chiari meno saturi
    import colorsys
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c])
    return {k:tuple(round(x*255) for x in colorsys.hsv_to_rgb(h,min(1,s*a),min(1,v*b))) for k,a,b in (('O',1.25,0.42),('d',1.2,0.62),('m',1.05,0.82),('b',0.9,1.0),('l',0.55,1.08),('L',0.25,1.15))}
D={}
D['1 posidonia bassa']=img([
"","","","....T.....T","....t..T..t",".....b.t..b",".T...m.b.lm","..t..m.m.bm..T","..lb.m.mlm..t",
"...m.mbm.m..b","...dm.mm.m.bm","....dmbmdm.m","....dmmmdmm","....dmdmmd","....OdOdmd",".....OdOO",],POS)
D['2 posidonia alta (due blocchi)']=img([
".....T","..T..t...T","..t..b...t","...b.m..b.T","...m.m..m.t","...m..m.m.b","...lm.m.m.m","....m.m.bm",
"..T.m.mlm..T","..t.bm.m...t","...b.m.m..b","...m.mbm.bm","...m..mm.m","...lm.mmbm","....m.mm.m","....mbmm.m",
"....dmmmbm","..l.dm.mm","..b.dm.mmd","...m.dmmd..l","...mdmmmd.lb","...dm.mmdbm","....dmmmmd","....dmmmd",
"..l.dmdmd","..bm.dmmd","...dmdmmd","....dmmmd","....dmdmd","....OdmdO",".....OdOO","......OO",],POS,32)
D['3 spugna di mare']=img([
"","","....OdO....OdO","...dhhd...dhhd","...mbhm.OdOmbhm","...blbm.dhhdlbm","...bLbm.mbhmLbm","...blbd.blbmbbd",
"...bbmdObLbmbmd","...mbmddblbdbmO","...dbmdmbbmdmd","....dmddmbmdd","...OdmmdmmdmO","....OdddddOO",".....OOOOO","",],SPU)
D['4 riccio di mare']=img([
"","","","","",".....l..l",".l...b.lb..l","..b.lm.bm.b",
"...mlbmbmbm","l.lbLbmbmbm.l",".bmlblbmbmdm","..dbbmbmmdd","l.dmbmmmdmd.d","..OdmdmdmdO","...OOdOdOO","",],RIC)
for n,c in (('zaffiro',(84,120,206)),('citrino',(214,186,96)),('quarzo rosa',(232,170,196))):
    P=gem(c)
    D[f'5 punta di cristallo ({n})']=img([
"......L","......Ll",".....lLlb",".....lLlb",".....lLbm","...L.lLbm","..Ll.lLbm","..lLblLbmd",
"..lLblbbmd..L","..lLbbbmmd.Ll","..lbbmbmmd.lLb","..lbbmmmdd.lbm","..bbmmdmdO.bmd","..Odmddd.Odmdd","...OddOOOOddO","....OO..OOO",],P)
D['6A rododendro']=img([
"","....qQ.....qQ","...PqQq...PqQq","..pPPqP..pPPqP","...pPpP...pPp","..lb.pl.lbl.l",".lbmb.lbmb.lbm","..bmd.bmdlbmd",
"..mPqQmd.bmd..","..pPPqPd.mdlb","...pPpdm.d.bm","..lbmdmmlbmd","..bmdmbmbmd","...dmdmmdmO","....OdmdOO",".....OO",],ROD)
D['6B rododendro, cespuglio']=img([
"","..qQ.....qQ....",".PqQq...PqQq.qQ",".pPPqP.pPPqPPqQq","..pPp.l.pPppPPqP",".lb.lbmb.lbm.pPp","lbmbmb.lbmdbml",".bmdmlbmd.mdlbm",
".mPqQbmdqQbmd..",".pPPqPd.PqQdlb.","..pPpdmpPPqPbm","..lbmdmmpPpmd",".lbmdmbmbmdmd","..bmdmdmmdmdO","...OdmdOdmOO","....OO.OO",],ROD)
S=7; W=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
sab=Image.open(V+'sand.png').convert('RGBA'); pietra=Image.open(V+'stone.png').convert('RGBA'); erba=Image.open(V+'grass_block_side.png').convert('RGBA')
acqua=Image.new('RGBA',(W,2*W),(40,80,190,95))
ordine=list(D.items()); cols=5
out=Image.new('RGB',(cols*(W+60)+20,2*(3*W+64)),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,im) in enumerate(ordine):
    x=15+(k%cols)*(W+60); y=8+(k//cols)*(3*W+64)
    marino=n[0] in '1234'; sotto=sab if marino else (pietra if n[0]=='5' else erba)
    alto=im.height==32
    t=im.resize((W,W*im.height//16),Image.NEAREST)
    out.paste(t,(x,y+(0 if alto else W)),t); out.paste(sotto.resize((W,W),Image.NEAREST),(x,y+2*W))
    if marino: out.paste(acqua,(x,y),acqua)
    num,nome=n.split(' ',1)
    d.text((x,y+3*W+4),num,fill=(255,220,120),font=f); d.text((x,y+3*W+20),nome.replace(' (','\n('),fill=(230,230,230),font=f)
    im.save(num.replace(' ','')+('_'+nome.split('(')[-1].rstrip(')').replace(' ','_') if num=='5' else '')+'.png')
out.save('/home/claude/doc_img/nuovi_biomi.png')
