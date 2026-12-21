exec(open('tappeti4.py').read().split("POS={")[0])
def arte(rows,P,nome):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); p=im.load(); off=16-len(rows)
    for y,r in enumerate(rows):
        for x,c in enumerate(r):
            if c!='.': p[x,y+off]=P[c]+(255,)
    im.save(T+nome+'.png'); im.save('/tmp/funghi2/'+nome+'.png')
# ovolo buono: cappello arancio, gambo giallo, uovo bianco (volva) alla base
arte([
".....dmmmmd.....",
"...dmllhhllmd...",
"..dmllllllllmd..",
"..oddmmmmmmddo..",
"....kyyyyyyk....",
"......yzyy......",
"......yyzy......",
".....yyzyy......",
"....wwyyzyw.....",
"....swwwwwws....",
".....sssss......",
],{'o':(150,58,10),'d':(196,84,14),'m':(226,112,22),'l':(240,138,34),'h':(250,166,60),'k':(232,196,60),'y':(240,210,80),'z':(222,186,58),'w':(240,238,228),'s':(206,202,190)},'ovolo')
# mazza di tamburo: gambo alto e sottile con l'anello, cappello largo a scaglie
arte([
"......dddd......",
"...cdkccckdc....",
"..ccckcckcccc...",
".ccccccccccccc..",
".oggggggggggo...",
".......ss.......",
".......ss.......",
"......rrrr......",
".......sb.......",
".......sb.......",
".......sb.......",
"......ssbb......",
],{'d':(96,64,40),'k':(120,84,54),'c':(224,210,180),'o':(178,162,132),'g':(206,194,168),'s':(214,198,166),'b':(150,120,90),'r':(232,224,206)},'mazza')
# texture per i due tappeti
rumore('t_prat_cappello',[(240,236,226),(228,222,210),(214,208,196)],41,[4,3,2])
rumore('t_prat_sotto',[(176,112,100),(150,92,82),(196,134,120)],42)
rumore('t_prat_gambo',[(236,232,222),(222,216,204)],43)
for nome,cols,sd in [('t_rus_rosso',[(198,52,52),(182,40,44),(214,74,66)],44),('t_rus_viola',[(140,72,120),(124,60,106),(160,90,138)],45),('t_rus_verde',[(126,150,92),(110,134,78),(144,166,108)],46),('t_rus_giallo',[(222,190,82),(206,174,66),(234,206,104)],47)]:
    rumore(nome,cols,sd)
rumore('t_rus_sotto',[(236,230,214),(224,218,200)],48)
rumore('t_rus_gambo',[(242,240,234),(228,226,218)],49)
def prataiolo(x,z,g):   # cupola bianca, lamelle rosa-marroni sotto
    if g: return [cubo2([x,0,z],[x+1,1,z+1],"#gambo"),cubo2([x-1,1,z-1],[x+2,2,z+2],"#cappello",sotto="#sotto"),cubo2([x-0.5,2,z-0.5],[x+1.5,2.5,z+1.5],"#cappello")]
    return [cubo2([x,0,z],[x+1,0.5,z+1],"#gambo"),cubo2([x-0.5,0.5,z-0.5],[x+1.5,1.5,z+1.5],"#cappello",sotto="#sotto")]
COL=['#rosso','#viola','#verde','#giallo']; nc=[0]
def russula(x,z,g):    # cappelli lisci e piatti di colori diversi, gambo bianco
    c=COL[nc[0]%4]; nc[0]+=1; h=2 if g else 1; w=1 if g else 0.5
    return [cubo2([x,0,z],[x+1,h,z+1],"#gambo"),cubo2([x-w,h,z-w],[x+1+w,h+0.5,z+1+w],c,sotto="#sotto"),cubo2([x-w+0.5,h+0.5,z-w+0.5],[x+0.5+w,h+0.75,z+0.5+w],c)]
POS={'prat':{1:[(3,3,True),(6,6,False)],2:[(2,13,False),(4,11,True)],3:[(11,11,True),(14,14,False),(10,14,False)],4:[(12,3,True),(10,6,False)]},
     'rus':{1:[(3,3,True),(6,6,False)],2:[(3,12,True),(1,10,False)],3:[(12,12,True),(10,10,False)],4:[(12,4,True),(14,1,False)]}}
json.dump({"textures":{k:f"riccos:block/zz_prova/{v}" for k,v in {"cappello":"t_prat_cappello","sotto":"t_prat_sotto","gambo":"t_prat_gambo"}.items()},
           "elements":[e for k in range(1,5) for (x,z,g) in POS['prat'][k] for e in prataiolo(x,z,g)]},open(Md+'prat.json','w'))
json.dump({"textures":{k:f"riccos:block/zz_prova/{v}" for k,v in {"rosso":"t_rus_rosso","viola":"t_rus_viola","verde":"t_rus_verde","giallo":"t_rus_giallo","sotto":"t_rus_sotto","gambo":"t_rus_gambo"}.items()},
           "elements":[e for k in range(1,5) for (x,z,g) in POS['rus'][k] for e in russula(x,z,g)]},open(Md+'rus.json','w'))
json.dump(POS,open('/tmp/funghi2/mancanti_pos.json','w'))
voci=[('1 Caesar\'s Mushroom (ovolo)','ovolo','x'),('2 Parasol Mushroom (mazza di tamburo)','mazza','x'),('3 Field Mushroom Carpet (prataioli)','prat','m'),('4 Russula Carpet (colorati)','rus','m')]
c=Image.new('RGB',(4*300+20,340),(58,54,48)); d=ImageDraw.Draw(c)
for i,(n,ref,k) in enumerate(voci):
    if k=='x': r=Image.open(T+ref+'.png').convert('RGBA'); r=r.crop(r.getbbox()); s=min(260/r.size[0],270/r.size[1],18)
    else: r=M.render('riccos:block/zz_prova/'+ref,yaw=-30,pitch=38,S=60,W=60,H=40,ox=30,oy=30); r=r.crop(r.getbbox()); s=min(280/r.size[0],280/r.size[1])
    r=r.resize((int(r.size[0]*s),int(r.size[1]*s)),Image.NEAREST); c.paste(r,(10+i*300+(280-r.size[0])//2,10+(290-r.size[1])//2),r); d.text((10+i*300,310),n,fill='white')
c.save('/tmp/Funghi mancanti.png'); shutil.rmtree(T); shutil.rmtree(Md)
