import math,random
from PIL import Image
S='/tmp/olivo/'; O='/tmp/olivo/out/'
def L(n): return Image.open(S+n+'.png').convert('RGBA')
# ---------- porta in basso: stessi montanti e traversi della parte alta, pannelli pieni dove sopra c'è il vetro ----------
top=L('olivo_door_top'); bot=top.copy(); p=bot.load()
Ap,B,C,D,E,H=(213,185,146),(171,135,95),(195,162,122),(94,64,40),(138,102,68),(230,210,176)
r=random.Random(3)
fin=[(x,y) for y in range(16) for x in range(16) if top.getpixel((x,y))[3]==0]
xs=sorted({x for x,_ in fin}); ys=sorted({y for _,y in fin})
for x,y in fin:
    # pannello incassato: ombra in alto e a sinistra, luce in basso e a destra, venatura verticale
    g=[xx for xx in xs if abs(xx-x)<=3 and (xx,y) in fin]; x0,x1=min(g),max(g)
    if y==ys[0] or x==x0: c=E
    elif y==ys[-1] or x==x1: c=Ap
    else: c=C if (x+r.randrange(2))%2 else B
    p[x,y]=c+(255,)
# cerniere: tolgo quelle in mezzo e le metto in basso come nel vanilla
for y in (6,7):
    for x in range(3): p[x,y]=top.getpixel((x,8 if y==6 else 9))
for x in range(3): p[x,10]=(145,145,151,255); p[x,11]=(51,51,55,255)
for x in range(16): p[x,15]=(59,39,23,255)   # contorno in basso più scuro (guida)
bot.save(O+'olive_door_bottom.png'); top.save(O+'olive_door_top.png')
# ---------- botola: stessa faccia della porta (due finestre lunghe), cerniere a sinistra ----------
tr=top.copy(); q=tr.load()
for y in (6,7):
    for x in range(3): q[x,y]=top.getpixel((x,8 if y==6 else 9))
for y,c in ((3,(145,145,151)),(4,(51,51,55)),(11,(145,145,151)),(12,(51,51,55))):
    for x in range(2): q[x,y]=c+(255,)
for x in range(16): q[x,15]=(59,39,23,255)
tr.save(O+'olive_trapdoor.png')
# ---------- oggetto porta: la porta intera rimpicciolita (parte alta sopra, parte bassa sotto) ----------
it=Image.new('RGBA',(16,16)); cols=[0,2,3,4,5,7,10,11,12,15]; rows=[0,2,4,6,8,10,12,15]
for half,im in ((0,top),(1,bot)):
    for j,y in enumerate(rows):
        for i,x in enumerate(cols):
            it.putpixel((3+i,half*8+j),im.getpixel((x,y)))
it.save(O+'olive_door_item.png')
# ---------- tronco in alto: anelli storti e decentrati, corteccia irregolare, una crepa ----------
BARK=[(59,53,42),(81,74,60),(104,96,80),(126,119,101),(149,143,126)]
def tondo(seed, corteccia):
    r=random.Random(seed); im=Image.new('RGBA',(16,16)); p=im.load()
    cx,cy=7.3,8.4; ang=r.random()*6.28
    cicli=[(213,185,146),(213,185,146),(195,162,122),(171,135,95),(138,102,68),(195,162,122)]
    for y in range(16):
        for x in range(16):
            bordo=min(x,y,15-x,15-y)
            if corteccia and (bordo==0 or (bordo==1 and r.random()<0.35)):
                p[x,y]=BARK[r.choice([0,1,1,2,2,3])]+(255,); continue
            dx,dy=(x-cx)/1.08,(y-cy)/0.94
            a=math.atan2(dy,dx); d=math.hypot(dx,dy)+0.35*math.sin(3*a+ang)+0.2*math.sin(5*a+1.3)+0.25*r.random()
            if not corteccia and bordo==0: c=(171,135,95) if r.random()<.5 else (138,102,68)
            else:
                k=int(d/1.05); c=(138,102,68) if k%3==2 else (213,185,146) if k%3==0 else (195,162,122)
                if k==0: c=(171,135,95)
            p[x,y]=c+(255,)
    # crepa dal centro verso il bordo
    a=ang+1.0
    for k in range(2,7):
        x=int(round(cx+math.cos(a)*k)); y=int(round(cy+math.sin(a)*k))
        if 1<=x<=14 and 1<=y<=14: p[x,y]=(94,64,40,255)
    p[int(cx),int(cy)]=(138,102,68,255)
    return im
tondo(5,True).save(O+'olive_log_top.png'); tondo(5,False).save(O+'stripped_olive_log_top.png')
# ---------- alberello: cespuglio tondo argentato su un tronchetto storto ----------
P={'.':None,'A':(31,46,20),'B':(51,71,31),'D':(74,95,48),'F':(100,120,70),'C':(130,148,95),'E':(161,176,128),'W':(196,206,170),
   'g':(38,34,26),'h':(59,53,42),'i':(81,74,60),'o':(67,42,87)}
G=[
"................",
".....BBDDB......",
"...BDCEWECDB....",
"..BFCEEWECCFB...",
".BDCEECFCEECDB..",
".BFCEFDDCECFDB..",
"BDFCCDBDFCCFDB..",
".BDFDBA.BDFDB...",
"..ABA.ih.ABA....",
"......ih........",
".......hi.......",
".......ih.......",
"......hi........",
"......ih........",
".....ghhg.......",
"................"]
im=Image.new('RGBA',(16,16))
for y,row in enumerate(G):
    for x,ch in enumerate(row):
        if P.get(ch): im.putpixel((x,y),P[ch]+(255,))
im.save(O+'olive_sapling.png')
# il resto lo tengo uguale (solo il nome nuovo)
for a,b in [('olivo_planks','olive_planks'),('olivo_log','olive_log'),('stripped_olivo_log','stripped_olive_log'),('olivo_leaves','olive_leaves'),
            ('olive','olive'),('olivo_boat_item','olive_boat_item'),('olivo_sign_item','olive_sign_item'),('olivo_hanging_sign_item','olive_hanging_sign_item')]:
    L(a).save(O+b+'.png')
