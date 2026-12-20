import sys; sys.path.insert(0,'/tmp/q4'); sys.path.insert(0,'/tmp/q7')
from base import *
import random, math
import modello3d as M3
from PIL import Image, ImageDraw, ImageFilter
def seme(n): random.seed(sum(map(ord,n))*19)
def misto(im,forza):
    w,h=im.size; corn=im.copy()
    m=im.resize((w*8,h*8),Image.NEAREST).filter(ImageFilter.GaussianBlur(5)).resize((w,h),Image.BOX)
    out=Image.blend(im,m,forza); px=out.load(); cp=corn.load()
    for x in range(w): px[x,0]=cp[x,0]; px[x,h-1]=cp[x,h-1]
    for y in range(h): px[0,y]=cp[0,y]; px[w-1,y]=cp[w-1,y]
    return out
def incolla(sf,ref,u,cx,terra,yaw=-35,pitch=24,lum=()):
    r=M3.render(ref,yaw=yaw,pitch=pitch,luminosi=lum); rr=M3.in_quadro(r,u); sf.alpha_composite(rr,(int(cx-24*u),int(terra-31*u)))

# 1 prateria di trifogli al tramonto (4x3)
def prateria():
    seme('pra'); w,h=64,48; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(120,110,170)),(0.4,(236,150,120)),(0.75,(252,200,140)),(1,(252,226,170))],0,22*K)
    E(d,36,15,48,25,(255,224,170)); E(d,38.5,17.5,45.5,23,(255,240,206))
    for _ in range(6): x=random.uniform(0,60); y=random.uniform(3,12); E(d,x,y,x+random.uniform(6,12),y+1.4,(236,170,150))
    d.polygon([(0,21*K),(12*K,18*K),(26*K,20*K),(40*K,17.5*K),(54*K,19.5*K),(64*K,18*K),(64*K,24*K),(0,24*K)],fill=(120,120,110))
    grad(d,w*K,h*K,[(0,(130,150,70)),(0.4,(96,140,56)),(1,(66,110,40))],22*K,h*K)
    # trifogli: macchie che diventano più grandi davanti
    for _ in range(140):
        y=random.uniform(23,48); t=(y-22)/26; x=random.uniform(-2,66); q=0.35+t*1.2
        for (dx,dy) in [(0,-q*0.8),(-q*0.8,q*0.4),(q*0.8,q*0.4)]:
            E(d,x+dx-q*0.8,y+dy-q*0.7,x+dx+q*0.8,y+dy+q*0.7,random.choice([(120,186,72),(98,164,60),(84,146,52),(140,196,90)]))
    # un albero solitario controluce
    R(d,14.4,13,15.4,23,(56,40,34)); E(d,10,7,20,14.6,(60,64,40)); E(d,10.8,7.4,16,11,(76,80,48))
    for _ in range(25): a=random.uniform(0,6.28); E(d,15+math.cos(a)*5-1,10.8+math.sin(a)*3.4-1,15+math.cos(a)*5+1,10.8+math.sin(a)*3.4+1,(56,60,38))
    im=finisci(B,w,h,5,0.8)
    # qualche fiorellino di trifoglio davanti
    for _ in range(14): x=random.randint(2,61); y=random.randint(36,46); P(im,[(x,y)],random.choice([(240,240,236),(236,170,200)]))
    return misto(cornice(im),0.15)

# 6 forno del vasaio acceso di notte (1x1)
def forno():
    seme('for'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(14,18,36)),(1,(30,28,44))],0,11*K)
    for _ in range(14): x=random.uniform(1,15); y=random.uniform(1,8); R(d,x,y,x+0.4,y+0.4,(200,206,230))
    R(d,0,11,16,16,(60,52,44)); R(d,0,11,16,11.7,(80,70,58))
    B=bagliore(B,10,10,7,(255,140,50),0.6)
    sf=finisci(B,w,h,4,0.5).convert('RGBA')
    incolla(sf,'riccos:block/forno_vasaio_on',0.48,8,13.4,yaw=145,lum=('front_on','top_on'))
    im=sf.convert('RGB')
    for (x,y) in [(9,3),(10,1),(8,2)]: P(im,[(x,y)],(150,150,170))   # fumo
    return misto(cornice(im),0.2)

# 8 casse di pomodori e lattughe al mercato (2x1)
def mercato():
    seme('mer'); w,h=32,16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(150,196,230)),(1,(214,228,236))],0,12*K)
    for (x,c) in [(5,(120,160,90)),(13,(110,150,84)),(24,(120,160,90))]: E(d,x-4,6,x+4,12.4,c)   # alberi dietro il banco
    for x in range(0,32,4): R(d,x,0,x+2,3.2,(200,60,50)); R(d,x+2,0,x+4,3.2,(240,232,216))   # tendone a righe
    for x in range(0,32,4): E(d,x,2.4,x+2,4,(200,60,50)); E(d,x+2,2.4,x+4,4,(240,232,216))
    R(d,1,3,2,16,(110,76,44)); R(d,30,3,31,16,(110,76,44))
    R(d,0,12,32,16,(150,140,120)); R(d,0,12,32,12.6,(176,166,146))
    sf=finisci(B,w,h,4,0.5).convert('RGBA')
    incolla(sf,'riccos:block/cassa_pomodori',0.4,11,13.6)
    incolla(sf,'riccos:block/cassa_lattughe',0.4,21,13.6)
    im=sf.convert('RGB')
    return misto(cornice(im),0.2)

# 10 sacco di riso e cassa di cipolle in cucina (1x1)
def cucina():
    seme('cuc'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(84,60,44)),(1,(104,76,54))],0,11*K)
    for y in range(0,11,2): R(d,0,y,16,y+0.25,(70,50,36))   # assi del muro
    R(d,10,2,15,7,(70,48,30)); R(d,10.8,2.8,14.2,6.2,(150,190,220))   # finestrella
    B=bagliore(B,12,4,7,(255,236,190),0.3)
    d=ImageDraw.Draw(B); R(d,0,11,16,16,(126,90,56)); R(d,0,11,16,11.7,(150,110,70))
    sf=finisci(B,w,h,4,0.5).convert('RGBA')
    incolla(sf,'riccos:block/cassa_cipolle',0.33,11,14)
    incolla(sf,'riccos:block/sacco_riso',0.33,5,14.4)
    im=sf.convert('RGB')
    return misto(cornice(im),0.2)

lavori=[('forno_vasaio',forno,'1x1'),('sacco_cipolle',cucina,'1x1'),('mercato',mercato,'2x1'),('prateria_trifogli',prateria,'4x3')]
res=[]
for n,f,dim in lavori:
    im=f(); im.save(f'/tmp/q8/{n}.png'); res.append((n,im,dim))
x=10; L=[]
for n,im,dim in res:
    s=8 if max(im.size)<=16 else (6 if max(im.size)<=32 else 5); L.append((n,im,dim,x,s)); x+=im.size[0]*s+24
c=Image.new('RGB',(x,48*5+50),(58,54,48)); dd=ImageDraw.Draw(c)
for i,(n,im,dim,xx,s) in enumerate(L):
    c.paste(im.resize((im.size[0]*s,im.size[1]*s),Image.NEAREST),(xx,10)); dd.text((xx,48*5+22),f"{i+1} {n} ({dim})",fill='white')
c.save('/tmp/quadri_gruppo5.png')
