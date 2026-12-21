import guida as G, math, random, numpy as np
from PIL import Image, ImageDraw, ImageFilter
def pal8(b):
    h=G.hsv
    return [h(b,.24,-.34,.03),h(b,.16,-.24,.02),h(b,.08,-.12,.01),b,h(b,-.08,.06,-.01),h(b,-.16,.11,-.015),h(b,-.26,.15,-.02),h(b,-.36,.18,-.025),h(b,-.46,.21,-.03)]
# indici: 0 luce .. 3 base .. 6 bordo, 7 bordo scuro, 8 bordo sotto
def pal8m(b):
    import colorsys
    hh,s,v=colorsys.rgb_to_hsv(*[x/255 for x in b]); g=tuple(int(x*255) for x in colorsys.hsv_to_rgb(.09,.11,.46+.16*v))
    return pal8(g)
def colora(mask,P,seed):
    r=random.Random(seed); A=np.zeros((20,20)); 
    for x,y in mask: A[y+2,x+2]=1
    H=np.array(Image.fromarray((A*255).astype('uint8')).filter(ImageFilter.GaussianBlur(1.1)),float)/255
    im=Image.new('RGBA',(16,16),(0,0,0,0)); p=im.load(); E=lambda x,y:(x,y) not in mask
    for x,y in mask:
        X,Y=x+2,y+2; gx=(H[Y,X+1]-H[Y,X-1]); gy=(H[Y+1,X]-H[Y-1,X])
        L=(-gx*-1 - gy*-1)*0  # placeholder
        L=(gx*-0.7+gy*-0.7)*-1   # luce da su-sinistra: superfici rivolte su-sx = positive
        L=-(gx*0.7+gy*0.7)*-1
        v= -(gx+gy)*1.6 + (H[Y,X]-.5)*.9 - (y/16)*.35   # alto = luce
        su,giu,sx,dx=E(x,y-1),E(x,y+1),E(x-1,y),E(x+1,y)
        if giu: t=8 if not su else 7
        elif su: t=r.choice((3,4)) if not dx else 5   # bordo sopra: due toni chiari
        elif sx: t=5 if r.random()<.6 else 4
        elif dx: t=6 if r.random()<.7 else 7
        else:
            t=int(round(3-v*3.2)); t=max(0,min(5,t))
            if r.random()<.18: t=max(0,min(5,t+r.choice((-1,1))))   # sporco
        p[x,y]=P[t]+(255,)
    return im
def blocco(c,P,seed):
    r=random.Random(seed); im=Image.new('RGB',(16,16)); p=im.load()
    def dw(a,b):d=abs(a-b)%16; return min(d,16-d)
    T=2*math.pi/16; V=np.zeros((16,16))
    pts=[(r.uniform(0,16),r.uniform(0,16)) for _ in range(9)]
    bum=[(r.uniform(0,16),r.uniform(0,16),r.uniform(1.6,2.6)) for _ in range(12)]
    for y in range(16):
        for x in range(16):
            if c=='lime':
                ds=sorted(math.hypot(dw(x+.5,a),dw(y+.5,b)) for a,b in pts); v=min(1,(ds[1]-ds[0])/2.2)*1.2-.5
                # cupola della celletta con luce in alto a sinistra
                a,b=min(pts,key=lambda q:math.hypot(dw(x+.5,q[0]),dw(y+.5,q[1])))
                v+=.25*(((a-x-.5+8)%16-8)+((b-y-.5+8)%16-8))/3
            elif c=='green':
                u=(x+1.2*math.sin(y*T+x*.3)); v=math.sin(u*2*math.pi/4)*.8+math.cos(u*2*math.pi/4)*.4
            elif c=='turquoise':
                v=(math.sin(x*T*2+math.sin(y*T)*2.2)+math.sin(y*T*2+math.sin(x*T*2)*1.3))/2
                v+= .3*(math.sin((x-1)*T*2+math.sin(y*T)*2.2)-math.sin(x*T*2+math.sin(y*T)*2.2))
            elif c=='light_blue':
                v=-.35+.25*math.sin(x*T+y*T*2)
                for a,b,rr in bum[:10]:
                    d=math.hypot(dw(x,a),dw(y,b))
                    if d<1.6: v=max(v,1-d*.7)
            else:
                v=-.6
                for a,b,rr in bum:
                    dx_=((x-a+8)%16-8); dy_=((y-b+8)%16-8); d=math.hypot(dx_,dy_)
                    if d<rr: v=max(v,(1-d/rr)*.8-(dx_+dy_)/rr*.5)
            V[y,x]=v
    V=(V-V.min())/(V.max()-V.min())
    for y in range(16):
        for x in range(16):
            t=1+int(round((1-V[y,x])*4.6)); 
            if r.random()<.2: t+=r.choice((-1,1))
            p[x,y]=P[max(0,min(6,t))]
    return im.convert('RGBA')
out={}
for c,(fp,fv) in G.PIANTE.items():
    for pre,P in (('',pal8(G.BASE[c])),('dead_',pal8m(G.BASE[c]))):
        out[pre+c+'_coral']=colora(fp(),P,c+'p'); out[pre+c+'_coral_fan']=colora(fv(),P,c+'v'); out[pre+c+'_coral_block']=blocco(c,P,c+'b')
import os; os.makedirs('fin',exist_ok=True)
for k,im in out.items(): im.save('fin/'+k+'.png')
W=82; cv=Image.new('RGBA',(150+6*W,40+5*W),(34,62,100,255)); d=ImageDraw.Draw(cv)
for i,t in enumerate(['corallo','ventaglio','blocco','corallo morto','ventaglio morto','blocco morto']): d.text((150+i*W,12),t,fill='white')
for r_,col in enumerate(G.PIANTE):
    d.text((8,40+r_*W+28),f"{r_+1}. {col.replace('_',' ')}",fill='white')
    for i,k in enumerate(['_coral','_coral_fan','_coral_block']):
        for j,pre in enumerate(('','dead_')): cv.alpha_composite(out[pre+col+k].resize((64,64),Image.NEAREST),(150+(i+3*j)*W,40+r_*W))
cv.save('/tmp/Coralli con piu sfumature.png')
