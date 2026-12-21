from PIL import Image, ImageDraw
import random, math
def scur(c,f): return tuple(max(0,min(255,int(v*f))) for v in c)
def salva(nome,fn,seed):
    random.seed(seed); im=Image.new('RGB',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16): p[x,y]=fn(x,y)
    im.save(nome+'.png'); return im
# porcino: castagna caldo vellutato, con rughette più scure ondulate e bordi di luce chiara (diverso dal marrone vanilla puntinato)
def porc(x,y):
    w=math.sin(x*0.9+math.sin(y*0.6)*2)+math.sin(y*1.1+math.cos(x*0.5)*2)
    if w>1.3: return random.choice([(176,112,64),(166,104,58)])
    if w<-1.2: return random.choice([(92,50,26),(84,46,24)])
    return random.choice([(132,76,40),(122,70,36),(140,84,46)])
salva('porcini_block',porc,1)
# colombina: verde con crepe chiare (la carne bianca che si vede quando il cappello si screpola)
random.seed(2); celle=[(random.uniform(0,16),random.uniform(0,16)) for _ in range(9)]
def dist(x,y):
    ds=sorted(math.hypot(((x-cx+8)%16)-8,((y-cy+8)%16)-8) for cx,cy in celle); return ds[1]-ds[0]
def colo(x,y):
    if dist(x+0.5,y+0.5)<0.7: return random.choice([(206,212,186),(190,198,168)])
    return random.choice([(112,140,90),(98,126,78),(126,152,102),(88,114,70)])
salva('green_russula_block',colo,2)
# sanguinello: arancio con anelli concentrici più scuri (zonato)
def sang(x,y):
    d=math.hypot(x-7.5,y-7.5)
    if int(d)%3==0: return random.choice([(168,70,24),(156,64,22)])
    return random.choice([(206,100,38),(194,90,32),(216,114,46)])
salva('saffron_milk_cap_block',sang,3)
# gallinaccio: giallo-oro con venature verticali ondulate ben visibili
def gall(x,y):
    w=(x+round(math.sin(y*0.7)*1.2))%4
    if w==0: return random.choice([(190,120,30),(178,110,26)])
    if w==1: return random.choice([(248,196,92),(244,188,82)])
    return random.choice([(232,166,58),(224,156,50)])
salva('chanterelle_block',gall,4)
c=Image.new('RGB',(4*140+20,170),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,k) in enumerate([('1 Porcini Block','porcini_block'),('2 Green Russula Block','green_russula_block'),('3 Saffron Milk Cap Block','saffron_milk_cap_block'),('4 Chanterelle Block','chanterelle_block')]):
    c.paste(Image.open(k+'.png').resize((128,128),Image.NEAREST),(10+i*140,10)); d.text((10+i*140,145),n,fill='white')
c.save('/tmp/Blocchi fungo nuovi.png')
