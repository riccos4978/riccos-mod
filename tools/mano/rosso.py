import sys, colorsys
from PIL import Image
def ricolora(src,dst):
    im=Image.open(src).convert('RGBA'); p=im.load()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=p[x,y]
            if not a: continue
            h,s,v=colorsys.rgb_to_hsv(r/255,g/255,b/255)
            if 0.55<=h<=0.92 and ((s>0.28 and (v<0.80 or s>0.45)) or (s>0.16 and v<0.86 and 0.6<=h) or (s>0.33 and 0.6<=h)):
                t=v                     # scuri -> rosso cupo un po' viola, chiari -> rosso-arancio (guida)
                h2=(0.975+0.04*t)%1; s2=min(1,s*1.15+0.1-0.15*t); v2=min(1,v*1.25+0.05)
                r2,g2,b2=colorsys.hsv_to_rgb(h2,s2,v2); p[x,y]=(int(r2*255),int(g2*255),int(b2*255),a)
    im.save(dst)
if __name__=='__main__': ricolora(sys.argv[1],sys.argv[2])
