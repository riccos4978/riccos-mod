from PIL import Image, ImageDraw
import random
# lisci e puliti: tinta quasi unita, poche sfumature morbide a chiazze grandi, bordo appena più scuro in basso
def liscio(nome,base,chiaro,scuro,seed):
    random.seed(seed); im=Image.new('RGB',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16):
            v=random.random()
            c=base
            if v<0.12: c=chiaro
            elif v>0.9: c=scuro
            p[x,y]=c
    # ammorbidisco: le chiazze si allargano un po' (blocchi 2x2 qua e là)
    for _ in range(10):
        x,y=random.randrange(15),random.randrange(15); c=random.choice([chiaro,scuro,base])
        for dx in (0,1):
            for dy in (0,1): p[x+dx,y+dy]=c
    im.save(nome+'.png')
liscio('porcini_block',(124,74,40),(140,88,50),(108,62,32),1)
liscio('green_russula_block',(116,144,94),(130,156,106),(100,128,80),2)
liscio('saffron_milk_cap_block',(204,98,36),(218,114,48),(186,84,30),3)
liscio('chanterelle_block',(232,164,56),(242,180,72),(216,148,46),4)
c=Image.new('RGB',(4*140+20,170),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,k) in enumerate([('1 Porcini Block','porcini_block'),('2 Green Russula Block','green_russula_block'),('3 Saffron Milk Cap Block','saffron_milk_cap_block'),('4 Chanterelle Block','chanterelle_block')]):
    c.paste(Image.open(k+'.png').resize((128,128),Image.NEAREST),(10+i*140,10)); d.text((10+i*140,145),n,fill='white')
c.save('/tmp/Blocchi fungo lisci.png')
