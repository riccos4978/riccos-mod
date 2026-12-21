from PIL import Image, ImageDraw
import random, math, colorsys
BASE={'lime':(150,186,52),'green':(62,140,72),'turquoise':(46,158,150),'light_blue':(70,142,204),'orange':(220,96,34)}
def hsv(c,dv,ds,dh=0):
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in c]); 
    return tuple(int(x*255) for x in colorsys.hsv_to_rgb((h+dh)%1,max(0,min(1,s+ds)),max(0,min(1,v+dv))))
def pal(b):  # guida: scuro = piu saturo, chiaro = meno saturo; bordo piu scuro e saturo
    return {'hl':hsv(b,.22,-.30,.02),'li':hsv(b,.11,-.15,.01),'ba':b,'sh':hsv(b,-.13,.10,-.01),
            'ol':hsv(b,-.30,.16,-.02),'ol2':hsv(b,-.44,.20,-.03)}
def pal_morto(b):
    h,s,v=colorsys.rgb_to_hsv(*[x/255 for x in b]); g=tuple(int(x*255) for x in colorsys.hsv_to_rgb(.09,.10,.44+.16*v))
    return pal(g)
ORD=['hl','li','ba','sh','ol','ol2']
def colora(mask,P,seed,luce=(-1,-1)):
    """mask: set di (x,y). bordo automatico secondo la guida + ombre + sporco"""
    r=random.Random(seed); im=Image.new('RGBA',(16,16),(0,0,0,0)); p=im.load()
    E=lambda x,y:(x,y) not in mask
    for (x,y) in mask:
        su,giu,sx,dx=E(x,y-1),E(x,y+1),E(x-1,y),E(x+1,y)
        if su or giu or sx or dx:
            if giu: t='ol2'                      # bordo sotto: secondo scuro
            elif su and not dx: t='sh' if r.random()<.6 else 'ba'   # bordo sopra: 2 toni chiari
            elif su: t='sh'
            elif sx and not dx: t='sh'
            else: t='ol'
        else:
            # ombra interna: luce da in alto a sinistra
            vicini_vuoti_luce=E(x-1,y-1) or E(x-2,y) or E(x,y-2)
            vicini_vuoti_ombra=E(x+1,y+1) or E(x+2,y) or E(x,y+2)
            if vicini_vuoti_luce and not vicini_vuoti_ombra: t='li'
            elif vicini_vuoti_ombra and not vicini_vuoti_luce: t='sh'
            else: t='ba'
            if t=='li' and E(x-1,y-1) and E(x-1,y) is False and r.random()<.5: t='hl'
        p[x,y]=P[t]+(255,); im.info.setdefault('t',{})[(x,y)]=t
    # sporco: un po' di colore che sfuma nei vicini (non sui bordi)
    T=im.info['t']
    for (x,y),t in list(T.items()):
        if t in('ba','li','sh') and r.random()<.22:
            n=ORD[max(0,min(3,ORD.index(t)+r.choice((-1,1))))]; p[x,y]=P[n]+(255,)
    return im
def M(): return set()
def linea(m,x0,y0,x1,y1,w=1):
    n=int(max(abs(x1-x0),abs(y1-y0))*2)+1
    for i in range(n+1):
        x=x0+(x1-x0)*i/n; y=y0+(y1-y0)*i/n
        for k in range(w):
            for j in range(w): 
                a,b=int(round(x-w/2+.5+k)),int(round(y-w/2+.5+j))
                if 0<=a<16 and 0<=b<16: m.add((a,b))
def disco(m,cx,cy,rx,ry=None):
    ry=ry or rx
    for y in range(16):
        for x in range(16):
            if ((x+.5-cx)/rx)**2+((y+.5-cy)/ry)**2<=1: m.add((x,y))
# ----- piante -----
def p_lime():   # corna di cervo
    m=M()
    linea(m,7,15,7,9,2); linea(m,7,10,3,6,2); linea(m,3,6,2,2,2); linea(m,3,6,5,2,2)
    linea(m,8,10,12,6,2); linea(m,12,6,14,2,2); linea(m,12,7,10,3,2); linea(m,8,12,11,11,2)
    disco(m,2.5,2.2,1.2); disco(m,14.3,2.2,1.2); disco(m,5.5,2.2,1.1); disco(m,10,3,1.1)
    return m
