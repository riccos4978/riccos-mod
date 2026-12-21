from PIL import Image, ImageDraw
import random, math, colorsys
PAL={  # scuro-bordo, scuro, medio, chiaro, luce
 'lime':[(70,96,24),(108,140,36),(146,180,52),(182,210,78),(214,232,120)],
 'green':[(26,74,40),(40,104,56),(60,136,72),(92,168,96),(136,198,130)],
 'turquoise':[(20,82,84),(30,118,116),(48,156,150),(82,190,178),(140,222,206)],
 'light_blue':[(28,70,118),(42,100,160),(64,138,198),(100,174,224),(156,208,240)],
 'orange':[(120,40,16),(170,62,20),(212,92,32),(238,130,54),(250,176,96)],
}
def morto(c):  # come i coralli morti vanilla: grigio-beige spento, stessa luminosità relativa
    h,l,s=colorsys.rgb_to_hls(*[v/255 for v in c]); g=colorsys.hls_to_rgb(0.1,0.30+0.42*l,0.06)
    return tuple(int(v*255) for v in g)
class Tela:
    def __init__(s): s.im=Image.new('RGBA',(16,16),(0,0,0,0)); s.p=s.im.load()
    def px(s,x,y,c):
        if 0<=x<16 and 0<=y<16: s.p[x,y]=c+(255,)
    def contorna(s,P):  # bordo scuro dove il pixel confina con il vuoto in basso o ai lati
        a=s.im.copy(); q=a.load()
        for y in range(16):
            for x in range(16):
                if q[x,y][3] and any(not(0<=x+dx<16 and 0<=y+dy<16) or q[x+dx,y+dy][3]==0 for dx,dy in((1,0),(-1,0),(0,1))):
                    c=q[x,y][:3]
                    if c in P[1:3]: s.p[x,y]=P[P.index(c)-1]+(255,)
def ramo(t,P,x0,y0,ang,lung,spess,liv,r):
    x,y=x0,y0
    for i in range(lung):
        x+=math.sin(ang); y-=math.cos(ang)
        for k in range(spess): t.px(int(round(x))+k,int(round(y)),P[2] if k==0 else P[1])
    t.px(int(round(x)),int(round(y))-0,P[3]); t.px(int(round(x)),int(round(y))-1,P[4])
    if liv>0:
        for d in (-0.6,0.55): ramo(t,P,x,y,ang+d+r.uniform(-0.15,0.15),max(2,lung-2),max(1,spess-1),liv-1,r)
