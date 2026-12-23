exec(open('/home/claude/riccos-mod/tools/pietre/pietre.py').read().split("PEZZI=")[0])
import random, os
os.chdir('/tmp/olivina')
# chiari giallo-oliva poco saturi, scuri più verdi e saturi (guida)
OLI=rampa(0.19,12,0.58,0.26,0.36,0.86,0.06)
def sporca(im,seed,frac=0.06):
    rnd=random.Random(seed); o=im.copy()
    for y in range(16):
        for x in range(16):
            if rnd.random()<frac:
                dx,dy=rnd.choice(((1,0),(-1,0),(0,1),(0,-1)))
                o.putpixel((x,y),im.getpixel(((x+dx)%16,(y+dy)%16)))
    return o
def grani(im,seed,n):
    # riflessi vetrosi dei granelli: un pixel chiaro con l'ombra sotto a destra
    rnd=random.Random(seed); o=im.copy(); messi=[]
    while len(messi)<n:
        x,y=rnd.randrange(16),rnd.randrange(16)
        if any(abs(x-a)+abs(y-b)<4 for a,b in messi): continue
        messi.append((x,y)); o.putpixel((x,y),OLI[11]+(255,)); o.putpixel(((x+1)%16,(y+1)%16),OLI[3]+(255,))
    return o
grani(adatta("calcite",OLI[2:11],1),11,6).save('oli_0.png')       # grezza A
grani(adatta("tuff",OLI[1:11],2),12,6).save('oli_1.png')      # grezza B
adatta('polished_andesite',OLI[3:12],3).save('oli_2.png')          # levigata
sporca(adatta('tuff_bricks',OLI,4),4).save('oli_3.png')            # mattoni (stessa struttura di giada e sale)
from PIL import ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
N=['1. grezza A','2. grezza B','3. levigata','4. mattoni','giada (confronto)']
F=['oli_0','oli_1','oli_2','oli_3',None]
S=150; W=Image.new('RGB',(len(N)*(S+20)+10,S+44),(40,40,46)); d=ImageDraw.Draw(W)
for j,n in enumerate(N):
    x=10+j*(S+20); d.text((x,8),n,fill=(230,230,230),font=fo)
    t=Image.open(f'{F[j]}.png' if F[j] else '/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/pietre/jade_bricks.png').convert('RGBA'); tile=Image.new('RGBA',(32,32))
    for a in (0,16):
        for b in (0,16): tile.paste(t,(a,b))
    W.paste(tile.resize((S,S),Image.NEAREST),(x,32))
W.save('/mnt/user-data/outputs/olivina.png')
