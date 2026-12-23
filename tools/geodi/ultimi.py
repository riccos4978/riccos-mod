exec(open('/tmp/geo/finale.py').read().split("GR={'small'")[0])
import random
def unisci(a,b):
    out=a.copy()
    for y in range(16):
        for x in range(16):
            if b.getpixel((x,y))[3] and not a.getpixel((x,y))[3]: out.putpixel((x,y),b.getpixel((x,y)))
    return out
def sposta(im,dx):
    out=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            if 0<=x-dx<16 and im.getpixel((x-dx,y))[3]: out.putpixel((x,y),im.getpixel((x-dx,y)))
    return out
# quarzo rosa: grappolo largo e basso
q=tinge('amethyst_cluster',*GEMME['quarzo_rosa']); q=deforma(q,1.22,0.92); q.save('U_quarzo_rosa_cluster.png')
for st,k in (('large',0.82),('medium',0.68),('small',0.54)): deforma(q,k,k).save(f'U_quarzo_rosa_{st}.png')
# citrino: corona fitta (grappolo + copia specchiata più bassa e spostata)
c=tinge('amethyst_cluster',*GEMME['citrino']); dietro=sposta(deforma(c.transpose(Image.FLIP_LEFT_RIGHT),0.9,0.78),0)
dl=sposta(deforma(c,0.62,0.62),-4); dr=sposta(deforma(c,0.62,0.62),4)
cit=unisci(c,unisci(dl,dr)); cit.save('U_citrino_cluster.png')
for st,k in (('large',0.82),('medium',0.68),('small',0.54)): deforma(cit,k,k).save(f'U_citrino_{st}.png')
# blocco citrino: taglio princess (quadrato con 4 facce a piramide), come il rombo dello zaffiro
def princess():
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            cx,cy=x-7.5,y-7.5; m=max(abs(cx),abs(cy))
            if m>7.0: v=2
            elif m>6.0: v=1
            else:
                if abs(cy)>=abs(cx): v=7 if cy<0 else 3
                else: v=5 if cx<0 else 4
                if m<2.2: v=6
                if abs(abs(cx)-abs(cy))<0.6 and m>2.2: v=v-1 if v>3 else v
                if -5<cx<-2 and -6<cy<-3 and abs(cy)>abs(cx): v=8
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

b=da_toni(princess(),tinge('amethyst_block',*GEMME['citrino']),5); b.save('U_citrino_block.png')
def cavita(im):
    im=im.copy(); P=sorted([im.getpixel((x,y))[:3] for y in range(16) for x in range(16)],key=lum)
    for (x,y) in ((3,3),(11,4),(6,9),(12,11),(2,12)):
        for (a,bb,k) in ((0,0,0),(1,0,0),(0,1,0),(1,1,3),(-1,0,10),(0,-1,10)):
            if 0<=x+a<16 and 0<=y+bb<16: im.putpixel((x+a,y+bb),P[k]+(255,))
    return im
cavita(b).save('U_citrino_budding.png')
import shutil
for g in ('zaffiro',):
    for f in ('block','budding','small','medium','large','cluster'): shutil.copy(f'N_{g}_{f}.png',f'U_{g}_{f}.png')
for f in ('block','budding'): shutil.copy(f'N_quarzo_rosa_{f}.png',f'U_quarzo_rosa_{f}.png')
