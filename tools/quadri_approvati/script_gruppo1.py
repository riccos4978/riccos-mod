import sys; sys.path.insert(0,'/tmp/q4')
from base import *
import random, math
from PIL import Image, ImageDraw
def seme(n): random.seed(sum(map(ord,n)))
def misto(im,forza):
    from PIL import ImageFilter
    w,h=im.size; corn=im.copy()
    m=im.resize((w*8,h*8),Image.NEAREST).filter(ImageFilter.GaussianBlur(5)).resize((w,h),Image.BOX)
    out=Image.blend(im,m,forza); px=out.load(); cp=corn.load()
    for x in range(w): px[x,0]=cp[x,0]; px[x,h-1]=cp[x,h-1]
    for y in range(h): px[0,y]=cp[0,y]; px[w-1,y]=cp[w-1,y]
    return out

# 1 vaso con la rana (1x1)
def vaso_rana():
    seme('vaso'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(70,48,34)),(1,(96,66,44))],0,12*K)
    R(d,0,12,16,16,(122,82,50)); R(d,0,12,16,12.8,(150,104,64))
    B=bagliore(B,4,3,7,(255,200,140),0.3); d=ImageDraw.Draw(B)
    T=(170,92,64); T2=(140,72,50); T3=(112,56,40)
    R(d,6,2,10,3.4,T2); R(d,5.4,3.2,10.6,4,T)       # collo
    E(d,3,3.6,13,12.6,T); E(d,8.6,4,13,12.4,T2); E(d,3.4,4,7,8,(194,110,78))
    R(d,4,11.6,12,12.6,T3)
    # rana incisa sul davanti
    im=finisci(B,w,h,4,0.5)
    RA=(96,48,34); RC=(206,128,92)
    P(im,[(6,6),(9,6)],RA); P(im,[(6,7),(7,7),(8,7),(9,7)],RA); P(im,[(5,8),(6,8),(7,8),(8,8),(9,8),(10,8)],RA)
    P(im,[(6,9),(7,9),(8,9),(9,9)],RA); P(im,[(5,10),(10,10)],RA); P(im,[(7,8),(8,8)],RC)
    return cornice(im)

# 2 barattolo di lucciole (1x1)
def lucciole():
    seme('lucciole'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(14,20,34)),(1,(22,30,40))])
    B=bagliore(B,8,9,7,(200,230,90),0.6); d=ImageDraw.Draw(B)
    R(d,0,13,16,16,(40,50,40))
    R(d,5.4,3,10.6,4.4,(170,130,90)); R(d,5.4,4.4,10.6,5,(130,96,64))          # tappo di sughero
    R(d,5,5,11,13.4,(130,170,170)); R(d,5.6,5.6,10.4,12.8,(70,96,96)); R(d,5.6,5.6,6.4,11,(190,220,220))
    im=finisci(B,w,h,4,0.5)
    for (x,y) in [(7,7),(9,8),(8,10),(7,11),(9,11),(8,6)]: P(im,[(x,y)],random.choice([(240,250,120),(210,240,90)]))
    for (x,y) in [(3,4),(13,6),(12,11),(2,9)]: P(im,[(x,y)],(170,200,80))
    return cornice(im)

# 3 funghi mensola sul tronco (1x1)
def funghi():
    seme('funghi'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(60,84,52)),(1,(40,60,38))])
    R(d,3,0,13,16,(104,80,54)); R(d,3,0,5,16,(124,98,66)); R(d,11,0,13,16,(80,60,40))
    for y in range(1,16,3): R(d,4,y,12,y+0.5,(88,66,44))
    for (y,x0,x1) in [(4,9,15),(8,10,15.5),(11.5,8.5,14)]:
        E(d,x0,y-0.4,x1,y+1.8,(126,76,46)); E(d,x0,y-0.6,x1,y+0.8,(164,108,66)); E(d,x0+0.4,y+1.1,x1-0.4,y+1.9,(222,206,170))
    R(d,0,14,16,16,(70,96,50))
    im=finisci(B,w,h,4,0.5)
    return cornice(im)

