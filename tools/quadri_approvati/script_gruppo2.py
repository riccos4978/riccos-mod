import sys; sys.path.insert(0,'/tmp/q4'); sys.path.insert(0,'/tmp/q5')
from base import *
import random, math
from PIL import Image, ImageDraw, ImageFilter
def seme(n): random.seed(sum(map(ord,n))*7)
def misto(im,forza):
    w,h=im.size; corn=im.copy()
    m=im.resize((w*8,h*8),Image.NEAREST).filter(ImageFilter.GaussianBlur(5)).resize((w,h),Image.BOX)
    out=Image.blend(im,m,forza); px=out.load(); cp=corn.load()
    for x in range(w): px[x,0]=cp[x,0]; px[x,h-1]=cp[x,h-1]
    for y in range(h): px[0,y]=cp[0,y]; px[w-1,y]=cp[w-1,y]
    return out
TERRA=(170,92,64); TERRA2=(140,72,50); TERRA3=(112,56,40)
def vaso(d,cx,base,lar,alt,c=TERRA):
    c2=scur(c,0.82); c3=scur(c,0.66)
    R(d,cx-lar*0.28,base-alt,cx+lar*0.28,base-alt*0.86,c2); R(d,cx-lar*0.36,base-alt*0.9,cx+lar*0.36,base-alt*0.82,c)
    E(d,cx-lar/2,base-alt*0.85,cx+lar/2,base,c); E(d,cx,base-alt*0.8,cx+lar/2,base-0.1,c2); E(d,cx-lar*0.45,base-alt*0.78,cx-lar*0.05,base-alt*0.4,scur(c,1.14))
    R(d,cx-lar*0.3,base-0.6,cx+lar*0.3,base,c3)

# 1 vaso con la rana, grande (1x1)
def vaso_rana():
    seme('vr'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(64,44,32)),(1,(92,64,42))],0,13*K)
    R(d,0,13,16,16,(122,82,50)); R(d,0,13,16,13.8,(150,104,64))
    B=bagliore(B,3,3,7,(255,200,140),0.3); d=ImageDraw.Draw(B)
    vaso(d,8,13.6,12,12.6)
    im=finisci(B,w,h,4,0.45)
    RA=(92,46,32); OC=(214,176,120)
    for (x,y) in [(6,6),(9,6),(5,7),(6,7),(7,7),(8,7),(9,7),(10,7),(5,8),(6,8),(7,8),(8,8),(9,8),(10,8),(6,9),(7,9),(8,9),(9,9),(4,10),(5,10),(10,10),(11,10)]: P(im,[(x,y)],RA)
    P(im,[(6,6),(9,6)],OC)
    return misto(cornice(im),0.3)

# 2 deserto in fiore (2x2)
def deserto():
    seme('de'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(196,116,120)),(0.45,(242,170,120)),(1,(252,214,156))],0,18*K)
    E(d,5,10,15,20,(255,226,176)); E(d,7,12,13,18,(255,240,206))
    d.polygon([(0,18*K),(9*K,15.5*K),(20*K,17*K),(32*K,14.5*K),(32*K,20*K),(0,20*K)],fill=(206,140,98))
    grad(d,w*K,h*K,[(0,(232,198,142)),(1,(206,166,112))],19*K,h*K)
    for _ in range(16): x=random.uniform(-2,32); y=random.uniform(20,32); E(d,x,y,x+5,y+0.7,(220,184,128))
    def cactus(x,b,a):
        R(d,x,b-a,x+3.4,b,(84,126,54)); R(d,x+2.4,b-a,x+3.4,b,(62,98,40)); R(d,x,b-a,x+0.8,b,(108,150,74))
        R(d,x-2.6,b-a*0.62,x,b-a*0.5,(84,126,54)); R(d,x-2.6,b-a*0.86,x-1.2,b-a*0.5,(84,126,54))
        R(d,x+3.4,b-a*0.42,x+5.6,b-a*0.3,(70,110,46)); R(d,x+4.4,b-a*0.7,x+5.6,b-a*0.3,(70,110,46))
        E(d,x-0.4,b-a-2.6,x+3.8,b-a+0.4,(236,192,56)); E(d,x+0.4,b-a-2.2,x+3,b-a-0.6,(252,226,118))
    cactus(21,28,16)
    im=finisci(B,w,h,5,0.7)
    for (gx,gy,c1,c2) in [(5,27,(242,160,190),(206,104,150)),(12,29,(248,168,72),(214,112,40)),(14,23,(244,238,224),(206,196,178)),(28,29,(242,160,190),(206,104,150))]:
        for k in range(4):
            x=int(gx+random.uniform(-2.5,2.5)); y=int(gy+random.uniform(-1,1))
            P(im,[(x,y+1),(x,y+2)],(141,128,64)); P(im,[(x,y),(x-1,y),(x+1,y),(x,y-1)],c1); P(im,[(x+1,y)],c2); P(im,[(x,y)],(250,214,96))
    return misto(cornice(im),0.3)

