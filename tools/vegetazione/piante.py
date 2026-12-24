"""Vegetazione nuova per i biomi della mod, disegnata a mano (vista di lato, sfondo trasparente). Luce da in alto a sinistra."""
from PIL import Image, ImageDraw, ImageFont
def img(righe,pal,h=16):
    im=Image.new('RGBA',(16,h)); assert len(righe)==h,(len(righe),h)
    for y,r in enumerate(righe):
        assert len(r)<=16,(y,r); r=r.ljust(16,'.')
        for x,ch in enumerate(r):
            if ch!='.': im.putpixel((x,y),pal[ch]+(255,))
    return im
VERDE={'O':(28,52,22),'d':(48,84,34),'m':(72,116,46),'b':(100,146,60),'l':(140,178,84),'L':(182,206,120)}
OCO={'O':(48,40,30),'d':(70,62,48),'m':(98,88,66),'b':(130,120,90),'l':(162,152,116),'r':(196,48,36),'R':(236,96,60),'x':(130,28,26),'v':(84,112,52),'V':(118,148,70)}
AGA={'O':(36,60,66),'d':(58,92,98),'m':(88,126,128),'b':(122,158,154),'l':(160,190,182),'L':(204,224,214),'t':(70,50,38),'y':(222,190,70),'Y':(248,224,120),'s':(110,120,70)}
ANE=dict(VERDE,W=(244,244,236),w=(212,214,208),q=(166,172,180),y=(232,196,60),Y=(252,232,120))
CIC=dict(VERDE,p=(214,70,140),P=(242,134,188),x=(150,36,98),g=(176,196,170),O=(22,46,26))
CIS=dict(VERDE,k=(230,146,176),K=(250,204,218),x=(186,92,132),y=(236,200,70),O=(40,56,34),d=(64,84,52),m=(94,112,70),b=(124,140,90),l=(160,170,116))
ASF=dict(VERDE,W=(246,242,232),w=(214,208,196),n=(140,96,70),y=(220,180,80))
IRI=dict(VERDE,v=(84,62,176),V=(132,112,222),U=(190,180,246),x=(54,36,124),y=(238,200,70))
D={}
# ---------- macchia di palo verde ----------
D['1A ocotillo, alto due blocchi']=(img([
"....R......R",".....r....xr","....x.R..R.",".....m..xr..R","..R..b..m..rx",".x..l..lb..m",".r..b..m.lb",".m..m.lb.b..",
"..b.m.b..m..R","..m.l.m.lb.xr","..m.bmb.m..m",".R.m.b.mb.lb","..rbm.lm..b","..m.m.b.m.m.","..lb..b.mb..","..m..lmb.m..",
"...m.b.m.m..","...b.m.bm...","...m.lmb....","...mbm.m....","....b.mb....","....mlm.....","....mbm.....","....mbd.....",
"....lmd.....","....bmd.....","...lbmdd....","...bmmdO....","...mdddO....","..ldmddO....","..ObddOO....","...OOOO.....",],OCO,32),True)
D['1B ocotillo, in foglia']=(img([
".....R.....R","....Rr....rx","....x.v..v.","..v..m.Vm..R",".V.R.b.v.m.rx","..vx.l.lbV.m",".V.r.bVm.lb.","..vm.mlb.bV.",
"...b.mb.Vm.R.","..Vm.lmVlb.xr","...m.bmb.mV.m","..Rm.b.mbVlb","...rbmVlm..b","..Vm.m.b.mVm.","...lb.Vb.mb..","..Vm..lmb.mV.",
"...m.b.m.m..","..Vb.m.bmV..","...m.lmb....","...mbmVm....","....b.mb....","....mlm.....","....mbm.....","....mbd.....",
"....lmd.....","....bmd.....","...lbmdd....","...bmmdO....","...mdddO....","..ldmddO....","..ObddOO....","...OOOO.....",],OCO,32),True)
D['2A agave, rosetta']=(img([
"","","","......t","......L.....t","..t...l....lO",".L....b...lb",".lb...m..lbd",
"..bl..mb.bmd","...bl.bmlbd....t","t...bmbbmmd..lO",".lbl.bbmmmdlbd","..bmbmbmmdbdd","...dbmbmdmdd","..OdmdmmdddOO","...OOddOdOO",],AGA))
D['2B agave, in fiore']=(img([
".....YyY","......y.","....Yys","......s.","......s","......s...t",".t....s..lO","..L...s.lb",
"..lb.lsmbd","...blbsbmd....t","t...bmbbmmd..lO",".lbl.bbmmmdlbd","..bmbmbmmdbdd","...dbmbmdmdd","..OdmdmmdddOO","...OOddOdOO",],AGA))
# ---------- faggeta ----------
D['3A anemone dei boschi']=(img([
"","","","....W.W","...WwYwW..W.W","....WyW..WwYwW","...q.m.q..WyW","......m..q.m.q",
"......m....m","..l...m...m","..bl..m..m..lb","...bl.m.m..lb","...dbmmmmlbd","....dbmmbbd","....OdmmdO","....OOdOO",],ANE))
D['3B anemone, a mazzetto']=(img([
"","..W.W",".WwYwW....W.W",".qWyW....WwYwW","..qmq.W.W.WyWq","...m.WwYwWqmq","...m..WyWq.m","...m..qmq..m",
"...m...m..m","..lm...m.m...l",".lb.m..mm..lb",".b...m.m..lb","..bl.mmm.bd","...dbmmmbd","....OdmdO","....OOOO",],ANE))
D['4A ciclamino']=(img([
"","","....x....x","...pP...Pp","...pP...Pp...x","...xp...px..Pp","....p...p...Pp","....p...p...px",
".....m..m...m","..lb..m.m..m","..bgl.mmm.m.lb","..lbgb.mm.lbgb","...dlbmmmbgld","....dbmmbbd","....OdmmdO","....OOdOO",],CIC))
D['4B ciclamino, foglie marmorizzate']=(img([
"","","","....x.....x","...pP....Pp","...xp....px","....p.x..p","....p.Pp.p",
".....mpm.m","..lgb.mmm..lgb",".lbgbl.m.lbgbl",".bglgb.m.bglgb","..dbgbmmbgbd","...dbbmmbbd","....OdmmdO","....OOdOO",],CIC))
D['5A felce aquilina']=(img([
"","......L",".....lb.L","....lb.lb..L","...lbmlbd.lb","..lbm.bm.lbd",".lb.m.bml.bm","l...m.m.bm..L",
"...l.mm..m.lb","..lb.mm.mlbd",".lb..m.m.bm..","l.m..mm.m....","...m.mmm.....","....dmm......","....dmd......","....OdO......",],VERDE))
D['5B felce, ciuffo largo']=(img([
"","..L.......L","..lb.....bl","...bl...lb..L","L..bml.lmb.lb","lb..bmlmb.lbd",".bl..bmb.lbd","..bml.m.lmb",
"...bmlmlmb..L","L...bmmmb..lb","lbl..mmm..lbd",".bmlbmmmblmb","..dbmmmmmbd","...dbmmmbd","....OdmdO","....OOdOO",],VERDE))
# ---------- uliveto ----------
D['6A cisto']=(img([
"","","","...kK.....kK","..kKyk...kKyk","..xkkx.l.xkkx","...xl.lbl..b","....bmlbm.b.kK",
".kK.lmbmd.bkKyk","kKykbmbm..mxkkx","xkkxmbmdmbm.x",".x.dmbmmbmd","..ldmbmbmmd","...dmmmmdd","...OdmmdO","....OOOO",],CIS))
D['6B cisto, cespuglio fiorito']=(img([
"","","..kK....kK",".kKyk..kKyk..kK",".xkkx..xkkx.kKyk","..x.l..lx.l.xkkx","...lbmlbmlbm.x","..lbmbmkKbmbml",
".lbmbmkKykbmbm.","kKbmbmxkkxmbmd","Kykmbmd.xbmbmdk","xkkxdmbmbmmdkKy",".xdmbmmmbmmdxkx","..dmmmdmmmdd","...OdmmmdO","....OOOO",],CIS))
D['7A asfodelo']=(img([
".....W","....WnW","...W.y.W","....WnW.W","...W.m.WnW","..WnW.m.yW","...W.m..W","..W..m.W",
".WnW.mWnW","..y..m.y","...W.m","...l.m.l","..lb.m.bl","..dbmmmbd","...OdmdO","....OOO",],ASF))
D['7B asfodelo, due steli']=(img([
"..W.......W",".WnW.....WnW","..y..W...y.W",".W..WnW.W.WnW","..m..y.WnW.y","..mW.m..y.m","..WnWm..m.m","..m.y.m.m.W",
"..m..m.m.WnW","...m.mm..m","...m.m..m","..lm.m.ml","..bdmmmbl","..dbmmmbd","...OdmdO","....OOO",],ASF))
# ---------- boschetto di jacaranda ----------
D['8A iris']=(img([
"","......U",".....UVU","....xVyVx","...VxvyvxV","...v.xvx.v","......m","......m",
"..l...m...l","..b...m..lb","..bl..m..bd","...b..m.lb","...bl.m.bd","...dbmmmbd","....OdmdO","....OOOO",],IRI))
D['8B iris, due fiori']=(img([
"..U",".UVU......U","xVyVx....UVU","VxvyvxV.xVyVx","v.xvx.vVxvyvxV","...m...v.xvx.v","...m......m","...m.....m",
"..lm.....m.l","..bm....m.lb","..bdm..m..bd","...bm.m..lb","...dbmm.lbd","...dbmmmbd","....OdmdO","....OOOO",],IRI))
W=7*16//2; S=7; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
erba=Image.open(V+'grass_block_side.png').convert('RGBA')
sabbia=Image.open(V+'sand.png').convert('RGBA')
ordine=list(D.items()); cols=8; Wd=16*S
out=Image.new('RGB',(cols*(Wd+22)+20,2*(3*Wd+56)),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,v) in enumerate(ordine):
    im,alto=(v[0],[True]) if isinstance(v,tuple) else (v,[])
    x=12+(k%cols)*(Wd+22); y=8+(k//cols)*(3*Wd+56)
    sotto=sabbia if n[0] in '12' else erba
    if alto:
        t=im.resize((Wd,2*Wd),Image.NEAREST); out.paste(t,(x,y),t)
    else:
        t=im.resize((Wd,Wd),Image.NEAREST); out.paste(t,(x,y+Wd),t)
    out.paste(sotto.resize((Wd,Wd),Image.NEAREST),(x,y+2*Wd))
    num,nome=n.split(' ',1); a,_,b=nome.partition(', ')
    d.text((x,y+3*Wd+6),num+'  '+a,fill=(240,240,240),font=f); d.text((x,y+3*Wd+22),b,fill=(185,185,195),font=f)
    im.save(num+'.png')
out.save('/home/claude/doc_img/vegetazione_biomi.png')
