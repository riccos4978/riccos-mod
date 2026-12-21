exec(open('mancanti.py').read().split("# ovolo buono")[0])
# colombina verde: cappello largo a cupola schiacciata verde-grigio con chiazze più chiare, lamelle bianche, gambo bianco grosso
arte([
".....dmmmmmd....",
"...dmllhllmlmd..",
"..dmlhllmlllmmd.",
"..ommmmmmmmmmmo.",
"...cccccccccc...",
".....wwwwws.....",
".....wwwwws.....",
".....wwwwws.....",
".....wwwwss.....",
"....swwwwsss....",
".....sssss......",
],{'o':(70,92,58),'d':(92,118,76),'m':(116,142,96),'l':(140,164,118),'h':(166,186,144),'c':(226,224,206),'w':(242,240,230),'s':(214,210,196)},'colombina')
# trombetta dei morti: imbuto nero-grigio, bordo largo e ondulato, gambo cavo che si stringe
arte([
"..d.ddmmdd..d...",
"..dmlhmmlhmmd...",
"...dmmkkkmmd....",
"....dmkkkmd.....",
".....dmkmd......",
".....dmmmd......",
"......dmd.......",
"......dmd.......",
"......dmmd......",
"......ddd.......",
],{'d':(34,32,36),'m':(62,58,64),'l':(92,88,94),'h':(118,114,120),'k':(20,18,22)},'trombetta')
rumore('t_piop_cappello',[(124,84,52),(108,70,42),(140,100,64)],51,[3,2,2])
rumore('t_piop_bordo',[(184,150,108),(170,136,96)],52)
rumore('t_piop_gambo',[(226,214,190),(212,198,172)],53)
rumore('t_stecc_cappello',[(236,190,132),(226,176,118),(244,204,150),(214,164,106)],54,[4,3,2,1])
rumore('t_stecc_sotto',[(242,214,170),(232,200,154)],55)
rumore('t_stecc_gambo',[(240,224,196),(230,212,182)],56)
def pioppino(x,z,g):  # ciuffo di 3-4 funghetti fitti: gambi alti chiari, cappellini marroni a cupola col bordo chiaro
    el=[]
    for dx,dz,h in ([(0,0,3),(1,0.5,2),(-0.5,1,2.5),(0.5,1.5,1.5)] if g else [(0,0,2),(1,0.5,1.5)]):
        X,Z=x+dx,z+dz
        el+=[cubo2([X,0,Z],[X+0.5,h,Z+0.5],"#gambo"),cubo2([X-0.5,h,Z-0.5],[X+1,h+0.5,Z+1],"#bordo"),cubo2([X-0.25,h+0.5,Z-0.25],[X+0.75,h+0.75,Z+0.75],"#cappello")]
    return el
def steccherino(x,z,g):  # cappello irregolare piatto e spostato rispetto al gambo, gambo corto e grosso
    if g: return [cubo2([x,0,z],[x+1,1,z+1],"#gambo"),cubo2([x-1,1,z-0.5],[x+2.5,1.5,z+1.5],"#cappello",sotto="#sotto"),cubo2([x-0.5,1,z+1.5],[x+1.5,1.5,z+2.5],"#cappello",sotto="#sotto")]
    return [cubo2([x,0,z],[x+1,0.5,z+1],"#gambo"),cubo2([x-0.5,0.5,z-0.5],[x+1.75,1,z+1.25],"#cappello",sotto="#sotto")]
POS={'piop':{1:[(3,3,True)],2:[(3,11,True)],3:[(12,12,False),(10,9,False)],4:[(11,4,True)]},
     'stecc':{1:[(3,3,True),(6,7,False)],2:[(2,12,False),(4,10,True)],3:[(11,11,True),(14,14,False)],4:[(11,3,False),(12,6,True)]}}
json.dump({"textures":{k:f"riccos:block/zz_prova/{v}" for k,v in {"cappello":"t_piop_cappello","bordo":"t_piop_bordo","gambo":"t_piop_gambo"}.items()},
           "elements":[e for k in range(1,5) for (x,z,g) in POS['piop'][k] for e in pioppino(x,z,g)]},open(Md+'piop.json','w'))
json.dump({"textures":{k:f"riccos:block/zz_prova/{v}" for k,v in {"cappello":"t_stecc_cappello","sotto":"t_stecc_sotto","gambo":"t_stecc_gambo"}.items()},
           "elements":[e for k in range(1,5) for (x,z,g) in POS['stecc'][k] for e in steccherino(x,z,g)]},open(Md+'stecc.json','w'))
json.dump(POS,open('/tmp/funghi2/tabella_pos.json','w'))
voci=[('1 Green Russula (colombina verde)','colombina','x'),('2 Black Trumpet (trombetta dei morti)','trombetta','x'),('3 Poplar Mushroom Carpet (pioppini)','piop','m'),('4 Golden Tooth Carpet (steccherino)','stecc','m')]
c=Image.new('RGB',(4*300+20,340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,ref,k) in enumerate(voci):
    if k=='x': r=Image.open(T+ref+'.png').convert('RGBA'); r=r.crop(r.getbbox()); s=min(260/r.size[0],270/r.size[1],18)
    else: r=M.render('riccos:block/zz_prova/'+ref,yaw=-30,pitch=30,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox()); s=min(280/r.size[0],280/r.size[1])
    r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST); c.paste(r,(10+i*300+(280-r.size[0])//2,10+(290-r.size[1])//2),r); d.text((10+i*300,310),n,fill='white')
c.save('/tmp/Funghi dalla tabella.png'); shutil.rmtree(T); shutil.rmtree(Md)