# 3 prato coi fiori a tappeto (4x3)
def prato():
    seme('pr'); w,h=64,48; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(140,190,226)),(1,(214,230,228))],0,16*K)
    d.polygon([(0,16*K),(14*K,12*K),(30*K,15*K),(46*K,11.5*K),(64*K,14*K),(64*K,18*K),(0,18*K)],fill=(124,160,104))
    grad(d,w*K,h*K,[(0,(106,152,64)),(1,(72,116,44))],17*K,h*K)
    col=[[(110,150,230),(80,120,210)],[(170,120,226),(140,90,200)],[(246,150,60),(220,120,40)],[(226,90,180),(196,60,150)],[(222,58,50),(180,36,34)]]
    for _ in range(26):
        cx=random.uniform(0,64); cy=random.uniform(18,48); ci=random.randrange(5); sc=0.4+(cy-17)/30
        for _ in range(int(28*sc)):
            x=cx+random.gauss(0,3.2*sc); y=cy+random.gauss(0,1.2*sc); q=0.35+0.55*sc
            E(d,x-q,y-q*0.7,x+q,y+q*0.7,random.choice(col[ci]))
    for (x,b) in [(8,20),(52,19)]:
        R(d,x-0.6,b-7,x+0.6,b,(84,60,40)); E(d,x-4,b-12,x+4,b-5,(70,112,52)); E(d,x-3.4,b-11.6,x+1,b-7,(92,136,64))
    im=finisci(B,w,h,5,0.8)
    return misto(cornice(im),0.2)

