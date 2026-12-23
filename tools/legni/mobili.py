"""Mobili e resto del set: intagliato, credenza, persiana, mensola, cartelli, barche, falò, ceppo, icone."""
import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from disegni import *
MOD='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
VT='/home/claude/jar264/assets/minecraft/textures/'
PADRE={'jacaranda':'cherry','beech':'dark_oak','palo_verde':'acacia','soul':'crimson','end':'warped'}
# palma e baobab: rampe prese dalle loro assi
def rampa_da(img,n=8):
    cs=sorted({c[:3] for c in Image.open(img).convert('RGBA').getdata() if c[3]},key=lum)
    return [cs[int(i*(len(cs)-1)/(n-1))] for i in range(n)]
for w in ('palm','baobab'):
    LEGNI[w]=dict(assi=rampa_da(MOD+f'block/{w}_planks.png'),corteccia=rampa_da(MOD+f'block/{w}_log.png'),foglie=rampa_da(MOD+f'block/{w}_leaves.png'))
MOTIVI={  # 10x10, disegnati a mano
'jacaranda':["...####...","..######..","..######..","###.##.###","####..####","####..####","###.##.###","..######..","..######..","...####..."],
'beech':["......###.","....#####.","...######.","..###m###.",".###m####.",".##m####..",".#m####...","#m####....","m.##......","m........."],
'palo_verde':["....##....","....##....","##.####.##",".########.","..######..","..######..",".###..###.",".##....##.","##......##",".........."],
'soul':["....#.....","....##....","...###....","...####...","..#####.#.","..######..",".###.####.",".##...###.",".##...###.","..######.."],
'end':["..........","...####...",".########.","###....###","##..##..##","##..##..##","###....###",".########.","...####...",".........."],
'palm':["#...#...#.",".#..#..#..","..#.#.#...","#..###..#.",".#.###.#..","..#####...","...###....","....#.....","....#.....","....#....."],
'baobab':[".##.##.##.","##########",".########.","..######..","...####...","...####...","..######..","..######..","..######..",".########."],
}
CIMA={  # motivo della cima dell'intagliato, diverso dal lato
'jacaranda':["..#....#..",".###..###.","..#....#..","....##....","...####...","...####...","....##....","..#....#..",".###..###.","..#....#.."],
'beech':["....##....","...####...","..##..##..",".##....##.","##..##..##","##..##..##",".##....##.","..##..##..","...####...","....##...."],
'palo_verde':["#...##...#",".#..##..#.","..#.##.#..","...####...","##########","##########","...####...","..#.##.#..",".#..##..#.","#...##...#"],
'soul':["...####...","..#....#..",".#..##..#.","#..#..#..#","#.#.##.#.#","#.#.##.#.#","#..#..#..#",".#..##..#.","..#....#..","...####..."],
'end':["....##....","....##....","...####...","##########",".########.","..######..","..######..",".###..###.",".##....##.","##......##"],
'palm':["...####...",".########.","##########","####..####","###....###","###....###","####..####","##########",".########.","...####..."],
'baobab':["....##....","...####...","..######..","..######..",".########.",".########.","..######..","..######..","...####...","....##...."],
}
def intaglio(motivo,A,seed):
    rnd=random.Random(seed)
    C=tela(16,16); rilievo(C,0,0,15,15,4); rett(C,2,2,13,13,2)
    for y in range(3,13):                      # fondo dell'incasso: più scuro vicino al bordo alto/sinistro (ombra del bordo)
        for x in range(3,13): C[y][x]=2 if (x>4 and y>4) else 1
    for x in range(2,14): C[2][x]=1; C[13][x]=5
    for y in range(2,14): C[y][2]=1; C[y][13]=5
    for i in range(1,15): C[1][i]=5 if i<14 else 3; C[14][i]=2 if i>1 else 3   # cornice a due toni
    for i in range(1,15): C[i][1]=5 if i<14 else 3; C[i][14]=3
    M=motivo; P={(x,y) for y,r in enumerate(M) for x,c in enumerate(r) if c!='.'}
    for (x,y) in P:
        v=5
        if (x,y-1) not in P: v=7
        elif (x-1,y) not in P: v=6
        elif (x,y+1) not in P: v=3
        elif (x+1,y) not in P: v=4
        if M[y][x]=='m': v=3
        C[3+y][3+x]=v
    for y in range(16):                        # sporco: un pixel su dieci prende il tono del vicino
        for x in range(16):
            if rnd.random()<0.10 and isinstance(C[y][x],int) and C[y][x]>0:
                a,b=rnd.choice(((1,0),(-1,0),(0,1),(0,-1))); q=C[(y+b)%16][(x+a)%16]
                if isinstance(q,int) and abs(q-C[y][x])<=2: C[y][x]=q
    for (x,y) in P:                    # ombra portata del rilievo
        if (x+1,y+1) not in P and 3+y+1<13 and 3+x+1<13: C[3+y+1][3+x+1]=min(C[3+y+1][3+x+1],1) if C[3+y+1][3+x+1]<=2 else C[3+y+1][3+x+1]
    venatura(C,0,0,15,15,seed,False,16)
    return disegna(C,A)
