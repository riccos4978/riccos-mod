import guida as G, sfumature as S, random, math, numpy as np
from PIL import Image, ImageDraw
P=S.pal8(G.BASE['orange']); PM=S.pal8m(G.BASE['orange'])
def dw(a,b):d=abs(a-b)%16; return min(d,16-d)
def quantizza(V,P,seed,lo=1,hi=5.2,sporco=.18):
    r=random.Random(seed); V=(V-V.min())/(V.max()-V.min()); im=Image.new('RGBA',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            t=lo+int(round((1-V[y,x])*(hi-lo)))
            if r.random()<sporco: t+=r.choice((-1,1))
            p[x,y]=P[max(0,min(7,t))]+(255,)
    return im
def bozzi(seed):  # 1: tante cupolette fitte che si toccano, luce in alto a sinistra
    r=random.Random(seed); pts=[]
    while len(pts)<14:
        a,b=r.uniform(0,16),r.uniform(0,16)
        if all(math.hypot(dw(a,u),dw(b,v))>3.2 for u,v in pts) or len(pts)==0: pts.append((a,b))
        if len(pts)>13: break
    V=np.zeros((16,16))
    for y in range(16):
        for x in range(16):
            best=-9
            for a,b in pts:
                dx=((x+.5-a+8)%16-8); dy=((y+.5-b+8)%16-8); d=math.hypot(dx,dy)
                v=(1-d/2.6)-(dx+dy)*.12
                best=max(best,v)
            V[y,x]=max(best,-.4)
    return V
def pori(seed):  # 2: superficie liscia con i forellini dei polipi
    r=random.Random(seed); V=np.zeros((16,16))
    T=2*math.pi/16
    for y in range(16):
        for x in range(16):
            V[y,x]=.35*math.sin(x*T+y*T*2+1)+.25*math.cos(x*T*2-y*T)
    for _ in range(18):
        a,b=r.randrange(16),r.randrange(16)
        V[b,a]=-1.4; V[(b+1)%16,a]-=.5; V[b,(a+1)%16]-=.3; V[(b-1)%16,(a-1)%16]+=.6
    return V
def rami(seed):  # 3: rametti intrecciati e schiacciati, come un corallo pressato
    r=random.Random(seed); V=np.full((16,16),-.6)
    for _ in range(7):
        x,y=r.uniform(0,16),r.uniform(0,16); a=r.uniform(0,6.3)
        for k in range(14):
            a+=r.uniform(-.5,.5); x+=math.cos(a)*.9; y+=math.sin(a)*.9
            for dx in (-1,0,1):
                for dy in (-1,0,1):
                    xx,yy=int(x+dx)%16,int(y+dy)%16
                    v=.9-.35*(abs(dx)+abs(dy))-.15*(dx+dy)
                    V[yy,xx]=max(V[yy,xx],v)
    return V
ops=[('1. cupolette fitte',bozzi),('2. liscio con i pori',pori),('3. rametti pressati',rami)]
W=90; cv=Image.new('RGBA',(200+4*W,40+3*W),(34,62,100,255)); d=ImageDraw.Draw(cv)
for i,t in enumerate(['vivo','vivo 2x2','morto','morto 2x2']): d.text((200+i*W,12),t,fill='white')
for r_,(n,f) in enumerate(ops):
    V=f(r_+7); a=quantizza(V,P,'a%d'%r_); m=quantizza(V,PM,'a%d'%r_)
    a.save(f'blocco_arancio_{r_+1}.png'); m.save(f'blocco_arancio_{r_+1}_morto.png')
    d.text((8,40+r_*W+30),n,fill='white')
    for i,im in enumerate([a,a,m,m]):
        if i%2: t=Image.new('RGBA',(32,32)); [t.paste(im,(x,y)) for x in (0,16) for y in (0,16)]; im=t
        cv.alpha_composite(im.resize((80,80),Image.NEAREST),(200+i*W,40+r_*W))
cv.save('/tmp/Blocco corallo arancio.png')
