exec(open('/tmp/geo/finale.py').read().split("GR={'small'")[0])
import random, math, shutil
def palette(src,g): r=tinge(src,*GEMME[g]); return sorted([r.getpixel((x,y))[:3] for y in range(16) for x in range(16) if r.getpixel((x,y))[3]],key=lum)
blk=Image.open(V+'amethyst_block.png').convert('RGB')
Lb=[lum(blk.getpixel((x,y))) for y in range(16) for x in range(16)]; mb=sum(Lb)/256; sb=(sum((l-mb)**2 for l in Lb)/256)**0.5
def grana(x,y): z=(lum(blk.getpixel(((x+3)%16,(y+5)%16)))-mb)/sb; return 0.5 if z>0.9 else (-0.5 if z<-0.9 else 0)
def mappa(sc,P):
    out=Image.new('RGBA',(16,16))
    for i,p in enumerate(sorted(sc,key=lambda p:sc[p])): out.putpixel(p,P[min(len(P)-1,int(i/len(sc)*len(P)))]+(255,))
    return out
# ---- CITRINO: prismi esagonali con le facce come il blocco ----
def prismi_esa(spec,seed):
    rnd=random.Random(seed); sc={}
    for i,(bx,ang,w,L,t) in enumerate(spec):
        a=math.radians(ang); dx,dy=math.sin(a),-math.cos(a); px,py=math.cos(a),math.sin(a)
        for y in range(16):
            for x in range(16):
                vx,vy=x+0.5-bx,y+0.5-16; al=vx*dx+vy*dy; ac=vx*px+vy*py
                if al<0 or al>L: continue
                hw=w/2 if al<L-t else w/2*(L-al)/t
                if abs(ac)>hw: continue
                u=ac/(w/2)
                # tre facce verticali (esagono visto di lato): sinistra chiara, centro media, destra scura
                v=6 if u<-0.33 else (4.5 if u<0.33 else 2.5)
                if al>L-t: v+=1.2 if u<0.33 else 0.6                 # punta più luminosa
                if abs(u)>0.85: v-=1.5                                 # contorno
                if al<1.0: v-=1.2                                      # base in ombra
                if -0.45<u<-0.25 and al>L*0.3: v=8                     # spigolo di luce
                sc[(x,y)]=v+grana(x,y)*0.6+rnd.uniform(-0.05,0.05)+i*0.01
    return sc
CIT={'small':[(8,4,6.0,8.5,3.2)],
     'medium':[(5.4,-14,5.4,8,3),(10.6,12,6.0,10,3.4)],
     'large':[(3.8,-26,5.2,8.5,3),(12.2,24,5.2,8,3),(8,2,6.4,12,3.6)],
     'cluster':[(3,-32,5.2,9,3),(13,30,5.2,9.5,3),(5.8,-12,5.8,12,3.4),(10.6,12,5.8,11,3.4),(8,0,6.4,14.5,3.8)]}
Pc=palette('amethyst_cluster','citrino')
for st,spec in CIT.items(): mappa(prismi_esa(spec,len(st)),Pc).save(f'R_citrino_{st}.png')
# ---- QUARZO ROSA: sagoma del grappolo di zaffiro, punte smussate, colori del quarzo ----
Pq=palette('amethyst_cluster','quarzo_rosa')
def smussa(im):
    A=lambda x,y: 0<=x<16 and 0<=y<16 and im.getpixel((x,y))[3]>0
    out=im.copy()
    for y in range(16):
        for x in range(16):
            if A(x,y) and not A(x,y-1) and not (A(x-1,y) and A(x+1,y)): out.putpixel((x,y),(0,0,0,0))
    o2=out.copy(); B=lambda x,y: 0<=x<16 and 0<=y<16 and out.getpixel((x,y))[3]>0
    for y in range(16):
        for x in range(16):
            if not B(x,y) and (B(x-1,y) and B(x,y+1) and B(x-1,y+1)) and not B(x,y-1): o2.putpixel((x,y),out.getpixel((x-1,y)))
    return o2
for st in ('small','medium','large','cluster'):
    z=Image.open(f'N_zaffiro_{st}.png').convert('RGBA')
    z=deforma(z,1.15,0.95)
    px=[(x,y) for y in range(16) for x in range(16) if z.getpixel((x,y))[3]]
    sc={p:lum(z.getpixel(p)[:3])/255+grana(*p)*0.08 for p in px}
    smussa(mappa(sc,Pq)).save(f'R_quarzo_rosa_{st}.png')
# ---- GEMMATI: crepe e cavità dell'ametista gemmata vanilla sopra il blocco ----
bud=Image.open(V+'budding_amethyst.png').convert('RGB')
def gemmato(block):
    out=block.copy(); P=sorted([block.getpixel((x,y))[:3] for y in range(16) for x in range(16)],key=lum)
    for y in range(16):
        for x in range(16):
            d=lum(bud.getpixel((x,y)))-lum(blk.getpixel((x,y)))
            if d<-34: out.putpixel((x,y),P[0]+(255,))          # cavità
            elif d<-24: out.putpixel((x,y),P[len(P)//6]+(255,))  # bordo della cavità
    return out
for g,f in (('zaffiro','N_zaffiro_block.png'),('quarzo_rosa','N_quarzo_rosa_block.png'),('citrino','U_citrino_block.png')):
    b=Image.open(f).convert('RGBA'); b.save(f'R_{g}_block.png'); gemmato(b).save(f'R_{g}_budding.png')
for st in ('small','medium','large','cluster'): shutil.copy(f'N_zaffiro_{st}.png',f'R_zaffiro_{st}.png')
