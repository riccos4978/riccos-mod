from PIL import Image, ImageDraw
import random, math, colorsys
# lisci ma con più sfumature: rumore morbido (somma di onde) diviso in 6 toni, dal più scuro al più chiaro
def toni(base,n=6):
    h,l,s=colorsys.rgb_to_hls(*[v/255 for v in base]); out=[]
    for i in range(n):
        t=i/(n-1); ll=l*(0.78+0.4*t); ss=min(1,s*(1.15-0.3*t))   # scuri più saturi, chiari meno
        out.append(tuple(int(v*255) for v in colorsys.hls_to_rgb(h,ll,ss)))
    return out
def liscio(nome,base,seed):
    random.seed(seed); T=toni(base)
    onde=[(random.uniform(0.3,0.9),random.uniform(0.3,0.9),random.uniform(0,6.3)) for _ in range(4)]
    im=Image.new('RGB',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            v=sum(math.sin(x*a*2*math.pi/16*3+ y*b*2*math.pi/16*3+f) for a,b,f in onde)/4   # ripetibile sui bordi
            v=v*0.8+random.uniform(-0.25,0.25)
            k=int((v+1)/2*len(T)); p[x,y]=T[max(0,min(len(T)-1,k))]
    im.save(nome+'.png')
liscio('porcini_block',(124,74,40),1)
liscio('green_russula_block',(116,144,94),2)
liscio('saffron_milk_cap_block',(204,98,36),3)
liscio('chanterelle_block',(232,164,56),4)
c=Image.new('RGB',(4*140+20,170),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,k) in enumerate([('1 Porcini Block','porcini_block'),('2 Green Russula Block','green_russula_block'),('3 Saffron Milk Cap Block','saffron_milk_cap_block'),('4 Chanterelle Block','chanterelle_block')]):
    c.paste(Image.open(k+'.png').resize((128,128),Image.NEAREST),(10+i*140,10)); d.text((10+i*140,145),n,fill='white')
c.save('/tmp/Blocchi fungo lisci.png')
