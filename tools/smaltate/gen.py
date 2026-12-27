from PIL import Image, ImageDraw
import colorsys, random
V='/home/claude/jar264/assets/minecraft/textures/block/'
def hsv(c): return colorsys.rgb_to_hsv(*(k/255 for k in c[:3]))
def lum(c): return 0.299*c[0]+0.587*c[1]+0.114*c[2]
def ramp(h,s0,s1,v0,v1,n):
    out=[]
    for i in range(n):
        t=i/max(1,n-1)
        r,g,b=colorsys.hsv_to_rgb(h%1,max(0,min(1,s0+(s1-s0)*t)),max(0,min(1,v0+(v1-v0)*t))); out.append((round(r*255),round(g*255),round(b*255)))
    return out
def gruppi(im):
    px=[p[:3] for p in im.getdata() if p[3]]
    cols=sorted(set(px),key=lum)
    # tinta dominante pesata per saturazione
    import math
    sx=sy=0
    for p in px:
        h,s,v=hsv(p); sx+=math.cos(h*6.283)*s; sy+=math.sin(h*6.283)*s
    hd=(math.atan2(sy,sx)/6.283)%1
    base=[];acc=[]
    for c in cols:
        h,s,v=hsv(c)
        dh=min(abs(h-hd),1-abs(h-hd))
        (acc if s>0.25 and dh>0.11 else base).append(c)
    return base,acc
def ricolora(src,pb,pa):
    im=Image.open(V+src+'_glazed_terracotta.png').convert('RGBA')
    base,acc=gruppi(im)
    if not acc: pa=None
    m={}
    for grp,pal in ((base,pb),(acc,pa or pb)):
        for i,c in enumerate(grp):
            t=i/max(1,len(grp)-1); k=t*(len(pal)-1); a=int(k); b=min(a+1,len(pal)-1); w=k-a
            m[c]=tuple(round(pal[a][j]*(1-w)+pal[b][j]*w) for j in range(3))
    out=im.copy(); px=out.load()
    for x in range(16):
        for y in range(16):
            p=px[x,y]
            if p[3]: px[x,y]=m[p[:3]]+(255,)
    return out
def griglia(t):
    q=Image.new('RGBA',(32,32)); q.paste(t,(0,0)); q.paste(t.rotate(-90),(16,0)); q.paste(t.rotate(90),(0,16)); q.paste(t.rotate(180),(16,16)); return q
