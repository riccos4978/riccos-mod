import json, math
from PIL import Image, ImageDraw
T="/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/"
M=json.load(open('/home/claude/riccos-mod/src/main/resources/assets/riccos/models/block/campfire/template_campfire.json'))
tex={'#log_1':Image.open(T+'campfire/oak_campfire_log_1.png').convert('RGBA'),'#log_2':Image.open(T+'campfire/oak_campfire_log_2.png').convert('RGBA'),
     '#campfire_ember':Image.open(T+'campfire/amber_campfire_ember.png').convert('RGBA').crop((0,0,16,16)),'#campfire_ash':Image.open(T+'campfire/campfire_ash.png').convert('RGBA'),
     '#fire':Image.open(T+'ambra/amber_campfire_fire.png').convert('RGBA').crop((0,0,16,16))}
yaw=math.radians(-35); pitch=math.radians(24)
def proj(p):
    x,y,z=p[0]-8,p[1],p[2]-8
    x2=x*math.cos(yaw)-z*math.sin(yaw); z2=x*math.sin(yaw)+z*math.cos(yaw)
    y2=y*math.cos(pitch)-z2*math.sin(pitch); z3=y*math.sin(pitch)+z2*math.cos(pitch)
    return x2,y2,z3
def faccia(f,t,n):
    x0,y0,z0=f; x1,y1,z1=t
    # angoli in ordine (alto-sinistra, alto-destra, basso-destra, basso-sinistra) come vista da fuori, per la uv
    if n=='north': return [(x1,y1,z0),(x0,y1,z0),(x0,y0,z0),(x1,y0,z0)]
    if n=='south': return [(x0,y1,z1),(x1,y1,z1),(x1,y0,z1),(x0,y0,z1)]
    if n=='west':  return [(x0,y1,z0),(x0,y1,z1),(x0,y0,z1),(x0,y0,z0)]
    if n=='east':  return [(x1,y1,z1),(x1,y1,z0),(x1,y0,z0),(x1,y0,z1)]
    if n=='up':    return [(x0,y1,z0),(x1,y1,z0),(x1,y1,z1),(x0,y1,z1)]
    if n=='down':  return [(x0,y0,z1),(x1,y0,z1),(x1,y0,z0),(x0,y0,z0)]
luce={'up':1.0,'north':0.8,'south':0.8,'east':0.6,'west':0.6,'down':0.5}
quads=[]
for e in M['elements']:
    for n,fc in e['faces'].items():
        c=faccia(e['from'],e['to'],n); u0,v0,u1,v1=fc.get('uv',[0,0,16,16]); tx=tex[fc['texture']]
        nu=max(1,int(abs(u1-u0))); nv=max(1,int(abs(v1-v0)))
        for i in range(nu):
            for j in range(nv):
                a,b=i/nu,(i+1)/nu; cc,dd=j/nv,(j+1)/nv
                def P(s,t):
                    top=[c[0][k]+(c[1][k]-c[0][k])*s for k in range(3)]; bot=[c[3][k]+(c[2][k]-c[3][k])*s for k in range(3)]
                    return [top[k]+(bot[k]-top[k])*t for k in range(3)]
                pts=[P(a,cc),P(b,cc),P(b,dd),P(a,dd)]
                uu=u0+(u1-u0)*(i+0.5)/nu; vv=v0+(v1-v0)*(j+0.5)/nv
                px=tx.getpixel((min(15,max(0,int(uu))),min(tx.size[1]-1,max(0,int(vv)))))
                if px[3]<20: continue
                f=1.0 if fc['texture']=='#fire' or fc['texture']=='#campfire_ember' else luce[n]
                col=tuple(int(px[k]*f) for k in range(3))
                pp=[proj(q) for q in pts]; depth=sum(q[2] for q in pp)/4
                quads.append((depth,pp,col))
def render(S=40,W=48,H=40,ox=24,oy=31):
    im=Image.new('RGBA',(W*S,H*S),(0,0,0,0)); d=ImageDraw.Draw(im)
    for depth,pp,col in sorted(quads,key=lambda q:q[0]):
        d.polygon([((ox+q[0])*S,(oy-q[1])*S) for q in pp],fill=col+(255,))
    return im
if __name__=='__main__':
    r=render(); r.resize((48*6,40*6),Image.BOX).save('/tmp/q3/falo3d.png')
