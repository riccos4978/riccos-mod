from PIL import Image, ImageDraw
import random
st=['','exposed_','weathered_','oxidized_']; nomi=['rame','rame esposto','rame corroso','rame ossidato']
el=[((2,0,2),(14,3,14)),((4,3,4),(12,9,12)),((3,9,3),(13,11,13))]
S=9
def P(x,y,z,ox,oy): return (ox+(x-z)*S*0.866, oy+(x+z)*S*0.5-y*S)
def shade(c,k): return tuple(min(255,int(v*k)) for v in c[:3])
def disegna(img,ox,oy,s,acqua=False,getto=0):
    d=ImageDraw.Draw(img)
    side=Image.open(f'{s}copper_nozzle_side.png').convert('RGBA').load()
    top=Image.open(f'{s}copper_nozzle_top.png').convert('RGBA').load()
    q=lambda pts,c: d.polygon(pts,fill=c)
    if acqua:
        W=(60,100,200)
        q([P(0,0,16,ox,oy),P(16,0,16,ox,oy),P(16,-16,16,ox,oy),P(0,-16,16,ox,oy)],shade(W,0.75))
        q([P(16,0,0,ox,oy),P(16,0,16,ox,oy),P(16,-16,16,ox,oy),P(16,-16,0,ox,oy)],shade(W,0.6))
        q([P(0,0,0,ox,oy),P(16,0,0,ox,oy),P(16,0,16,ox,oy),P(0,0,16,ox,oy)],W)
    for a,b in el:
        x0,y0,z0=a; x1,y1,z1=b
        for u in range(x0,x1):
            for v in range(y0,y1): q([P(u,v,z1,ox,oy),P(u+1,v,z1,ox,oy),P(u+1,v+1,z1,ox,oy),P(u,v+1,z1,ox,oy)],shade(side[u,15-v],0.8))
        for w in range(z0,z1):
            for v in range(y0,y1): q([P(x1,v,w,ox,oy),P(x1,v,w+1,ox,oy),P(x1,v+1,w+1,ox,oy),P(x1,v+1,w,ox,oy)],shade(side[w,15-v],0.62))
        for u in range(x0,x1):
            for w in range(z0,z1): q([P(u,y1,w,ox,oy),P(u+1,y1,w,ox,oy),P(u+1,y1,w+1,ox,oy),P(u,y1,w+1,ox,oy)],shade(top[u,w],1.0))
    if getto:
        r=random.Random(3)
        for k in range(170):
            h=r.random()**0.7*getto*16; sp=(h/(getto*16))**2*5
            X,Y=P(8+r.gauss(0,0.6+sp),11+h,8+r.gauss(0,0.6+sp),ox,oy)
            d.rectangle([X-2,Y-2,X+2,Y+2],fill=r.choice([(170,210,255),(120,170,240),(230,245,255)]))
img=Image.new('RGB',(1040,860),(45,45,45)); d=ImageDraw.Draw(img)
for i,s in enumerate(st):
    ox=130+i*250; oy=170
    disegna(img,ox,oy,s); d.text((ox-100,30),f'{i+1} ugello di {nomi[i]}',fill='white')
for j,(s,g,t) in enumerate([('',3,'5 acceso: acqua sotto, getto di 3 blocchi (rame)'),('oxidized_',1,'6 acceso, ossidato: getto di 1 blocco')]):
    ox=300+j*450; oy=740
    disegna(img,ox,oy,s,acqua=True,getto=g); d.text((ox-140,330),t,fill='white')
img.save('/mnt/user-data/outputs/ugello_prova.png')