def p_green():  # dita
    m=M()
    for x0,h in ((1,8),(4,12),(8,14),(12,9)):
        for y in range(15,15-h,-1):
            for x in range(x0,x0+3): m.add((x,y))
        m.discard((x0,15-h+1)); m.discard((x0+2,15-h+1))
    return m
def p_turq():   # penna di mare: piuma
    m=M()
    for y in range(2,16):
        w=0 if y>13 else int(4.2*math.sin((13-y)/11*math.pi)**.8)+1
        for x in range(8-w,8+w): 
            if not (y%3==0 and abs(x-7.5)>1.5): m.add((x,y))
    m|={(7,y) for y in range(12,16)}|{(8,y) for y in range(12,16)}
    return m
def p_lblue():  # a tavolo
    m=M()
    for y in range(9,16): m.add((7,y)); m.add((8,y))
    for y,w in ((12,6),(8,5),(4,3)):
        for x in range(8-w,8+w): m.add((x,y)); m.add((x,y+1))
        for x in range(9-w,7+w): m.add((x,y-1))
    for y in range(4,9): m.add((7,y)); m.add((8,y))
    return m
def p_orange(): # frusta di mare
    m=M()
    for i,x0 in enumerate((1.5,5.5,9.5,13.5)):
        h=(9,13,11,7)[i]
        X=lambda k:x0+math.sin(k*.4+i*2.1)*.9
        for k in range(h): linea(m,X(k),15-k,X(k+1),14-k,2)
        disco(m,X(h)+1,15-h+.5,1.2)
    return m
# ----- ventagli -----
def v_lime():   # rete con buchi
    m=M(); disco(m,8,15,7.6,11)
    for (x,y) in [(5,6),(8,4),(11,6),(4,10),(7,8),(10,9),(12,11),(6,12),(9,12)]:
        m.discard((x,y)); m.discard((x+1,y))
    m={(x,y) for (x,y) in m if y<15 or 6<=x<=9}
    return m
def v_green():  # lattuga: semicerchio col bordo ondulato
    m=M()
    for x in range(16):
        top=int(5+2.2*abs(math.sin(x*.9))+ (x-7.5)**2*.06)
        for y in range(top,14): m.add((x,y))
    for y in range(13,16): m.add((7,y)); m.add((8,y))
    for x in (4,11): 
        for y in range(9,13): m.discard((x,y))
    return m
def v_turq():   # fronde a piuma
    m=M()
    for a in (-1.05,-.45,.15,.75):
        x1,y1=8+math.sin(a)*12,15-math.cos(a)*12; linea(m,8,15,x1,y1,2)
        for k in range(3,11,2):
            x=8+math.sin(a)*k; y=15-math.cos(a)*k; linea(m,x,y,x-math.cos(a)*1.6-1,y-1.4,1)
    return m
def v_lblue():  # disco
    m=M(); disco(m,8,8.5,6.8,6.2)
    for y in range(13,16): m.add((7,y)); m.add((8,y))
    for (x,y) in [(5,6),(9,5),(11,9),(6,10),(8,8)]: m.discard((x,y))
    return m
def v_orange(): # candelabro grande
    m=M(); linea(m,7.5,15,7.5,11,2)
    linea(m,7,12,3,9,2); linea(m,8,12,12,9,2)
    for x in (3,12): linea(m,x,9,x,2,2)
    linea(m,7.5,11,7.5,1,2); linea(m,3,6,1,4,2); linea(m,12,6,14,4,2)
    for x,y in ((1,3),(3,1),(7.5,0.5),(12,1),(14,3)): disco(m,x+.5,y+.5,1.1)
    return m