# 4 stella alpina (1x1)
def stella():
    seme('stella'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(104,150,210)),(1,(186,210,234))],0,11*K)
    d.polygon([(0,11*K),(3*K,6*K),(6*K,8*K),(10*K,4*K),(13*K,7*K),(16*K,5.5*K),(16*K,11*K)],fill=(146,152,168))
    d.polygon([(8.8*K,5.2*K),(10*K,4*K),(11.2*K,5.2*K),(10*K,5.6*K)],fill=(238,242,248)); d.polygon([(2.2*K,7.2*K),(3*K,6*K),(3.8*K,7.2*K)],fill=(238,242,248))
    R(d,0,11,16,16,(118,116,110)); E(d,-3,11.5,8,18,(140,138,130)); E(d,9,12,19,18,(98,96,92))
    im=finisci(B,w,h,4,0.5)
    # fiore a pixel: petali appuntiti e lanosi, centro giallo a grappolo, foglie grigio-verdi
    BI=(240,240,232); BI2=(214,214,204); BI3=(190,190,182); GI=(222,196,90); GI2=(186,160,60); FO=(132,146,110); FO2=(104,118,86); ST=(96,110,74)
    for y in range(9,14): P(im,[(8,y)],ST)
    P(im,[(6,12),(7,12),(5,13),(9,13),(10,13),(10,12)],FO); P(im,[(6,13),(9,12)],FO2)
    petali={(8,3):BI,(8,4):BI,(7,5):BI2,(9,5):BI2,(3,7):BI,(4,7):BI,(5,7):BI2,(11,7):BI2,(12,7):BI,(13,7):BI,
            (5,4):BI,(6,5):BI2,(11,4):BI,(10,5):BI2,(5,10):BI,(6,9):BI2,(11,10):BI,(10,9):BI2,(8,10):BI3,(8,11):BI3}
    for (x,y),c in petali.items(): P(im,[(x,y)],c)
    for (x,y) in [(6,6),(10,6),(6,8),(10,8),(8,5),(8,9),(5,6),(11,6),(5,8),(11,8)]: P(im,[(x,y)],BI2)
    for (x,y) in [(7,6),(8,6),(9,6),(7,7),(9,7),(7,8),(8,8),(9,8)]: P(im,[(x,y)],GI)
    P(im,[(8,7)],GI2); P(im,[(9,8)],GI2)
    return misto(cornice(im),0.45)

# 5 glicine (1x2)
def glicine():
    seme('glicine'); w,h=16,32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(150,190,222)),(1,(226,226,210))])
    R(d,0,0,16,3,(96,66,42)); R(d,0,2.4,16,3,(70,48,30))
    for _ in range(60): x=random.uniform(0,16); y=random.uniform(2,6); E(d,x-1,y-0.8,x+1,y+0.8,random.choice([(70,110,50),(90,130,60)]))
    for (cx,lung) in [(2.2,14),(5.6,20),(9.2,16),(12.8,22),(7.4,10)]:
        d.line([(cx*K,3*K),(cx*K,(4+lung*0.9)*K)],fill=(90,110,60),width=int(0.3*K))
        for i in range(int(lung*1.6)):
            t=i/(lung*1.6); y=4+t*lung; larg=1.5*(1-t)+0.3
            x=cx+random.uniform(-larg,larg)
            c=random.choice([(176,130,226),(150,100,206),(200,160,240),(120,76,176)]) if t<0.9 else (210,180,246)
            E(d,x-0.8,y-0.7,x+0.8,y+0.7,c)
    R(d,0,30,16,32,(110,130,80))
    im=finisci(B,w,h,4,0.6)
    return cornice(im)

