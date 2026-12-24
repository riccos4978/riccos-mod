"""Altre piante, stesso metodo della vegetazione approvata: disegno a mano con 6 toni, poi ombre.ombreggia per le sfumature."""
from PIL import Image, ImageDraw, ImageFont
exec(open('piante.py').read().split("D={}")[0])
exec(open('ombre.py').read().split("T={")[0])
SECCO={'O':(66,52,30),'d':(98,80,46),'m':(132,112,66),'b':(170,150,96),'l':(206,190,140),'L':(236,226,190)}
PAM=dict(VERDE,p=(196,180,140),P=(226,214,180),Q=(246,240,220),q=(160,144,108))
ALO=dict(AGA,r=(196,70,30),R=(236,120,50),Y=(250,176,90),t=(90,70,40))
CRO=dict(VERDE,v=(112,64,170),V=(150,104,206),U=(196,168,236),x=(72,38,120),y=(240,150,40),Y=(252,196,90))
GEN=dict(VERDE,v=(30,56,170),V=(52,92,212),U=(120,156,236),x=(18,30,110),w=(220,226,240))
ELI=dict(VERDE,O=(40,52,40),d=(70,86,66),m=(104,120,96),b=(138,152,124),l=(172,184,156),L=(204,212,188),y=(214,160,30),Y=(246,204,60),Z=(252,232,140))
GIG=dict(AGA,W=(248,248,240),w=(214,216,212),q=(170,176,180),y=(226,206,120))
D={}
D['1 erba della pampa']=img([
"...Q.......Q",
"..QPq.....QPq",
"..PQp..Q..PQp",
"..QPq.QPq.QPq",
"..pPp.PQp.pPq",
"...q..QPq..q",
"...m..pPp..m",
"...m...q...m",
"..lm...m..m.l",
"..bm...m..m.lb",
".lb.m..m.m.lb",
"..bl.m.m.m.bd",
"..bdbmmmmlbd",
"...dbmmmmbd",
"....OdmmdO",
"....OOdOO",],PAM)
D['2 aloe in fiore']=img([
"......Y",
"......R",
".....RYR",
"......r",
".....RrR",
"......r",
"......t",
"..t...t...t",
"..L...t..lO",
"..lb..t.lbd",
"...bl.tlbd..t",
"t..lbmbbmd.lO",
".lbbmbbmmdlbd",
"..dbmbmmdbdd",
"..OdmdmmddOO",
"...OOddOOO",],ALO)
D['3 croco']=img([
"",
"",
"",
"",
"...U.U.....U.U",
"..VUyUV...VUyUV",
"..vVYVv...vVYVv",
"..xvyvx...xvyvx",
"...xvx.....xvx",
"..l.m...l...m.l",
"..b.m..lb..m.lb",
"...bm.lb..m.lb",
"...dbmmb.m.bd",
"....dbmmmmbd",
"....OdmmdO",
"....OOdOO",],CRO)
D['4 genziana']=img([
"",
"",
"",
"..U.U.....U.U",
"..VwV.....VwV",
"..vVv.....vVv",
"..xvx.U.U.xvx",
"...x..VwV..x",
"...m..vVv..m",
"...m..xvx..m",
"..lm...x..m.l",
"..bml..m.m.lb",
"...bdlmmm.lbd",
"....dbmmmbd",
"....OdmmdO",
"....OOdOO",],GEN)
D['5 elicriso']=img([
"",
"",
"",
"..ZY....ZY..",
".YyYy..YyYy.ZY",
"..yy....yy.YyYy",
"..m......m..yy",
"..m.l...m...m",
"...m.l.m...m",
"..l.m.mm..m.l",
".lb.m.m..m.lb",
"..bl.mm.m.lb",
"..dbmmmmmbd",
"...dbmmmbd",
"...OdmmdO",
"....OOOO",],ELI)
D['6 giglio di mare']=img([
"",
"",
"..W.W.W",
"...wyw",
"..WwywW....W.W.W",
"...qwq......wyw",
"....m......WwywW",
"....m.......qwq",
"....m........m",
"..l.m.......m",
"..lbm...L..m..l",
"...bl..lb.m..lb",
"t..lbmlbmbm.lbd",
".lbbmbbmmdlbd",
"..OdmdmmddOO",
"...OOddOOO",],GIG)
S=7; Wd=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
sotto={'1':'grass_block_side','2':'coarse_dirt','3':'grass_block_side','4':'grass_block_side','5':'coarse_dirt','6':'sand'}
out=Image.new('RGB',(len(D)*(Wd+40)+20,2*Wd+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(D.items()):
    im=ombreggia(im); num,nome=n.split(' ',1); x=15+i*(Wd+40)
    t=im.resize((Wd,Wd),0); out.paste(t,(x,8),t); out.paste(Image.open(V+sotto[num]+'.png').convert('RGBA').resize((Wd,Wd),0),(x,8+Wd))
    d.text((x,2*Wd+14),num,fill=(255,220,120),font=f); d.text((x,2*Wd+30),nome,fill=(230,230,230),font=f)
    im.save(f'nuova_{num}.png')
out.save('/home/claude/doc_img/piante_nuove.png')
