from PIL import Image
import colorsys, random
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def rampa(h,n,ss,sc,v0,v1,caldo):
    return [tuple(int(q*255) for q in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
GIADA=rampa(0.372,12,0.65,0.25,0.355,0.84,-0.025)
LAPIS=rampa(0.635,12,0.88,0.42,0.16,0.80,-0.02)
ORO=[(160,118,40),(214,170,72)]
def adatta(src,P,seed=0,oro=False):
    t=Image.open(V+src+'.png').convert('RGBA').crop((0,0,16,16))
    px=[(x,y) for y in range(16) for x in range(16) if t.getpixel((x,y))[3]]
    rnd=random.Random(seed); px.sort(key=lambda p:(lum(t.getpixel(p)[:3]),rnd.random()))
    out=Image.new('RGBA',(16,16))
    for i,p in enumerate(px): out.putpixel(p,P[min(len(P)-1,int(i/len(px)*len(P)))]+(255,))
    if oro:   # pagliuzze di pirite, solo sulle parti chiare (non nelle fughe)
        chiari=[p for p in px[len(px)//2:]]
        for p in rnd.sample(chiari,max(4,len(px)//38)):
            out.putpixel(p,ORO[1]+(255,))
            q=(p[0]+1,p[1]+1)
            if q in chiari: out.putpixel(q,ORO[0]+(255,))
    return out
PEZZI=[('grezza','calcite'),('levigata','polished_diorite'),('mattoni','tuff_bricks'),('piastrelle','deepslate_tiles'),('intagliata','chiseled_tuff_bricks'),('colonna (lato)','calcite_pillar_side'),('colonna (cima)','calcite_pillar_top')]
for nome,P,oro in (('giada',GIADA,False),('lapislazzuli',LAPIS,True)):
    for i,(n,src) in enumerate(PEZZI):
        if nome=='lapislazzuli' and n=='grezza': src='lapis_block'
        adatta(src,P,i,oro).save(f'{nome}_{i}.png')
from PIL import ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
S=110; W=Image.new('RGB',(130+7*(S+10),2*(S+20)+40),(40,40,46)); d=ImageDraw.Draw(W)
for j,(n,_) in enumerate(PEZZI): d.text((130+j*(S+10),10),f"{j+1}. {n}",fill=(230,230,230),font=fo)
for i,nome in enumerate(('giada','lapislazzuli')):
    y=36+i*(S+20); d.text((10,y+S//2),nome,fill=(240,240,240),font=fo)
    for j in range(len(PEZZI)):
        t=Image.open(f'{nome}_{j}.png')
        tile=Image.new('RGBA',(32,32))
        for a in (0,16):
            for b in (0,16): tile.paste(t,(a,b))
        W.paste(tile.resize((S,S),Image.NEAREST),(130+j*(S+10),y))
W.save('/mnt/user-data/outputs/giada_lapis.png')
