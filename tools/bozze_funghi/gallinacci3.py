exec(open('tappeti4.py').read().split("POS={")[0])
rumore('t_gall_cappello',[(242,176,62),(232,160,50),(248,192,84),(220,146,42)],31,[4,3,2,1])
rumore('t_gall_lamelle',[(226,150,52),(210,132,40),(236,166,66)],32,[3,2,2])
rumore('t_gall_bordo',[(250,200,96),(246,188,78),(252,212,118)],34)
rumore('t_gall_centro',[(214,138,40),(200,124,34)],35)
rumore('t_gall_gambo',[(240,200,124),(230,186,108),(246,212,144)],33)
def gall(x,z,g):
    # imbuto: gambo che si allarga (lamelle), conca col centro più scuro e più basso, bordo chiaro tutto alla stessa altezza
    if g:
        return [cubo2([x,0,z],[x+1,2,z+1],"#gambo"),
            cubo2([x-0.5,2,z-0.5],[x+1.5,2.5,z+1.5],"#lamelle"),
            cubo2([x-1,2.5,z-1],[x+2,3,z+2],"#lamelle",sopra="#cappello"),
            cubo2([x-1.5,3,z-1.5],[x+2.5,3.5,z-0.5],"#lamelle",sopra="#cappello"),
            cubo2([x-1.5,3,z+1.5],[x+2.5,3.5,z+2.5],"#lamelle",sopra="#cappello"),
            cubo2([x-1.5,3,z-0.5],[x-0.5,3.5,z+1.5],"#lamelle",sopra="#cappello"),
            cubo2([x+1.5,3,z-0.5],[x+2.5,4,z+1.5],"#lamelle",sopra="#cappello")]
    return [cubo2([x,0,z],[x+1,1,z+1],"#gambo"),
            cubo2([x-0.25,1,z-0.25],[x+1.25,1.5,z+1.25],"#lamelle",sopra="#cappello"),
            cubo2([x-0.75,1.5,z-0.75],[x+1.75,2,z-0.25],"#lamelle",sopra="#cappello"),
            cubo2([x-0.75,1.5,z+1.25],[x+1.75,2,z+1.75],"#lamelle",sopra="#cappello"),
            cubo2([x-0.75,1.5,z-0.25],[x-0.25,2,z+1.25],"#lamelle",sopra="#cappello"),
            cubo2([x+1.25,1.5,z-0.25],[x+1.75,2.25,z+1.25],"#lamelle",sopra="#cappello")]
POS={1:[(3,3,True),(6,6,False)],2:[(2,12,False),(4,10,False),(5,13,True)],3:[(12,12,True),(10,14,False)],4:[(12,3,False),(11,6,True),(14,2,False)]}
json.dump({"textures":{k:f"riccos:block/zz_prova/{v}" for k,v in {"cappello":"t_gall_cappello","lamelle":"t_gall_lamelle","gambo":"t_gall_gambo"}.items()},
           "elements":[e for k in range(1,5) for (x,z,g) in POS[k] for e in gall(x,z,g)]},open(Md+'gall.json','w'))
json.dump({"pos":POS},open('/tmp/funghi2/tappeto_gallinacci_v2.json','w'))
c=Image.new('RGB',(2*320,340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(yaw,pitch) in enumerate([(-30,40),(150,25)]):
    r=M.render('riccos:block/zz_prova/gall',yaw=yaw,pitch=pitch,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox())
    s=min(290/r.size[0],290/r.size[1]); r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST)
    c.paste(r,(10+i*320+(300-r.size[0])//2,10+(290-r.size[1])//2),r)
d.text((10,310),'Chanterelle Carpet (da sopra e di lato)',fill='white')
c.save('/tmp/Tappeto gallinacci.png'); shutil.rmtree(T); shutil.rmtree(Md)