# ---------- piante (modello a croce) ----------
def pianta(c):
    P=PAL[c]; t=Tela(); r=random.Random(c)
    if c=='lime':      # corna di cervo: rami grossi a Y con le punte tonde
        for x0,a in ((3,-0.35),(7,0.05),(11,0.4)): ramo(t,P,x0,15,a,6,2,2,r)
    elif c=='green':   # dita: colonne tonde di altezze diverse
        for x0,h in ((1,7),(4,11),(7,13),(10,9),(13,6)):
            for y in range(15,15-h,-1): t.px(x0,y,P[3]); t.px(x0+1,y,P[2]); t.px(x0+2,y,P[1])
            t.px(x0,15-h,P[4]); t.px(x0+1,15-h,P[3]); t.px(x0+2,15-h,P[2]); t.px(x0+1,15-h-1,P[4])
    elif c=='turquoise':  # penna di mare: gambo con filamenti ai lati come una piuma
        for y in range(15,2,-1):
            t.px(7,y,P[1]); t.px(8,y,P[2])
            if y<13 and y%2==0:
                w=min(5,(13-y)//2+2)
                for k in range(1,w): t.px(7-k,y-k//2,P[3] if k==w-1 else P[2]); t.px(8+k,y-k//2,P[3] if k==w-1 else P[2])
        t.px(7,2,P[4]); t.px(8,2,P[4])
    elif c=='light_blue':  # a tavolo: piatti orizzontali uno sopra l'altro su un gambo corto
        for y in range(15,11,-1): t.px(7,y,P[1]); t.px(8,y,P[2])
        for y,w in ((11,6),(8,5),(5,3)):
            for x in range(8-w,8+w): t.px(x,y,P[2]); t.px(x,y-1,P[3])
            t.px(8-w,y,P[1]); t.px(7+w,y,P[1]); t.px(8,y-1,P[4])
            if y>5:
                for yy in range(y-2,y-3+1): t.px(7,yy,P[1])
    elif c=='orange':  # frusta di mare: fili sottili e ondulati che salgono dalla base
        for i,x0 in enumerate((3,6,8,10,13)):
            h=9+(i*3)%5
            for k in range(h):
                x=x0+int(round(math.sin(k*0.6+i)*1.2)); t.px(x,15-k,P[2] if k<h-2 else P[3])
            t.px(x0+int(round(math.sin((h)*0.6+i)*1.2)),15-h,P[4])
    t.contorna(P); return t.im
# ---------- ventagli (modello piatto) ----------
def ventaglio(c):
    P=PAL[c]; t=Tela(); r=random.Random(c+'v')
    cx,cy=8,15
    if c=='lime':      # rete: ventaglio a reticolo con i buchi
        for y in range(4,16):
            for x in range(16):
                d=math.hypot(x-cx,(y-cy)*1.2)
                if d<11.5 and (x%3!=1 or y%3!=1): t.px(x,y,P[2] if (x+y)%2 else P[3])
    elif c=='green':   # lobi larghi e lisci come foglie
        for a in (-0.9,-0.3,0.3,0.9):
            for k in range(11):
                w=2 if 3<k<9 else 1
                x=cx+math.sin(a)*k; y=cy-math.cos(a)*k
                for dx in range(-w,w+1): t.px(int(round(x+dx*math.cos(a))),int(round(y+dx*math.sin(a))),P[2] if dx else P[3])
    elif c=='turquoise':  # fronde a piuma che partono dal basso
        for a in (-1.0,-0.5,0,0.5,1.0):
            for k in range(1,12):
                x=cx+math.sin(a)*k; y=cy-math.cos(a)*k; t.px(int(round(x)),int(round(y)),P[2])
                if k%2==0: t.px(int(round(x+math.cos(a))),int(round(y+math.sin(a))),P[3])
    elif c=='light_blue':  # disco tondo con i polipi chiari
        for y in range(16):
            for x in range(16):
                if math.hypot(x-8,y-9)<6.5: t.px(x,y,P[2] if (x*3+y)%5 else P[4])
        for y in range(14,16): t.px(7,y,P[1]); t.px(8,y,P[1])
    elif c=='orange':  # candelabro: rami che si aprono
        for x0 in (8,):
            ramo(t,P,7.5,15,0,3,1,3,r)
    t.contorna(P); return t.im
# ---------- blocchi ----------
def blocco(c):
    P=PAL[c]; r=random.Random(c+'b'); im=Image.new('RGB',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            if c=='lime':   # cellette esagonali dei polipi
                cxx=(x+(y//4%2)*2)%4; v=P[2] if (cxx==0 or y%4==0) else (P[4] if (cxx==2 and y%4==2) else P[3])
            elif c=='green':  # scanalature verticali
                v=P[1] if x%4==0 else (P[3] if x%4==2 else P[2])
                if r.random()<0.08: v=P[4]
            elif c=='turquoise':  # vortici
                a=math.atan2(y-7.5,x-7.5); d=math.hypot(x-7.5,y-7.5); v=P[1] if int(d+a*1.3)%3==0 else P[2]
                if int(d+a*1.3)%3==2: v=P[3]
            elif c=='light_blue':  # stelline dei polipi
                v=P[2]
                if (x%4,y%4)==(1,1): v=P[4]
                elif (x%4,y%4) in ((0,1),(2,1),(1,0),(1,2)): v=P[3]
                elif r.random()<0.15: v=P[1]
            else:  # orange: bitorzoli tondi
                d=math.hypot((x%5)-2,(y%5)-2); v=P[3] if d<1 else (P[2] if d<2 else P[1])
            if r.random()<0.12: v=P[max(0,min(4,P.index(v)+r.choice((-1,1))))] if v in P else v
            p[x,y]=v
    return im
out={}
for c in PAL:
    for k,f in (('_coral',pianta),('_coral_fan',ventaglio),('_coral_block',blocco)):
        im=f(c); im.save(c+k+'.png'); out[c+k]=im
        m=im.convert('RGBA'); q=m.load()
        for y in range(16):
            for x in range(16):
                if q[x,y][3]: q[x,y]=morto(q[x,y][:3])+(q[x,y][3],)
        m.save('dead_'+c+k+'.png'); out['dead_'+c+k]=m
c=Image.new('RGBA',(6*80+20,5*80+30),(36,64,104,255)); d=ImageDraw.Draw(c)
for r,col in enumerate(PAL):
    for i,k in enumerate(['_coral','_coral_fan','_coral_block']):
        c.alpha_composite(out[col+k].convert('RGBA').resize((64,64),Image.NEAREST),(10+i*80,10+r*80))
        c.alpha_composite(out['dead_'+col+k].convert('RGBA').resize((64,64),Image.NEAREST),(10+(i+3)*80,10+r*80))
d.text((10,5*80+12),'vivi: corallo, ventaglio, blocco         morti: corallo, ventaglio, blocco     (righe: lime, green, turquoise, light blue, orange)',fill='white')
c.save('/tmp/Coralli nuovi.png')
