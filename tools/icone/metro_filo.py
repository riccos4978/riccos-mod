"""Metro come filo per misurare: spago di canapa (lo spago vanilla, color corda) avvolto su un picchetto di legno
(i colori del bastone vanilla), teso in diagonale con i nodi a distanza regolare per contare i blocchi."""
from PIL import Image, ImageDraw, ImageFont
P={'s':(236,226,198),'m':(206,190,152),'o':(64,56,40),'k':(150,118,74),'K':(112,84,48),
   'a':(73,54,21),'b':(40,30,11),'c':(137,103,39),'d':(104,78,30)}
def da(G):
    assert len(G)==16 and all(len(r)==16 for r in G),[len(r) for r in G]
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            if G[y][x]!='.': im.putpixel((x,y),P[G[y][x]]+(255,))
    return im
OP={}
OP['1 filo teso col picchetto']=da([
"................",
"............o...",
"...........oko..",
"..........okKo..",
"..........som...",
".........sm.....",
"........sm......",
".......kK.......",
"......sm........",
".....sm.........",
"...oomkKo.......",
"..osmsmsmo......",
"..omsmsmso......",
"...oacdo........",
"...acb..........",
"..bb............"])
OP['2 matassa coi nodi']=da([
"................",
"..........o.....",
".........skso...",
".........o.m....",
".........mso....",
"....s.....mms...",
"...om.......mo..",
"..sm..osos...ms.",
"..o..smkKmos..o.",
"..ms.mo...mmo.s.",
"...mosmm...sm.o.",
"....mmKkosom.sm.",
"......mmmmm.om..",
"........msosm...",
".........mmm....",
"................"])
OP['3 filo arrotolato sul picchetto']=da([
"................",
"................",
".............oo.",
"............okKo",
"...........som..",
"..........sm....",
".........kK.....",
"........sm......",
".......sm.......",
"......kK........",
"...ooosmoo......",
"..osmsmsmso.....",
"..omsmsmsmo.....",
"..osmsmsmso.....",
"...ooacdoo......",
"....acb........."])
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
S=112; out=Image.new('RGB',(20+4*(S+80),S+60),(46,46,52)); d=ImageDraw.Draw(out)
voci=[('metro adesso',Image.open('/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/measuring_rod.png').convert('RGBA'))]+list(OP.items())
for i,(n,im) in enumerate(voci):
    x=20+i*(S+80); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120) if n[0].isdigit() else (190,190,190))
    if n[0].isdigit(): im.save(f'/tmp/filo_{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')
