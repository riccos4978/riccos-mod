"""Seconda prova: si parte dalla sagoma di una pianta vanilla e la si ricolora con la rampa della guida, poi si ritocca la forma."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
from spugne import rampa
V='/home/claude/jar264/assets/minecraft/textures/block/'
def carica(n): return Image.open(V+n+'.png').convert('RGBA').crop((0,0,16,16))
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
def ricolora(im,regole):
    """regole: lista di (test(pixel)->bool, colore base). Ogni gruppo di pixel prende la rampa del suo colore, in base alla luminosità."""
    px=im.load(); grp={}
    for y in range(im.height):
        for x in range(im.width):
            c=px[x,y]
            if not c[3]: continue
            for k,(t,_) in enumerate(regole):
                if t(c): grp.setdefault(k,[]).append((x,y)); break
    for k,pts in grp.items():
        r=rampa(regole[k][1]); scala=[r[t] for t in 'Odmbl'] + [r['L']]
        ls=[lum(px[p]) for p in pts]; lo,hi=min(ls),max(ls)
        for p,l in zip(pts,ls):
            i=0 if hi==lo else round((l-lo)/(hi-lo)*(len(scala)-1)); px[p]=scala[i]+(255,)
    return im
def verde(c): h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c[:3]]); return 0.18<h<0.45 and s>0.2
def nonverde(c): return not verde(c)
def tutto(c): return True
def ritocca(im,righe,pal):
    for y,r in enumerate(righe):
        for x,ch in enumerate(r):
            if ch=='.' : continue
            if ch==' ': continue
            if ch=='_': im.putpixel((x,y),(0,0,0,0)); continue
            im.putpixel((x,y),pal[ch]+(255,))
    return im
D={}
# 1 asfodelo: foglie e stelo del tulipano bianco, testa allungata in spiga di stelline bianche con la venatura rosata
a=ricolora(carica('white_tulip'),[(verde,(78,124,60)),(nonverde,(230,226,214))])
W=rampa((230,226,214)); R=(176,110,96)
D['1 asfodelo']=ritocca(a,[
".......L","......LlL",".......b","......lRl",".......b.","......LlR","......mbb","......lRl",
".......b",],{'L':W['L'],'l':W['l'],'b':W['b'],'m':W['m'],'R':R})
# 2 elicriso: cespuglio grigio-argento dal "bush" vanilla, con ombrellini gialli sopra
e=ricolora(carica('short_dry_grass'),[(tutto,(140,150,118))])
Y=rampa((236,190,40))
D['2 elicriso']=ritocca(e,[
"","","","..lL.....lL","..bll...Lbl..lL","...m....bm...bl","..............m",],{'L':Y['L'],'l':Y['l'],'b':Y['b'],'m':Y['m']})
# 3 aloe: la rosetta del fiore di cactus, ricolorata verde-glauco, con la spiga di fiori arancioni (come la torchflower)
al=ricolora(carica('cactus_flower'),[(tutto,(100,136,96))])
O=rampa((230,110,40)); S=rampa((110,96,60))
D['3 aloe']=ritocca(al,[
".......L","......Ll",".......l","......lb",".......m","......bm",".......s",".......s",],{'L':O['L'],'l':O['l'],'b':O['b'],'m':O['m'],'s':S['m']})
# 4 erba della pampa: l'erba secca alta vanilla, verde in basso e pennacchi color crema in alto
pa=carica('tall_dry_grass'); px=pa.load()
alto=Image.new('RGBA',(16,16))
for y in range(16):
    for x in range(16):
        if px[x,y][3]: alto.putpixel((x,y),px[x,y])
sopra=ricolora(alto.crop((0,0,16,7)).copy(),[(tutto,(226,214,180))]); sotto=ricolora(alto.crop((0,7,16,16)).copy(),[(tutto,(96,130,70))])
p4=Image.new('RGBA',(16,16)); p4.paste(sopra,(0,0)); p4.paste(sotto,(0,7)); D['4 erba della pampa']=p4
# 5 genziana: dal fiordaliso, ricolorata blu intenso a trombetta (montagna)
g=ricolora(carica('cornflower'),[(verde,(70,116,56)),(nonverde,(40,70,200))]); D['5 genziana']=g
# 6 croco: dal tulipano rosa, più basso e viola, con il cuore arancione
c=ricolora(carica('pink_tulip'),[(verde,(84,128,60)),(nonverde,(146,90,196))])
c2=Image.new('RGBA',(16,16)); c2.paste(c.crop((0,0,16,14)),(0,2))
X=rampa((240,150,40)); ritocca(c2,["","","","","","........b"],{'b':X['b']})
# prende le foglie basse dal tulipano per non lasciare il buco in fondo
c2.paste(c.crop((0,14,16,16)),(0,14),c.crop((0,14,16,16)))
D['6 croco']=c2
Wd=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
sotto_b={'1':'grass_block_side','2':'coarse_dirt','3':'coarse_dirt','4':'grass_block_side','5':'grass_block_side','6':'grass_block_side'}
vecchie={'1':'pianta_1.png','2':'pianta_2.png','3':'pianta_3.png','4':'pianta_4.png','5':'pianta_5.png','6':'pianta_6.png'}
out=Image.new('RGB',(len(D)*(Wd+40)+20,2*Wd+60),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(D.items()):
    num,nome=n.split(' ',1); x=15+i*(Wd+40)
    t=im.resize((Wd,Wd),0); out.paste(t,(x,8),t); out.paste(Image.open(V+sotto_b[num]+'.png').convert('RGBA').resize((Wd,Wd),0),(x,8+Wd))
    d.text((x,2*Wd+14),num+'B',fill=(255,220,120),font=f); d.text((x,2*Wd+30),nome,fill=(230,230,230),font=f)
    im.save('pianta_'+num+'B.png')
out.save('/home/claude/doc_img/piante_nuove.png')
