exec(open('forme4.py').read().split("\nnomi={")[0])
def faggio2(k):
    """Faggi col tronco 2x2 come la quercia scura: rami grossi che escono dai quattro angoli."""
    rng=random.Random(40+k); v=nuovo()
    if k==0:   # basso e largo, cupola schiacciata
        tronco(v,0,0,5,largo=True)
        for (sx,sz,dx,dz) in ((0,0,-1,-1),(1,1,1,1)): ramo(v,(sx,3,sz),dx,dz,2)
        palla(v,(0,6,1),4.2,2.8,4.2,rng,0.5)
    elif k==1: # alto e ovale
        tronco(v,0,0,10,largo=True)
        for (sx,sz,dx,dz,y) in ((0,0,-1,0,5),(1,1,1,0,6),(1,0,0,-1,7)): ramo(v,(sx,y,sz),dx,dz,1)
        palla(v,(0,10,1),3.8,4.6,3.8,rng,0.5)
    elif k==2: # grande a cupola
        tronco(v,0,0,9,largo=True)
        for (sx,sz,dx,dz) in ((0,0,-1,-1),(1,0,1,-1),(0,1,-1,1),(1,1,1,1)): ramo(v,(sx,5,sz),dx,dz,2)
        palla(v,(0,9,1),5.2,3.6,5.2,rng,0.5); palla(v,(2,11,0),3,2.4,3,rng)
    else:      # a gruppi, rami lunghi dagli angoli
        tronco(v,0,0,8,largo=True)
        for (sx,sz,dx,dz,l,y0) in ((1,0,1,-1,3,5),(0,1,-1,1,3,6),(1,1,1,1,2,4)):
            e=ramo(v,(sx,y0,sz),dx,dz,l); palla(v,(e[0],e[1]+1,e[2]),2.8,2.0,2.8,rng)
        palla(v,(0,9,1),3.4,2.6,3.4,rng)
    return v
def nuvola(v,c,rx,ry,rng,densita=0.5,tipo='leaves'):
    """Chioma ariosa a cupola bassa: più larga che alta, con buchi da cui si vedono i rami."""
    cx,cy,cz=c
    for x in range(-int(rx)-1,int(rx)+2):
        for y in range(0,int(ry)+1):
            for z in range(-int(rx)-1,int(rx)+2):
                d=(x/rx)**2+(z/rx)**2+(y/ry)**2
                if d>1.0 or rng.random()>densita*(1.15 if y>0 else 0.9): continue
                p=(cx+x,cy+y,cz+z)
                if p not in v: v[p]=tipo
def ventaglio(v,base,fusti):
    """Più fusti verdi che si aprono da un punto: salgono e si allargano a gradini."""
    fine=[]
    for (dx,dz,lun) in fusti:
        x,y,z=base
        for i in range(lun):
            y+=1
            if i%2==0: x+=dx; z+=dz
            log(v,(x,y,z))
        fine.append((x,y,z))
    return fine
def paloverde2(k, fiorito=False):
    rng=random.Random(50+k); v=nuovo(); t='fiori' if fiorito else 'leaves'
    def chioma(cima,rx,dens):
        # cupola che parte dalla cima dei fusti: lo strato sotto è più stretto, così i fusti restano scoperti
        cx=sum(p[0] for p in cima)//len(cima); cz=sum(p[2] for p in cima)//len(cima); cy=max(p[1] for p in cima)-1
        nuvola(v,(cx,cy+1,cz),rx,2.0,rng,dens,t)
        for p in cima: nuvola(v,(p[0],p[1],p[2]),2.2,1.2,rng,dens+0.1,t)
    if k==0:   # fusti già da terra che si aprono a ventaglio
        log(v,(0,0,0))
        chioma(ventaglio(v,(0,0,0),((1,0,7),(-1,1,6),(0,-1,7),(-1,-1,5))),5.0,0.40)
    elif k==1: # tronco corto che si divide in tre
        tronco(v,0,0,2)
        chioma(ventaglio(v,(0,1,0),((1,1,7),(-1,0,7),(1,-1,6))),5.5,0.38)
    elif k==2: # grande e larghissimo, cinque fusti
        tronco(v,0,0,2)
        chioma(ventaglio(v,(0,1,0),((1,0,8),(-1,1,8),(0,-1,7),(1,1,6),(-1,-1,7))),6.5,0.36)
    else:      # giovane
        log(v,(0,0,0)); chioma(ventaglio(v,(0,0,0),((1,0,4),(-1,1,4),(0,-1,3))),3.0,0.45)
    return v
from render import carica
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
# foglie gialle per la versione fiorita: le foglie del palo verde ricolorate di giallo
fo=Image.open(M+'palo_verde_leaves.png').convert('RGBA').crop((0,0,16,16)); gi=Image.new('RGBA',(16,16))
import colorsys
for yy in range(16):
    for xx in range(16):
        c=fo.getpixel((xx,yy))
        if c[3]==0: continue
        h,s,vv=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]])
        r,g,b=colorsys.hsv_to_rgb(0.14,min(1,s*1.25),min(1,vv*1.12)); gi.putpixel((xx,yy),(int(r*255),int(g*255),int(b*255),c[3]))
EXTRA={'fiori':(gi,gi)}
nomi={'beech':['basso e largo','alto e ovale','grande a cupola','a gruppi'],'palo_verde':['fusti da terra','tre fusti, ombrello','grande e largo','giovane']}
it={'beech':'F','palo_verde':'P'}
SC=0.9; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
righe=[]
for w,fn,fior in (('beech',faggio2,False),('palo_verde',paloverde2,False),('palo_verde',paloverde2,True)):
    imgs=[]
    for k in range(4):
        vox=fn(k,True) if fior else fn(k)
        im=disegna_(vox,w,extra=EXTRA); im=im.crop(im.getbbox()); im=im.resize((int(im.size[0]*SC),int(im.size[1]*SC)),Image.NEAREST); imgs.append(im)
    righe.append((w,fior,imgs))
CW=330; RH=max(max(i.size[1] for i in im) for _,_,im in righe)+50
out=Image.new('RGB',(4*CW+20,len(righe)*RH+10),(232,236,240)); d=ImageDraw.Draw(out)
for r,(w,fior,imgs) in enumerate(righe):
    for k,im in enumerate(imgs):
        x=10+k*CW+(CW-im.size[0])//2; y=r*RH+RH-40-im.size[1]
        out.paste(im,(x,y),im)
        d.text((10+k*CW+8,r*RH+RH-34),f"{it[w]}{k+1}{'F' if fior else ''}  {nomi[w][k]}{' (fiorito)' if fior else ''}",fill=(30,30,30),font=f)
    hpx=int(2*14*SC); d.rectangle([4,r*RH+RH-40-hpx,8,r*RH+RH-40],fill=(200,60,60))
out.save('/home/claude/doc_img/alberi_nuovi.png'); print(out.size)
