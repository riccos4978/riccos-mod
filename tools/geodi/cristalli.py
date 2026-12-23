exec(open('/tmp/g2/guida2.py').read())
import math, random
def prisma(im,bx,by,ang,w,L,t,R,piatto=False,seed=0,occ=None):
    a=math.radians(ang); dx,dy=math.sin(a),-math.cos(a); px,py=math.cos(a),math.sin(a)
    m={}
    for y in range(16):
        for x in range(16):
            vx,vy=x+0.5-bx,y+0.5-by; al=vx*dx+vy*dy; ac=vx*px+vy*py
            if al<0 or al>L: continue
            hw=w/2 if (piatto or al<L-t) else w/2*(L-al)/max(t,0.01)
            if piatto and al>L-1.0: hw=w/2-0.6*(al-(L-1.0))      # smusso in cima
            if abs(ac)>hw+0.05: continue
            u=ac/(w/2)
            v=6 if u<-0.3 else (3 if u>0.35 else 5)
            if not piatto and al>L-t: v+=1
            if piatto and al>L-1.2: v=7 if u<0.35 else 5         # faccia piatta in cima: chiara
            if -0.7<u<-0.35 and al>L*0.25: v=8                   # spigolo di luce
            m[(x,y)]=v
    rnd=random.Random(seed)
    for (x,y),v in m.items():
        su=(x,y-1) not in m; giu=(x,y+1) not in m; sx=(x-1,y) not in m; dxx=(x+1,y) not in m
        if giu: v=0 if y>=15 or (x,y+1) not in m else 1
        elif dxx and not su: v=1 if v<6 else 2
        elif su or sx: v=max(2,min(v,4)) if (x+y)%2 else 3
        elif v<8 and rnd.random()<0.10: v=max(3,min(7,v+rnd.choice((-1,1))))
        im.putpixel((x,y),R[v]+(255,))
def nodulo(im,cx,cy,rx,ry,R,seed):
    guida(im,ell(cx,cy,0,rx,ry),R,seed)
def gemma_rampa(h,ss,sc,v0,v1,caldo): return rampa(h,ss=ss,sc=sc,v0=v0,v1=v1,caldo=caldo)
R_ZAF=gemma_rampa(0.62,0.90,0.30,0.24,0.98,-0.03)
R_SME=gemma_rampa(0.38,0.92,0.30,0.14,0.92,-0.03)
R_CIT=gemma_rampa(0.12,1.00,0.38,0.32,1.00,-0.05)
R_QUA=gemma_rampa(0.95,0.55,0.10,0.42,1.00,0.02)
# stadi: piccolo, medio, grande, grappolo
def zaffiro(n):
    im=Image.new('RGBA',(16,16))
    C={0:[(8,16,0,4.4,7.5,2.2),(5.2,16,-14,2.8,4,1.6)],1:[(5,16,-12,3.6,7,2.2),(10,16,8,4.2,10,2.6)],2:[(4,16,-18,3.4,7,2.2),(12,16,16,3.4,6.5,2.2),(8,16,0,4.4,10.5,2.8)],
       3:[(2.8,16,-26,3.2,7,2.2),(13.2,16,24,3.2,6.5,2.2),(5.4,16,-10,3.8,10,2.6),(10.8,16,9,3.8,10.5,2.6),(8,16,0,4.6,14,3)]}[n]
    for i,(bx,by,a,w,L,t) in enumerate(C): prisma(im,bx,by,a,w,L,t,R_ZAF,seed=i)
    return im
def smeraldo(n):
    im=Image.new('RGBA',(16,16))
    C={0:[(8.3,16,0,4,6.5),(5.3,16,-10,3,4)],1:[(5.2,16,-8,3.6,6.5),(10,16,6,4,9)],2:[(4.5,16,-14,3,6),(11.5,16,12,3,5),(8,16,0,3.6,8.5)],
       3:[(3,16,-22,3,6),(13,16,20,3,7),(5.8,16,-6,3.4,10),(10.5,16,7,3.2,8),(8.2,16,0,3.8,12.5)]}[n]
    for i,(bx,by,a,w,L) in enumerate(C): prisma(im,bx,by,a,w,L,0,R_SME,piatto=True,seed=i)
    return im
def citrino(n):
    im=Image.new('RGBA',(16,16))
    C={0:[(6.5,16,-14,3.6,6,3),(10,16,16,3.4,5,2.8)],
       1:[(4.5,16,-24,3.8,7,3.4),(11.5,16,22,3.8,6.5,3.2),(8,16,2,4.2,8.5,3.6)],
       2:[(3,16,-34,3.8,7.5,3.4),(13,16,32,3.8,7,3.4),(5.8,16,-12,4.4,9.5,3.8),(10.4,16,14,4.4,9,3.8),(8,16,0,4,6,3)],
       3:[(2.5,16,-40,3.8,8,3.6),(13.5,16,38,3.8,8,3.6),(5,16,-20,4.6,11,4.2),(11,16,20,4.6,10.5,4.2),(8,16,0,5,13,4.6),(8,16,-50,3,5,2.6)]}[n]
    for i,(bx,by,a,w,L,t) in enumerate(C): prisma(im,bx,by,a,w,L,t,R_CIT,seed=i)
    return im
def quarzo(n):
    im=Image.new('RGBA',(16,16)); rnd=random.Random(n)
    num={0:5,1:8,2:11,3:15}[n]; hmax={0:6,1:8,2:11,3:14}[n]
    aghi=[]
    for i in range(num):
        x=rnd.uniform(3,13); a=(x-8)*rnd.uniform(3.5,5.5)+rnd.uniform(-6,6)
        L=hmax*rnd.uniform(0.5,1.0)*(1-abs(x-8)/12)
        aghi.append((x,a,L))
    for (x,a,L) in sorted(aghi,key=lambda t:-abs(t[0]-8)):   # quelli ai lati dietro
        prisma(im,x,16,a,2.2,L,1.6,R_QUA,seed=int(x*7))
    return im
G={'zaffiro':zaffiro,'smeraldo':smeraldo,'citrino':citrino,'quarzo_rosa':quarzo}
for g,f in G.items():
    for n,nome in enumerate(('small','medium','large','cluster')): f(n).save(f'C_{g}_{nome}.png')
