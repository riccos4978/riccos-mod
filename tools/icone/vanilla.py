"""Icone rifatte partendo dalle texture vanilla: o si ricolora un oggetto vanilla tono per tono,
o si riempie la sagoma con il materiale vanilla (lana, spugna, cactus, tavole...) e si ombreggia il bordo."""
import colorsys, random
from PIL import Image, ImageDraw, ImageFont
VI='/tmp/vv/assets/minecraft/textures/item/'; VB='/tmp/vv/assets/minecraft/textures/block/'
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
def lum(p): return 0.3*p[0]+0.59*p[1]+0.11*p[2]
def apri(p): return Image.open(p).convert('RGBA').crop((0,0,16,16))
def palette(nome):
    im=Image.open(R+f'palettes/trim/{nome}.png').convert('RGB'); return [im.getpixel((x,0)) for x in range(im.width)]
def ricolora_toni(im, pal):
    """ogni colore dell'oggetto vanilla prende il tono della palette nella stessa posizione di luminosità"""
    cs=sorted({im.getpixel((x,y))[:3] for x in range(16) for y in range(16) if im.getpixel((x,y))[3]>0},key=lum,reverse=True)
    m={c:pal[round(i*(len(pal)-1)/max(1,len(cs)-1))] for i,c in enumerate(cs)}
    out=im.copy()
    for y in range(16):
        for x in range(16):
            p=im.getpixel((x,y))
            if p[3]>0: out.putpixel((x,y),m[p[:3]]+(p[3],))
    return out
def tinta(im, dh=0, sk=1, vk=1, filtro=lambda h,s,v: True):
    out=im.copy()
    for y in range(16):
        for x in range(16):
            r,g,b,a=im.getpixel((x,y))
            if not a: continue
            h,s,v=colorsys.rgb_to_hsv(r/255,g/255,b/255)
            if filtro(h,s,v): h=(h+dh)%1; s=min(1,s*sk); v=min(1,v*vk)
            out.putpixel((x,y),tuple(int(c*255) for c in colorsys.hsv_to_rgb(h,s,v))+(a,))
    return out
def hsv(c,ds=0,dv=0):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c[:3]]); return tuple(int(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s+ds)),max(0,min(1,v+dv))))
def riempi(G, materiali, seme=1):
    """G: griglia 16x16, '.' vuoto, ogni altro carattere = quale materiale (dizionario carattere -> texture 16x16).
    Bordo esterno: contorno più scuro e più saturo del materiale; dentro, luce sui pixel col vuoto in alto/sinistra
    e ombra su quelli col vuoto in basso/destra (luce in alto a sinistra)."""
    im=Image.new('RGBA',(16,16)); vuoto=lambda x,y: not(0<=x<16 and 0<=y<16) or G[y][x]=='.'
    for y in range(16):
        for x in range(16):
            ch=G[y][x]
            if ch=='.': continue
            mat=materiali[ch]; p=mat.getpixel((x,y))[:3] if isinstance(mat,Image.Image) else mat
            if any(vuoto(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1))): p=hsv(p,0.15,-0.42)          # contorno
            elif vuoto(x-1,y) or vuoto(x,y-1) or G[y-1][x]!=ch or G[y][x-1]!=ch: p=hsv(p,-0.05,0.10)        # luce
            elif vuoto(x+1,y+1) or G[y+1][x]!=ch or G[y][x+1]!=ch: p=hsv(p,0.06,-0.14)                       # ombra
            im.putpixel((x,y),p+(255,))
    return im
OUT={}
# 4 citrino e 14 quarzo rosa: il frammento d'ametista vanilla con le palette dei trim (gli stessi colori dei grappoli e dei trim)
OUT['citrine_shard']=ricolora_toni(apri(VI+'amethyst_shard.png'),palette('citrine'))
OUT['rose_quartz_shard']=ricolora_toni(apri(VI+'amethyst_shard.png'),palette('rose_quartz'))
# 2 carne secca: l'alga essiccata vanilla (una striscia arrotolata) con i colori della bistecca cotta
bist=apri(VI+'cooked_beef.png'); pal_carne=sorted({bist.getpixel((x,y))[:3] for x in range(16) for y in range(16) if bist.getpixel((x,y))[3]>0},key=lum,reverse=True)
pal_carne=[hsv(c,0.08,-0.10) for c in pal_carne]
OUT['carne_secca']=ricolora_toni(apri(VI+'dried_kelp.png'),pal_carne)
# 3 spugna: la spugna vanilla per la parte gialla, il muschio per lo strato abrasivo
SP=["................","................","................","...MMMMMMMMMM...","..MMMMMMMMMMMM..","..MMMMMMMMMMMM..",
    "..SSSSSSSSSSSS..","..SSSSSSSSSSSS..","..SSSSSSSSSSSS..","..SSSSSSSSSSSS..","..SSSSSSSSSSSS..","..SSSSSSSSSSSS..",
    "..SSSSSSSSSSSS..","...SSSSSSSSSS...","................","................"]
