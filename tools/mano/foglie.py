from PIL import Image
import random
P={0:(34,50,36),1:(64,86,56),2:(96,114,76),3:(162,174,138),4:(208,214,190)}
W=16; random.seed(11)
g={}
# base a macchie 2x2 (ombra/mezzo)
for by in range(0,16,2):
    for bx in range(0,16,2):
        c=random.choice((1,1,1,2))
        for y in range(by,by+2):
            for x in range(bx,bx+2): g[(x,y)]=c
# foglioline chiare con ombra scura sotto, direzioni miste
F=[(0,1,1,0,4),(6,0,1,1,4),(12,3,1,-1,3),(13,5,0,1,4),(1,5,1,1,4),(7,6,1,0,3),(3,11,1,-1,4),(9,9,1,1,4),
   (15,10,-1,1,3),(11,14,1,0,4),(9,2,0,1,2),(5,14,1,0,2)]
for (x,y,dx,dy,n) in F:
    for i in range(n):
        px,py=(x+dx*i)%W,(y+dy*i)%W
        g[(px,py)]=4 if i==n-1 else (3 if i>0 else 2)
    for i in range(n):
        k=((x+dx*i)%W,(y+dy*i+1)%W)
        if g.get(k,0) not in (3,4): g[k]=0 if i==n-1 else 1
# buchi a gruppetti
H=[(4,2),(4,3),(5,3),(9,0),(10,0),(15,7),(0,7),(0,8),(7,9),(8,9),(7,10),(2,12),(3,12),(13,12),(13,13),(12,12),
   (14,1),(15,1),(6,15),(7,15),(10,6),(11,5),(3,8),(1,10),(14,15),(9,14),(5,6),(10,15),(14,3),(0,3)]
for h in H: g.pop(h,None)
# bordo dei buchi: il pixel sotto un buco è più scuro (profondità)
for (x,y) in H:
    k=(x,(y+1)%W)
    if k in g and g[k] in (1,2): g[k]=0
im=Image.new('RGBA',(16,16))
for (x,y),c in g.items(): im.putpixel((x,y),P[c]+(255,))
print(256-len(g),'trasparenti')
im.save('/tmp/mano/olive_leaves.png')
bg=Image.new('RGBA',(48,48),(130,170,220,255))
for a in range(3):
  for b in range(3): bg.alpha_composite(im,(a*16,b*16))
bg.resize((384,384),Image.NEAREST).save('/tmp/mano/f_prev.png')
