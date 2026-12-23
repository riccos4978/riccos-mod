exec(open('/tmp/geo/varianti.py').read().split("# Citrino A:")[0])
f=open('/tmp/geo/finale.py').read(); exec(f[f.index('def deforma('):f.index('def arrotonda(')])
def petali(spec,seed):
    sc={}
    for i,(ang,L,w,punta) in enumerate(spec):
        a=math.radians(ang); dx,dy=math.sin(a),-math.cos(a); px,py=math.cos(a),math.sin(a)
        for y in range(16):
            for x in range(16):
                vx,vy=x+0.5-8,y+0.5-15.5; al=vx*dx+vy*dy; ac=vx*px+vy*py
                if al<0: continue
                r=w/2
                if punta:      # punta a ogiva: si stringe negli ultimi pixel
                    if al>L: continue
                    hw=r if al<L-3.2 else r*((L-al)/3.2)**0.7
                    if abs(ac)>hw+0.05: continue
                else:
                    if al>L-r:
                        if (al-(L-r))**2+ac**2>r*r: continue
                    elif abs(ac)>r: continue
                u=ac/r; v=0.62 if u<-0.2 else (0.36 if u>0.35 else 0.5)
                if al>L-2.5 and u<0.2: v+=0.15
                sc[(x,y)]=max(sc.get((x,y),-9),v+grana(x,y)*0.05+i*0.003)
    return mappa(sc,Pq)
GRAP=[(-75,5.5,4,False),(75,5.5,4,False),(-50,8,4.4,False),(50,8,4.4,False),(-24,10.5,4.6,False),(24,10.5,4.6,False),(0,14,5,True)]
petali(GRAP,1).save('R_quarzo_rosa_cluster.png')
petali([(-55,6,4,False),(55,6,4,False),(-26,8.5,4.4,False),(26,8.5,4.4,False),(0,11.5,4.8,True)],2).save('R_quarzo_rosa_large.png')
petali([(-40,6,4,False),(40,6,4,False),(0,9,4.6,True)],3).save('R_quarzo_rosa_medium.png')
petali([(-30,5,3.8,False),(30,5,3.8,False),(0,7,4.2,True)],4).save('R_quarzo_rosa_small.png')
