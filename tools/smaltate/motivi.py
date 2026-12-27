import sys, math; sys.path.insert(0,'/home/claude/riccos-mod/tools/smaltate'); from disegno import *
def petalo(t,cx,cy,ang,lun,lar,v):
    # petalo a goccia dal centro verso fuori
    a=math.radians(ang); ux,uy=math.cos(a),math.sin(a); vx,vy=-uy,ux
    pts=[]
    for k in range(13):
        s=k/12; w=lar*math.sin(math.pi*s)**0.8
        pts.append((cx+ux*lun*s+vx*w, cy+uy*lun*s+vy*w))
    for k in range(12,-1,-1):
        s=k/12; w=lar*math.sin(math.pi*s)**0.8
        pts.append((cx+ux*lun*s-vx*w, cy+uy*lun*s-vy*w))
    t.poli(pts,v)
M={}
def bordeaux():
    t=Tela('fondo')
    for a,rr in [(187,10.2),(203,10.4),(219,10.6),(235,10.4),(251,10.2),(267,10.0)]:
        x=16+rr*math.cos(math.radians(a)); y=16+rr*math.sin(math.radians(a)); t.disco(x,y,1.9,'uva')
    for a in [195,225,255]:
        x=16+6.6*math.cos(math.radians(a)); y=16+6.6*math.sin(math.radians(a)); t.disco(x,y,1.7,'uva')
    t.disco(16,16,3.6,'cuore')
    petalo(t,0,0,45,8.5,2.6,'foglia'); t.linea(0,0,6,6,'tralcio')
    return t,{'fondo':rampa(0.09,5,0.30,0.12,0.80,0.98),'uva':rampa(0.95,6,0.85,0.45,0.30,0.80),'cuore':rampa(0.11,5,0.6,0.3,0.6,0.95),
              'foglia':rampa(0.30,5,0.7,0.4,0.3,0.7),'tralcio':rampa(0.08,4,0.7,0.5,0.25,0.5)}
def coral():
    t=Tela('fondo')
    rami=[(16,16,4,4),(4,4,1,7),(4,4,7,1),(8,8,3,10),(8,8,10,3),(11,11,6,13),(11,11,13,6)]
    for x0,y0,x1,y1 in rami:
        t.linea(x0,y0,x1,y1,'corallo'); t.linea(x0+1,y0,x1+1,y1,'corallo')
    t.disco(16,16,3.2,'perla')
    t.disco(0,0,2.6,'conchiglia')
    return t,{'fondo':rampa(0.08,5,0.35,0.15,0.75,0.97),'corallo':rampa(0.01,6,0.85,0.40,0.45,1.0),'perla':rampa(0.50,5,0.6,0.25,0.45,0.95),
              'conchiglia':rampa(0.50,5,0.6,0.25,0.45,0.95)}
def cream():
    t=Tela('fondo')
    for a in range(180,271,18): petalo(t,16,16,a,12.5,2.3,'petalo')
    t.disco(16,16,4.2,'cuore')
    t.anello(0,0,3.2,4.6,'pizzo'); t.disco(0,0,1.6,'pizzo')
    return t,{'fondo':rampa(0.08,5,0.55,0.30,0.45,0.78),'petalo':rampa(0.11,6,0.35,0.06,0.70,1.0),'cuore':rampa(0.10,5,0.85,0.55,0.55,0.95),
              'pizzo':rampa(0.11,5,0.35,0.06,0.70,1.0)}
def forest():
    t=Tela('fondo')
    petalo(t,16,16,225,15,4.2,'foglia'); petalo(t,16,16,195,11,3.0,'foglia2'); petalo(t,16,16,255,11,3.0,'foglia2')
    t.linea(15,15,6,6,'nervo')
    t.disco(1.5,1.5,2.4,'ghianda'); t.poli([(0,0),(4.2,0),(0,4.2)],'cappello')
    return t,{'fondo':rampa(0.40,5,0.85,0.55,0.18,0.40),'foglia':rampa(0.30,6,0.80,0.40,0.35,0.85),'foglia2':rampa(0.34,6,0.80,0.45,0.30,0.75),
              'nervo':rampa(0.25,4,0.6,0.35,0.55,0.9),'ghianda':rampa(0.10,5,0.8,0.5,0.55,0.95),'cappello':rampa(0.07,5,0.75,0.5,0.25,0.55)}
