"""Piante dell'End disegnate a mano (vista di lato, sfondo trasparente). Lettere: O contorno, d ombra, m mezzo, b base, l luce, L riflesso, g bagliore."""
from PIL import Image
import colorsys, random
V='/home/claude/jar264/assets/minecraft/textures/block/'
def img(righe,pal):
    im=Image.new('RGBA',(16,16))
    assert len(righe)==16,len(righe)
    for y,r in enumerate(righe):
        r=r.ljust(16,'.'); assert len(r)==16,(y,r)
        for x,ch in enumerate(r):
            if ch!='.': im.putpixel((x,y),pal[ch]+(255,))
    return im
G='g'
ERBA={'O':(30,16,84),'d':(62,40,150),'m':(96,76,196),'b':(128,112,222),'l':(170,160,238),'L':(208,208,248),'g':(190,226,255)}
CAMP={'s':(36,22,104),'t':(58,44,146),'u':(88,80,176),'O':(26,34,96),'d':(52,74,156),'m':(92,124,204),'b':(134,168,228),'l':(178,208,242),'L':(224,238,252),'g':(190,226,255)}
OCCHIO={'s':(36,22,104),'t':(58,44,146),'u':(88,80,176),'O':(40,8,70),'d':(78,24,128),'m':(116,52,172),'b':(150,88,204),'l':(188,140,228),'L':(222,196,244),'e':(10,6,24),'g':(120,230,200)}
PERLA={'s':(36,22,104),'t':(58,44,146),'u':(88,80,176),'O':(14,58,70),'d':(30,104,112),'m':(58,150,150),'b':(98,196,186),'l':(160,228,214),'L':(226,250,244)}
D={}
D['1A erba del vuoto, riccioli']=img([
"",
"",
"..dbl......lbd",
".m...L....L...m",
".m..lb....bl..m",
"..d.m......m.d",
"...dm..lb..md",
"....m.d..m.m...g",
"..g.m.m..m.m..l",
"..l.dmm..dm..b",
"..b..dm.l.m..m",
"..m..m..b.dm.m",
"...m.m.m..d.m",
"...dmdmd.mdmd",
"....dOdmdOdd",
".....OdOOdO",
],ERBA)
D['1B erba del vuoto, antenne']=img([
"",
"....g......g",
"...l.l....l.l",
"...b.b..g.b.b",
"....m..l.l.m",
"....m..b.b.m",
".g..dm..m..d..g",
".l...m..m.m...l",
".b...m.dm.m..b",
"..m..dmd..dm.m",
"..m...dm..d.m",
"...dm.dm.dm.d",
"....dmdm.mdd",
"....dmdOdmd",
".....dOOdO",
".....OO.OO",
],ERBA)
D['4A campanula dell\'End, una']=img([
"",
".....ttt",
"....t...tt",
"...t......t",
"..t........t",
"..s........t",
".OdO.......s",
"OmbbO.....OdO",
"dbLlm....Odbbm",
"mblLm....mblLm",
".dmd.....dbLlm",
"..g.......dmd",
"..s........g",
"..s",
".ts",
".ts",
],CAMP)
D['4B campanula dell\'End, due steli']=img([
"",
"..tt.......tt",
".t..t.....t..t",
".s...t...t...s",
"OdO..t...t..OdO",
"mbbm.s...s.mbbm",
"dLlm.t...t.dlLm",
".dd..s...s..dd",
".g...st..t...g",
"......t.ts",
"..OdO.s.s",
".mbLlmsts",
".dblmdts",
"..dmd.ts",
"..g..ts",
".....ts",
],CAMP)
D['5A occhio del vuoto, aperto']=img([
"",
"",
".....lb.bl",
"...lbLmbmLbl",
"...bmmdddmmb",
"..lbmdOeOdmbl",
"..bmdeegeedmb",
"..lbmdOeOdmbl",
"...bmmdddmmb",
"...dbmbdbmbd",
".....dm.md",
"tt.....s",
".ut....s..tt",
"..ut...s.tu",
"...uttss.t",
"......ss",
],OCCHIO)
D['5B occhio del vuoto, a calice']=img([
"",
"",
"....l.....l",
"...lb.L.L.bl",
"...bmlbmblmb",
"...mbdOeOdbm",
"...dmeegeemd",
"....dmeeemd",
".....dmdmd",
".......s",
"..t....s",
"..ut...s..t",
"...ut..s.tu",
"....ut.sut",
".....utsu",
".......s",
],OCCHIO)
D['6A fiore di perla, una perla']=img([
"",
".....OdddO",
"....dmbbbmd",
"...dmbLLlbmd",
"...dmbLlbbmd",
"...dmbbbbmmd",
"...Odmmmmmd",
"....Oddddd",
"......ts",
".......s",
"..tt...s",
"...ut..s..tt",
"....ut.s.tu",
".....utsu",
"......ts",
".......s",
],PERLA)
D['6B fiore di perla, grappolo']=img([
"",
"..OdO",
".dbLm.....OdO",
".mlbd....dbLm",
".dmmd....mlbd",
"..dd.OdO.dmmd",
"...tdbLm..dd",
"...tmlbd.t",
"....dmmdt",
".....ddt",
"......s",
"..t...s..t",
"...ut.s.tu",
"....utsut",
"......s",
"......s",
],PERLA)
D['7A liane del vuoto, perline']=img([
"..m.....d....m",
"..b.....m....b",
"..m..g..d...m",
"..d.lml.m...m",
"..m..b..dm..d",
"...m.m...m..m",
"...d.d...m.l.l",
"...m.....d..b",
"..lm.....m..m",
"..b.l...m...d",
"..m.....d...m",
"..d.....m..m",
"..m...g.d..d",
"..m..lbl.m.m",
"..d...m..d.m",
"..m.....m...m",
],ERBA)
D['7B liane del vuoto, foglioline']=img([
"...dm.......dm",
"...mb......lmb",
"..lbm.......bd",
".lb.dm.....dm",
"....mb.....mbl",
"....bdl...dm.lb",
"...lm.....mb",
"..lbd......bdl",
"....dm....lm.lb",
"....mbl....bd",
"...dm.lb...dm",
"..lmb......mb",
".lb.d.....lbd",
"....dm...lb.dm",
"....mb......mb",
"...dm.......dm",
],ERBA)
# muschio e lichene: struttura vanilla, rampa nuova, stelle a mano
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def ricolora(src,R,stelle,seed):
    im=Image.open(V+src).convert('RGBA'); out=Image.new('RGBA',(16,16)); rr=random.Random(seed)
    cs=sorted({im.getpixel((x,y))[:3] for x in range(16) for y in range(16) if im.getpixel((x,y))[3]},key=lum)
    for y in range(16):
        for x in range(16):
            p=im.getpixel((x,y))
            if not p[3]: continue
            i=round(cs.index(p[:3])*(len(R)-1)/max(1,len(cs)-1))
            if rr.random()<0.1: i=max(0,min(len(R)-1,i+rr.choice((-1,1))))
            out.putpixel((x,y),R[i]+(255,))
    for (x,y),c in stelle: out.putpixel((x,y),c+(255,))
    return out
