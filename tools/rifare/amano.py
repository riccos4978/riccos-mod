"""Cortecce disegnate a mano: livelli 0 (fessura) .. 8 (luce), luce da in alto a sinistra; poi rampa + sporco."""
exec(open('rifai2.py').read().split("\nD=[")[0])
def vuota(v): return [[v]*16 for _ in range(16)]
def placca(T,x,y,w,h,base=5):
    for j in range(h):
        for i in range(w):
            X,Y=(x+i)%16,(y+j)%16
            v=base
            if j==0 and i<w-1: v=base+1                       # bordo in alto illuminato
            if i==w-1 and w>2 and j%3!=1: v=base-1            # piega in ombra, non continua
            if w>2 and i==1 and j in (1,h-2): v=base+1
            T[Y][X]=v
def tinta(T,R,seed,p=0.10,extra=None):
    T=sporca(T,p,seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),R[T[y][x]]+(255,))
    if extra: extra(im,T)
    return im
# --- jacaranda: piccole placche verticali sfalsate, fessure sottili ---
def jac(layout):
    T=vuota(2)
    for (x,y,w,h,b) in layout: placca(T,x,y,w,h,b)
    for (x,y) in ((3,4),(8,10),(12,6),(15,14),(7,1)): T[y][x]=0   # fessure più profonde
    return T
JA=jac([(0,0,3,4,5),(0,5,3,5,6),(0,11,3,5,4),(4,2,4,5,5),(4,8,4,3,6),(4,12,4,6,5),(9,0,3,3,6),(9,4,3,6,5),(9,11,3,4,4),(13,1,3,5,5),(13,7,3,4,4),(13,12,3,5,6)])
JB=jac([(0,1,2,6,5),(0,8,2,4,4),(0,13,2,4,6),(3,0,3,3,6),(3,4,3,7,5),(3,12,3,4,4),(7,2,2,4,4),(7,7,2,6,6),(10,0,4,4,5),(10,5,4,3,4),(10,9,4,6,5),(15,3,1,7,5),(15,11,1,7,4)])
# --- faggio: liscio, a fasce orizzontali appena accennate, con qualche "occhio" scuro orizzontale ---
def fag(occhi,fasce):
    T=[[fasce[y] for x in range(16)] for y in range(16)]
    for y in range(16):          # leggere onde verticali della superficie
        for x in (3,4,10,11):
            T[y][x]=max(0,T[y][x]-1) if x in (4,11) else min(8,T[y][x]+1)
    for (x,y,l) in occhi:
        for i in range(l): T[y][(x+i)%16]=2
        T[y][(x-1)%16]=3; T[y][(x+l)%16]=3
        for i in range(l): T[(y-1)%16][(x+i)%16]=7
        T[(y+1)%16][(x+l//2)%16]=4
    return T
FA=fag([(1,3,4),(9,7,3),(4,12,3),(12,14,2)],[6,6,5,4,6,7,6,5,4,5,7,7,6,4,5,6])
FB=fag([(6,2,5),(0,9,3),(11,11,4)],[6,7,7,6,5,4,5,6,7,6,4,4,5,7,6,6])
# --- palo verde: liscio, venature verticali fini e qualche cicatrice ovale ---
def pv(venature,cicatrici):
    T=vuota(5)
    for (x,v) in venature:
        for y in range(16): T[y][x]=v
    for y in range(16):
        for x in range(16):
            if T[y][x]==5 and (x+y*3)%7==0: T[y][x]=6
    for (x,y) in cicatrici:
        for (a,b,v) in ((0,0,3),(1,0,3),(0,1,2),(1,1,2),(0,2,3),(1,2,4),(-1,0,6),(-1,1,6),(0,-1,7),(1,-1,6),(2,1,4),(2,2,4),(1,3,4)):
            T[(y+b)%16][(x+a)%16]=v
    return T
PA=pv([(1,6),(2,4),(6,6),(7,4),(11,7),(12,4),(14,6)],[(4,3),(10,11)])
PB=pv([(0,4),(3,6),(5,4),(9,6),(10,4),(13,6),(15,4)],[(7,6),(1,13),(12,1)])
# --- anime: fibre diagonali attorcigliate, fessure lungo le fibre ---
def anime(sh,fess):
    T=vuota(4)
    for y in range(16):
        for x in range(16):
            k=(x+[0,0,1,1,1,2,3,3,4,4,4,5,6,6,7,7][y]+sh)%6
            T[y][x]=[6,5,5,4,3,4][k] if (x*7+y*3)%11 else 5
    for (x0,y0,l) in fess:
        for i in range(l): T[(y0+i)%16][(x0+i//2)%16]=0
    return T
AA=anime(0,[(2,0,7),(9,5,8),(13,10,6),(5,11,5)])
AB=anime(2,[(0,3,6),(7,0,9),(12,7,7),(4,12,6)])
def accendi(punti,col):
    def f(im,T):
        for (x,y) in punti:
            im.putpixel((x,y),col+(255,)); im.putpixel((x,(y+1)%16),tuple(int(c*0.65) for c in col)+(255,))
    return f
CY=(110,220,232)
# --- End: la 5B tenuta, ma spezzata in anelli orizzontali (come i rami del chorus) con le luci nelle crepe ---
def end5():
    T=strutturaMod('willow_log')
    T=[r[5:]+r[:5] for r in T]                 # sposto le fessure
    for y in (4,11):                            # crepe orizzontali ad anello
        for x in range(16):
            T[y][x]=0 if x%5 else 1
            T[(y-1)%16][x]=max(T[(y-1)%16][x]-1,1)
            T[(y+1)%16][x]=min(T[(y+1)%16][x]+1,8)
    return T
D=[
('1A','corteccia jacaranda','placche sfalsate',tinta(JA,J,1,0.08)),
('1B','corteccia jacaranda','placche strette',tinta(JB,J,2,0.08)),
('2A','corteccia faggio','liscia con gli occhi',tinta(FA,FAG,3,0.07)),
('2B','corteccia faggio','liscia, occhi lunghi',tinta(FB,FAG,4,0.07)),
('3A','corteccia palo verde','venature e cicatrici',tinta(PA,PV,5,0.08)),
('3B','corteccia palo verde','venature fitte',tinta(PB,PV,6,0.08)),
('4A','corteccia anime','fibre attorcigliate',tinta(AA,AN,7,0.08,accendi([(3,2),(11,9),(14,12)],CY))),
('4B','corteccia anime','fibre, più luci',tinta(AB,AN,8,0.08,accendi([(1,5),(8,2),(10,6),(14,10),(6,14)],CY))),
('5B','corteccia End','la tua, ad anelli',tinta(end5(),EN,10,0.08,accendi([(1,4),(9,4),(5,11),(14,11)],(206,160,240)))),
]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
cols=3; rows=3
out=Image.new('RGB',(cols*(2*W+30)+20,rows*(W+52)+10),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=15+(k%cols)*(2*W+30); y=10+(k//cols)*(W+52)
    out.paste(im.resize((W,W),Image.NEAREST),(x,y))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    out.paste(t.resize((W,W),Image.NEAREST),(x+W+4,y))
    d.text((x,y+W+4),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,y+W+20),sub,fill=(185,185,195),font=f)
    im.save('m'+n+'.png')
out.save('/home/claude/doc_img/cortecce.png')
