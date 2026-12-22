from PIL import Image
P={0:(42,38,32),1:(70,64,54),2:(98,92,78),3:(124,118,100),4:(150,145,124),5:(178,174,154)}
# solchi: x del solco per ogni riga (serpeggiano, chiudono in verticale)
S=[[2,2,2,3,3,3,3,2,2,1,1,1,2,2,2,2],
   [7,7,8,8,8,7,7,7,6,6,6,7,7,7,7,7],
   [12,12,11,11,11,11,12,12,12,13,13,13,12,12,12,12]]
im=Image.new('RGBA',(16,16))
for y in range(16):
    xs=sorted(s[y] for s in S)
    for x in range(16):
        # distanza dal solco a sinistra e a destra
        sx=[ (x-s)%16 for s in xs]; d_l=min(sx)               # distanza dal solco alla sinistra
        dx=[ (s-x)%16 for s in xs]; d_r=min(dx)               # distanza dal solco alla destra
        if d_l==0: c=0
        elif d_r==1: c=1            # ombra prima del solco
        elif d_l==1: c=4 if y%5 else 5   # luce sul bordo sinistro della costola
        elif d_l==2: c=3
        else: c=2 if (x*3+y*5)%7 else 3
        im.putpixel((x,y),P[c]+(255,))
# crepe orizzontali corte e un nodo
for (x,y,c) in [(4,4,1),(5,4,0),(9,11,1),(10,11,0),(14,7,1),(15,7,0),(9,5,1),
                (4,12,1),(5,12,2),(4,13,0),(5,13,1),(4,11,3)]:
    im.putpixel((x,y),P[c]+(255,))
im.save('/tmp/mano/olive_log.png')
