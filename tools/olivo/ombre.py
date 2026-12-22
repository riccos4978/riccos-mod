"""I disegni dell'ulivo di prima (forme mie e di Riccardo) ma con le ombre "alla Minecraft": ogni colore passa su una scala lunga
(12 toni, scuri più saturi e caldi, chiari meno saturi) con una leggera variazione pixel per pixel, così non sembra finto."""
import sys,random,os,colorsys
sys.path.insert(0,'/tmp/olivo2')
from PIL import Image
exec(open('/tmp/olivo2/vanilla.py').read().split("grigio=lambda")[0].split("SPAN={}")[0])  # scala(), LEGNO, CORTECCIA, FOGLIE, lum, hsv
P='/home/claude/riccos-mod/tools/olivo/texture/'   # i disegni approvati prima della versione vanilla
O='/tmp/olivo2/out/'
def rifai(src,scala_,out,seed,toni=12,var=0.05,span=(0.0,1.0),maschera=None):
    r=random.Random(seed); im=Image.open(src).convert('RGBA'); p=im.load(); W,H=im.size
    cols=sorted({p[x,y][:3] for y in range(H) for x in range(W) if p[x,y][3] and (maschera is None or maschera(p[x,y][:3]))},key=lum)
    L=[lum(c) for c in cols]; a,b=min(L),max(L)
    for y in range(H):
        for x in range(W):
            c=p[x,y]
            if not c[3] or (maschera and not maschera(c[:3])): continue
            t=(lum(c[:3])-a)/max(1,b-a)
            t=t+r.uniform(-var,var)                       # sporco: i toni scivolano un po'
            t=round(max(0,min(1,t))*(toni-1))/(toni-1)    # 12 toni
            p[x,y]=scala_(span[0]+(span[1]-span[0])*t)+(c[3],)
    os.makedirs(os.path.dirname(O+out),exist_ok=True); im.save(O+out)
non_grigio=lambda c: hsv(c)[1]>=0.16
rifai(P+'olive_log.png',CORTECCIA,'block/olive_log.png',1,var=0.06,span=(0.02,0.95))
rifai(P+'stripped_olive_log.png',LEGNO,'block/stripped_olive_log.png',2,span=(0.12,0.95))
rifai(P+'olive_door_top.png',LEGNO,'block/olive_door_top.png',3,var=0.03,maschera=non_grigio,span=(0.0,0.97))
rifai(P+'olive_door_bottom.png',LEGNO,'block/olive_door_bottom.png',4,var=0.03,maschera=non_grigio,span=(0.0,0.97))
rifai(P+'olive_trapdoor.png',LEGNO,'block/olive_trapdoor.png',5,var=0.03,maschera=non_grigio,span=(0.0,0.97))
rifai(P+'olive_door_item.png',LEGNO,'item/olive_door.png',6,var=0.02,maschera=non_grigio)
rifai(P+'carved_olive.png',LEGNO,'block/carved/carved_olive.png',7,var=0.03)
rifai(P+'carved_olive_top.png',LEGNO,'block/carved/carved_olive_top.png',8,var=0.03)
# cime: anelli con il legno, bordo con la corteccia
for src,out,seed in ((P+'olive_log_top.png','block/olive_log_top.png',9),(P+'stripped_olive_log_top.png','block/stripped_olive_log_top.png',10)):
    im=Image.open(src).convert('RGBA'); px=im.load(); r=random.Random(seed)
    corte=lambda c: hsv(c)[1]<0.3 and lum(c)<150 and abs(c[0]-c[2])<40
    cw=[lum(px[x,y][:3]) for y in range(16) for x in range(16) if not corte(px[x,y][:3])]
    cb=[lum(px[x,y][:3]) for y in range(16) for x in range(16) if corte(px[x,y][:3])] or [0,1]
    for y in range(16):
        for x in range(16):
            c=px[x,y][:3]
            bordo=min(x,y,15-x,15-y)
            if 'stripped' not in out and (bordo==0 or (bordo==1 and hsv(c)[1]<0.3)): t=min(1,max(0,(lum(c)-40)/120)); f=CORTECCIA
            else: t=(lum(c)-min(cw))/max(1,max(cw)-min(cw))*0.85+0.1; f=LEGNO
            t=round(max(0,min(1,t+r.uniform(-.04,.04)))*11)/11
            px[x,y]=f(t)+(255,)
    im.save(O+out)
# foglie: il disegno di Riccardo (senza olive) con 12 toni di verde argentato
rifai(P+'olive_leaves.png',FOGLIE,'block/olive_leaves.png',11,var=0.06,span=(0.08,0.85))
fl=Image.open(O+'block/olive_leaves.png').convert('RGBA'); q=fl.load()
NERA={'h':(150,118,160),'b':(92,52,100),'o':(46,24,54)}; VERDE={'h':(206,212,130),'b':(152,162,72),'o':(92,102,36)}
for x0,y0,Pp in [(1,2,NERA),(6,0,VERDE),(11,3,NERA),(3,8,VERDE),(8,6,NERA),(13,9,NERA),(1,13,NERA),(9,12,VERDE),(5,4,NERA)]:
    for dy,row in enumerate(['hb','bo']):
        for dx,ch in enumerate(row):
            if q[(x0+dx)%16,(y0+dy)%16][3]: q[(x0+dx)%16,(y0+dy)%16]=Pp[ch]+(255,)
fl.save(O+'block/fruiting_olive_leaves.png')
# alberello nuovo: tronchetto storto che si divide in due, ciuffi di foglie lunghe e argentate, una piccola oliva
G=[
"................",
"....7.....8.....",
"...685...796....",
"..57964.68975...",
"..4686..58964...",
"...453...4753...",
"....3.2..2.3....",
".....2.12.......",
"......c1........",
".......cb.......",
"......bc........",
"......cb........",
".......cb.......",
"......cba.......",
".....c.aa.c.....",
"................"]
sap=Image.new('RGBA',(16,16)); sp=sap.load()
for y,row in enumerate(G):
    for x,ch in enumerate(row):
        if ch=='.': continue
        if ch.isdigit(): sp[x,y]=FOGLIE(int(ch)/9*0.85+0.05)+(255,)
        else: sp[x,y]=CORTECCIA({'a':0.05,'b':0.25,'c':0.45}[ch])+(255,)
sp[11,6]=(92,52,100,255); sp[12,6]=(46,24,54,255)   # oliva
sap.save(O+'block/olive_sapling.png')
print('ok')
