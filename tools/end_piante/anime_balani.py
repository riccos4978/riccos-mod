exec(open('disegna.py').read().split("D={}")[0])
ANIME={'O':(32,36,46),'d':(58,66,80),'m':(88,98,112),'b':(120,130,140),'l':(158,168,176),'L':(198,206,210),'g':(96,206,220),'G':(176,242,248)}
D={}
D['9A erba delle anime, ciuffi']=img([
"",
"",
"",
"",
"......l",
"..l...b...L",
"..b..lm...l..l",
"..m..bd..lb..b",
".lm..m..lbm..m",
".bd.lm..bm..lm",
"..m.bd.lm..lbd",
"..dmmd.bd.lbm",
"...dmdmmdmbmd",
"...dmdmddmmd",
"....dOdmdOdd",
"....OdOOdOO",
],ANIME)
D['9B erba delle anime, fiammelle']=img([
"",
"",
"...G.......G",
"..GgG.....GgG",
"...g...G...g",
"...l..GgG..l",
"...b...g...b",
"...m...l..lm",
"..lm...b..bd",
"..bd..lm..m",
"...m..bd.lm",
"...dm.m..bd",
"....dmd.md",
"....dmdmdd",
"....dOdOd",
"....OdOOdO",
],ANIME)
D['9C erba delle anime, spettrale']=img([
"",
"...........G",
"..G.......Gg",
".Gg........g.l",
"..g..L......lb",
"...l.l.....lm",
"...b..b...lb",
"....m.m..lm..L",
".l..m..m.bm..l",
".bl.dm.m.m..lb",
"..bl.m.dmm.lb",
"...bmdm.dm.bm",
"....mdmd.dmd",
"....dmdmdmd",
".....dOdOd",
".....OdOdO",
],ANIME)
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
D['10A balani, gruppetti']=img(balani([((2,2),GROS),((6,3),MEDIO),((4,6),PICC),((1,7),MEDIO),((10,9),GROS),((13,8),PICC),((9,13),MEDIO),((12,12),MEDIO),((3,12),PICC)]),BAL)
D['10B balani, colonia fitta']=img(balani([((0,0),GROS),((4,1),MEDIO),((7,0),GROS),((11,1),MEDIO),((14,0),PICC),((1,4),MEDIO),((4,4),GROS),((8,4),MEDIO),((11,4),GROS),((0,8),GROS),((4,8),MEDIO),((7,7),PICC),((9,8),MEDIO),((12,8),GROS),((2,12),MEDIO),((6,11),GROS),((10,12),MEDIO),((13,12),MEDIO)]),BAL)
D['10C balani, con le cozze']=img(balani([((1,1),GROS),((5,2),MEDIO),((2,5),PICC),((9,1),COZZA),((12,3),COZZA),((11,0),PICC),((3,8),COZZA),((6,9),COZZA),((1,12),MEDIO),((10,8),GROS),((13,10),MEDIO),((9,12),MEDIO),((12,13),PICC),((5,13),PICC)]),BAL)
from PIL import ImageDraw, ImageFont
S=8;W=128
fnt=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',14)
soul=Image.open(V+'soul_soil.png').convert('RGBA').resize((W,W),Image.NEAREST)
pietra=Image.open(V+'stone.png').convert('RGBA').resize((W,W),Image.NEAREST)
out=Image.new('RGB',(3*(W+50)+30,2*(2*W+70)+10),(40,38,48));d=ImageDraw.Draw(out)
for k,(n,im) in enumerate(D.items()):
    x=25+(k%3)*(W+50); y=15+(k//3)*(2*W+70); t=im.resize((W,W),Image.NEAREST)
    if n.startswith('9'): out.paste(t,(x,y),t); out.paste(soul,(x,y+W))
    else:
        out.paste(pietra,(x,y)); out.paste(t,(x,y),t)
        # sotto: com'è da vicino sullo scoglio, mezzo sott'acqua
        out.paste(pietra,(x,y+W)); out.paste(t,(x,y+W),t)
        ac=Image.new('RGBA',(W,W//2),(40,80,190,110)); out.paste(ac,(x,y+W+W//2),ac)
    num,nome=n.split(' ',1)
    d.text((x,y+2*W+6),num+'  '+nome.split(', ')[0],fill=(240,240,240),font=fnt)
    d.text((x,y+2*W+24),nome.split(', ')[1],fill=(190,190,200),font=fnt)
    im.save(num+'.png')
out.save('/home/claude/doc_img/anime_balani.png')
