exec(open('tappeti2.py').read().split("# posizioni diverse")[0])
rumore('t_chiodino_cappello',[(196,140,58),(178,120,46),(212,160,76),(160,104,40)],11,[4,3,2,1])
rumore('t_chiodino_centro',[(132,86,36),(116,74,30)],12)
rumore('t_chiodino_gambo',[(214,190,138),(198,172,120)],13)
rumore('t_spugnola_cappello',[(150,118,74),(96,70,42),(176,144,96),(80,58,34)],14,[3,3,2,2])
rumore('t_spugnola_gambo',[(232,222,194),(218,206,176)],15)
def chiodino(x,z,g):   # a ciuffi: 2-3 gambi vicini, cappellini piatti col centro scuro
    el=[]
    for dx,dz,h in ([(0,0,3),(1,1,2),(-1,1,2)] if g else [(0,0,2),(1,0,1)]):
        X,Z=x+dx,z+dz
        el.append(cubo([X,0,Z],[X+1,h,Z+1],"#gambo"))
        el.append(cubo([X-0.5,h,Z-0.5],[X+1.5,h+0.5,Z+1.5],"#cappello"))
        el.append(cubo([X,h+0.5,Z],[X+1,h+0.75,Z+1],"#centro"))
    return el
def spugnola(x,z,g):   # cappello a cono alveolato, più alto che largo
    if g: return [cubo([x,0,z],[x+1,1,z+1],"#gambo"),cubo([x-0.5,1,z-0.5],[x+1.5,3,z+1.5],"#cappello"),cubo([x,3,z],[x+1,4,z+1],"#cappello")]
    return [cubo([x,0,z],[x+1,1,z+1],"#gambo"),cubo([x,1,z],[x+1,3,z+1],"#cappello")]
# porcini più distanziati
POS={'porcino':{1:[(2,2,True),(6,6,False)],2:[(1,13,False),(4,10,True)],3:[(10,11,True),(14,14,False)],4:[(13,2,False),(10,5,True)]},
     'chiodino':{1:[(3,3,True)],2:[(3,11,True),(6,14,False)],3:[(12,11,True)],4:[(11,3,False),(13,6,True)]},
     'spugnola':{1:[(2,3,True),(6,6,False)],2:[(4,11,True),(1,14,False)],3:[(11,12,False),(13,10,True)],4:[(10,3,True),(14,5,False)]}}
FUN={'porcino':porcino,'chiodino':chiodino,'spugnola':spugnola}
TEX={'porcino':{"cappello":"t_porcino_cappello","sotto":"t_porcino_sotto","gambo":"t_porcino_gambo"},
     'chiodino':{"cappello":"t_chiodino_cappello","centro":"t_chiodino_centro","gambo":"t_chiodino_gambo"},
     'spugnola':{"cappello":"t_spugnola_cappello","gambo":"t_spugnola_gambo"}}
for t in FUN:
    tx={k:f"riccos:block/zz_prova/{v}" for k,v in TEX[t].items()}
    json.dump({"textures":tx,"elements":[e for k in range(1,5) for (x,z,g) in POS[t][k] for e in FUN[t](x,z,g)]},open(Md+t+'.json','w'))
    json.dump({"textures":TEX[t],"pos":POS[t]},open(f'/tmp/funghi2/tappeto_{t}.json','w'))
# i tre già approvati, per vederli tutti insieme
for f in os.listdir('/tmp/funghi/bozza/textures'): shutil.copy('/tmp/funghi/bozza/textures/'+f,R+'textures/block/'+f)
shutil.copytree('/tmp/funghi/bozza/models/funghetti',R+'models/block/funghetti')
nomi=[('1 Red Mushroom Carpet','riccos:block/funghetti/rossi_tutti'),('2 Brown Mushroom Carpet','riccos:block/funghetti/marroni_tutti'),('3 Chanterelle Carpet','riccos:block/funghetti/gallinacci_tutti'),
      ('4 Porcini Carpet','riccos:block/zz_prova/porcino'),('5 Honey Mushroom Carpet','riccos:block/zz_prova/chiodino'),('6 Morel Carpet','riccos:block/zz_prova/spugnola')]
c=Image.new('RGB',(3*320+20,2*340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,ref) in enumerate(nomi):
    cx,cy=10+(i%3)*320,(i//3)*340
    r=M.render(ref,yaw=-30,pitch=35,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox())
    s=min(290/r.size[0],280/r.size[1]); r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST)
    c.paste(r,(cx+(300-r.size[0])//2,cy+10+(280-r.size[1])//2),r); d.text((cx,cy+305),n,fill='white')
c.save('/tmp/Funghi a tappeto 2.png')
shutil.rmtree(T); shutil.rmtree(Md); shutil.rmtree(R+'models/block/funghetti')
for f in os.listdir('/tmp/funghi/bozza/textures'): os.remove(R+'textures/block/'+f)
