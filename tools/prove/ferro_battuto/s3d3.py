from PIL import Image, ImageDraw
exec(open('/tmp/ferro/ferro.py').read().split('def ombreggia')[0])
pan=Image.open('/tmp/ferro/fence_3.png').convert('RGBA').load()
S=7
def P(x,y,z,ox,oy): return (ox+(x-z)*S*0.866, oy+(x+z)*S*0.5-y*S)
def sh(c,k): return tuple(max(0,min(255,int(v*k))) for v in c[:3])
def mix(a,b,t): return tuple(int(a[k]*(1-t)+b[k]*t) for k in range(3))
RAIL_ROWS={5,13,15}   # righe dei corrimano nella texture F3
def scena(v, ox, oy, img):
    d=ImageDraw.Draw(img); Q=[]
    def box(x0,y0,z0,x1,y1,z1,base=B):
        dep=x1+z1
        Q.append((dep+0.3,[(x0,y1,z0),(x1,y1,z0),(x1,y1,z1),(x0,y1,z1)],mix(base,L,0.6)))
        Q.append((dep+0.2,[(x0,y0,z1),(x1,y0,z1),(x1,y1,z1),(x0,y1,z1)],base))
        Q.append((dep+0.2,[(x1,y0,z0),(x1,y0,z1),(x1,y1,z1),(x1,y1,z0)],mix(O,D,0.5)))
    def piano(xa,cz,lungo_x,salta_corrimano,solo_fiore=False):
        for u in range(16):
            for y in range(16):
                row=15-y; c=pan[u,row]
                if not c[3]: continue
                if salta_corrimano and row in RAIL_ROWS: continue
                if solo_fiore and not (u in (3,4,5,11,12,13) and row in (8,9,10)): continue
                if lungo_x: Q.append((xa+u+cz+0.5,[(xa+u,y,cz),(xa+u+1,y,cz),(xa+u+1,y+1,cz),(xa+u,y+1,cz)],sh(c,0.9)))
                else: Q.append((cz+xa+u+0.5,[(cz,y,xa+u),(cz,y,xa+u+1),(cz,y+1,xa+u+1),(cz,y+1,xa+u)],sh(c,0.7)))
    def tratto(xa,cz,lungo_x):
        if v==1: piano(xa,cz,lungo_x,False); return
        # corrimano 3D alle altezze della texture (in alto e in basso), 2x2
        for (y0,y1) in ((10,12),(1,3)):
            if lungo_x: box(xa,y0,cz-1,xa+16,y1,cz+1)
            else: box(cz-1,y0,xa,cz+1,y1,xa+16)
        if v==3: piano(xa,cz,lungo_x,True); return
        for i,u in enumerate((2,6,10,14)):
            alto = i%2==0
            top=15 if alto else 13
            if lungo_x:
                box(xa+u,0,cz,xa+u+1,top-1,cz+1); box(xa+u-1,top-2,cz,xa+u+2,top-1,cz+1); box(xa+u,top-1,cz,xa+u+1,top,cz+1)
            else:
                box(cz,0,xa+u,cz+1,top-1,xa+u+1); box(cz,top-2,xa+u-1,cz+1,top-1,xa+u+2); box(cz,top-1,xa+u,cz+1,top,xa+u+1)
        piano(xa,cz,lungo_x,True,solo_fiore=True)
    def palo(cx,cz):
        box(cx-1,0,cz-1,cx+1,16,cz+1)
        box(cx-2,0,cz-2,cx+2,1,cz+2)
        box(cx-2,11,cz-2,cx+2,12,cz+2)
        box(cx-2,15,cz-2,cx+2,16,cz+2)
        box(cx-1,16,cz-1,cx+1,18,cz+1)
    for i in range(3): tratto(8+16*i,8,True)
    for j in range(2): tratto(8+16*j,56,False)
    for p in [(8+16*i,8) for i in range(4)]+[(56,24),(56,40)]: palo(*p)
    d.polygon([P(0,0,0,ox,oy),P(64,0,0,ox,oy),P(64,0,48,ox,oy),P(0,0,48,ox,oy)],fill=(98,152,58))
    d.polygon([P(0,0,48,ox,oy),P(64,0,48,ox,oy),P(64,-6,48,ox,oy),P(0,-6,48,ox,oy)],fill=(120,85,58))
    d.polygon([P(64,0,0,ox,oy),P(64,0,48,ox,oy),P(64,-6,48,ox,oy),P(64,-6,0,ox,oy)],fill=(92,65,45))
    for dep,pts,col in sorted(Q,key=lambda q:q[0]): d.polygon([P(*p,ox,oy) for p in pts],fill=col)
img=Image.new('RGB',(3*650,460),(150,190,230)); d=ImageDraw.Draw(img)
for k in (1,2,3): scena(k,330+(k-1)*650,100,img)
d.text((10,10),'1  palo 3D, pannello 2D',fill=(30,30,30))
d.text((660,10),'2  tutto 3D (corrimano e picchetti tondini, fiore piatto)',fill=(30,30,30))
d.text((1310,10),'3  palo e corrimano 3D, picchetti e fiore 2D',fill=(30,30,30))
img.save('/mnt/user-data/outputs/staccionata_3d.png')
