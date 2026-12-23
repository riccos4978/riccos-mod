from PIL import Image
import math, random
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
def frammento(L,w,punta_a,punta_b,ang,arrotondato=False):
    a=math.radians(ang); dx,dy=math.cos(a),-math.sin(a); px,py=-dy,dx
    cx,cy=7.5,8.5; sc={}
    for y in range(16):
        for x in range(16):
            vx,vy=x+0.5-cx-0.5,y+0.5-cy; al=vx*dx+vy*dy; ac=vx*px+vy*py
            if abs(al)>L/2: continue
            t=al+L/2   # 0..L dal fondo alla cima
            hw=w/2
            if t>L-punta_a: hw*=(L-t)/punta_a
            if t<punta_b:
                hw*= (math.sqrt(max(0,1-((punta_b-t)/punta_b)**2)) if arrotondato else t/punta_b)
            if abs(ac)>hw+0.05: continue
            u=ac/(w/2)
            v=0.7 if u<-0.25 else (0.35 if u>0.3 else 0.52)
            if t>L-punta_a: v+=0.12
            if abs(ac)>hw-0.8: v-=0.25      # bordo
            if -0.55<u<-0.25 and L*0.25<t<L*0.8: v=0.95   # spigolo di luce
            sc[(x,y)]=v+random.Random(x*31+y).uniform(-0.04,0.04)
    return sc
def colora(sc,ref):
    r=Image.open(ref).convert('RGBA'); P=sorted([r.getpixel((x,y))[:3] for y in range(16) for x in range(16) if r.getpixel((x,y))[3]],key=lum)
    out=Image.new('RGBA',(16,16))
    for i,p in enumerate(sorted(sc,key=lambda p:sc[p])): out.putpixel(p,P[min(len(P)-1,int(i/len(sc)*len(P)))]+(255,))
    return out
colora(frammento(16,5.6,4.5,4.5,45),'R_zaffiro_cluster.png').save('R_zaffiro_shard.png')
colora(frammento(13,7.4,4.6,2.6,45),'R_citrino_cluster.png').save('R_citrino_shard.png')
colora(frammento(15,7.0,4.6,5,45,arrotondato=True),'R_quarzo_rosa_cluster.png').save('R_quarzo_rosa_shard.png')
