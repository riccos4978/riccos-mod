exec(open('disegna.py').read().split("D={}")[0])
ANIME={'O':(32,36,46),'d':(58,66,80),'m':(88,98,112),'b':(120,130,140),'l':(158,168,176),'L':(198,206,210),'g':(96,206,220),'G':(176,242,248)}
# balani: piccoli coni di guscio con l'apertura scura, luce da in alto a sinistra
BAL={'L':(228,224,210),'l':(198,192,176),'b':(162,156,142),'m':(124,118,108),'d':(84,80,76),'O':(34,32,36),'k':(28,32,50),'K':(56,64,92),'q':(112,124,154)}
PICC=["lb","bO"]
MEDIO=["Llb","lOd","bdd"]
GROS=[".Ll.","LlbO".replace('O','m'),"lOOd","bdd."]
GROS=[".Ll.","LbOm","lOOd",".dd."]
COZZA=[".qK",
       "qKk",
       "Kkk",
       "kk."]
def balani(pezzi):
    g=[['.']*16 for _ in range(16)]
    for (x,y),f in pezzi:
        for j,r in enumerate(f):
            for i,ch in enumerate(r):
                if ch!='.' and 0<=x+i<16 and 0<=y+j<16: g[y+j][x+i]=ch
    return ["".join(r) for r in g]

M={}
# 9B + 9C: i ciuffi disordinati della 9C con tre fiammelle come la 9B
M['9D erba delle anime, mista']=img([
"",
"...G.......G",
"..GgG.....GgG",
"...g..G....g.L",
"...l.GgG...lb",
"...b..g...lm",
"....m.l..lb",
".L..m.b..m...L",
".l..dm.m.bm..l",
".bl..m.m.m..lb",
"..bl.m.dmm.lb",
"...bmdm.dm.bm",
"....mdmd.dmd",
"....dmdmdmd",
".....dOdOd",
".....OdOdO",
],ANIME)
M['9E erba delle anime, mista bassa']=img([
"",
"",
"",
"..G.........G",
".GgG.......GgG",
"..g...G.....g",
"..l..GgG...lb",
"..b...g...lm..L",
"...m..l..lb...l",
".L..m.b..m...lb",
".l..dm.m.bm.lb",
".bl..m.dmm.lb",
"..bmdm.dm.bm",
"...mdmd.dmd",
"....dOdOdmd",
".....OdOdO",
],ANIME)
M['10D balani, gruppetti più pieni']=img(balani([((2,2),GROS),((6,3),MEDIO),((4,6),PICC),((1,7),MEDIO),((10,9),GROS),((13,8),PICC),((9,13),MEDIO),((12,12),MEDIO),((3,12),PICC),
    ((9,1),MEDIO),((12,3),GROS),((7,7),PICC),((5,10),MEDIO),((0,13),PICC),((14,14),PICC),((6,14),PICC)]),BAL)
from PIL import ImageDraw, ImageFont
W=128
fnt=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14)
soul=Image.open(V+'soul_soil.png').convert('RGBA').resize((W,W),Image.NEAREST)
pietra=Image.open(V+'stone.png').convert('RGBA').resize((W,W),Image.NEAREST)
out=Image.new('RGB',(3*(W+50)+30,2*W+70),(40,38,48));d=ImageDraw.Draw(out)
for k,(n,im) in enumerate(M.items()):
    x=25+k*(W+50); y=15; t=im.resize((W,W),Image.NEAREST)
    if n.startswith('9'): out.paste(t,(x,y),t); out.paste(soul,(x,y+W))
    else:
        out.paste(pietra,(x,y)); out.paste(t,(x,y),t); out.paste(pietra,(x,y+W)); out.paste(t,(x,y+W),t)
        ac=Image.new('RGBA',(W,W//2),(40,80,190,110)); out.paste(ac,(x,y+W+W//2),ac)
    num,nome=n.split(' ',1)
    d.text((x,y+2*W+6),num+'  '+nome.split(', ')[0],fill=(240,240,240),font=fnt)
    d.text((x,y+2*W+24),nome.split(', ')[1],fill=(190,190,200),font=fnt)
    im.save(num+'.png')
out.save('/home/claude/doc_img/anime_balani_misti.png')