OUT['cleaning_sponge']=riempi(SP,{'S':apri(VB+'sponge.png'),'M':apri(VB+'moss_block.png')})
# 5 grembiule e 6 cappello: la sagoma di adesso riempita con la lana bianca vanilla
def sagoma(p): im=apri(R+'item/'+p+'.png'); return ["".join('W' if im.getpixel((x,y))[3]>0 else '.' for x in range(16)) for y in range(16)]
lana=apri(VB+'white_wool.png')
g=sagoma('grembiule'); OUT['grembiule']=riempi(g,{'W':lana})
c=sagoma('cappello_cuoco'); OUT['cappello_cuoco']=riempi(c,{'W':lana})
# 10 ricettario: il libro vanilla con la copertina rossa
OUT['ricettario']=tinta(apri(VI+'book.png'),dh=-0.07,sk=1.25,vk=1.05,filtro=lambda h,s,v: s>0.25 and h<0.15)
# 8 metro: la sagoma a Z riempita con le tavole di betulla, tacche nere e cerniere d'oro
MZ=["................","................","..BBBBBBBBBBB...",".BBBBBBBBBBBBG..",".BBBBBBBBBBBBB..","..........BBB...",
    ".........BBB....","........BBB.....",".......BBB......","......BBB.......",".....BBB........","....GBBBBBBBBB..",
    "...BBBBBBBBBBBB.","...BBBBBBBBBBBB.","................","................"]
oro=apri(VI+'gold_nugget.png'); colore_oro=sorted({oro.getpixel((x,y))[:3] for x in range(16) for y in range(16) if oro.getpixel((x,y))[3]>0},key=lum)[-2]
m=riempi(MZ,{'B':apri(VB+'birch_planks.png'),'G':colore_oro})
for x,y in [(4,3),(7,3),(10,3),(6,12),(9,12),(12,12),(11,6),(8,9)]: m.putpixel((x,y),(40,32,26,255))
OUT['measuring_rod']=m
# 9 fico d'India: pale riempite con il lato del cactus vanilla (ha già le spine) e fichi dalle bacche dolci
FI=["................","...RR......RR...","..RRRR....RRRR..","..CCCC....CCCC..",".CCCCCC..CCCCCC.",".CCCCCC.CCCCCCC.",
    ".CCCCCC.CCCCCCC.","..CCCC..CCCCCC..","...CCCCCCCCCC...","....CCCCCCCC....","...CCCCCCCCCC...","...CCCCCCCCCC...",
    "...CCCCCCCCCC...","....CCCCCCCC....",".....CCCCCC.....","................"]
bac=apri(VI+'sweet_berries.png'); rosso=sorted({bac.getpixel((x,y))[:3] for x in range(16) for y in range(16) if bac.getpixel((x,y))[3]>0 and bac.getpixel((x,y))[0]>bac.getpixel((x,y))[1]+40},key=lum)
OUT['prickly_pear']=riempi(FI,{'C':apri(VB+'cactus_side.png'),'R':rosso[len(rosso)//2]})
# 1 borsa: la sagoma della borsa riempita con la pelle vanilla, fibbia d'oro
BO=["................",".....TTTTTT.....","....TT....TT....","...TT......TT...","...T........T...","..LLLLLLLLLLLL..",
    ".LLLLLLLLLLLLLL.",".LLLLLLLLLLLLLL.",".LLLLLGGGLLLLLL.",".LLLLLGLGLLLLLL.",".LLLLLGGGLLLLLL.",".LLLLLLLLLLLLLL.",
    ".LLLLLLLLLLLLLL.",".LLLLLLLLLLLLLL.",".LLLLLLLLLLLLLL.","..LLLLLLLLLLLL.."]
pelle=apri(VI+'leather.png'); tp=Image.new('RGBA',(16,16))
cs=[pelle.getpixel((x,y)) for x in range(16) for y in range(16) if pelle.getpixel((x,y))[3]>0]
r=random.Random(5)
for y in range(16):
    for x in range(16): tp.putpixel((x,y),r.choice(cs))
OUT['builders_bag']=riempi(BO,{'L':tp,'T':hsv(sorted(cs,key=lum)[len(cs)//4],0.05,-0.1),'G':colore_oro})
if __name__=='__main__':
    for k,v in OUT.items(): v.save(f'/tmp/v_{k}.png')
    L=[('borsa','builders_bag'),('carne secca','carne_secca'),('spugna','cleaning_sponge'),('citrino','citrine_shard'),('grembiule','grembiule'),('cappello chef','cappello_cuoco'),('metro','measuring_rod'),("fico d'India",'prickly_pear'),('ricettario','ricettario'),('quarzo rosa','rose_quartz_shard')]
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=80; C=5; W=S*2+30
    out=Image.new('RGB',(20+C*W,2*(S+50)+20),(46,46,52)); d=ImageDraw.Draw(out)
    for i,(n,t) in enumerate(L):
        x=20+(i%C)*W; y=12+(i//C)*(S+50)
        for j,im in enumerate([apri(R+'item/'+t+'.png'),OUT[t]]):
            bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((S,S),0),(x+j*(S+6),y))
        d.text((x,y+S+4),f'{i+1} {n}',font=f,fill=(255,220,120)); d.text((x,y+S+20),'adesso → nuova',font=f,fill=(170,170,170))
    out.save('/mnt/user-data/outputs/icone_nuove.png')