def lilac():
    t=Tela('fondo')
    fiori=[(9,3),(12,4),(6,6),(10,7),(13,8),(4,9),(8,10),(11,11),(3,12),(7,13),(14,12),(12,14)]
    for i,(x,y) in enumerate(fiori):
        v='fiore' if i%3 else 'fiore2'
        for dx,dy in((0,0),(1,0),(-1,0),(0,1),(0,-1)): t.p(x+dx,y+dy,v)
        t.p(x,y,'occhio')
    petalo(t,0,0,45,7,2.2,'foglia')
    return t,{'fondo':rampa(0.76,5,0.20,0.06,0.80,1.0),'fiore':rampa(0.76,5,0.75,0.40,0.45,0.90),'fiore2':rampa(0.80,5,0.70,0.35,0.50,0.95),
              'occhio':rampa(0.13,3,0.6,0.4,0.85,1.0),'foglia':rampa(0.28,5,0.65,0.35,0.30,0.70)}
def mauve():
    t=Tela('fondo')
    for a in [190,262]: petalo(t,16,16,a,14,5.0,'petalo')
    petalo(t,16,16,226,14,5.0,'petalo2')
    for a in [190,226,262]:
        t.linea(16,16,16+9*math.cos(math.radians(a)),16+9*math.sin(math.radians(a)),'vena')
    t.disco(16,16,2.8,'cuore')
    petalo(t,0,0,30,6,2.0,'foglia'); petalo(t,0,0,60,6,2.0,'foglia')
    return t,{'fondo':rampa(0.85,5,0.15,0.05,0.85,1.0),'petalo':rampa(0.86,6,0.70,0.30,0.40,0.92),'petalo2':rampa(0.84,6,0.65,0.25,0.45,0.95),
              'vena':rampa(0.87,4,0.85,0.6,0.30,0.55),'cuore':rampa(0.14,4,0.7,0.4,0.7,1.0),'foglia':rampa(0.30,5,0.65,0.35,0.30,0.70)}
def ochre():
    t=Tela('fondo')
    for a in range(180,271,15):
        r=math.radians(a); l=14 if (a//15)%2==0 else 10.5
        t.poli([(16+6*math.cos(r-0.18),16+6*math.sin(r-0.18)),(16+l*math.cos(r),16+l*math.sin(r)),(16+6*math.cos(r+0.18),16+6*math.sin(r+0.18))],'raggio')
    t.disco(16,16,6.2,'sole'); t.anello(16,16,3.5,4.4,'anello')
    t.disco(0,0,3.4,'stella')
    return t,{'fondo':rampa(0.03,5,0.80,0.55,0.35,0.60),'raggio':rampa(0.11,6,0.90,0.45,0.55,1.0),'sole':rampa(0.12,6,0.85,0.40,0.65,1.0),
              'anello':rampa(0.06,4,0.85,0.6,0.40,0.70),'stella':rampa(0.11,5,0.85,0.45,0.60,1.0)}
def sage():
    t=Tela('fondo')
    t.linea(16,16,2,2,'stelo')
    for (x,y,a) in [(11,11,160),(11,11,290),(7,7,165),(7,7,285),(4,4,170),(4,4,280)]: petalo(t,x,y,a,6.5,2.0,'foglia')
    t.disco(16,16,3.4,'fiore')
    return t,{'fondo':rampa(0.15,5,0.18,0.05,0.82,1.0),'stelo':rampa(0.28,4,0.5,0.35,0.30,0.55),'foglia':rampa(0.27,6,0.45,0.15,0.35,0.85),
              'fiore':rampa(0.75,5,0.6,0.3,0.45,0.90)}
def teal():
    t=Tela('fondo')
    for r0 in (4.5,8.5,12.5): t.anello(16,16,r0,r0+1.8,'onda')
    for r0 in (6.3,10.3,14.3): t.anello(16,16,r0,r0+0.9,'schiuma')
    t.disco(16,16,3.0,'cuore')
    t.disco(0,0,2.4,'cuore')
    return t,{'fondo':rampa(0.50,5,0.90,0.70,0.25,0.45),'onda':rampa(0.49,6,0.85,0.40,0.45,0.90),'schiuma':rampa(0.47,4,0.25,0.05,0.85,1.0),
              'cuore':rampa(0.12,5,0.8,0.5,0.6,1.0)}
TUTTI={'bordeaux':bordeaux,'coral':coral,'cream':cream,'forest':forest,'lilac':lilac,'mauve':mauve,'ochre':ochre,'sage':sage,'teal':teal}
