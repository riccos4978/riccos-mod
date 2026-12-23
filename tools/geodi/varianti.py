exec(open('/tmp/geo/rifai.py').read().split('# ---- CITRINO')[0])
import math, random
def rimappa(img,P,k=0.0):
    px=[(x,y) for y in range(16) for x in range(16) if img.getpixel((x,y))[3]]
    sc={p:lum(img.getpixel(p)[:3])/255+grana(*p)*k for p in px}
    return mappa(sc,P)
Pc=palette('amethyst_cluster','citrino'); Pq=palette('amethyst_cluster','quarzo_rosa')
zc=Image.open('N_zaffiro_cluster.png').convert('RGBA'); am=tinge('amethyst_cluster',0.75,1,1)
out={}
# Citrino A: corona (grappolo d'ametista + due grappoli piccoli ai lati)
out['citA']=Image.open('U_citrino_cluster.png')
# Citrino B: sagoma del grappolo di zaffiro, più larga e bassa, coi colori del citrino
out['citB']=rimappa(deforma(zc,1.3,0.9),Pc)
# Citrino C: raggiera di punte attorno a un nucleo, come un sole (spunto dal glowstone)
im=Image.new('RGBA',(16,16)); sc={}
for i,(ang,L,w) in enumerate([(-70,6,3),(70,6,3),(-45,8.5,3.4),(45,8.5,3.4),(-20,11,3.8),(20,11,3.8),(0,13,4.2)]):
    a=math.radians(ang); dx,dy=math.sin(a),-math.cos(a); px,py=math.cos(a),math.sin(a)
    for y in range(16):
        for x in range(16):
            vx,vy=x+0.5-8,y+0.5-15.5; al=vx*dx+vy*dy; ac=vx*px+vy*py
            if al<0 or al>L: continue
            hw=w/2*min(1,(L-al)/3.0)
            if abs(ac)>hw: continue
            u=ac/(w/2); v=0.65 if u<-0.2 else (0.35 if u>0.3 else 0.5)
            if al<2.5: v+=0.3                                   # nucleo luminoso
            sc[(x,y)]=max(sc.get((x,y),-9),v+grana(x,y)*0.05+i*0.003)
out['citC']=mappa(sc,Pc)
def smussa(im):
    A=lambda x,y: 0<=x<16 and 0<=y<16 and im.getpixel((x,y))[3]>0
    out=im.copy()
    for y in range(16):
        for x in range(16):
            if A(x,y) and not A(x,y-1) and not (A(x-1,y) and A(x+1,y)): out.putpixel((x,y),(0,0,0,0))
    o2=out.copy(); B=lambda x,y: 0<=x<16 and 0<=y<16 and out.getpixel((x,y))[3]>0
    for y in range(16):
        for x in range(16):
            if not B(x,y) and (B(x-1,y) and B(x,y+1) and B(x-1,y+1)) and not B(x,y-1): o2.putpixel((x,y),out.getpixel((x-1,y)))
    return o2

# Quarzo A: sagoma dello zaffiro più tozza con punte smussate di due pixel
q=rimappa(deforma(zc,1.25,0.88),Pq); out['quaA']=smussa(smussa(q))
# Quarzo B: "rosa" di cristalli, punte tonde che si aprono come petali
im=Image.new('RGBA',(16,16)); sc={}
for i,(ang,L,w) in enumerate([(-75,5.5,4),(75,5.5,4),(-50,8,4.4),(50,8,4.4),(-24,10.5,4.6),(24,10.5,4.6),(0,12.5,5)]):
    a=math.radians(ang); dx,dy=math.sin(a),-math.cos(a); px,py=math.cos(a),math.sin(a)
    for y in range(16):
        for x in range(16):
            vx,vy=x+0.5-8,y+0.5-15.5; al=vx*dx+vy*dy; ac=vx*px+vy*py
            if al<0: continue
            r=w/2
            if al>L-r:   # punta tonda
                if (al-(L-r))**2+ac**2>r*r: continue
            elif abs(ac)>r: continue
            u=ac/r; v=0.62 if u<-0.2 else (0.36 if u>0.35 else 0.5)
            if al>L-r and u<0.2: v+=0.15
            sc[(x,y)]=max(sc.get((x,y),-9),v+grana(x,y)*0.05+i*0.003)
out['quaB']=mappa(sc,Pq)
for k,v in out.items(): v.save(f'V_{k}.png')
from PIL import ImageDraw, ImageFont
fo=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
N=[('citrino A','citA'),('citrino B','citB'),('citrino C','citC'),('quarzo rosa A','quaA'),('quarzo rosa B','quaB')]
S=160; W=Image.new('RGB',(3*(S+40)+10,2*(S+50)+10),(40,40,46)); d=ImageDraw.Draw(W)
for i,(n,k) in enumerate(N):
    x=10+(i%3)*(S+40) if i<3 else 10+(i-3)*(S+40); y=10 if i<3 else S+60
    d.text((x,y),n,fill=(240,240,240),font=fo)
    t=out[k].resize((S,S),Image.NEAREST); bg=Image.new('RGBA',(S,S),(78,78,88,255)); bg.alpha_composite(t); W.paste(bg,(x,y+22))
W.save('/mnt/user-data/outputs/varianti_cristalli.png')
