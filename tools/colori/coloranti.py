"""Quattro colori nuovi (bordeaux, corallo, salvia, ocra): coloranti e motivi della terracotta smaltata, prima proposta.
Coloranti: il piattino vanilla dei coloranti di 26.4, con sopra un mucchietto disegnato a mano per ognuno:
bordeaux a chicchi tondi (come acini), corallo con le punte ramificate, salvia con una foglia sopra, ocra a grumi di terra.
Terracotta smaltata: solo la forma, in quattro toni di grigio, provata come si piazza in gioco (2x2 ruotata a girandola)."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
V='/home/claude/jar264/assets/minecraft/textures/'
def rampa(h,n,ss,sc,v0,v1,caldo=0.0):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
COLORI={'bordeaux':('bordeaux',rampa(0.965,9,0.92,0.48,0.16,0.78,caldo=0.01)),
        'coral':('corallo',rampa(0.025,9,0.88,0.40,0.42,1.0,caldo=-0.02)),
        'sage':('salvia',rampa(0.24,9,0.42,0.16,0.26,0.86,caldo=0.03)),
        'ochre':('ocra',rampa(0.105,9,0.95,0.48,0.32,0.95,caldo=-0.03))}
# piattino vanilla, preso intero: in ogni pixel il colore che hanno più coloranti vanilla (il piatto è uguale in tutti);
# dove è sempre coperto dal mucchio si riempie col tono del piatto della stessa riga
from collections import Counter
ims=[Image.open(V+'item/'+c+'_dye.png').convert('RGBA') for c in ['white','light_gray','gray','black','brown','red','orange','yellow','lime','green','cyan','light_blue','blue','purple','magenta','pink']]
piatto=Image.new('RGBA',(16,16),(0,0,0,0))
for y in range(9,16):
    for x in range(16):
        p,n=Counter(im.getpixel((x,y)) for im in ims).most_common(1)[0]
        if p[3] and n>=3: piatto.putpixel((x,y),p)
for y in range(9,16):
    xs=[x for x in range(16) if piatto.getpixel((x,y))[3]]
    if len(xs)<2: continue
    riga=[piatto.getpixel((x,y)) for x in xs]
    tono=Counter(riga).most_common(1)[0][0]
    for x in range(min(xs),max(xs)+1):
        if not piatto.getpixel((x,y))[3]: piatto.putpixel((x,y),tono)
MUCCHI={
'bordeaux':[  # acini tondi ammucchiati
"................",
"................",
"......1111......",
"....11788611....",
"...1786678761...",
"..176651176651..",
"..1655411665541.",
".17864417865441.",
".16654311655431.",
".15543115544321.",
"..1432113432211.",
"...111111111111."],
'coral':[     # mucchietto con le punte ramificate
"................",
"....1...1..1....",
"...181.181171...",
"...171.1711761..",
"....171761.171..",
"..1.17671..1661.",
".1811766611761..",
".17611766676541.",
".16677665665431.",
"..1655544554321.",
"..1544433443211.",
"...111111111111."],
'sage':[      # mucchio basso con una foglia di salvia sopra
"................",
"..........111...",
"........117781..",
".......1776661..",
"......17665511..",
".....1765551....",
"...11765111111..",
"..1786677766611.",
".178766666655441",
".166655555544321",
"..1544444433211.",
"...111111111111."],
'ochre':[     # grumi di terra con le briciole
"................",
"................",
".........11.....",
".....111.181.1..",
"....17861171.181",
"...1766611761.1.",
"..1766551165611.",
".17865543165541.",
".16654433655431.",
".156543221554321",
"..1443322143221.",
"...111111111111."]}
# il piatto sotto il mucchio rosso era coperto: si riempie riga per riga col colore del piatto, la riga più alta più chiara
from collections import Counter
toni=Counter(p for p in piatto.get_flattened_data() if p[3])
chiaro,medio=sorted([t for t,_ in toni.most_common(3)],key=lambda p:-sum(p[:3]))[:2]
for y in range(10,16):
    xs=[x for x in range(16) if piatto.getpixel((x,y))[3]]
    if len(xs)<2: continue
    for x in range(min(xs)+1,max(xs)):
        if not piatto.getpixel((x,y))[3]: piatto.putpixel((x,y),chiaro if y<=12 else medio)
def colorante(c):
    R=COLORI[c][1]; im=piatto.copy()
    for y,riga in enumerate(MUCCHI[c][:-2]+[MUCCHI[c][-1]]):
        assert len(riga)==16,(c,y)
        for x,ch in enumerate(riga):
            if ch!='.': im.putpixel((x,y+1),R[int(ch)]+(255,))
    # ombra del mucchietto sul piattino, una riga sotto il mucchio
    for x in range(16):
        p=im.getpixel((x,12))
        if p[3] and im.getpixel((x,11))[3] and x not in (0,15):
            # sotto il mucchio il piatto è in ombra
            im.putpixel((x,12),tuple(int(a*0.62) for a in p[:3])+(255,))
    return im
# motivi della terracotta smaltata in 4 toni (0 scuro, 3 chiaro), disegnati per stare bene ruotati a girandola
MOTIVI={
'bordeaux':[  # grappolo, foglia di vite con le nervature e il viticcio; acini sparsi negli spazi vuoti
"3333333333100013",
"3213333331022201",
"3133333310222120",
"3333213102221220",
"3333131022212101",
"3331110122221013",
"3310001012220133",
"3100200101001333",
"1002220013113333",
"1022022001033333",
"0220222020121333",
"0202220220113333",
"1022022201333333",
"3102220013333123",
"3310200113333313",
"3331001333333333"],
'coral':["0011333333333333",
"0001133332223333",
"1000113322122333",
"3110011321112233",
"3311001122111223",
"3331100111211123",
"3333110001121113",
"3222311000112111",
"2212231100011211",
"2111223110001121",
"2112122331100011",
"3211112233110001",
"3221111223331100",
"3322111122333110",
"3332211112233311",
"3333222111223333"],
'sage':[  # foglie di salvia in diagonale con la nervatura; i pezzetti negli angoli opposti si corrispondono
"0000111333333100",
"0011222113333310",
"0122222221133331",
"1222333222213333",
"1223333332221333",
"3223330333221333",
"3122330033222133",
"3312233003322133",
"3331223300332213",
"3333122330032221",
"3333312233003221",
"3333331222333221",
"3333333112222210",
"1333333331122100",
"0133333333311000",
"0013333333333100"],
'ochre':[  # sole a raggi come sui vasi; il ventaglio scuro in un angolo lo rende diverso girandolo
"2000020110012222",
"0200233003301222",
"0022333333330122",
"0023331111333011",
"0233310000133300",
"2333102222013330",
"0331022332201330",
"1310223333220131",
"1310223333220131",
"0331022332201330",
"0333102222013330",
"0033310000133300",
"1103331111333011",
"2210333333330122",
"2221033003301222",
"2222100110012222"]}
GR=[(48,48,52),(100,100,106),(160,160,166),(222,222,226)]
# sfondo con le sfumature dello smalto: macchioline di due toni vicini al fondo, a gruppetti come nelle crepe dello smalto vanilla
SFONDO={'bordeaux':[(222,196,170),(232,176,160)],'coral':[(214,150,128),(156,198,182)]}
def motivo(c,pal=GR):
    import random
    im=Image.new('RGB',(16,16)); r=random.Random(c)
    for y,riga in enumerate(MOTIVI[c]):
        assert len(riga)==16,(c,y)
        for x,ch in enumerate(riga): im.putpixel((x,y),pal[int(ch)])
    if pal is not GR and c=='coral':
        # più dettagli nel corallo: luce sul bordo alto delle bande, ombra in basso sul verde acqua,
        # e piccoli rombi geometrici negli spazi di sabbia
        g=[[int(ch) for ch in riga] for riga in MOTIVI[c]]
        luce=(250,150,128); ombra=(40,112,106); chiaro=(150,214,200)
        for y in range(16):
            for x in range(16):
                v=g[y][x]; su=g[(y-1)%16][x]; sx=g[y][(x-1)%16]; giu=g[(y+1)%16][x]; dx=g[y][(x+1)%16]
                if v==1 and (su==3 or sx==3): im.putpixel((x,y),luce)
                elif v==2 and (giu in (0,1) or dx in (0,1)): im.putpixel((x,y),ombra)
                elif v==2 and (su==3 or sx==3): im.putpixel((x,y),chiaro)
        for cx,cy in ((12,2),(3,13),(14,6),(6,1)):
            for dx,dy,col in ((0,0,pal[0]),(1,0,pal[2]),(-1,0,pal[2]),(0,1,pal[2]),(0,-1,pal[2])):
                xx,yy=(cx+dx)%16,(cy+dy)%16
                if g[yy][xx]==3: im.putpixel((xx,yy),col)
    if pal is not GR and c=='bordeaux':
        # meno crema: sullo sfondo un pergolato di losanghe rosa antico con un acino viola a ogni incrocio,
        # e luce e ombra su acini e foglia
        g=[[int(ch) for ch in riga] for riga in MOTIVI[c]]
        rosa=(214,150,140); rosa_scuro=(176,92,96); viola=(96,40,72); luce=(170,60,84); ombra=(48,8,22)
        for y in range(16):
            for x in range(16):
                v=g[y][x]
                if v==3:
                    if (x+y)%6==0 or (x-y)%6==0: im.putpixel((x,y),rosa)
                    if (x+y)%6==0 and (x-y)%6==0: im.putpixel((x,y),viola)
                    elif ((x+y)%6==0 and (x-y)%6 in (1,5)) or ((x-y)%6==0 and (x+y)%6 in (1,5)): im.putpixel((x,y),rosa_scuro)
                elif v==1 and (g[(y-1)%16][x]==3 or g[y][(x-1)%16]==3): im.putpixel((x,y),luce)
                elif v==2 and (g[(y+1)%16][x] in (0,1) or g[y][(x+1)%16] in (0,1)): im.putpixel((x,y),(176,96,96))
                elif v==0 and (g[(y+1)%16][x]==3 or g[y][(x+1)%16]==3): im.putpixel((x,y),ombra)
    if pal is not GR and c in SFONDO:
        fondo=pal[3]
        for _ in range(16 if c=='bordeaux' else 45):
            x,y=r.randrange(16),r.randrange(16); col=SFONDO[c][r.randrange(2)]
            for dx,dy in ((0,0),(1,0),(0,1),(r.choice((-1,1)),r.choice((-1,1)))):
                xx,yy=(x+dx)%16,(y+dy)%16
                if im.getpixel((xx,yy))==fondo and r.random()<0.8: im.putpixel((xx,yy),col)
    return im
SMALTO={'bordeaux':[(70,14,30),(128,30,52),(205,120,110),(236,220,196)],
        'coral':[(150,52,44),(232,108,88),(70,160,150),(236,196,170)],
        'sage':[(58,74,52),(126,148,108),(196,206,170),(240,238,222)],
        'ochre':[(110,62,22),(196,138,44),(162,64,38),(240,214,150)]}
def girandola(t):
    o=Image.new('RGB',(32,32)); o.paste(t,(0,0)); o.paste(t.rotate(-90),(16,0)); o.paste(t.rotate(90),(0,16)); o.paste(t.rotate(180),(16,16)); return o
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(150+5*(W+24),4*(W+40)+40),(40,38,48)); d=ImageDraw.Draw(out)
for i,t in enumerate(['colorante','motivo smaltata','4 piazzate','lana / cemento','terracotta']):
    d.text((150+i*(W+24),8),t,fill=(200,200,200),font=f)
n=1
for r,(c,(nome,R)) in enumerate(COLORI.items()):
    y=30+r*(W+40); d.text((10,y+W//2-8),nome,fill=(255,255,255),font=fb)
    col=colorante(c); col.save(f'{c}_dye.png'); mo=motivo(c); mo.save(f'{c}_glazed_forma.png')
    bg=Image.new('RGBA',(16,16),(40,38,48,255)); bg.alpha_composite(col)
    out.paste(bg.convert('RGB').resize((W,W),0),(150,y)); d.text((150,y+W+4),f'{n} colorante {nome}',fill=(255,220,120),font=f); n+=1
    d.text((150+(W+24),y+W+4),f'{n} motivo {nome}',fill=(255,220,120),font=f); n+=1
    ms=motivo(c,SMALTO[c]); ms.save(f'{c}_glazed_terracotta.png')
    out.paste(ms.resize((W,W),0),(150+(W+24),y))
    out.paste(girandola(ms).resize((W,W),0),(150+2*(W+24),y))
    # campioni dei blocchi pieni: lana (struttura vanilla bianca ricolorata), cemento (tinta piatta), terracotta (spenta)
    lana=Image.open(V+'block/white_wool.png').convert('L'); lw=Image.new('RGB',(16,16))
    for yy in range(16):
        for xx in range(16): lw.putpixel((xx,yy),R[min(8,max(0,int((lana.getpixel((xx,yy))-150)/105*8)))])
    cem=Image.new('RGB',(16,16),R[4]); camp=Image.new('RGB',(32,16)); camp.paste(lw,(0,0)); camp.paste(cem,(16,0))
    out.paste(camp.resize((W,W//2),0),(150+3*(W+24),y+W//4))
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in R[4]]); tc=tuple(int(a*255) for a in colorsys.hsv_to_rgb(h,s*0.55,v*0.78))
    out.paste(Image.new('RGB',(W,W),tc),(150+4*(W+24),y))
out.save('/home/claude/doc_img/colori_nuovi.png')
