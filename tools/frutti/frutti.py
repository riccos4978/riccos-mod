"""Frutti degli alberi nuovi, disegnati a mano: luce in alto a sinistra, contorno più scuro e più saturo."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
def img(righe,pal):
    im=Image.new('RGBA',(16,16)); assert len(righe)==16,len(righe)
    for y,r in enumerate(righe):
        assert len(r)<=16,(y,r)
        for x,ch in enumerate(r.ljust(16,'.')):
            if ch!='.': im.putpixel((x,y),pal[ch]+(255,))
    return im
# frutto del baobab: ovale vellutato verde-oliva/beige, picciolo lungo
BAO={'O':(64,58,30),'d':(102,96,52),'m':(138,130,74),'b':(168,160,98),'l':(196,188,130),'L':(222,216,170),'s':(92,70,44),'S':(128,100,64)}
D={}
D['1A frutto del baobab, appeso']=img([
".......S","......sS",".......s",".......s",".......s",".......s","......dS",".....dbbd",
"....dbllbd","....bllLbm","....blLbbm","....bbbbmd","....mbbmmd","....dmmmdO",".....ddddO",".......OO",],BAO)
D['1B frutto del baobab, due frutti']=img([
"....S....S","....s...sS","....s...s","....s...s","...dSd..s","..dbllbds","..bllLbmdbd","..blLbbmbllbd",
"..bbbbmdbLlbm","..mbbmmdbbbbm","..dmmmdOmbmmd","...dddOOdmmdO","....OO..ddddO",".........OO","","",],BAO)
D['2 frutto del baobab (oggetto)']=img([
"","..........sS",".........sS","........sS","......dbS","....dbllbd","...dblLlbbd","...bllLbbbm",
"...blLbbbmm","...bbbbbmmd","...mbbbmmdO","....mbmmddO",".....dddOO","......OO","","",],BAO)
POL={'O':(132,118,92),'d':(176,162,132),'m':(206,194,164),'b':(228,220,194),'l':(242,238,222),'L':(252,250,242),'c':(96,72,48),'C':(138,104,66),'k':(70,52,36)}
D['3 polvere di baobab (ciotola)']=img([
"","","","","",".....lLl","...lbLLlbl","..bblllbbmb",
".kCCCCCCCCCCk",".kcCCCCCCCCck","..kcCCCCCCck","...kccCCcck","....kkcckk","......kk","","",],POL)
# succo: la stessa bottiglia dei succhi della mod, ricolorata color crema
b=Image.open(T+'item/succo_fragole.png').convert('RGBA')
def ricolora(im,h,s_mul,v_add,solo=lambda c:True):
    o=im.copy()
    for y in range(16):
        for x in range(16):
            c=im.getpixel((x,y))
            if not c[3]: continue
            H,S,V=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
            if S>0.12 and (H<0.1 or H>0.85):   # il liquido rosso e rosa
                r,g,bb=colorsys.hsv_to_rgb(h,min(1,S*s_mul),min(1,V+v_add)); o.putpixel((x,y),(int(r*255),int(g*255),int(bb*255),c[3]))
    return o
D['4 succo di baobab']=ricolora(b,0.11,0.45,0.12)
# palo verde: le foglie con i baccelli (le foglie di adesso + baccelli verde-beige che pendono)
PV=Image.open(T+'block/palo_verde_leaves.png').convert('RGBA')
BAC=[(92,70,30),(146,112,52),(188,150,78),(220,190,118)]   # baccelli color paglia-nocciola: si staccano dal verde
def baccello(im,x,y,l,obliquo=0):
    for i in range(l):
        X=(x+(i*obliquo)//3)%16; Y=(y+i)%16
        im.putpixel((X,Y),BAC[2 if i==0 else (1 if i<l-1 else 0)]+(255,))
        im.putpixel(((X+1)%16,Y),BAC[0]+(255,))              # contorno in ombra a destra
        if i%2==1: im.putpixel(((X-1)%16,Y),BAC[1]+(255,))   # le gobbe dei semi
    im.putpixel((x%16,y%16),BAC[3]+(255,))
def foglie_baccelli(lista):
    im=PV.copy()
    for a in lista: baccello(im,*a)
    return im
D['5A foglie di palo verde con baccelli']=foglie_baccelli([(2,1,4),(10,3,5,1),(6,9,4),(13,10,4),(1,12,3)])
D['5B foglie con più baccelli']=foglie_baccelli([(2,1,4),(10,3,5,1),(6,9,4),(13,10,4),(1,12,3),(5,3,3),(9,12,4,1),(14,0,3)])
BC={'O':(84,82,28),'d':(116,112,40),'m':(158,150,66),'b':(194,184,96),'l':(222,212,138),'L':(240,234,180),'g':(60,82,30)}
D['6 baccelli di palo verde']=img([
"","","...........g","..........gO",".........dbd","........dblm","...g...dbLbd","..gO..dblbmO",
"..dbd.dbLbmd","..blmdblbmO","..dbLbbbmd","...dblbmO","....dbmd","....dmO","....dO","",],BC)
BT={'O':(70,46,20),'d':(108,72,30),'m':(146,100,44),'b':(176,128,60),'l':(204,160,88),'L':(228,196,130),'g':(60,48,26)}
D['7 baccelli tostati']=img([
"","","...........g","..........gO",".........dbd","........dblm","...g...dbLbd","..gO..dblbmO",
"..dbd.dbLbmd","..blmdblbmO","..dbLbbbmd","...dblbmO","....dbmd","....dmO","....dO","",],BT)
# faggiole: noccioline a tre facce nella cupola spinosa che si apre
FA={'O':(54,34,20),'d':(88,56,30),'m':(124,82,44),'b':(156,108,60),'l':(186,138,84),'L':(214,176,124),'c':(98,84,46),'C':(136,120,70),'x':(170,154,98)}
D['8 faggiole (oggetto)']=img([
"","","....x..x","...xCCCCx","..xCcmbCcx","...cmbLmc",".....bLbd","....mblmd.x",
"....dbmdxCCx","....Odd.cbLc",".........blbd","........dbmd","........Odd","","","",],FA)
FT={'O':(40,24,14),'d':(70,40,20),'m':(102,62,30),'b':(132,86,44),'l':(160,114,64),'L':(190,148,96)}
D['9 faggiole tostate']=img([
"","","","",".....d","....mbd","...mblbd","...blLbm",
"...dbbmd..d","....Odd..mbd",".......mblbd",".......blLbm",".......dbbmd","........Odd","","",],FT)
# faggiole a terra (blocco piatto come i sassolini): vista dall'alto
FG=dict(FA,g=(62,46,26))
D['10 faggiole a terra (vista dall\'alto)']=img([
"","..c.........x","..mbd.....xCCx","..blL.....cbLc","...dO.....dbmd","...........Od","","......x",
".....xCx","....cmbLc","....dbbmd.....m",".....Odd.....bL","..............dO","..m","..bLd","...Od",],FG)
S=7; W=16*S; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
cols=5; ordine=list(D.items()); rows=(len(ordine)+cols-1)//cols
out=Image.new('RGB',(cols*(W+110)+20,rows*(W+58)+10),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,im) in enumerate(ordine):
    x=15+(k%cols)*(W+110); y=10+(k//cols)*(W+58)
    if n.startswith('5'):
        sotto=Image.new('RGBA',(16,16),(0,0,0,0))
    t=im.resize((W,W),Image.NEAREST); out.paste(t,(x,y),t)
    num,nome=n.split(' ',1); a,_,bb=nome.partition(', ')
    d.text((x,y+W+6),num+'  '+a,fill=(240,240,240),font=f); d.text((x,y+W+22),bb,fill=(185,185,195),font=f)
    im.save(num+'.png')
out.save('/home/claude/doc_img/frutti.png')
