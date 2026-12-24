exec(open('forme5.py').read().split("\nnomi={")[0])
def piano(v,c,r,rng,spessore=1,densita=0.85):
    """Un piano di foglie: disco piatto e sfrangiato, come le fronde a strati del faggio."""
    cx,cy,cz=c
    for dy in range(spessore):
        rr=r-dy*0.8
        for x in range(-int(r)-1,int(r)+2):
            for z in range(-int(r)-1,int(r)+2):
                d=(x*x+z*z)/(rr*rr)
                if d>1: continue
                if d>0.6 and rng.random()>densita: continue
                foglia(v,(cx+x,cy+dy,cz+z))
    for _ in range(int(r*1.5)):   # qualche foglia che pende dal bordo
        a=rng.random()*6.283; import math
        x=round(math.cos(a)*(r-0.5)); z=round(math.sin(a)*(r-0.5))
        if (cx+x,cy,cz+z) in v: foglia(v,(cx+x,cy-1,cz+z))
def radici(v):
    """Base del tronco 2x2 che si allarga: radici di un blocco attorno."""
    for (x,z) in ((-1,0),(2,1),(0,2),(1,-1),(-1,1)): log(v,(x,0,z))
def braccio(v,da,dx,dz,lun):
    """Ramo quasi orizzontale: avanza, sale solo ogni due passi."""
    x,y,z=da
    for i in range(lun):
        if dx and dz: log(v,(x+dx,y,z))     # passa dal blocco di mezzo: ramo continuo, non a spigoli
        x+=dx; z+=dz
        log(v,(x,y,z))
        if i%2==1: y+=1; log(v,(x,y,z))
    return (x,y,z)
def faggio3(k):
    rng=random.Random(60+k); v=nuovo()
    if k==0:   # medio: due piani di rami e cupola
        tronco(v,0,0,8,largo=True); radici(v)
        for (sx,sz,dx,dz,l,y) in ((0,0,-1,-1,3,4),(1,1,1,1,3,4),(1,0,1,-1,3,6),(0,1,-1,1,2,6)):
            e=braccio(v,(sx,y,sz),dx,dz,l); piano(v,(e[0],e[1]+1,e[2]),2.8,rng,2)
        palla(v,(0,9,1),3.6,2.6,3.6,rng,0.4)
    elif k==1: # grande: tre piani, rami lunghi
        tronco(v,0,0,11,largo=True); radici(v)
        for (sx,sz,dx,dz,l,y) in ((0,0,-1,-1,4,4),(1,1,1,1,4,5),(1,0,1,-1,3,7),(0,1,-1,1,3,7),(0,0,-1,0,3,9),(1,1,1,0,3,9)):
            e=braccio(v,(sx,y,sz),dx,dz,l); piano(v,(e[0],e[1]+1,e[2]),3.0,rng,2)
        palla(v,(0,12,1),3.6,2.4,3.6,rng,0.4)
    elif k==2: # largo e basso, rami che toccano quasi terra (faggio isolato)
        tronco(v,0,0,6,largo=True); radici(v)
        for (sx,sz,dx,dz,l,y) in ((0,0,-1,-1,4,2),(1,1,1,1,4,2),(1,0,1,-1,4,3),(0,1,-1,1,4,3)):
            e=braccio(v,(sx,y,sz),dx,dz,l); piano(v,(e[0],e[1]+1,e[2]),3.0,rng,2)
        palla(v,(0,7,1),4.4,2.6,4.4,rng,0.4)
    else:      # alto e stretto (faggio di bosco fitto)
        tronco(v,0,0,12,largo=True); radici(v)
        for (sx,sz,dx,dz,l,y) in ((1,0,1,-1,2,7),(0,1,-1,1,2,8),(0,0,-1,0,2,10)):
            e=braccio(v,(sx,y,sz),dx,dz,l); piano(v,(e[0],e[1]+1,e[2]),2.4,rng,2)
        palla(v,(0,12,1),3.2,3.2,3.2,rng,0.4)
    return v
def misto(vox,rng,quota=0.45):
    """Foglie fiorite e verdi mescolate: a macchie, non pixel per pixel."""
    semi=[p for p in vox if vox[p]=='leaves']; centri=rng.sample(semi,max(1,len(semi)//18))
    for p in semi:
        vicino=min(abs(p[0]-c[0])+abs(p[1]-c[1])+abs(p[2]-c[2]) for c in centri)
        if vicino<=1 and rng.random()<0.9 or rng.random()<quota*0.35: vox[p]='fiori'
    return vox
it={'beech':'F','palo_verde':'P'}
nomi={'beech':['medio a piani','grande a tre piani','largo e basso','alto e stretto'],'palo_verde':['fusti da terra','tre fusti, ombrello','grande e largo','giovane']}
SC=0.85; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
righe=[]
for w,fn,mix in (('beech',faggio3,False),('palo_verde',paloverde2,True)):
    imgs=[]
    for k in range(4):
        vox=fn(k)
        if mix: vox=misto(vox,random.Random(70+k))
        im=disegna_(vox,w,extra=EXTRA); im=im.crop(im.getbbox()); im=im.resize((int(im.size[0]*SC),int(im.size[1]*SC)),Image.NEAREST); imgs.append(im)
    righe.append((w,imgs))
CW=330; RH=max(max(i.size[1] for i in im) for _,im in righe)+50
out=Image.new('RGB',(4*CW+20,len(righe)*RH+10),(232,236,240)); d=ImageDraw.Draw(out)
for r,(w,imgs) in enumerate(righe):
    for k,im in enumerate(imgs):
        x=10+k*CW+(CW-im.size[0])//2; y=r*RH+RH-40-im.size[1]
        out.paste(im,(x,y),im)
        d.text((10+k*CW+8,r*RH+RH-34),f"{it[w]}{k+1}  {nomi[w][k]}",fill=(30,30,30),font=f)
    hpx=int(2*14*SC); d.rectangle([4,r*RH+RH-40-hpx,8,r*RH+RH-40],fill=(200,60,60))
out.save('/home/claude/doc_img/alberi_nuovi.png'); print(out.size)