def piccolo(motivo,w=5,h=5):
    return [''.join(motivo[int(y*10/h)][int(x*10/w)] for x in range(w)) for y in range(h)]
def credenza(nome,A):
    m=piccolo(MOTIVI[nome])
    C=tela(16,16); rett(C,0,0,15,15,3)
    for i in range(16): C[0][i]=6; C[i][0]=5; C[15][i]=1; C[i][15]=1
    for x0 in (1,8):
        rilievo(C,x0,1,x0+6,14,4)
        for y in range(2,14):                  # anta: più chiara in alto, più scura in basso
            for x in range(x0+1,x0+6): C[y][x]=5 if y<5 else (4 if y<11 else 3)
        venatura(C,x0+1,2,x0+5,13,x0,True,3)
        P={(x,y) for y,r in enumerate(m) for x,c in enumerate(r) if c!='.'}
        for (x,y) in P: C[3+y][x0+1+x]=7 if (x,y-1) not in P else (6 if (x-1,y) not in P else 5)
        for (x,y) in P:
            if (x,y+1) not in P: C[3+y+1][x0+1+x]=1
            if (x+1,y) not in P and x0+2+x<=x0+5: C[3+y][x0+2+x]=min(C[3+y][x0+2+x],2)
        rnd=random.Random(x0)
        for y in range(2,14):
            for x in range(x0+1,x0+6):
                if rnd.random()<0.08: C[y][x]=max(1,min(7,C[y][x]+rnd.choice((-1,1))))
    C[10][6]=0; C[10][9]=0; C[9][6]=7; C[9][9]=7      # maniglie
    chiusa=disegna(C,A)
    O=tela(16,16); rett(O,0,0,15,15,3)
    for i in range(16): O[0][i]=6; O[i][0]=5; O[15][i]=1; O[i][15]=1
    rett(O,1,1,14,14,'D')
    for x in range(1,15): O[1][x]='D2'; O[8][x]=3; O[9][x]='D2'        # ripiano
    for y in range(1,15): O[y][1]='D2'
    scuro=tuple(int(q*0.38) for q in A[0]); scuro2=tuple(int(q*0.22) for q in A[0])
    aperta=disegna(O,A,{'D':scuro,'D2':scuro2})
    return chiusa,aperta
def rimappa_rango(src,R,tieni=lambda c:False,seed=0):
    t=Image.open(src).convert('RGBA')
    px=[(x,y) for y in range(t.size[1]) for x in range(t.size[0]) if t.getpixel((x,y))[3] and not tieni(t.getpixel((x,y)))]
    rnd=random.Random(seed); px.sort(key=lambda p:(lum(t.getpixel(p)[:3]),rnd.random())); o=t.copy()
    for i,p in enumerate(px): o.putpixel(p,R[min(len(R)-1,int(i/len(px)*len(R)))]+(t.getpixel(p)[3],))
    return o
def metallo(c):
    h,s,v=colorsys.rgb_to_hsv(*[q/255 for q in c[:3]]); return s<0.12
