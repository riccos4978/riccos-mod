exec(open('/tmp/geo/finale.py').read().split("GR={'small'")[0])
exec(open('/tmp/geo/cristalli.py').read().split('def gemma_rampa')[0].split("exec(open('/tmp/g2/guida2.py').read())")[1]) if False else None
exec(open('/tmp/g2/guida2.py').read())
import random, math
def palette_da(src,g):
    h,ks,kv=GEMME[g]; ref=tinge(src,h,ks,kv); return sorted([ref.getpixel((x,y))[:3] for y in range(16) for x in range(16) if ref.getpixel((x,y))[3]],key=lum)
def estendi(P):   # aggiunge scuri saturi e chiari spenti (guida)
    import colorsys
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in P[0]]); d1=tuple(int(q*255) for q in colorsys.hsv_to_rgb(h,min(1,s*1.15),v*0.72))
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in P[-1]]); l1=tuple(int(q*255) for q in colorsys.hsv_to_rgb(h,s*0.55,min(1,v*1.1+0.05)))
    return [d1]*max(1,len(P)//10)+P+[l1]*max(1,len(P)//14)
def mappa(score,P,out):
    for i,p in enumerate(sorted(score,key=lambda p:score[p])): out.putpixel(p,P[min(len(P)-1,int(i/len(score)*len(P)))]+(255,))
# ---------- CITRINO: pepite spigolose con nucleo luminoso ----------
def pepita(cx,cy,r,ang):
    pts=[]; 
    for y in range(16):
        for x in range(16):
            dx,dy=x+0.5-cx,y+0.5-cy; a=math.radians(ang); u=dx*math.cos(a)+dy*math.sin(a); w=-dx*math.sin(a)+dy*math.cos(a)
            if abs(u)+abs(w)*1.25<=r: pts.append((x,y,u,w))
    return pts
def mucchio_citrino(spec,seed):
    rnd=random.Random(seed); sc={}
    for i,(cx,cy,r,ang) in enumerate(spec):
        for (x,y,u,w) in pepita(cx,cy,r,ang):
            v=0.55-0.30*(u+w)/r                                  # faccia in alto a sinistra più chiara
            if abs(u)+abs(w)*1.25>r-0.9: v-=0.35                 # bordo della pepita scuro
            if abs(u)<r*0.3 and abs(w)<r*0.3: v+=0.45            # nucleo luminoso (glowstone)
            sc[(x,y)]=v+rnd.uniform(-0.08,0.08)+i*0.001
    im=Image.new('RGBA',(16,16)); mappa(sc,estendi(palette_da('amethyst_cluster','citrino')),im); return im
CIT={0:[(7,12.6,3.6,10),(11,14.2,2.6,-20),(4.6,14.6,2.0,0)],
     1:[(5.4,12.8,3.6,-10),(10.8,12.2,3.8,15),(8.2,14.6,2.6,0),(2.8,14.8,1.8,0)],
     2:[(4,13.8,2.8,-15),(12,13.6,3.0,20),(8,11.2,3.8,5),(6.5,15,2.2,0),(10,15,2.2,0)],
     3:[(3,14,2.8,-20),(13,13.8,2.8,20),(5.6,11.6,3.4,-8),(10.6,11.0,3.6,12),(8,7.4,3.8,0),(8,14.4,3.0,0)]}
for n,st in enumerate(('small','medium','large','cluster')): mucchio_citrino(CIT[n],n).save(f'N_citrino_{st}.png')
# blocco citrino: pepite luminose in una matrice scura, ripetibile
sc={(x,y):0.1+0.05*((x*7+y*3)%5)/5 for y in range(16) for x in range(16)}
rnd=random.Random(4)
for (cx,cy,r) in ((3,3,2.6),(11,3,2.2),(7,8,3.0),(14,10,2.4),(2,12,2.4),(10,14,2.6),(6,15,1.6)):
    for ox in (-16,0,16):
        for oy in (-16,0,16):
            for (x,y,u,w) in pepita(cx+ox,cy+oy,r,20):
                v=0.55-0.30*(u+w)/r
                if abs(u)<r*0.35 and abs(w)<r*0.35: v+=0.5
                sc[(x,y)]=max(sc[(x,y)],v+rnd.uniform(-0.06,0.06))
im=Image.new('RGBA',(16,16)); mappa(sc,estendi(palette_da('amethyst_block','citrino')),im); im.save('N_citrino_block.png')
# ---------- QUARZO ROSA: prismi tozzi a ventaglio, venature della resina ----------
resina=Image.open(V+'resin_block.png').convert('RGB')
def prismi_quarzo(spec,seed):
    rnd=random.Random(seed); sc={}
    for i,(bx,ang,w,L) in enumerate(spec):
        a=math.radians(ang); dx,dy=math.sin(a),-math.cos(a); px,py=math.cos(a),math.sin(a)
        for y in range(16):
            for x in range(16):
                vx,vy=x+0.5-bx,y+0.5-16; al=vx*dx+vy*dy; ac=vx*px+vy*py
                if al<0 or al>L: continue
                hw=w/2 if al<L-1.6 else w/2*max(0.35,(L-al)/1.6)
                if abs(ac)>hw: continue
                u=ac/(w/2)
                v=0.62 if u<-0.25 else (0.32 if u>0.35 else 0.48)
                if al>L-1.6: v+=0.15
                if abs(u)>0.8: v-=0.25
                v+=0.18*(lum(resina.getpixel((x,y)))/255-0.5)        # venature della resina
                sc[(x,y)]=v+rnd.uniform(-0.04,0.04)+i*0.002
    im=Image.new('RGBA',(16,16)); mappa(sc,estendi(palette_da('amethyst_cluster','quarzo_rosa')),im); return im
QUA={0:[(6,-12,4.2,6),(10,14,4.2,7.5)],
     1:[(4.5,-22,4.2,7),(11.5,20,4.2,7.5),(8,0,4.8,9.5)],
     2:[(3.5,-32,4.2,7.5),(12.5,30,4.2,8),(6,-10,4.8,10.5),(10.5,12,4.8,10),(8,0,5,7)],
     3:[(3,-38,4.4,8),(13,36,4.4,8.5),(5.5,-16,5,11.5),(10.8,18,5,11),(8,0,5.6,14)]}
for n,st in enumerate(('small','medium','large','cluster')): prismi_quarzo(QUA[n],n).save(f'N_quarzo_rosa_{st}.png')
sc={(x,y):lum(resina.getpixel((x,y)))/255 for y in range(16) for x in range(16)}
im=Image.new('RGBA',(16,16)); mappa(sc,estendi(palette_da('amethyst_block','quarzo_rosa')),im); im.save('N_quarzo_rosa_block.png')
# gemmati: cavità
def cavita(im):
    im=im.copy(); P=sorted([im.getpixel((x,y))[:3] for y in range(16) for x in range(16)],key=lum)
    for (x,y) in ((3,3),(11,4),(6,9),(12,11),(2,12)):
        for (a,b,k) in ((0,0,0),(1,0,0),(0,1,0),(1,1,3),(-1,0,12),(0,-1,12)):
            if 0<=x+a<16 and 0<=y+b<16: im.putpixel((x+a,y+b),P[k]+(255,))
    return im
for g in ('citrino','quarzo_rosa'): cavita(Image.open(f'N_{g}_block.png')).save(f'N_{g}_budding.png')
# ---------- ZAFFIRO: stadi ricavati dal grappolo che va bene ----------
cl=Image.open('F_zaffiro_cluster.png').convert('RGBA'); cl.save('N_zaffiro_cluster.png')
for st,k in (('large',0.82),('medium',0.66),('small',0.5)):
    deforma(cl,k,k).save(f'N_zaffiro_{st}.png')
import shutil
for f in ('block','budding'): shutil.copy(f'F_zaffiro_{f}.png',f'N_zaffiro_{f}.png')