# 4 davanzale coi vasi colorati (2x1)
def davanzale():
    seme('da'); w,h=32,16; B,d=tela(w,h)
    R(d,0,0,32,16,(176,110,80))
    for y in range(0,16,3):
        off=(y//3)%2*3
        for x in range(-3+off,32,6): R(d,x+0.3,y+0.3,x+5.6,y+2.6,random.choice([(190,120,88),(170,104,76),(200,130,96)]))
    R(d,3,0,29,9,(70,44,28)); R(d,4,0,28,9,(232,190,120)); R(d,4,0,28,2,(250,214,150)); R(d,15.6,0,16.4,9,(90,56,32))
    R(d,1,9,31,10.8,(204,198,186)); R(d,1,10.8,31,11.8,(124,92,70))
    vasi=[(186,40,40),(60,90,170),(230,180,40),(220,120,160),(80,150,80),(240,140,50)]
    fiori=[(250,250,250),(230,80,100),(250,220,90),(150,110,220),(240,150,60),(120,160,240)]
    for k in range(6):
        c=vasi[k]; x=2.6+k*4.6; R(d,x,6,x+3.6,9,c); R(d,x+2.6,6,x+3.6,9,scur(c,0.72)); R(d,x-0.3,5.4,x+3.9,6.2,scur(c,1.2))
        E(d,x-0.4,2.4,x+4,6,(76,134,58)); E(d,x,1.8,x+2,4,(96,156,70)); f=fiori[k]; E(d,x+0.2,2,x+1.8,3.6,f); E(d,x+1.8,3,x+3.4,4.6,f)
    im=finisci(B,w,h,4,0.6)
    return cornice(im)

# 5 vasaio al tornio (2x2)
def vasaio():
    seme('va'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(84,60,44)),(1,(110,80,56))],0,24*K)
    for y in range(0,24,4):
        off=(y//4)%2*4
        for x in range(-4+off,32,8): R(d,x+0.4,y+0.4,x+7.6,y+3.6,random.choice([(96,70,50),(88,64,46),(104,76,54)]))
    # forno del vasaio acceso dietro a destra
    R(d,21,8,31,24,(120,96,74)); R(d,21,8,31,9.4,(150,124,98)); R(d,23,14,29,21,(40,26,18)); E(d,23.6,16,28.4,21,(250,150,50)); E(d,24.6,17.4,27.4,21,(255,214,110))
    B=bagliore(B,26,18,10,(255,150,60),0.45); d=ImageDraw.Draw(B)
    R(d,0,24,32,32,(126,92,60)); R(d,0,24,32,25,(150,112,74))
    # vasaio (veste del villager, grembiule marrone)
    R(d,6,9,13,22,(116,76,50)); R(d,7,12,12,22,(150,118,80)); E(d,6.4,3,12.6,10,(196,150,120)); R(d,8.6,6,10.4,9.6,(170,120,94))
    R(d,6.6,5.4,8.4,6.6,(255,255,255)); R(d,10.6,5.4,12.4,6.6,(255,255,255)); R(d,7.4,5.4,8.4,6.6,(40,90,40)); R(d,11.4,5.4,12.4,6.6,(40,90,40))
    R(d,12,13,17.6,15,(116,76,50)); R(d,15.6,13,18,16,(196,150,120))
    # tornio con il vaso crudo sopra
    R(d,13,22,23,24,(100,78,58)); E(d,13,20.4,23,22.6,(140,140,140)); E(d,14,20.6,22,22,(164,164,164))
    vaso(d,18,20.8,6,7.4,(176,132,104))
    im=finisci(B,w,h,5,0.6)
    return misto(cornice(im),0.25)

# 6 tronco cavo con muschio e funghi (2x1)
def tronco():
    seme('tr'); w,h=32,16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(150,184,150)),(1,(100,140,84))],0,11*K)
    for x in (2,8,13,21,30): R(d,x-0.7,0,x+0.7,11,(92,76,58)); R(d,x+0.1,0,x+0.7,11,(74,60,46))
    for _ in range(45): x=random.uniform(-2,34); y=random.uniform(-1,2.6); E(d,x-2.4,y-1.6,x+2.4,y+1.6,random.choice([(66,104,58),(84,124,68),(56,92,52)]))
    grad(d,w*K,h*K,[(0,(92,128,58)),(1,(70,104,44))],10*K,h*K)
    E(d,2,11.8,31,14,(56,84,36))  # ombra sotto il tronco
    # tronco: cilindro sdraiato, chiaro sopra e scuro sotto, corteccia a righe
    for i in range(14):
        t=i/13; y=5.4+t*7.2; c=(int(132-56*t),int(104-46*t),int(72-34*t))
        R(d,3,y,24.2,y+0.6,c)
    for y in (7,8.6,10.2,11.6):
        for x0 in range(4,25,3): R(d,x0+random.uniform(0,1),y,x0+random.uniform(1.6,2.6),y+0.3,(66,48,32))
    R(d,3,5.4,24.2,6,(146,118,82))  # luce sul bordo alto
    for x0 in (6,11,15,20): R(d,x0,6.4,x0+0.3,12.4,(84,62,42))  # crepe verticali della corteccia
    # bocca cava quadrata come il tronco cavo della mod: bordo di corteccia, anelli squadrati, buio dentro
    R(d,24,5,31,13,(96,74,52)); R(d,24.8,5.8,30.2,12.2,(176,140,96)); R(d,25.6,6.6,29.4,11.4,(150,114,76)); R(d,26.2,7.2,28.8,10.8,(50,34,22))
    R(d,24,5,31,5.6,(120,94,66)); R(d,30.4,5.6,31,13,(70,52,36))
    # muschio a ciuffi sopra
    for x in range(3,24,2): R(d,x,4.4+random.choice([0,0.5]),x+2,6.0,random.choice([(84,140,58),(104,162,70),(70,120,50)]))
    # funghi mensola sul fianco
    for (x,y) in [(8,8.4),(12.5,7.6),(17,9.4)]:
        R(d,x-1.8,y-0.6,x+1.8,y+0.6,(178,120,74)); R(d,x-1.8,y+0.6,x+1.8,y+1.2,(224,208,172))
    # felci e fiorellini davanti
    for x in (2,6,27,30):
        for k in range(-2,3): d.line([(x*K,15.6*K),((x+k*0.9)*K,(12.4+abs(k)*0.5)*K)],fill=(72,128,50),width=int(0.5*K))
    for (x,y) in [(4,12.2),(9,12.4),(15,12.2),(21,12.4)]: R(d,x,y,x+1.4,y+1.2,(84,140,58))  # muschio che scende
    for _ in range(8): x=random.uniform(0,32); y=random.uniform(13,15.4); E(d,x,y,x+0.9,y+0.9,random.choice([(250,250,250),(250,220,90),(150,110,220)]))
    im=finisci(B,w,h,4,0.4)
    return cornice(im)