def rampa(h,n,ss,sc,v0,v1):  # dagli scuri saturi ai chiari meno saturi
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb(h,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
MUSCHIO=rampa(0.70,6,0.85,0.45,0.22,0.62)
S1,S2=(190,226,255),(150,180,240)
D['3A muschio stellato, puntini']=ricolora('moss_block.png',MUSCHIO,[((2,3),S1),((9,1),S2),((13,6),S1),((5,9),S2),((11,12),S1),((3,14),S2),((7,6),S1)],1)
croce=lambda x,y:[((x,y),S1),((x-1,y),S2),((x+1,y),S2),((x,y-1),S2),((x,y+1),S2)]
D['3B muschio stellato, stelline']=ricolora('moss_block.png',MUSCHIO,croce(3,3)+croce(11,6)+croce(6,12)+[((13,13),S1),((9,1),S2),((1,9),S2)],2)
LICH_A=rampa(0.75,5,0.45,0.15,0.35,0.85)
LICH_B=rampa(0.47,5,0.6,0.2,0.30,0.88)
D['8A lichene della pietra, lilla']=ricolora('glow_lichen.png',LICH_A,[],3)
D['8B lichene della pietra, verde acqua']=ricolora('glow_lichen.png',LICH_B,[],4)
# anteprima: ogni pianta sopra il nylium dell'End, numero e nome sotto
from PIL import ImageDraw, ImageFont
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
ny=Image.open(B+'void_nylium.png').convert('RGBA'); es=Image.open(V+'end_stone.png').convert('RGBA')
S=8; W=16*S
ordine=sorted(D,key=lambda k:(int(k.split()[0][:-1]),k.split()[0][-1]))
cols=4; rows=(len(ordine)+cols-1)//cols
fnt=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14)
out=Image.new('RGB',(cols*(W+50)+30,rows*(W*2+70)+20),(40,38,48)); d=ImageDraw.Draw(out)
for k,n in enumerate(ordine):
    x=25+(k%cols)*(W+50); y=15+(k//cols)*(W*2+70)
    t=D[n].resize((W,W),Image.NEAREST)
    if n.startswith(('3','8')):        # tappeti/lichene: mostro la texture sopra la pietra
        sotto=(ny if n.startswith('3') else es).resize((W,W),Image.NEAREST)
        out.paste(sotto,(x,y)); out.paste(t,(x,y),t); out.paste(es.resize((W,W),Image.NEAREST),(x,y+W))
        if n.startswith('8'): out.paste(t,(x,y+W),t)
    else:
        if n.startswith('7'): out.paste(t,(x,y),t); out.paste(t,(x,y+W),t)
        else: out.paste(t,(x,y),t); out.paste(ny.resize((W,W),Image.NEAREST),(x,y+W))
    num,nome=n.split(' ',1)
    d.text((x,y+2*W+6),num+'  '+nome.split(', ')[0],fill=(240,240,240),font=fnt)
    d.text((x,y+2*W+24),nome.split(', ')[1],fill=(190,190,200),font=fnt)
    D[n].save(n.split()[0]+'.png')
out.save('/home/claude/doc_img/piante_end.png')
print(ordine)
