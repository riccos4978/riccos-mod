exec(open('forme4.py').read().split("def jacaranda(k):")[0])
from PIL import Image
def disco(v,cx,cy,cz,r,rng,sfrangia=0.35):
    for x in range(-r-1,r+2):
        for z in range(-r-1,r+2):
            d=(x-0.5)**2+(z-0.5)**2
            if d>(r+0.5)**2: continue
            if d>(r-0.3)**2 and rng.random()<sfrangia: continue
            foglia(v,(cx+x,cy,cz+z))
def chioma(v,cima,raggi,rng):
    """Dischi piatti impilati, ognuno più stretto: la chioma a pagoda del video."""
    x,y,z=cima
    for i,r in enumerate(raggi):
        disco(v,x,y+i,z,r,rng)
        # sotto il bordo di ogni piano, qualche foglia che pende: fa vedere lo scalino
        for _ in range(r*3):
            a=rng.random()*6.283; import math
            px=round(0.5+math.cos(a)*r); pz=round(0.5+math.sin(a)*r)
            if (x+px,y+i,z+pz) in v and rng.random()<0.5: foglia(v,(x+px,y+i-1,z+pz))
def fusto(v,h,largo=2):
    for y in range(h):
        for a in range(largo):
            for b in range(largo): log(v,(a,y,b))
def base(v,largo,rng,pezzi):
    """La base che si allarga: blocchi di tronco attaccati in basso, alti 1-2."""
    for (x,z,h) in pezzi:
        for y in range(h): log(v,(x,y,z))
def baobab(k):
    rng=random.Random(90+k); v={}
    if k==0:   # medio: tronco 2x2, chioma a tre piani
        fusto(v,9); base(v,2,rng,((-1,0,2),(2,1,1),(0,2,2),(1,-1,1)))
        chioma(v,(0,9,0),(5,3,1),rng)
    elif k==1: # alto: chioma a quattro piani
        fusto(v,13); base(v,2,rng,((-1,1,2),(2,0,2),(1,2,1),(0,-1,2),(-1,0,1)))
        chioma(v,(0,13,0),(6,4,2,1),rng)
    elif k==2: # due chiome: una a metà e una in cima
        fusto(v,14); base(v,2,rng,((-1,0,2),(2,1,2),(0,2,1),(1,-1,2)))
        chioma(v,(0,7,0),(5,3),rng); chioma(v,(0,14,0),(5,3,1),rng)
    else:      # basso e massiccio: tronco 3x3, chioma larga
        fusto(v,7,3); base(v,3,rng,((-1,1,2),(3,0,2),(1,3,2),(0,-1,1),(3,2,1),(-1,2,1)))
        chioma(v,(1,7,1),(7,5,3,1),rng)
    return v
grig=Image.open('/home/claude/riccos-mod/tools/baobab_leaves_grigie.png').convert('RGBA')
def tinta(im,col):
    r,g,b=(col>>16)&255,(col>>8)&255,col&255; o=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            c=im.getpixel((x,y))
            if c[3]: o.putpixel((x,y),(c[0]*r//255,c[1]*g//255,c[2]*b//255,255))
    return o
sav=tinta(grig,0x8A9A4E)   # verde oliva come nel video
nomi=['B1  medio, tre piani','B2  alto, quattro piani','B3  due chiome','B4  basso e massiccio']
SC=0.85; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
imgs=[]
for k in range(4):
    im=disegna_(baobab(k),'baobab',extra={'leaves':(sav,sav)}); im=im.crop(im.getbbox()); im=im.resize((int(im.size[0]*SC),int(im.size[1]*SC)),Image.NEAREST); imgs.append(im)
CW=300; RH=max(i.size[1] for i in imgs)+50
out=Image.new('RGB',(4*CW+20,RH+10),(232,236,240)); d=ImageDraw.Draw(out)
for k,im in enumerate(imgs):
    x=10+k*CW+(CW-im.size[0])//2; y=RH-40-im.size[1]; out.paste(im,(x,y),im); d.text((10+k*CW+8,RH-34),nomi[k],fill=(30,30,30),font=f)
hpx=int(2*14*SC); d.rectangle([4,RH-40-hpx,8,RH-40],fill=(200,60,60))
out.save('/home/claude/doc_img/baobab.png')