# 7 salice piangente sullo stagno (2x2)
def salice():
    seme('sa'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(160,196,220)),(1,(222,228,214))],0,20*K)
    grad(d,w*K,h*K,[(0,(84,130,140)),(1,(46,86,100))],21*K,h*K)
    R(d,0,19,32,21,(94,126,70))
    R(d,14,8,18,22,(84,79,70)); R(d,16.6,8,18,22,(62,58,52))
    E(d,4,1,28,14,(115,146,48)); E(d,6,0,20,8,(140,170,64))
    for i in range(40):
        x=random.uniform(4,28); top=random.uniform(4,10); lung=random.uniform(8,15)
        d.line([(x*K,top*K),(x*K+random.uniform(-4,4),(top+lung)*K)],fill=random.choice([(115,146,48),(96,126,40),(140,170,64)]),width=int(0.8*K))
    for (x,y,l) in [(3,24,4),(20,27,5),(9,29,3)]: R(d,x,y,x+l,y+0.4,(130,176,190))
    E(d,22,23,27,25.4,(60,130,56)); E(d,23.6,23.2,25.4,24.4,(240,180,200))
    im=finisci(B,w,h,5,0.7)
    return cornice(im)

# 8 coralli nuovi (2x2)
def coralli():
    seme('co'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(70,160,200)),(1,(30,80,130))])
    for i in range(6): x=random.uniform(0,32); d.polygon([(x*K,0),((x+3)*K,0),((x+8)*K,24*K),((x+6)*K,24*K)],fill=(90,176,210))
    R(d,0,26,32,32,(210,196,140)); E(d,-2,24,12,29,(214,200,146)); E(d,18,25,34,30,(200,186,132))
    cols=[(51,149,125),(62,152,55),(36,101,128),(181,76,16),(118,149,32)]
    for (cx,b,ci,a) in [(5,27,0,10),(11,28,3,8),(17,27,1,12),(23,28,4,9),(28,27,2,11)]:
        c=cols[ci]; c1=scur(c,1.3); c2=scur(c,0.75)
        for k in range(5):
            ang=-1.57+(k-2)*0.35; x2=cx+math.cos(ang)*a*0.5; y2=b+math.sin(ang)*a
            d.line([(cx*K,b*K),(x2*K,y2*K)],fill=c,width=int(1.2*K)); E(d,x2-1,y2-1,x2+1,y2+1,c1)
        E(d,cx-2,b-2,cx+2,b+0.6,c2)
    for _ in range(12): x=random.uniform(1,31); y=random.uniform(2,22); E(d,x,y,x+0.6,y+0.6,(200,236,250))
    im=finisci(B,w,h,5,0.7)
    return cornice(im)

