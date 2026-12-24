exec(open('forme6.py').read().split("\nit={")[0])
def faggio4(k):
    rng=random.Random(80+k); v=nuovo()
    if k==0:   # F5: medio-alto, due piani sfalsati e cupola larga
        tronco(v,0,0,10,largo=True); radici(v)
        for (sx,sz,dx,dz,l,y) in ((0,1,-1,1,3,5),(1,0,1,-1,3,5),(0,0,-1,-1,2,7),(1,1,1,1,3,7)):
            e=braccio(v,(sx,y,sz),dx,dz,l); piano(v,(e[0],e[1]+1,e[2]),2.6,rng,2)
        palla(v,(0,11,1),4.0,2.6,4.0,rng,0.4)
    else:      # F6: grande, tronco che si divide in due in alto, ogni metà con i suoi piani
        tronco(v,0,0,7,largo=True); radici(v)
        a=braccio(v,(0,7,1),-1,1,3); b=braccio(v,(1,7,0),1,-1,3)
        for (cima,dx,dz) in ((a,-1,1),(b,1,-1)):
            tronco(v,cima[0],cima[1],3,y0=cima[1]) if False else None
            for y in range(cima[1],cima[1]+3): log(v,(cima[0],y,cima[2]))
            e=braccio(v,(cima[0],cima[1]+1,cima[2]),dx,0,2); piano(v,(e[0],e[1]+1,e[2]),2.6,rng,2)
            e=braccio(v,(cima[0],cima[1]+1,cima[2]),0,dz,2); piano(v,(e[0],e[1]+1,e[2]),2.6,rng,2)
            palla(v,(cima[0],cima[1]+4,cima[2]),3.2,2.4,3.2,rng,0.4)
    return v
lista=[('F1  medio a piani',faggio3(0)),('F2  grande a tre piani',faggio3(1)),('F5  medio-alto, piani sfalsati',faggio4(0)),('F6  grande, si divide in due',faggio4(1))]
SC=0.85; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',15)
imgs=[]
for n,vox in lista:
    im=disegna_(vox,'beech'); im=im.crop(im.getbbox()); im=im.resize((int(im.size[0]*SC),int(im.size[1]*SC)),Image.NEAREST); imgs.append((n,im))
CW=330; RH=max(i.size[1] for _,i in imgs)+50
out=Image.new('RGB',(4*CW+20,RH+10),(232,236,240)); d=ImageDraw.Draw(out)
for k,(n,im) in enumerate(imgs):
    x=10+k*CW+(CW-im.size[0])//2; y=RH-40-im.size[1]; out.paste(im,(x,y),im); d.text((10+k*CW+8,RH-34),n,fill=(30,30,30),font=f)
hpx=int(2*14*SC); d.rectangle([4,RH-40-hpx,8,RH-40],fill=(200,60,60))
out.save('/home/claude/doc_img/faggi.png')