# 6 tifa e ninfea fiorita (1x2)
def stagno():
    seme('stagno'); w,h=16,32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(150,196,226)),(1,(224,230,214))],0,20*K)
    for _ in range(30): x=random.uniform(-2,16); E(d,x,16,x+4,21,random.choice([(110,150,90),(96,136,78)]))  # riva lontana
    grad(d,w*K,h*K,[(0,(74,126,144)),(1,(40,82,102))],20*K,h*K)
    for (x,y,l) in [(2,24,3),(9,22,4),(5,30,5),(11,27,3)]: R(d,x,y,x+l,y+0.35,(126,176,196))  # riflessi
    E(d,2,25,14,30,(52,118,52)); E(d,2.4,25.2,13.6,28.4,(76,150,62)); d.polygon([(8*K,27.6*K),(14*K,25.6*K),(14*K,28*K)],fill=(46,92,110))
    im=finisci(B,w,h,4,0.6)
    # tife a pixel: steli scuri, spighe marroni con la punta, foglie a lama
    ST=(62,104,38); ST2=(48,84,30); MA=(124,72,40); MA2=(92,52,30); MA3=(150,92,52)
    for (x,top) in [(3,5),(6,8),(10,4),(13,9)]:
        for y in range(top+5,22): P(im,[(x,y)],ST)
        for y in range(top+1,top+5): P(im,[(x,y)],MA); P(im,[(x+1,y)],MA2)
        P(im,[(x,top+1)],MA3); P(im,[(x,top)],ST2)
    for (x0,y0,dx) in [(2,21,1),(8,21,-1),(11,21,1),(5,21,1)]:
        for k in range(5): P(im,[(x0+(k//2)*dx,y0-k)],ST2 if k%2 else ST)
    # ninfea fiorita: fiore rosa con il centro giallo
    RO=(240,176,196); RO2=(214,130,160); GI=(250,224,120)
    P(im,[(7,25),(8,25),(6,26),(9,26),(7,27),(8,27)],RO); P(im,[(6,27),(9,27)],RO2); P(im,[(7,26),(8,26)],GI)
    return cornice(im)

# 7 campo di lavanda (2x1): filari in prospettiva, colline e un albero
def lavanda():
    seme('lavanda'); w,h=32,16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(206,150,170)),(0.55,(246,204,170)),(1,(252,226,190))],0,7*K)
    E(d,19,3.2,27,9,(252,226,186)); E(d,21,4.4,25,7.6,(255,242,212))
    d.polygon([(0,7*K),(7*K,5.4*K),(15*K,6.4*K),(24*K,5.6*K),(32*K,6.6*K),(32*K,8*K),(0,8*K)],fill=(140,146,160))
    d.polygon([(0,7.6*K),(10*K,6.8*K),(22*K,7.4*K),(32*K,7*K),(32*K,8.4*K),(0,8.4*K)],fill=(112,128,104))
    R(d,0,8,32,16,(92,110,62))
    # filari che convergono verso il punto di fuga
    vx,vy=16,7.6
    for k in range(-9,10):
        xb=16+k*4.2
        for t in [i/60 for i in range(60)]:
            x=vx+(xb-vx)*t; y=vy+(16.5-vy)*t
            if y<8.2: continue
            q=0.25+t*0.9
            E(d,x-q,y-q*0.6,x+q,y+q*0.6,random.choice([(150,110,210),(126,86,186),(176,140,226)]))
    # albero solitario e casetta lontana
    R(d,5.6,4.4,6.2,8,(70,52,40)); E(d,4,2.6,8,6,(70,100,60)); E(d,4.4,2.8,6.6,4.6,(92,124,72))
    R(d,26,6.2,28,7.6,(214,200,180)); d.polygon([(25.6*K,6.3*K),(27*K,5.4*K),(28.4*K,6.3*K)],fill=(170,90,60))
    im=finisci(B,w,h,4,0.6)
    return cornice(im)

# 8 vasi colorati sul davanzale (2x1)
def davanzale():
    seme('davanzale'); w,h=32,16; B,d=tela(w,h)
    R(d,0,0,32,16,(176,110,80))
    for y in range(0,16,3):
        off=(y//3)%2*3
        for x in range(-3+off,32,6): R(d,x+0.3,y+0.3,x+5.6,y+2.6,random.choice([(190,120,88),(170,104,76),(200,130,96)]))
    R(d,4,1,28,10,(70,44,28)); R(d,5,2,27,10,(244,200,120)); R(d,15.6,2,16.4,10,(90,56,32))
    R(d,2,10,30,11.6,(200,194,182)); R(d,2,11.6,30,12.4,(130,96,74))
    vasi=[(186,40,40),(60,90,170),(230,180,40),(220,120,160),(80,150,80),(240,140,50)]
    fiori=[(250,250,250),(230,80,100),(250,220,90),(150,110,220),(240,150,60),(120,160,240)]
    for k in range(6):
        c=vasi[k]; x=3+k*4.5; R(d,x,7,x+3.4,10,c); R(d,x+2.5,7,x+3.4,10,scur(c,0.72)); R(d,x-0.2,6.6,x+3.6,7.2,scur(c,1.2))
        E(d,x-0.2,3.6,x+3.6,7.2,(76,134,58)); f=fiori[k]; E(d,x+0.4,3.2,x+1.8,4.6,f); E(d,x+1.8,4.2,x+3.2,5.6,f)
    im=finisci(B,w,h,4,0.6)
    return cornice(im)

# 9 deserto in fiore (2x2)
def deserto():
    seme('deserto'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(214,130,110)),(0.5,(246,184,120)),(1,(252,220,160))],0,18*K)
    E(d,6,9,16,19,(255,232,180))
    d.polygon([(0,18*K),(10*K,15*K),(22*K,17*K),(32*K,14*K),(32*K,20*K),(0,20*K)],fill=(214,150,104))
    grad(d,w*K,h*K,[(0,(236,204,150)),(1,(214,176,120))],19*K,h*K)
    for _ in range(14): x=random.uniform(0,32); y=random.uniform(20,32); E(d,x,y,x+4,y+0.6,(222,188,134))
    # cactus col fiore giallo
    R(d,20,9,24,27,(86,128,56)); R(d,22.8,9,24,27,(64,100,40)); R(d,20,9,24,9.8,(116,160,80))
    R(d,16.5,14,20,16,(86,128,56)); R(d,16.5,11,18.4,16,(86,128,56)); R(d,24,17,27,19,(76,116,50)); R(d,25.4,13.4,27,19,(76,116,50))
    E(d,19.6,6.4,24.4,9.6,(238,196,58)); E(d,20.6,6.8,23.4,8.6,(252,226,118))
    for x,y in [(21,12),(22.5,15),(21,19),(22.5,23),(17,12)]: E(d,x,y,x+0.6,y+0.6,(220,220,180))
    # fiori del deserto
    for (gx,gy,col) in [(5,27,[(242,160,190),(206,104,150)]),(12,29,[(248,168,72),(214,112,40)]),(13,24,[(244,238,224),(206,196,178)]),(27,28,[(242,160,190),(206,104,150)])]:
        for k in range(4):
            cx=gx+random.uniform(-2.5,2.5); cy=gy+random.uniform(-1.2,1.2)
            R(d,cx-0.25,cy,cx+0.25,cy+2,(141,128,64))
            E(d,cx-1.3,cy-1.2,cx+1.3,cy+1,col[0]); E(d,cx-0.6,cy-0.2,cx+1.2,cy+1,col[1]); E(d,cx-0.4,cy-0.5,cx+0.4,cy+0.2,(250,214,96))
    im=finisci(B,w,h,5,0.7)
    return cornice(im)

