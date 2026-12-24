exec(open('baobab.py').read().split("nomi=[")[0])
import math
def tronco_baobab(v,h,rng):
    """Lo stesso tronco della mod: cilindro cavo che si stringe salendo (raggio 3,5 in basso)."""
    ox,oz=rng.random()-0.5,rng.random()-0.5
    for y in range(0,h-1):
        rr=3.5-1.66*(y/h)
        for x in range(-4,5):
            for z in range(-4,5):
                d=(x-ox)**2+(z-oz)**2
                if (rr-1)**2<=d<=rr*rr: log(v,(x,y,z))
    return ox,oz
def cupola(v,cy,R,H,rng,ox=0,oz=0):
    """Cupola di foglie: semisfera schiacciata, bordo sfrangiato, qualche foglia che pende sotto il bordo."""
    for y in range(0,H+1):
        for x in range(-R-1,R+2):
            for z in range(-R-1,R+2):
                d=((x-ox)/R)**2+((z-oz)/R)**2+(y/H)**2
                if d>1: continue
                if d>0.8 and rng.random()<0.35: continue
                foglia(v,(x,cy+y,z))
    for _ in range(R*4):
        a=rng.random()*6.283; r=R-0.6
        x,z=round(ox+math.cos(a)*r),round(oz+math.sin(a)*r)
        if (x,cy,z) in v and rng.random()<0.6:
            for k in range(1,1+rng.randint(1,2)): foglia(v,(x,cy-k,z))
def bao(k):
    rng=random.Random(100+k); v={}
    h=[15,17,16][k]; ox,oz=tronco_baobab(v,h,rng)
    if k==0: cupola(v,h-2,6,4,rng,ox,oz)
    elif k==1: cupola(v,h-2,7,4,rng,ox,oz)
    else: cupola(v,h-2,8,3,rng,ox,oz)
    return v
SC=0.8; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
nomi=['C1  cupola media','C2  cupola grande','C3  cupola larga e bassa']
imgs=[]
for k in range(3):
    im=disegna_(bao(k),'baobab',extra={'leaves':(sav,sav)}); im=im.crop(im.getbbox()); im=im.resize((int(im.size[0]*SC),int(im.size[1]*SC)),Image.NEAREST); imgs.append(im)
CW=380; RH=max(i.size[1] for i in imgs)+50
out=Image.new('RGB',(3*CW+20,RH+10),(232,236,240)); d=ImageDraw.Draw(out)
for k,im in enumerate(imgs):
    x=10+k*CW+(CW-im.size[0])//2; y=RH-40-im.size[1]; out.paste(im,(x,y),im); d.text((10+k*CW+8,RH-34),nomi[k],fill=(30,30,30),font=f)
hpx=int(2*14*SC); d.rectangle([4,RH-40-hpx,8,RH-40],fill=(200,60,60))
out.save('/home/claude/doc_img/baobab.png')

# ---------- esportazione delle forme scelte (C2, C3) con i rami nascosti dentro la cupola ----------
import json
exec(open('esporta.py').read().split("tot={}")[0].split("exec(")[0]) if False else None
def asse(v,p):
    x,y,z=p
    if v.get((x,y+1,z))=='log' or v.get((x,y-1,z))=='log': return 'y'
    if v.get((x+1,y,z))=='log' or v.get((x-1,y,z))=='log': return 'x'
    if v.get((x,y,z+1))=='log' or v.get((x,y,z-1))=='log': return 'z'
    return 'y'
def rami_nascosti(v,cy,R):
    """Rami dentro la cupola (non si vedono): tengono vive le foglie del bordo, lontane dal tronco."""
    for (dx,dz) in ((1,0),(-1,0),(0,1),(0,-1),(1,1),(-1,1),(1,-1),(-1,-1)):
        lun=R-2 if dx==0 or dz==0 else round((R-2)*0.7)
        for i in range(1,lun+1): v[(dx*i,cy+1,dz*i)]='log'
OUT='/home/claude/riccos-mod/src/main/resources/data/riccos/alberi/'
for n,k,R in (('baobab_0',1,7),('baobab_1',2,8)):
    v=bao(k); h=[15,17,16][k]; rami_nascosti(v,h-2,R)
    righe=[[p[0],p[1],p[2],('L'+asse(v,p)) if t=='log' else 'F'] for p,t in sorted(v.items())]
    json.dump(righe,open(OUT+n+'.json','w'),separators=(',',':')); print(n,len(righe))
