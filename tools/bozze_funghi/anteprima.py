import sys, json, os, shutil
sys.path.insert(0,'/tmp/q7'); sys.path.insert(0,'/tmp/giganti'); import modello3d as M; import forme as F
from PIL import Image, ImageDraw
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
Md=R+'models/block/zz_giganti/'; os.makedirs(Md,exist_ok=True)
def modello(blocchi,cap,inside):
    S=1.6; el=[]
    cappi={(x,y,z) for x,y,z,k in blocchi if k=='cap'}; tutti={(x,y,z) for x,y,z,k in blocchi}
    for x,y,z,k in blocchi:
        o=[8+x*S-S/2,y*S,8+z*S-S/2]; e=[o[0]+S,o[1]+S,o[2]+S]
        t="#cap" if k=='cap' else "#gambo"
        f={}
        for d,(dx,dy,dz) in {'north':(0,0,-1),'south':(0,0,1),'east':(1,0,0),'west':(-1,0,0),'up':(0,1,0),'down':(0,-1,0)}.items():
            if (x+dx,y+dy,z+dz) in tutti: continue
            tt=t
            if k=='cap' and d=='down': tt="#inside"
            f[d]={"uv":[0,0,16,16],"texture":tt}
        if f: el.append({"from":o,"to":e,"faces":f})
    return {"textures":{"cap":cap,"inside":inside,"gambo":"minecraft:block/mushroom_stem"},"elements":el}
voci=[('1 Giant Porcini',F.porcino(),'porcini'),('2 Giant Green Russula',F.colombina(),'green_russula'),('3 Giant Saffron Milk Cap',F.sanguinello(),'saffron_milk_cap'),('4 Giant Chanterelle',F.gallinaccio(),'chanterelle')]
c=Image.new('RGB',(4*300+20,360),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,b,k) in enumerate(voci):
    json.dump(modello(b,f"riccos:block/{k}_block",f"riccos:block/{k}_block_inside"),open(Md+k+'.json','w'))
    r=M.render('riccos:block/zz_giganti/'+k,yaw=-35,pitch=22,S=40,W=80,H=80,ox=40,oy=62); r=r.crop(r.getbbox())
    s=min(280/r.size[0],310/r.size[1]); r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST)
    c.paste(r,(10+i*300+(280-r.size[0])//2,10+(310-r.size[1])//2),r); d.text((10+i*300,330),n,fill='white')
c.save('/tmp/Funghi giganti.png'); shutil.rmtree(Md)