# 10 prato di fiori a tappeto (2x2)
def prato():
    seme('prato'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(150,196,226)),(1,(214,230,226))],0,10*K)
    d.polygon([(0,10*K),(12*K,7*K),(26*K,9*K),(32*K,7.5*K),(32*K,11*K),(0,11*K)],fill=(110,150,90))
    grad(d,w*K,h*K,[(0,(104,150,64)),(1,(74,118,46))],10*K,h*K)
    col=[[(110,150,230),(80,120,210)],[(170,120,226),(140,90,200)],[(246,150,60),(220,120,40)],[(226,90,180),(196,60,150)],[(222,58,50),(180,36,34)]]
    zone=[(5,15,0),(16,13,1),(27,16,2),(9,24,3),(22,25,4),(3,30,2),(15,29,0),(28,29,1)]
    for (cx,cy,ci) in zone:
        sc=0.5+(cy-10)/22
        for _ in range(int(40*sc)):
            x=cx+random.gauss(0,3.4*sc); y=cy+random.gauss(0,1.4*sc); q=0.4+0.5*sc
            E(d,x-q,y-q*0.7,x+q,y+q*0.7,random.choice(col[ci]))
    im=finisci(B,w,h,5,0.7)
    return cornice(im)

lavori=[('vaso_rana',vaso_rana,'1x1'),('lucciole',lucciole,'1x1'),('funghi_mensola',funghi,'1x1'),('stella_alpina',stella,'1x1'),
        ('glicine',glicine,'1x2'),('stagno',stagno,'1x2'),('campo_lavanda',lavanda,'2x1'),('davanzale',davanzale,'2x1'),
        ('deserto_in_fiore',deserto,'2x2'),('prato_fiorito',prato,'2x2')]
res=[]
for n,f,dim in lavori:
    im=f(); im.save(f'/tmp/q4/{n}.png'); res.append((n,im,dim))
S=7
rows=[res[:4],res[4:8],res[8:]]
layout=[];y=10;Wt=0
for r in rows:
    x=10;hm=0
    for n,im,dim in r:
        s=S if max(im.size)<=32 else 5; layout.append((n,im,dim,x,y,s)); x+=im.size[0]*s+24; hm=max(hm,im.size[1]*s)
    Wt=max(Wt,x); y+=hm+30
c=Image.new('RGB',(Wt,y),(58,54,48)); dd=ImageDraw.Draw(c)
for i,(n,im,dim,x,yy,s) in enumerate(layout):
    c.paste(im.resize((im.size[0]*s,im.size[1]*s),Image.NEAREST),(x,yy)); dd.text((x,yy+im.size[1]*s+5),f"{i+1} {n} ({dim})",fill='white')
c.save('/tmp/quadri_nuovi.png'); print(c.size)