# 9 orchidee colorate nella giungla (1x2)
def orchidee():
    seme('or'); w,h=16,32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(70,120,70)),(1,(36,70,40))])
    for i in range(3): x=random.uniform(2,12); d.polygon([(x*K,0),((x+2)*K,0),((x+5)*K,26*K),((x+3.6)*K,26*K)],fill=(96,148,84))  # raggi di luce
    for _ in range(26): x=random.uniform(-2,16); y=random.uniform(-1,12); E(d,x-2.6,y-1.6,x+2.6,y+1.6,random.choice([(50,96,44),(64,114,50),(44,84,40)]))
    R(d,0,25,16,32,(76,58,38)); E(d,-3,23.5,19,28,(60,104,44)); E(d,-1,24,7,26.4,(84,132,58))
    for (x,y) in [(1,22),(14,21)]:
        for k in range(-2,3): d.line([(x*K,26*K),((x+k)*K,(y+abs(k))*K)],fill=(70,122,48),width=int(0.6*K))
    im=finisci(B,w,h,4,0.6)
    # orchidee grandi come quella vanilla: stelo curvo, foglie e fiori a cinque petali
    tinte=[[(255,236,110),(252,220,70),(240,190,40),(206,148,20)],[(255,190,222),(250,160,204),(236,120,180),(200,80,146)],[(252,252,246),(238,238,230),(214,212,204),(176,172,168)]]
    ST=(74,143,40); ST2=(52,104,30)
    def fiore(x,y,t):
        c=tinte[t]
        P(im,[(x,y-1)],c[0]); P(im,[(x-1,y),(x+1,y)],c[1]); P(im,[(x,y)],c[2]); P(im,[(x-1,y+1),(x+1,y+1)],c[2]); P(im,[(x,y+1)],c[3])
    for (x,top,t,rami) in [(4,13,0,[(2,17,0)]),(10,9,1,[(12,14,1),(8,15,1)]),(7,18,2,[(5,21,2)]),(13,17,0,[])]:
        for y in range(top+2,26): P(im,[(x+(1 if (y//4)%2 else 0),y)],ST)
        fiore(x,top,t)
        for (fx,fy,ft) in rami:
            for k in range(abs(fx-x)): P(im,[(min(x,fx)+k,fy+2)],ST2)
            fiore(fx,fy,ft)
        P(im,[(x-1,24),(x-2,23),(x+2,24),(x+3,23)],ST2)
    return misto(cornice(im),0.25)

# 10 calderone d'acqua colorata con l'armatura di pelle (1x1)
def calderone():
    seme('ca'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(60,46,40)),(1,(80,62,48))],0,12*K)
    R(d,0,12,16,16,(96,74,54))
    B=bagliore(B,8,6,7,(200,90,220),0.3); d=ImageDraw.Draw(B)
    R(d,2,6,14,14,(58,58,64)); R(d,2,6,14,7.2,(86,86,94)); R(d,12.4,7,14,14,(42,42,48)); R(d,3,13,5,15,(50,50,56)); R(d,11,13,13,15,(50,50,56))
    E(d,3,4.6,13,7.4,(186,70,200)); E(d,4,5,9,6.4,(214,120,226))
    # corpetto di pelle che esce dall'acqua, già tinto
    R(d,5,1.6,11,6,(170,70,186)); R(d,5,1.6,6.6,3.6,(170,70,186)); R(d,9.4,1.6,11,3.6,(170,70,186)); R(d,6.6,1.6,9.4,2.6,(60,46,40)); R(d,9.6,2.6,11,6,(130,50,146))
    im=finisci(B,w,h,4,0.45)
    for (x,y) in [(4,4),(12,3),(13,5)]: P(im,[(x,y)],(220,150,236))
    return cornice(im)

# 11 calderone di pozione con le frecce (1x1)
def pozione():
    seme('po'); w=h=16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(30,30,44)),(1,(46,40,52))],0,12*K)
    R(d,0,12,16,16,(70,60,58))
    B=bagliore(B,8,6,7,(120,220,120),0.4); d=ImageDraw.Draw(B)
    R(d,2,6,14,14,(58,58,64)); R(d,2,6,14,7.2,(86,86,94)); R(d,12.4,7,14,14,(42,42,48)); R(d,3,13,5,15,(50,50,56)); R(d,11,13,13,15,(50,50,56))
    E(d,3,4.6,13,7.4,(110,200,96)); E(d,4,5,9,6.4,(160,236,140))
    for (x0,y0,x1,y1) in [(5,6,7,1.2),(8,6,9.4,0.8),(10.4,6,11,1.6)]:
        d.line([(x0*K,y0*K),(x1*K,y1*K)],fill=(120,90,60),width=int(0.6*K)); E(d,x1-0.6,y1-0.6,x1+0.6,y1+0.4,(230,230,230))
    im=finisci(B,w,h,4,0.45)
    for (x,y) in [(4,3),(12,4),(3,6)]: P(im,[(x,y)],(180,250,170))
    return cornice(im)

