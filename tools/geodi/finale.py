from PIL import Image
import colorsys, random, math
V='/home/claude/jar264/assets/minecraft/textures/block/'
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
GEMME={'quarzo_rosa':(0.95,0.70,1.08),'citrino':(0.085,1.55,1.02),'zaffiro':(0.62,1.25,0.92)}
def tinge(src,h2,ks,kv):
    im=Image.open(V+src+'.png').convert('RGBA'); p=im.load()
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=p[x,y]
            if not a: continue
            h,s,v=colorsys.rgb_to_hsv(r/255,g/255,b/255)
            hh=(h2+0.025*(1-v)) % 1; s2=min(1,s*ks*(1.12-0.25*v)); v2=min(1,v*kv)
            r2,g2,b2=colorsys.hsv_to_rgb(hh,s2,v2); p[x,y]=(int(r2*255),int(g2*255),int(b2*255),a)
    return im.crop((0,0,16,16))
def deforma(im,sx,sy):
    """scala attorno al centro in basso (8,16), vicino più vicino"""
    out=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            u=8+(x+0.5-8)/sx; v=16-(16-(y+0.5))/sy
            if 0<=u<16 and 0<=v<16:
                c=im.getpixel((int(u),int(v)))
                if c[3]: out.putpixel((x,y),c)
    return out
def arrotonda(im):
    out=im.copy(); A=lambda x,y: 0<=x<16 and 0<=y<16 and im.getpixel((x,y))[3]>0
    for y in range(16):
        for x in range(16):
            if A(x,y) and not A(x,y-1) and not (A(x-1,y) and A(x+1,y)): out.putpixel((x,y),(0,0,0,0))   # toglie le punte singole
    # allarga di un pixel ai lati le punte, per renderle tonde
    o2=out.copy(); B=lambda x,y: 0<=x<16 and 0<=y<16 and out.getpixel((x,y))[3]>0
    for y in range(16):
        for x in range(16):
            if not B(x,y) and B(x,y+1) and (B(x-1,y+1) and B(x+1,y+1)) and B(x,y+2): o2.putpixel((x,y),out.getpixel((x,y+1)))
    return o2
GR={'small':'small_amethyst_bud','medium':'medium_amethyst_bud','large':'large_amethyst_bud','cluster':'amethyst_cluster'}
for g,(h,ks,kv) in GEMME.items():
    for st,gr in GR.items():
        im=tinge(gr,h,ks,kv)
        k={'small':1.45,'medium':1.2,'large':1.0,'cluster':1.0}[st]
        if g=='zaffiro': im=deforma(im,0.82*k,1.18*k)
        elif g=='citrino': im=deforma(im,1.12*k,0.9*k)
        else: im=arrotonda(deforma(im,k,k))
        im.save(f'F_{g}_{st}.png')
# ---- blocchi: gemma tagliata grande, come lo zaffiro ----
def blocco_toni(forma):
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            cx,cy=x-7.5,y-7.5
            if forma=='ottagono':
                d=max(abs(cx)/1.0,abs(cy)/0.85,(abs(cx)+abs(cy))/1.3)
                bordo,anello=7.4,5.2
            else:
                d=math.hypot(cx,cy*1.05); bordo,anello=7.4,4.8
            if d>bordo: v=3 if (x+y)%3 else 2
            elif d>bordo-1: v=1
            elif d>anello:
                v=6 if (cx+cy)<0 else 3
                if forma=='ottagono' and abs(abs(cx)-abs(cy))<0.8: v=4
            else:
                v=5 if (cx+cy)<0 else 4
                if d<2.0: v=6
                if -4<cx<-1 and -4<cy<-1 and (forma!='ottagono' or abs(cx-cy)<1.2): v=8
            T[y][x]=v
    return T
def da_toni(T,ref_block,seed):
    blk=Image.open(V+'amethyst_block.png').convert('RGB')
    L=[lum(blk.getpixel((x,y))) for y in range(16) for x in range(16)]; m=sum(L)/len(L); sd=(sum((l-m)**2 for l in L)/len(L))**0.5
    sc={}
    rnd=random.Random(seed)
    for y in range(16):
        for x in range(16):
            z=(lum(blk.getpixel(((x+3)%16,(y+5)%16)))-m)/sd
            sc[(x,y)]=T[y][x]+(0.8 if z>0.9 else (-0.8 if z<-0.9 else 0))+rnd.uniform(-0.2,0.2)
    P=sorted([ref_block.getpixel((x,y))[:3] for y in range(16) for x in range(16)],key=lum)
    out=Image.new('RGBA',(16,16))
    for i,p in enumerate(sorted(sc,key=lambda p:sc[p])): out.putpixel(p,P[min(len(P)-1,int(i/256*len(P)))]+(255,))
    return out
def cavita(im,seed):
    im=im.copy(); P=sorted([im.getpixel((x,y))[:3] for y in range(16) for x in range(16)],key=lum)
    for (x,y) in ((3,3),(11,4),(6,9),(12,11),(2,12)):
        for (a,b,k) in ((0,0,0),(1,0,0),(0,1,0),(1,1,3),(-1,0,10),(0,-1,10)):
            if 0<=x+a<16 and 0<=y+b<16: im.putpixel((x+a,y+b),P[k]+(255,))
    return im
for g,forma in (('citrino','ottagono'),('quarzo_rosa','tondo')):
    h,ks,kv=GEMME[g]; ref=tinge('amethyst_block',h,ks,kv)
    b=da_toni(blocco_toni(forma),ref,3); b.save(f'F_{g}_block.png'); cavita(b,1).save(f'F_{g}_budding.png')
import shutil; shutil.copy('A_zaffiro_block.png','F_zaffiro_block.png'); shutil.copy('A_zaffiro_budding.png','F_zaffiro_budding.png')
