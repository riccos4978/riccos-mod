exec(open('mancanti.py').read().split("# ovolo buono")[0])
# cardoncello: cappello color nocciola chiaro, liscio e ricurvo verso il basso, lamelle chiare che scendono sul gambo grosso
arte([
"......dmmnd.....",
"....dmnlhlnmd...",
"...dmnlhjhlnmd..",
"..dmnnllhllnnmd.",
"..ommdmmmmmdmmo.",
"...okccccccko...",
".....kcwwck.....",
".....swwwvs.....",
".....swwwvs.....",
".....swwvvt.....",
"....swwwvvst....",
".....tsssst.....",
],{'o':(108,86,62),'d':(132,108,80),'m':(156,130,98),'n':(176,150,116),'l':(196,172,138),'h':(214,194,162),'j':(230,214,186),
   'k':(196,184,158),'c':(224,214,192),'w':(242,238,228),'v':(226,220,208),'s':(206,198,182),'t':(182,174,158)},'cardoncello')
# texture a più toni per i tappeti
rumore('t_crem_cappello',[(120,80,46),(104,68,38),(136,94,56),(92,58,32)],61,[4,3,2,1])
rumore('t_crem_cima',[(152,110,70),(140,100,62),(166,124,82)],62)
rumore('t_crem_sotto',[(214,200,176),(200,186,160)],63)
rumore('t_crem_gambo',[(238,232,218),(224,216,200),(210,202,186)],64,[3,2,1])
rumore('t_prug_cappello',[(224,214,190),(210,198,172),(236,228,208),(196,184,158)],65,[4,3,2,1])
rumore('t_prug_cima',[(240,234,218),(232,224,206)],66)
rumore('t_prug_sotto',[(220,206,184),(206,192,168)],67)
rumore('t_prug_gambo',[(236,230,216),(220,212,196),(206,198,182)],68,[3,2,1])
def cupola(x,z,g):   # gambo, cappello a cupola in due piani con la cima più chiara
    if g: return [cubo2([x,0,z],[x+1,1.5,z+1],"#gambo"),cubo2([x-1,1.5,z-1],[x+2,2.5,z+2],"#cappello",sotto="#sotto"),cubo2([x-0.5,2.5,z-0.5],[x+1.5,3,z+1.5],"#cima")]
    return [cubo2([x,0,z],[x+1,1,z+1],"#gambo"),cubo2([x-0.5,1,z-0.5],[x+1.5,1.75,z+1.5],"#cappello",sotto="#sotto"),cubo2([x,1.75,z],[x+1,2,z+1],"#cima")]
def tozzo(x,z,g):    # prugnolo: gambo grosso e corto, cappello bombato chiaro un po' storto
    if g: return [cubo2([x,0,z],[x+1.5,1,z+1.5],"#gambo"),cubo2([x-0.75,1,z-0.75],[x+2.25,2,z+2.25],"#cappello",sotto="#sotto"),cubo2([x-0.25,2,z-0.25],[x+1.75,2.5,z+1.75],"#cima")]
    return [cubo2([x,0,z],[x+1,0.75,z+1],"#gambo"),cubo2([x-0.5,0.75,z-0.5],[x+1.5,1.5,z+1.5],"#cappello",sotto="#sotto"),cubo2([x,1.5,z],[x+1,1.75,z+1],"#cima")]
POS={'crem':{1:[(3,3,True),(6,6,False)],2:[(2,12,False),(4,10,True)],3:[(11,11,True),(14,14,False)],4:[(12,2,False),(11,5,True)]},
     'prug':{1:[(2,3,True),(6,6,False)],2:[(3,11,True),(1,14,False)],3:[(12,12,True),(10,9,False)],4:[(11,3,True),(14,6,False)]}}
for t,f,tx in [('crem',cupola,{"cappello":"t_crem_cappello","cima":"t_crem_cima","sotto":"t_crem_sotto","gambo":"t_crem_gambo"}),('prug',tozzo,{"cappello":"t_prug_cappello","cima":"t_prug_cima","sotto":"t_prug_sotto","gambo":"t_prug_gambo"})]:
    json.dump({"textures":{k:f"riccos:block/zz_prova/{v}" for k,v in tx.items()},"elements":[e for k in range(1,5) for (x,z,g) in POS[t][k] for e in f(x,z,g)]},open(Md+t+'.json','w'))
json.dump(POS,open('/tmp/funghi2/resto_pos.json','w'))
voci=[('1 Ivory Mushroom (cardoncello)','cardoncello','x'),('2 Cremino Carpet','crem','m'),('3 Prugnolo Carpet','prug','m')]
c=Image.new('RGB',(3*320+20,340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,ref,k) in enumerate(voci):
    if k=='x': r=Image.open(T+ref+'.png').convert('RGBA'); r=r.crop(r.getbbox()); s=min(260/r.size[0],270/r.size[1],18)
    else: r=M.render('riccos:block/zz_prova/'+ref,yaw=-30,pitch=30,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox()); s=min(290/r.size[0],280/r.size[1])
    r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST); c.paste(r,(10+i*320+(300-r.size[0])//2,10+(290-r.size[1])//2),r); d.text((10+i*320,310),n,fill='white')
c.save('/tmp/Funghi ultimi.png'); shutil.rmtree(T); shutil.rmtree(Md)