# ----- blocchi (tileable) -----
def blocco(c,P,seed):
    r=random.Random(seed); im=Image.new('RGB',(16,16)); p=im.load()
    def dw(a,b):d=abs(a-b)%16; return min(d,16-d)
    if c=='lime':   # cellette irregolari (voronoi)
        pts=[(r.uniform(0,16),r.uniform(0,16)) for _ in range(9)]
        for y in range(16):
            for x in range(16):
                ds=sorted(math.hypot(dw(x+.5,a),dw(y+.5,b)) for a,b in pts)
                e=ds[1]-ds[0]; t='sh' if e<.8 else 'ba' if e<1.6 and False else ('ba' if e<1.6 else ('li' if ds[0]<1.2 else 'ba'))
                p[x,y]=P[t]
    elif c=='green':  # scanalature ondulate
        for y in range(16):
            for x in range(16):
                u=(x+1.2*math.sin(y*2*math.pi/16+x*.3))%4
                t=['sh','ba','li','ba'][int(u)]
                if u<.4: t='ol'
                p[x,y]=P[t]
    elif c=='turquoise':  # creste a cervello
        for y in range(16):
            for x in range(16):
                v=math.sin(x*2*math.pi/16*2+math.sin(y*2*math.pi/16)*2.2)+math.sin(y*2*math.pi/16*2+math.sin(x*2*math.pi/16*2)*1.3)
                t='sh' if v<-.3 else 'ba' if v<.6 else 'li' if v<1.3 else 'hl'
                p[x,y]=P[t]
    else:
        for y in range(16):
            for x in range(16): p[x,y]=P['ba' if c=='orange' else ('sh' if (x*7+y*3)%5 else 'ba')]
        pts=[]; tent=0
        while len(pts)<(10 if c=='orange' else 13) and tent<500:
            tent+=1; a,b=r.randrange(16),r.randrange(16)
            if all(dw(a,u)+dw(b,v)>=4 for u,v in pts): pts.append((a,b))
        for a,b in pts:
            if c=='orange':  # bitorzoli: luce su-sx, ombra giu-dx
                for dx,dy,t in ((0,0,'li'),(1,0,'ba'),(0,1,'ba'),(1,1,'sh'),(-1,0,'li'),(0,-1,'hl'),(2,1,'sh'),(1,2,'sh'),(2,2,'ol'),(-1,-1,'hl')):
                    p[(a+dx)%16,(b+dy)%16]=P[t]
            else:  # stelline dei polipi
                for dx,dy,t in ((0,0,'hl'),(1,0,'li'),(-1,0,'li'),(0,1,'li'),(0,-1,'li'),(1,1,'ba'),(-1,1,'ba')):
                    p[(a+dx)%16,(b+dy)%16]=P[t]
    # sporco
    for y in range(16):
        for x in range(16):
            if r.random()<.12:
                v=p[x,y]; k=[P[t] for t in ORD].index(v) if v in [P[t] for t in ORD] else 2
                if k<=3: p[x,y]=P[ORD[max(0,min(3,k+r.choice((-1,1))))]]
    return im
PIANTE={'lime':(p_lime,v_lime),'green':(p_green,v_green),'turquoise':(p_turq,v_turq),'light_blue':(p_lblue,v_lblue),'orange':(p_orange,v_orange)}
out={}
for c,(fp,fv) in PIANTE.items():
    for morto,P in ((False,pal(BASE[c])),(True,pal_morto(BASE[c]))):
        pre='dead_' if morto else ''
        out[pre+c+'_coral']=colora(fp(),P,c+'p'); out[pre+c+'_coral_fan']=colora(fv(),P,c+'v')
        out[pre+c+'_coral_block']=blocco(c,P,c+'b').convert('RGBA')
for k,im in out.items(): im.save(k+'.png')
# anteprima con numeri e nomi
W=82; c=Image.new('RGBA',(150+6*W,40+5*W),(34,62,100,255)); d=ImageDraw.Draw(c)
for i,t in enumerate(['corallo','ventaglio','blocco','corallo morto','ventaglio morto','blocco morto']): d.text((150+i*W,12),t,fill='white')
for r_,col in enumerate(PIANTE):
    d.text((8,40+r_*W+28),f"{r_+1}. {col.replace('_',' ')}",fill='white')
    for i,k in enumerate(['_coral','_coral_fan','_coral_block']):
        for j,pre in enumerate(('','dead_')):
            c.alpha_composite(out[pre+col+k].resize((64,64),Image.NEAREST),(150+(i+3*j)*W,40+r_*W))
c.save('/tmp/Coralli secondo la guida.png')
