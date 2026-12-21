import json, os, shutil, sys, random
sys.path.insert(0,'/tmp/q7'); import modello3d as M
from PIL import Image, ImageDraw
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
T=R+'textures/block/zz_prova/'; Md=R+'models/block/zz_prova/'; os.makedirs(T,exist_ok=True); os.makedirs(Md,exist_ok=True)
def rumore(nome,cols,seed,pesi=None):
    random.seed(seed); im=Image.new('RGBA',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16): p[x,y]=random.choices(cols,weights=pesi)[0]+(255,)
    im.save(T+nome+'.png'); shutil.copy(T+nome+'.png','/tmp/funghi2/'+nome+'.png')
rumore('t_porcino_cappello',[(132,82,44),(116,70,36),(150,98,56),(100,58,30)],1,[4,3,2,1])
rumore('t_porcino_sotto',[(204,190,128),(190,174,112)],2)
rumore('t_porcino_gambo',[(230,222,198),(214,204,176),(240,234,214)],3)
rumore('t_coprino_cappello',[(222,218,208),(204,198,188),(184,178,170)],4,[4,3,2])
rumore('t_coprino_bordo',[(92,86,86),(70,66,68),(110,104,102)],5)
rumore('t_coprino_gambo',[(240,238,232),(226,222,214)],6)
rumore('t_anello_cappello',[(198,160,112),(182,144,98),(212,178,132),(166,128,86)],7,[4,3,2,1])
rumore('t_anello_cima',[(222,192,148),(210,178,134)],8)
rumore('t_anello_gambo',[(226,210,178),(212,194,160)],9)
def cubo(a,b,tex,sopra=None,sotto=None):
    w=max(1,b[0]-a[0]); d=max(1,b[2]-a[2]); h=max(1,b[1]-a[1])
    f={k:{"uv":[2,2,2+w,2+h],"texture":tex} for k in ("north","south","east","west")}
    f["up"]={"uv":[2,2,2+w,2+d],"texture":sopra or tex}; f["down"]={"uv":[4,4,4+w,4+d],"texture":sotto or tex}
    return {"from":a,"to":b,"faces":f}
def porcino(x,z,g):   # gambo grosso panciuto, cappello largo a cupola
    s=2 if g else 1; h=2 if g else 1
    el=[cubo([x,0,z],[x+s,h,z+s],"#gambo")]
    c=1 if g else 0.5
    el.append(cubo([x-c,h,z-c],[x+s+c,h+1,z+s+c],"#cappello",sotto="#sotto"))
    if g: el.append(cubo([x,h+1,z],[x+s,h+1.5,z+s],"#cappello"))
    return el
def coprino(x,z,g):   # campana alta che si stringe in cima, bordo scuro sotto
    h=1
    el=[cubo([x,0,z],[x+1,h,z+1],"#gambo")]
    if g:
        el+= [cubo([x-0.5,h,z-0.5],[x+1.5,h+1,z+1.5],"#bordo",sopra="#cappello"),cubo([x-0.5,h+1,z-0.5],[x+1.5,h+2,z+1.5],"#cappello"),cubo([x,h+2,z],[x+1,h+3,z+1],"#cappello")]
    else:
        el+= [cubo([x-0.5,h,z-0.5],[x+1.5,h+1,z+1.5],"#bordo",sopra="#cappello"),cubo([x,h+1,z],[x+1,h+2,z+1],"#cappello")]
    return el
def anello(x,z,g):    # gambo sottile e alto, cappellino a cupola con la cima più chiara
    h=3 if g else 2
    return [cubo([x,0,z],[x+1,h,z+1],"#gambo"),cubo([x-0.5,h,z-0.5],[x+1.5,h+0.5,z+1.5],"#cappello"),cubo([x,h+0.5,z],[x+1,h+1,z+1],"#cima")]
# posizioni diverse per ogni tipo, così non sembrano tutti uguali
POS={'porcino':{1:[(2,2,True),(6,5,False)],2:[(2,11,False),(4,13,True)],3:[(10,10,True),(14,13,False)],4:[(11,3,False),(13,6,True)]},
     'coprino':{1:[(3,3,True),(5,6,False),(1,6,False)],2:[(3,12,True),(6,14,False)],3:[(11,11,False),(13,13,True),(10,14,False)],4:[(12,3,True),(10,6,False)]},
     # un arco di funghetti: a 4 quarti fanno un cerchio delle fate
     'anello':{1:[(3,5,True),(5,3,False),(7,2,True)],2:[(2,8,False),(3,11,True),(5,13,False)],3:[(8,14,True),(11,13,False),(13,11,True)],4:[(14,8,False),(13,5,True),(11,3,False)]}}
FUN={'porcino':porcino,'coprino':coprino,'anello':anello}
TEX={'porcino':{"cappello":"t_porcino_cappello","sotto":"t_porcino_sotto","gambo":"t_porcino_gambo"},
     'coprino':{"cappello":"t_coprino_cappello","bordo":"t_coprino_bordo","gambo":"t_coprino_gambo"},
     'anello':{"cappello":"t_anello_cappello","cima":"t_anello_cima","gambo":"t_anello_gambo"}}
for t in FUN:
    tx={k:f"riccos:block/zz_prova/{v}" for k,v in TEX[t].items()}
    json.dump({"textures":tx,"elements":[e for k in range(1,5) for (x,z,g) in POS[t][k] for e in FUN[t](x,z,g)]},open(Md+t+'.json','w'))
json.dump({'POS':POS},open('/tmp/funghi2/tappeti2_pos.json','w'))
nomi=[('4 Porcini Carpet','porcino'),('5 Ink Cap Carpet','coprino'),('6 Fairy Ring','anello')]
c=Image.new('RGB',(3*320+20,340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,t) in enumerate(nomi):
    r=M.render('riccos:block/zz_prova/'+t,yaw=-30,pitch=35,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox())
    s=min(290/r.size[0],290/r.size[1]); r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST)
    c.paste(r,(10+i*320+(300-r.size[0])//2,10+(290-r.size[1])//2),r); d.text((10+i*320,310),n,fill='white')
c.save('/tmp/Funghi a tappeto.png'); shutil.rmtree(T); shutil.rmtree(Md)
