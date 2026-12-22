exec(open('/tmp/g2/guida2.py').read())
VERDE=rampa(0.29,ss=0.88,sc=0.32,v0=0.14,v1=0.80,caldo=-0.04)
FICO=[tuple(int(c*255) for c in colorsys.hsv_to_rgb((0.92+0.16*i/8)%1,0.90-0.45*i/8,0.22+0.74*i/8)) for i in range(9)]
SPINA=[(250,238,176),(122,98,44)]
def areole(im,m,seed):
    r=random.Random(seed)
    inner=[p for p in sorted(m) if all(q in m for q in ((p[0],p[1]-1),(p[0],p[1]+1),(p[0]-1,p[1]),(p[0]+1,p[1])))]
    for (x,y) in r.sample(inner,max(1,len(inner)//10)):
        im.putpixel((x,y),SPINA[0]+(255,)); im.putpixel((x,y+1),SPINA[1]+(255,))
def pianta_fico(pale,frutti,out):
    im=Image.new('RGBA',(16,16))
    for i,(cx,cy,a,rx,ry) in enumerate(pale): m=ell(cx,cy,a,rx,ry); guida(im,m,VERDE,i); areole(im,m,i+5)
    for i,(cx,cy) in enumerate(frutti):
        m=ell(cx,cy,0,1.5,1.9); guida(im,m,FICO,20+i); im.putpixel((round(cx),max(0,round(cy-2))),(84,40,22,255))
    im.save(out)
pianta_fico([(7.5,11.6,0,2.8,3.6),(10.2,7.4,22,1.6,2.1)],[],'fico_0.png')
pianta_fico([(7.5,11.5,0,3.0,4.0),(4.6,6.2,-28,2.2,3.0),(10.8,6.0,26,2.3,3.1)],[],'fico_1.png')
P2=[(7.5,12.0,0,3.2,3.9),(4.0,7.6,-30,2.3,3.1),(11.2,7.3,28,2.4,3.2),(6.4,3.4,-12,1.9,2.5),(10.8,2.6,18,1.7,2.3)]
pianta_fico(P2,[],'fico_2.png'); pianta_fico(P2,[(2.6,4.6),(13.2,4.2),(6.0,1.0),(9.2,0.8)],'fico_3.png')
f=Image.new('RGBA',(16,16)); m=ell(7.5,8.8,0,5.0,6.2); guida(f,m,FICO,3)
for (x,y) in ((5,6),(9,5),(7,9),(10,10),(5,11),(8,13)): f.putpixel((x,y),(240,214,150,255)); f.putpixel((x,y+1),(118,48,40,255))
for x in (6,7,8,9): f.putpixel((x,2),(108,58,30,255))
f.putpixel((7,1),(80,40,20,255)); f.putpixel((8,1),(142,82,40,255)); f.save('fico_frutto.png')
# ---- fragole ----
FOG=rampa(0.30,ss=0.90,sc=0.34,v0=0.13,v1=0.78,caldo=-0.04)
ROSSO=[tuple(int(c*255) for c in colorsys.hsv_to_rgb((0.955+0.065*i/8)%1,0.94-0.40*i/8,0.26+0.70*i/8)) for i in range(9)]
STELO=[(48,80,28),(74,112,42)]
def stelo(im,x0,y0,x1,y1):
    n=max(abs(x1-x0),abs(y1-y0))
    for i in range(n+1): im.putpixel((round(x0+(x1-x0)*i/n),round(y0+(y1-y0)*i/n)),STELO[i%2]+(255,))
def foglia3(im,cx,cy,sc,seed):
    m=set()
    for k,(dx,dy,a) in enumerate(((0,-1.6*sc,0),(-1.5*sc,-0.2*sc,-50),(1.5*sc,-0.2*sc,50))): m|=ell(cx+dx,cy+dy,a,1.35*sc,1.7*sc)
    m={p for p in m if not ((p[0]+2*p[1])%7==0 and any(q not in m for q in ((p[0],p[1]-1),(p[0]-1,p[1]),(p[0]+1,p[1]))))}   # seghettatura
    guida(im,m,FOG,seed)
def fiore(im,x,y):
    for (a,b) in ((0,-1),(-1,0),(1,0)): im.putpixel((x+a,y+b),(244,242,230,255))
    im.putpixel((x,y+1),(190,186,168,255)); im.putpixel((x+1,y+1),(150,146,130,255)); im.putpixel((x,y),(238,196,58,255))
FORMA_P=["XXX","XXX",".X."]
def fragolina(im,x,y,seed):
    m={(x+i,y+j) for j,r in enumerate(FORMA_P) for i,c in enumerate(r) if c=='X'}
    guida(im,m,ROSSO,seed); im.putpixel((x+1,y+1),(248,226,118,255))
    for a in (0,1,2): im.putpixel((x+a,y-1),STELO[(a+1)%2]+(255,))
def stadio(n,out):
    im=Image.new('RGBA',(16,16))
    if n==0: stelo(im,8,15,5,11); stelo(im,8,15,11,11); stelo(im,8,15,8,10); foglia3(im,5,10,0.85,1); foglia3(im,11,10,0.85,3); foglia3(im,8,8,0.9,6)
    else:
        top=9 if n>1 else 10
        stelo(im,8,15,4,top); stelo(im,8,15,12,top); stelo(im,8,15,8,top-2)
        if n>=2: stelo(im,8,15,2,12); stelo(im,8,15,14,12)
        foglia3(im,4,top-1,1.0,2); foglia3(im,12,top-1,1.0,5); foglia3(im,8,top-4 if n>1 else 7,1.05,8)
        if n==2:
            for (x,y) in ((2,11),(13,11),(8,11)): fiore(im,x,y)
        if n==3:
            for i,(x,y) in enumerate(((1,11),(12,11),(6,11),(9,12))): fragolina(im,x,y,30+i)
    im.save(out)
for n in range(4): stadio(n,f'frag_{n}.png')
it=Image.new('RGBA',(16,16)); FORMA=[".XXXX.","XXXXXX","XXXXXX","XXXXXX",".XXXX.",".XXXX.","..XX.."]
def fragolona(x0,y0,seed):
    m={(x0+i,y0+j) for j,r in enumerate(FORMA) for i,c in enumerate(r) if c=='X'}
    o=guida(it,m,ROSSO,seed)
    for (i,j) in ((1,1),(3,1),(2,3),(4,3),(1,4),(3,5)):
        q=(x0+i,y0+j)
        if q in o and 3<=o[q]<8: it.putpixel(q,(246,222,112,255))
    for i,c in enumerate([(52,100,32),(88,146,52),(52,100,32),(88,146,52)]): it.putpixel((x0+1+i,y0-1),c+(255,))
    it.putpixel((x0+2,y0-2),(52,90,30,255)); it.putpixel((x0+3,y0-2),(88,146,52,255)); it.putpixel((x0,y0),(88,146,52,255)); it.putpixel((x0+5,y0),(52,100,32,255))
fragolona(8,3,2); fragolona(2,7,1); it.save('fragole.png')
