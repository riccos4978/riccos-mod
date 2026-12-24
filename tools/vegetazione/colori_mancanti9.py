"""Fior di luna (ex lunaria) che si apre di notte, e la lanterna delle anime per la valle delle anime."""
from PIL import Image, ImageDraw, ImageFont, ImageFilter
exec(open('colori_mancanti6.py').read().split('\nvoci=[]\n')[0])
LUN=dict(PAL,w=(176,178,180),W=(210,212,214),X=(236,238,240),q=(140,142,146),T=(250,160,50),o=(200,100,30),Y=(255,214,110))
gambo=["..m..m...m...m","...m.m.m..mm","....mmmm.m","...lLlmm.lLl","..lbLbmmLbLbl","...dbbmmmbbd","....OdmmdO"]
# di giorno: boccioli chiusi, tutti pallidi, senza arancione
giorno=img([
"...WX.......WX","..wXWq.....wXXq","..qWw..WX..qWw","...m..wXXq..m","...m..qWw...m","WX..m..m...m.WX",
"XXq.m..m..m.wXW","Ww..m.m...m.qWw",".m...mm..m...m",]+gambo,LUN)
# di notte: ogni bocciolo si apre a stella, i petali si allargano e il cuore arancione si vede bene
notte=img([
"..X.X......X.X","...TY.......TY","..XoTW.X.X.WoTX","...W..WTYW..W","...m..XoTX..m","X.X.m..W...m.X.X",
".TY.m..m..m...TY","XoTW.m.m...m.WoTX"[:16],".m...mm..m...m",]+gambo,LUN)
# luce di notte: solo il cuore arancione
luce=Image.new('RGBA',(16,16))
for y in range(16):
    for x in range(16):
        c=notte.getpixel((x,y))
        if c[3] and c[:3] in (LUN['T'],LUN['Y'],LUN['o']): luce.putpixel((x,y),c)
G=ombreggia(giorno); N=ombreggia(notte)
G.save('fior_di_luna_giorno.png'); N.save('fior_di_luna_notte.png'); luce.save('fior_di_luna_notte_luce.png')
# lanterna delle anime: stelo d'osso storto che si divide, in cima gabbie di costole con dentro la fiamma ciano delle anime
SOU=dict(O=(40,30,24),d=(66,52,42),m=(100,84,68),b=(140,124,104),l=(176,164,140),L=(212,204,184),
         c=(0,130,140),C=(40,200,210),Q=(150,240,244),W=(230,255,255),k=(30,22,18))
lan=img([
"..k.k.....k.k",".lbmbm...lbmbm",".bQCQb...bQCQb",".mCWCm...mCWCm",".bcCcb...bcCcb","..mbm.....mbm",
"...m.......m","...bm.....mb","....m.k.k.m","....mlbmbm.",".....bQCQb","....mmCWCm","...m.bcCcb.m","..d...mbm...d","...dm.mm.md","..OdmdmmdmdO",],SOU)
luceL=Image.new('RGBA',(16,16))
for y in range(16):
    for x in range(16):
        c=lan.getpixel((x,y))
        if c[3] and c[:3] in (SOU['c'],SOU['C'],SOU['Q'],SOU['W']): luceL.putpixel((x,y),c)
L=ombreggia(lan); L.save('lanterna_anime.png'); luceL.save('lanterna_anime_luce.png')
S=7; W=128; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',13)
pale=Image.open(VB+'block/pale_moss_block.png').convert('RGBA').resize((W,W),0)
soul=Image.open(VB+'block/soul_soil.png').convert('RGBA').resize((W,W),0)
voci=[('fior di luna, di giorno',G,pale,None),('fior di luna, di notte',N,pale,luce),('lanterna delle anime',L,soul,luceL)]
out=Image.new('RGB',(3*(W+70)+20,2*W+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(nome,im,sotto,lu) in enumerate(voci):
    x=15+i*(W+70); y=12
    if lu is not None:
        d.rectangle((x-8,y-8,x+W+8,y+2*W+8),fill=(14,16,30) if 'luna' in nome else (30,20,22))
        alone=lu.resize((W,W),0).filter(ImageFilter.GaussianBlur(9))
        for _ in range(2): out.paste(alone,(x,y),alone)
    t=im.resize((W,W),0); out.paste(t,(x,y),t); out.paste(sotto,(x,y+W))
    d.text((x,y+2*W+14),nome,fill=(255,220,120),font=f)
out.save('/home/claude/doc_img/fior_di_luna.png')
