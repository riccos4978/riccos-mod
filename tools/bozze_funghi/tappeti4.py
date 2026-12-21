exec(open('tappeti2.py').read().split("# posizioni diverse")[0])
import random as rr
# rosso: texture con i puntini bianchi sparsi un po' ovunque (rosso vanilla con puntini ridistribuiti)
rr.seed(21); im=Image.new('RGBA',(16,16)); p=im.load()
for y in range(16):
    for x in range(16): p[x,y]=rr.choice([(198,30,30),(176,22,24),(214,44,40)])+(255,)
for (x,y) in [(x,y) for y in range(16) for x in range(16) if (x*7+y*3)%5==0 and (x+2*y)%3!=1]:
    p[x,y]=(236,232,226,255)
im.save(T+'t_rosso_cappello.png'); im.save('/tmp/funghi2/t_rosso_cappello.png')
rumore('t_rosso_sotto',[(220,206,190),(204,190,174)],22)
rumore('t_rosso_gambo',[(222,214,200),(206,198,184)],23)
rumore('t_micena_cappello',[(150,132,112),(128,112,94),(170,152,130),(110,96,80)],24,[4,3,2,1])
rumore('t_micena_gambo',[(206,196,180),(190,180,164)],25)
rumore('t_mazza_cappello',[(222,208,178),(214,198,166),(120,84,52),(96,66,40)],26,[5,4,2,1])
rumore('t_mazza_centro',[(104,70,42),(88,58,34)],27)
rumore('t_mazza_gambo',[(206,190,160),(150,120,90),(190,172,140)],28,[3,1,2])
rumore('t_grappolo_cappello',[(240,238,230),(228,224,214),(214,210,200)],29)
rumore('t_grappolo_gambo',[(216,210,196),(200,194,180)],30)
def cubo2(a,b,tex,o=(2,2),sopra=None,sotto=None):
    w=max(1,b[0]-a[0]); d=max(1,b[2]-a[2]); h=max(1,b[1]-a[1]); u,v=o
    f={k:{"uv":[u,v,u+w,v+h],"texture":tex} for k in ("north","south","east","west")}
    f["up"]={"uv":[u,v,u+w,v+d],"texture":sopra or tex}; f["down"]={"uv":[4,4,4+w,4+d],"texture":sotto or tex}
    return {"from":a,"to":b,"faces":f}
n_r=[0]
def rosso(x,z,g):
    n_r[0]+=1; o=[(1,1),(9,1),(3,8),(10,10),(6,4),(1,12),(12,5),(7,12),(4,2),(11,13)][n_r[0]%10]
    h=2 if g else 1; c=1 if g else 0.5
    return [cubo2([x,0,z],[x+1,h,z+1],"#gambo"),cubo2([x-c,h,z-c],[x+1+c,h+1,z+1+c],"#cappello",o=o,sotto="#sotto")]
def micena(x,z,g):   # gambo sottilissimo, cappellino a cono
    h=3 if g else 2
    return [cubo2([x+0.25,0,z+0.25],[x+0.75,h,z+0.75],"#gambo"),cubo2([x-0.25,h,z-0.25],[x+1.25,h+0.5,z+1.25],"#cappello"),cubo2([x+0.25,h+0.5,z+0.25],[x+0.75,h+1,z+0.75],"#cappello")]
def mazza(x,z,g):    # gambo alto, cappello largo piatto a scaglie col centro scuro
    if not g: return [cubo2([x,0,z],[x+1,2,z+1],"#gambo"),cubo2([x-0.5,2,z-0.5],[x+1.5,3,z+1.5],"#cappello"),cubo2([x,3,z],[x+1,3.5,z+1],"#centro")]
    return [cubo2([x,0,z],[x+1,5,z+1],"#gambo"),cubo2([x-1.5,5,z-1.5],[x+2.5,5.5,z+2.5],"#cappello"),cubo2([x-0.5,5.5,z-0.5],[x+1.5,6,z+1.5],"#cappello"),cubo2([x,6,z],[x+1,6.5,z+1],"#centro")]
def grappolo(x,z,g):  # tanti puntini bianchi attaccati, quasi senza gambo
    el=[]
    for dx,dz,s in ([(0,0,1),(1,0,0.5),(0,1,0.5),(1,1,1),(-0.5,0.5,0.5),(0.5,-0.5,0.5)] if g else [(0,0,0.5),(0.5,0.5,1),(1,0,0.5)]):
        X,Z=x+dx,z+dz; el.append(cubo2([X,0,Z],[X+0.5,0.5,Z+0.5],"#gambo")); el.append(cubo2([X-s/4,0.5,Z-s/4],[X+0.5+s/4,0.5+s/2+0.25,Z+0.5+s/4],"#cappello"))
    return el
POS={'rosso':{1:[(2,3,True),(5,6,False)],2:[(3,11,False),(5,13,True),(1,14,False)],3:[(11,10,True),(14,13,False)],4:[(10,5,False),(13,2,True)]},
     'micena':{1:[(2,2,True),(4,5,False),(6,2,True),(1,6,False)],2:[(2,10,True),(5,12,False),(3,14,True),(6,9,False)],3:[(10,10,False),(12,12,True),(14,10,False),(11,14,True)],4:[(10,2,True),(13,4,False),(11,6,True),(14,1,False)]},
     'mazza':{1:[(4,4,True)],2:[(3,12,False),(6,14,False)],3:[(12,12,True)],4:[(11,3,False),(14,6,False)]},
     'grappolo':{1:[(2,2,True),(5,5,False)],2:[(2,11,False),(4,13,True)],3:[(11,11,True),(14,9,False)],4:[(11,3,False),(13,5,True)]}}
FUN={'rosso':rosso,'micena':micena,'mazza':mazza,'grappolo':grappolo}
TEX={'rosso':{"cappello":"t_rosso_cappello","sotto":"t_rosso_sotto","gambo":"t_rosso_gambo"},
     'micena':{"cappello":"t_micena_cappello","gambo":"t_micena_gambo"},
     'mazza':{"cappello":"t_mazza_cappello","centro":"t_mazza_centro","gambo":"t_mazza_gambo"},
     'grappolo':{"cappello":"t_grappolo_cappello","gambo":"t_grappolo_gambo"}}
for t in FUN:
    n_r[0]=0
    tx={k:f"riccos:block/zz_prova/{v}" for k,v in TEX[t].items()}
    json.dump({"textures":tx,"elements":[e for k in range(1,5) for (x,z,g) in POS[t][k] for e in FUN[t](x,z,g)]},open(Md+t+'.json','w'))
    json.dump({"textures":TEX[t],"pos":POS[t]},open(f'/tmp/funghi2/tappeto_{t}.json','w'))
nomi=[('1 Red Mushroom Carpet (puntini sparsi)','rosso'),('7 Bonnet Carpet (micene)','micena'),('8 Parasol Carpet (mazza di tamburo)','mazza'),('9 White Cluster Carpet','grappolo')]
c=Image.new('RGB',(4*300+20,340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,t) in enumerate(nomi):
    r=M.render('riccos:block/zz_prova/'+t,yaw=-30,pitch=35,S=60,W=60,H=48,ox=30,oy=36); r=r.crop(r.getbbox())
    s=min(280/r.size[0],290/r.size[1]); r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST)
    c.paste(r,(10+i*300+(280-r.size[0])//2,10+(290-r.size[1])//2),r); d.text((10+i*300,310),n,fill='white')
c.save('/tmp/Funghi a tappeto 3.png'); shutil.rmtree(T); shutil.rmtree(Md)