# --- persiana: pannello 16x32 per legno, montato nell'atlante della quercia ---
def pannello(nome):
    C=tela(16,32); rett(C,0,0,15,31,4)
    for y in range(32): C[y][0]=6; C[y][15]=1
    for x in range(16): C[0][x]=6; C[31][x]=1
    if nome=='jacaranda':
        for y0 in (1,16):
            rilievo(C,1,y0,14,y0+14,4)
            P={(x,y) for y,r in enumerate(MOTIVI[nome]) for x,c in enumerate(r) if c!='.'}
            for (x,y) in P: C[y0+2+y][3+x]=6 if (x,y-1) not in P else 5
    elif nome=='beech':
        for y in range(1,31):
            C[y][1]=5; C[y][14]=2
            for x in range(2,14): C[y][x]=[6,4,2][(y-1)%3]
        for x in range(2,14): C[15][x]=6; C[16][x]=2
    elif nome=='palo_verde':
        for y in range(1,31):
            for x in range(1,15): C[y][x]=[5,4,4,2][(x-1)%4]
        for x in range(1,15): C[1][x]=6; C[15][x]=6; C[16][x]=2; C[30][x]=2
    elif nome=='soul':
        rett(C,1,1,14,30,1)
        for y in range(1,31):
            for x in (2,6,10): C[y][x]=6; C[y][x+1]=5; C[y][x+2]=3
        rilievo(C,1,14,14,16,5)
        for x,y in [(3,2),(7,2),(11,2),(3,15),(7,15),(11,15),(3,29),(7,29),(11,29)]: C[y][x]='*'
    elif nome=='baobab':
        for y in range(1,31):
            for x in range(1,15): C[y][x]=4
        for y0 in range(2,30,6):                # fasce a zig-zag in rilievo
            for x in range(1,15):
                yy=y0+abs((x%6)-3)
                if yy<31: C[yy][x]=7
                if yy-1>0 and C[yy-1][x]==4: C[yy-1][x]=5
                if yy+1<31: C[yy+1][x]=1
        for x in range(1,15): C[15][x]=6; C[16][x]=2
    elif nome=='end':
        rett(C,1,1,14,30,3)
        for y0 in (2,10,18,26):
            for d in range(4):
                for x in (7-d,8+d):
                    if 1<=x<=14:
                        C[y0+d][x]=6 if d<2 else 5; C[y0+6-d if y0+6-d<31 else 30][x]=2
            C[y0+3][7]='*'
    return C
def atlante_persiana(nome,A):
    base=rimappa_rango(MOD+'block/shutter/oak_shutter.png',A,metallo,7)
    pan=colora(pannello(nome),nome)
    for gx,gy in ((4,2),(0,4),(2,4),(4,4)): base.paste(pan,(gx*16,gy*16))
    # icona: due ante col disegno vero della persiana, affiancate (come si vedono aperte ai lati di una finestra)
    anta=pan.resize((7,14),Image.NEAREST)
    item=Image.new('RGBA',(16,16)); item.paste(anta,(1,1)); item.paste(anta,(8,1))
    for y in range(1,15):
        item.putpixel((0,y),A[0]+(255,)); item.putpixel((15,y),A[0]+(255,))
    oak=Image.open(MOD+'block/shutter/oak_shutter.png').convert('RGBA')
    for gx,gy in ((0,0),(2,0),(4,0),(0,2)):
        for y in range(16):
            for x in range(16):
                if oak.getpixel((gx*16+x,gy*16+y))[3]>0 and not metallo(oak.getpixel((gx*16+x,gy*16+y))):
                    q=item.getpixel((x,y)); base.putpixel((gx*16+x,gy*16+y),q if q[3] else A[2]+(255,))
    return base,item
def porta_item(nome):
    t=Image.open(f'{OUT}{nome}/door_top.png'); b=Image.open(f'{OUT}{nome}/door_bottom.png')
    p=Image.new('RGBA',(16,32)); p.paste(t,(0,0)); p.paste(b,(0,16))
    s=p.resize((8,16),Image.NEAREST); o=Image.new('RGBA',(16,16)); o.paste(s,(4,0)); return o
