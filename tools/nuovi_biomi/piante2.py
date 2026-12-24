"""Altre piante, viste di lato su sfondo trasparente. Luce da in alto a sinistra."""
from PIL import Image, ImageDraw, ImageFont
from disegni import img
from spugne import rampa
def pal(**k):
    P={}
    for pre,c in k.items():
        r=rampa(c)
        for t,v in r.items(): P[(pre+t) if len(pre)==0 else None]=v
    return P
def unisci(*coppie):
    """Ogni rampa ha un suo gruppo di lettere: scuro→chiaro."""
    P={}
    for lettere,c in coppie:
        r=rampa(c)
        for ch,t in zip(lettere,'OdmblL'): P[ch]=r[t]
    return P
VER=('012345',(70,120,56))      # foglie: 0 scuro … 5 chiaro
D={}
# 1 asfodelo: spiga di fiori bianchi su stelo nudo, foglie a nastro alla base (macchia)
P=unisci(VER,('abcdef',(226,220,206)),('xyz',(150,90,60)))
P['y']=(170,110,70)
D['1 asfodelo']=img([
".......f","......fe.","......ef",".....cfe.","......ey","....cfef.",".....yfe","....dfec",
".....ef","......3","......3","..4...3...4","...3..3..3",".4.3.33.3..","..3233223","..2122112",],P)
# 2 elicriso: cespuglietto grigio-argento con fiorellini gialli a ombrello (macchia)
P=unisci(('012345',(130,140,110)),('abcdef',(232,190,50)))
D['2 elicriso']=img([
"","","","...ef..def","..cfed.cfed.ef","..bcb..bcb.cfe","...4....4...b","..4.4..4.4..4",
"...4.4.4.4.4.","..5.4.4.4.4.5",".4.5.44.44.4.","..4.4.44.44.","...343434343","...23232332","....121121","",],P)
# 3 aloe: rosetta carnosa a spine con spiga di fiori arancioni (savana del baobab)
P=unisci(('012345',(96,128,84)),('abcdef',(226,104,40)),('xy',(120,100,60)))
D['3 aloe']=img([
"......f","......e",".....fd","......c","......e","......x",".4....x....4","..4...x...43",
"..34..y..43",".4.34.x.43.4","..4.343434.",".34.34x343.","..3434343.3","..2323232",".1212121","..11111",],P)
# 4 erba della pampa: pennacchi chiari e alti, foglie sottili (savana)
P=unisci(VER,('abcdef',(226,212,176)))
D['4 erba della pampa']=img([
"...ef.....ef","..fed....efd","..ede...feed","..dec...edc..ef","...ec...dc..fed","...c.....c.edc","...3.....3..c..","...4.....4..3",
"..4.3...3.4.3","..3.4...4.34.","...3.3.3.34..",".4..343.43.4","..4.3434343.","...343434.3","...2323232","....1212",],P)
# 5 bucaneve: fiori bianchi a campanella che pendono (zone innevate)
P=unisci(VER,('abcdef',(236,236,230)))
D['5 bucaneve']=img([
"","","","","....43","...4..3","..fe...3","..ed...3....43",
"..dc...3...4..3","...4...3..fe..3","....4..3..ed..3",".....4.3..dc..3","..4...43.....3.","...4..33....33","....3.32..332","....223222",],P)
# 6 croco: fiorellini viola a calice con il cuore arancione, foglie sottili (prati)
P=unisci(VER,('abcdef',(140,90,190)),('xy',(240,150,40)))
D['6 croco']=img([
"","","","","","","...d.f.....d.f","...cyed.....cxed",
"...cxed....cyec","....cd.......cd","....3.....4..3","..4.3.4...3..3","...43.3...3.3","....3433.3433","....232323232",".....1212121",],P)
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
V='/home/claude/jar264/assets/minecraft/textures/block/'
sotto={'1':'grass_block_side','2':'coarse_dirt','3':'coarse_dirt','4':'grass_block_side','5':'grass_block_snow','6':'grass_block_side'}
out=Image.new('RGB',(len(D)*(W+40)+20,2*W+56),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(D.items()):
    num,nome=n.split(' ',1); x=15+i*(W+40)
    t=im.resize((W,W),0); out.paste(t,(x,8),t); out.paste(Image.open(V+sotto[num]+'.png').convert('RGBA').resize((W,W),0),(x,8+W))
    d.text((x,2*W+14),num,fill=(255,220,120),font=f); d.text((x,2*W+30),nome,fill=(230,230,230),font=f)
    im.save('pianta_'+num+'.png')
out.save('/home/claude/doc_img/piante_nuove.png')
