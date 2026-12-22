from PIL import Image
import math
B={0:(42,38,32),1:(70,64,54),2:(98,92,78),3:(124,118,100)}
W={0:(104,72,42),1:(140,104,64),2:(170,134,88),3:(194,160,110),4:(214,186,136)}
def cima(cort=True):
    im=Image.new('RGBA',(16,16))
    bordo_seq=[1,2,3,2,1,2,2,3,1,2,3,2,2,1,2,3]
    for y in range(16):
        for x in range(16):
            if x in (0,15) or y in (0,15):
                if cort: c=B[bordo_seq[(x*3+y*5)%16]]
                else: c=W[1] if (x+y)%3 else W[0]
                im.putpixel((x,y),c+(255,)); continue
            dx,dy=abs(x-7.3),abs(y-8.2)
            r=round(0.65*max(dx,dy)+0.35*math.hypot(dx,dy) + (0.4 if (x>9 and y<6) else 0))
            c={0:0,1:2,2:1,3:3,4:3,5:1,6:4}.get(r,4)
            if r==4 and (x+2*y)%9==0: c=2
            im.putpixel((x,y),W[c]+(255,))
    # crepa radiale e anello interno ombreggiato
    for (x,y) in ((9,7),(10,6),(11,5)): im.putpixel((x,y),W[0]+(255,))
    return im
cima().save('olive_log_top.png'); cima(False).save('stripped_olive_log_top.png')