# 12 falò d'ambra (2x2): stesso modello del falò di zolfo, con fuoco e braci d'ambra
def ambra():
    import falo3d
    seme('am'); w=h=32; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(20,12,10)),(1,(44,26,18))])
    B=bagliore(B,16,17,14,(255,150,40),0.75); d=ImageDraw.Draw(B)
    grad(d,w*K,h*K,[(0,(60,42,32)),(1,(36,26,20))],24*K,h*K)
    E(d,3,23,29,31,(90,60,36))
    sf=finisci(B,w,h,5,1.0).convert('RGBA')
    r=falo3d.render(S=30,W=48,H=40,ox=24,oy=31); u=0.95
    rr=r.resize((int(48*u),int(40*u)),Image.BOX); px=rr.load()
    for y in range(rr.size[1]):
        for x in range(rr.size[0]):
            p=px[x,y]; px[x,y]=(p[0],p[1],p[2],255 if p[3]>110 else 0)
    sf.alpha_composite(rr,(16-int(24*u),27-int(31*u)))
    return cornice(sf.convert('RGB'))

# 13 sentiero di sassi e rametti (2x1)
def sentiero():
    seme('se'); w,h=32,16; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(70,104,60)),(1,(52,84,46))],0,7*K)
    for x in (4,11,22,29): R(d,x-0.8,0,x+0.8,8,(78,56,38))
    for _ in range(50): x=random.uniform(0,32); y=random.uniform(-1,4); E(d,x-2,y-1.4,x+2,y+1.4,random.choice([(60,100,50),(86,130,64)]))
    grad(d,w*K,h*K,[(0,(96,132,66)),(1,(76,110,52))],7*K,h*K)
    d.polygon([(14*K,7*K),(18*K,7*K),(26*K,16*K),(6*K,16*K)],fill=(130,110,78))
    for _ in range(22):
        y=random.uniform(8,15.5); t=(y-7)/9; xl=14-8*t; xr=18+8*t; x=random.uniform(xl,xr); q=0.4+0.7*t
        E(d,x-q,y-q*0.6,x+q,y+q*0.6,random.choice([(150,150,146),(126,126,122),(170,168,160)]))
    for _ in range(30): x=random.uniform(0,32); y=random.uniform(8,16); E(d,x,y,x+0.9,y+0.5,random.choice([(110,180,60),(96,160,52)]))
    im=finisci(B,w,h,4,0.6)
    for (x,y) in [(5,12),(6,12),(7,11),(25,13),(26,13),(27,14)]: P(im,[(x,y)],(110,78,46))
    return cornice(im)