def fai_mobili(nome):
    L=LEGNI[nome]; A,Cr=L['assi'],L['corteccia']; d=f'{OUT}{nome}/'; os.makedirs(d,exist_ok=True)
    intaglio(MOTIVI[nome],A,1).save(d+'carved.png'); intaglio(CIMA[nome],A,2).save(d+'carved_top.png')
    c,a=credenza(nome,A); c.save(d+'cabinet_front.png'); a.save(d+'cabinet_front_open.png')
    # lato e sopra: le assi del legno dentro una cornice pulita (lato con lo zoccolo in basso)
    assi=Image.open(MOD+f'block/{nome}_planks.png' if nome in ('palm','baobab') else d+'planks.png').convert('RGBA')
    for k,zoccolo in (('cabinet_side',True),('cabinet_top',False)):
        im=assi.copy()
        for i in range(16):
            im.putpixel((i,0),A[6]+(255,)); im.putpixel((0,i),A[5]+(255,)); im.putpixel((i,15),A[0]+(255,)); im.putpixel((15,i),A[1]+(255,))
        if zoccolo:
            for i in range(1,15): im.putpixel((i,13),A[6]+(255,)); im.putpixel((i,14),A[3]+(255,))
        im.save(d+k+'.png')
    if nome=='baobab':
        at,it=atlante_persiana(nome,A); at.save(d+'shutter.png'); it.save(d+'shutter_item.png')
    if nome in ('palm','baobab'): return
    p=PADRE[nome]
    at,it=atlante_persiana(nome,A); at.save(d+'shutter.png'); it.save(d+'shutter_item.png')
    rimappa_rango(VT+f'block/{p}_shelf.png',A,seed=5).save(d+'shelf.png')
    for src,dst in ((f'block/{p}_sign.png','sign.png'),(f'block/{p}_hanging_sign.png','hanging_sign.png'),(f'entity/boat/{p}.png','boat_entity.png'),(f'entity/chest_boat/{p}.png','chest_boat_entity.png'),
                    (f'item/{p}_sign.png','sign_item.png'),(f'item/{p}_hanging_sign.png','hanging_sign_item.png'),(f'gui/signs/{p}.png','gui_sign.png'),(f'gui/hanging_signs/{p}.png','gui_hanging_sign.png')):
        if os.path.exists(VT+src) and 'chest_boat' not in dst: rimappa_rango(VT+src,A,metallo,6).save(d+dst)
    if os.path.exists(VT+f'item/{p}_boat.png'):
        rimappa_rango(VT+f'item/{p}_boat.png',A,metallo,6).save(d+'boat_item.png')
        b=Image.open(VT+f'item/{p}_boat.png').convert('RGBA'); cb=Image.open(VT+f'item/{p}_chest_boat.png').convert('RGBA')
        baule=lambda x,y: b.getpixel((x,y))!=cb.getpixel((x,y))
        rc=rimappa_rango(VT+f'item/{p}_chest_boat.png',A,metallo,6)
        for y in range(16):
            for x in range(16):
                if baule(x,y): rc.putpixel((x,y),cb.getpixel((x,y)))
        rc.save(d+'chest_boat_item.png')
        be=Image.open(VT+f'entity/boat/{p}.png').convert('RGBA'); ce=Image.open(VT+f'entity/chest_boat/{p}.png').convert('RGBA')
        re_=rimappa_rango(VT+f'entity/chest_boat/{p}.png',A,metallo,6)
        for y in range(ce.size[1]):
            for x in range(ce.size[0]):
                if y>=64 or be.getpixel((x,y))!=ce.getpixel((x,y)): re_.putpixel((x,y),ce.getpixel((x,y)))
        re_.save(d+'chest_boat_entity.png')
    porta_item(nome).save(d+'door_item.png')
    cp=p if os.path.exists(MOD+f'block/campfire/{p}_campfire_log_1.png') else 'oak'
    for k in (1,2):
        t=Image.open(MOD+f'block/campfire/{cp}_campfire_log_{k}.png').convert('RGBA'); med=sorted(lum(c[:3]) for c in t.getdata() if c[3])[len([1 for c in t.getdata() if c[3]])//2]
        mappa(t,lambda x,y,c:Cr if lum(c[:3])<med else A,9+k).save(d+f'campfire_log_{k}.png')
    rimappa_rango(MOD+f'item/campfire/{cp}_campfire_base.png',Cr,metallo,12).save(d+'campfire_base.png')
    st=MOD+f'block/stump/{p}_top.png'
    mappa(Image.open(st).convert('RGBA'),lambda x,y,c:Cr if x in(0,15) or y in(0,15) else A,13).save(d+'stump_top.png')
if __name__=='__main__':
    for n in ('jacaranda','beech','palo_verde','soul','end','palm','baobab'): fai_mobili(n)
