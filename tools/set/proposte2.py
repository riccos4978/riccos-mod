"""Proposte 2: levigate da più texture vanilla ricolorate, colonne disegnate da me (mappe di toni + sporco), mattoni ciano."""
from PIL import Image, ImageDraw, ImageFont
import random
import colorsys
def rampa(h,n,ss,sc,v0,v1,caldo=0.02):   # stessa rampa di tools/mano/guida.py
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
V='/home/claude/jar264/assets/minecraft/textures/block/'
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def lum(c): return 0.3*c[0]+0.59*c[1]+0.11*c[2]
AME=rampa(0.765,9,0.80,0.32,0.20,0.88,caldo=-0.02)
pal=sorted(set(Image.open(T+'ambra/amber_block.png').convert('RGB').crop((0,0,16,16)).get_flattened_data()),key=lum)
AMB=rampa(0.058,9,0.97,0.62,0.26,0.97,caldo=-0.02)
CIA=rampa(0.52,9,0.96,0.52,0.18,0.84,caldo=-0.015)
def ric(path,R):
    im=Image.open(path).convert('RGB').crop((0,0,16,16)); px=im.load()
    ls=[lum(px[x,y]) for y in range(16) for x in range(16)]; lo,hi=min(ls),max(ls)
    for y in range(16):
        for x in range(16): px[x,y]=R[round((lum(px[x,y])-lo)/(hi-lo)*8)]
    return im
def toni(M,R,seed):
    """mappa di toni 0-8 -> immagine, con sporco: ~1 pixel su 10 passa al tono vicino"""
    r=random.Random(seed); im=Image.new('RGB',(16,16))
    for y in range(16):
        for x in range(16):
            v=M[y][x]
            if r.random()<0.10: v+=r.choice((-1,1))
            im.putpixel((x,y),R[max(0,min(8,v))])
    return im
def mappa(righe): 
    assert all(len(r)==16 for r in righe) and len(righe)==16
    return [[int(c) for c in r] for r in righe]
# --- colonna 1: tre doghe di cristallo, ognuna con giunti a altezze diverse
col1=mappa([
"6554166541665542",
"6544166542665442",
"6544166542222222",
"6544166542766542",
"6544166542665442",
"2222216542665442",
"7665416542665442",
"6654416542665442",
"6544166542665432",
"6544122222265442",
"6544176654165442",
"6544166544165432",
"6543166541665442",
"6544166541222222",
"6544166541766542",
"5433155431554331"])
# --- colonna 2: fusto tondo dentro una cornice, con un anello a metà
col2=mappa([
"7366777666554433",
"7366776665554423",
"7366776665544423",
"7366776655544323",
"7366776655544323",
"7366766655543323",
"7255555444333213",
"7322222222222213",
"7377777766666513",
"7366776655544323",
"7366776655544323",
"7366766655444323",
"7366766655443323",
"7366766655443323",
"7366766555443223",
"6255655544332212"])
# --- cima comune: anello smussato e cristallo al centro
cima=mappa([
"7777777777777776",
"7666666666666653",
"7655555555555443",
"7652222222222343",
"7652777777764343",
"7652766666543343",
"7652765787543343",
"7652768876543343",
"7652757665543343",
"7652765554433343",
"7652764433332343",
"7652544444443343",
"7653333333333343",
"7644444444444443",
"7533333333333332",
"6222222222222221"])
W=80; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
def tavola(titolo,righe,out):
    n=max(len(v) for _,v in righe)
    im=Image.new('RGB',(110+n*(W+14),30+len(righe)*(W+30)),(40,38,48)); d=ImageDraw.Draw(im); d.text((10,6),titolo,fill=(255,220,120),font=fb)
    for r,(nm,v) in enumerate(righe):
        y=30+r*(W+30); d.text((10,y+W//2-8),nm,fill=(255,255,255),font=fb)
        for i,(lab,t) in enumerate(v):
            x=110+i*(W+14); im.paste(t.resize((W,W),0),(x,y)); d.text((x,y+W+4),lab,fill=(230,230,230),font=f)
    im.save(out)
# levigate
lev=['polished_andesite','polished_diorite','polished_granite','polished_tuff','polished_blackstone','smooth_stone','polished_deepslate']
nomi=['andesite','diorite','granito','tufo','pietranera','pietra liscia','ardesia']
righe=[]
for nm,R in (('ametista',AME),('ambra',AMB)):
    v=[]
    for k,(t,n) in enumerate(zip(lev,nomi)):
        im=ric(V+t+'.png',R); im.save(f'lev_{nm}_{k+1}.png'); v.append((f'{k+1} {n}',im))
    righe.append((nm,v))
tavola('LEVIGATE: texture vanilla ricolorate',righe,'/home/claude/doc_img/levigate_proposte.png')
# colonne
righe=[]
for nm,R,s in (('ametista',AME,1),('ambra',AMB,2)):
    v=[]
    for k,M in enumerate((col1,col2)):
        im=toni(M,R,s*10+k); im.save(f'col_{nm}_{k+1}.png'); v.append((f'colonna {k+1}',im))
    c=toni(cima,R,s*7); c.save(f'col_{nm}_cima.png'); v.append(('cima',c))
    # 1x3 colonna in piedi per vedere la ripetizione
    for k in range(2):
        st=Image.new('RGB',(16,16*3))
        for j in range(3): st.paste(Image.open(f'col_{nm}_{k+1}.png'),(0,16*j))
        v.append((f'{k+1} in fila',st.resize((5,16),0).resize((16,16)) if False else st.crop((0,0,16,16))))
    righe.append((nm,v[:3]))
tavola('COLONNE disegnate a mano',righe,'/home/claude/doc_img/colonne_mano.png')
# pila di 3 blocchi per colonna
pila=Image.new('RGB',(2*2*(W//2+10)+40,3*(W//2)+40),(40,38,48)); dp=ImageDraw.Draw(pila)
for a,nm in enumerate(('ametista','ambra')):
    for k in range(2):
        x=10+(a*2+k)*(W//2+10)
        for j in range(3): pila.paste(Image.open(f'col_{nm}_{k+1}.png').resize((W//2,W//2),0),(x,10+j*(W//2)))
        dp.text((x,10+3*(W//2)+4),f'{nm[:3]} {k+1}',fill=(230,230,230),font=f)
pila.save('/home/claude/doc_img/colonne_pila.png')
# mattoni ciano
mt=['stone_bricks','deepslate_bricks','bricks','mud_bricks','tuff_bricks','end_stone_bricks','nether_bricks','prismarine_bricks']
mn=['pietra','ardesia','mattoni','fango','tufo','pietra dell\'End','Nether','prismarino']
v=[]
for k,(t,n) in enumerate(zip(mt,mn)):
    im=ric(V+t+'.png',CIA); im.save(f'ciano_{k+1}.png'); v.append((f'{k+1} {n}',im))
v.append(('cemento ciano',Image.open(V+'cyan_concrete.png').convert('RGB')))
tavola('MATTONI CIANO: strutture vanilla ricolorate',[('ciano',v[:5]),('',v[5:])],'/home/claude/doc_img/mattoni_ciano.png')