# 14 casa del vasaio nel villaggio (4x3)
def casa_vasaio():
    seme('cv'); w,h=64,48; B,d=tela(w,h)
    grad(d,w*K,h*K,[(0,(140,186,224)),(1,(214,228,232))],0,30*K)
    d.polygon([(0,26*K),(16*K,22*K),(40*K,25*K),(64*K,21*K),(64*K,30*K),(0,30*K)],fill=(124,162,98))
    grad(d,w*K,h*K,[(0,(110,150,70)),(1,(84,122,52))],30*K,h*K)
    d.polygon([(10*K,40*K),(54*K,40*K),(64*K,48*K),(0,48*K)],fill=(150,122,80))  # sentiero
    # casa di mattoni di fango col tetto di terracotta
    R(d,12,16,46,36,(150,102,72))
    for y in range(16,36,3):
        off=(y//3)%2*3
        for x in range(12+off-3,46,6): R(d,max(12,x+0.3),y+0.3,min(46,x+5.6),y+2.6,random.choice([(160,110,78),(140,94,66),(170,118,84)]))
    d.polygon([(9*K,17*K),(29*K,6*K),(49*K,17*K)],fill=(176,92,60)); d.polygon([(29*K,6*K),(49*K,17*K),(29*K,17*K)],fill=(146,72,46))
    for k in range(6): d.line([((10+k*3.3)*K,(17-k*1.8)*K),((48-k*3.3)*K,(17-k*1.8)*K)],fill=(130,62,40),width=3)
    R(d,25,26,32,36,(90,60,36)); R(d,26,27,31,36,(120,80,46)); R(d,30,31,30.6,31.6,(200,170,90))
    for x0 in (15,37):
        R(d,x0,21,x0+6,27,(70,44,28)); R(d,x0+0.8,21.8,x0+5.2,26.2,(244,200,120)); R(d,x0+2.7,21.8,x0+3.3,26.2,(90,56,32))
    # comignolo del forno che fuma
    R(d,40,7,43,14,(110,80,60))
    for i in range(5): E(d,40.6+i*0.8,5-i*1.4,42.6+i*1.1,6.6-i*1.4,(200,200,206))
    # vasi crudi fuori e qualcuno cotto
    for (x,c) in [(6,(176,132,104)),(9.6,(176,132,104)),(50,TERRA),(54,(176,132,104)),(57.6,(60,90,170))]:
        vaso(d,x,39,3.4,4.4,c)
    for (x,c) in [(48.4,TERRA),(52.4,(186,40,40))]: vaso(d,x,43.5,3,3.8,c)
    im=finisci(B,w,h,5,0.8)
    return misto(cornice(im),0.15)

# 15 muro di mattoni di fango colorati con persiana (2x2)
def muro():
    seme('mu'); w=h=32; B,d=tela(w,h)
    fasce=[(33,81,89),(73,51,36),(140,60,50),(170,140,70)]
    for y in range(0,32,3):
        c=fasce[(y//9)%4]; off=(y//3)%2*3
        for x in range(-3+off,32,6): R(d,x+0.35,y+0.35,x+5.65,y+2.65,random.choice([scur(c,1.0),scur(c,0.9),scur(c,1.1)]))
    for y in range(0,32,3): R(d,0,y,32,y+0.35,(60,50,44))
    R(d,10,7,22,23,(60,40,26)); R(d,11,8,21,22,(36,30,40)); R(d,11,8,21,13,(60,60,84))
    R(d,15.6,8,16.4,22,(80,52,30)); R(d,11,14.6,21,15.4,(80,52,30))
    R(d,4,7,10,23,(150,112,66)); R(d,4,7,5,23,(176,136,84))
    for y in range(9,22,3): R(d,4.6,y,9.4,y+1.2,(120,86,48))
    R(d,22,7,24,23,(130,96,56)); R(d,22,7,22.6,23,(104,74,42))  # l'altra persiana aperta di taglio
    R(d,9,23,23,25,(176,170,160))
    im=finisci(B,w,h,4,0.6)
    return cornice(im)

lavori=[('orchidee',orchidee,'1x2'),('tronco_cavo',tronco,'2x1'),('deserto_in_fiore',deserto,'2x2'),('salice',salice,'2x2')]
res=[]
for n,f,dim in lavori:
    im=f(); im.save(f'/tmp/q5/{n}.png'); res.append((n,im,dim))
rows=[res]
layout=[];y=10;Wt=0
for r in rows:
    x=10;hm=0
    for n,im,dim in r:
        s=8 if max(im.size)<=16 else (6 if max(im.size)<=32 else 5); layout.append((n,im,dim,x,y,s)); x+=im.size[0]*s+24; hm=max(hm,im.size[1]*s)
    Wt=max(Wt,x); y+=hm+30
c=Image.new('RGB',(Wt,y),(58,54,48)); dd=ImageDraw.Draw(c)
for i,(n,im,dim,x,yy,s) in enumerate(layout):
    c.paste(im.resize((im.size[0]*s,im.size[1]*s),Image.NEAREST),(x,yy)); dd.text((x,yy+im.size[1]*s+5),f"{i+1} {n} ({dim})",fill='white')
c.save('/tmp/quadri_gruppo2_scelti.png'); print(c.size)
