exec(open('tappeti4.py').read().split("POS={")[0])
# rosso come il primo (texture vanilla del blocco di fungo rosso), ma ogni cappello prende un pezzo diverso della texture,
# così i puntini bianchi finiscono in posti diversi invece che sempre in basso a sinistra
GR=[(1,1),(13,8),(4,4),(5,13),(10,5),(4,1),(8,10)]
PI=[(4,2),(11,8),(6,13),(2,4),(13,6),(8,11)]
n=[0]
def rosso(x,z,g):
    o=(GR if g else PI)[n[0]%(len(GR) if g else len(PI))]; n[0]+=1; h=2 if g else 1; c=1 if g else 0.5
    return [cubo2([x,0,z],[x+1,h,z+1],"#gambo",o=(7,7)),cubo2([x-c,h,z-c],[x+1+c,h+1,z+1+c],"#cappello",o=o,sotto="#sotto")]
POS={1:[(2,3,True),(5,6,False)],2:[(3,11,False),(5,13,True),(1,14,False)],3:[(11,10,True),(14,13,False)],4:[(10,5,False),(13,2,True)]}
json.dump({"textures":{"cappello":"minecraft:block/red_mushroom_block","sotto":"minecraft:block/mushroom_block_inside","gambo":"minecraft:block/mushroom_stem"},
           "elements":[e for k in range(1,5) for (x,z,g) in POS[k] for e in rosso(x,z,g)]},open(Md+'rosso.json','w'))
json.dump({"grandi":GR,"piccoli":PI,"pos":POS},open('/tmp/funghi2/tappeto_rosso_v2.json','w'))
c=Image.new('RGB',(320,340),(58,54,48)); d=ImageDraw.Draw(c)
r=M.render('riccos:block/zz_prova/rosso',yaw=-30,pitch=45,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox())
s=min(290/r.size[0],290/r.size[1]); r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST)
c.paste(r,(10+(300-r.size[0])//2,10+(290-r.size[1])//2),r); d.text((10,310),'1 Red Mushroom Carpet',fill='white')
c.save('/tmp/Tappeto rosso.png'); shutil.rmtree(T); shutil.rmtree(Md)
