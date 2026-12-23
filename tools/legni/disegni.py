"""Alberelli, porte, botole e foglie disegnati a mano per i 5 legni (niente sagome vanilla)."""
import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from legni import *
# saturazione più alta per viola, lime, azzurro
LEGNI['jacaranda'].update(assi=rampa(0.78,8,0.64,0.34,0.30,0.82,0.03), foglie=rampa(0.765,8,0.74,0.38,0.36,0.94,0.03))
LEGNI['palo_verde'].update(assi=rampa(0.20,8,0.64,0.36,0.40,0.88,0.03), corteccia=rampa(0.235,8,0.80,0.48,0.32,0.82,0.03), foglie=rampa(0.225,8,0.82,0.52,0.28,0.82,0.03))
LEGNI['soul'].update(assi=rampa(0.54,8,0.72,0.32,0.38,0.92,0.02))
GIALLO=[(196,150,20),(250,214,64)]          # fiori del palo verde
NUCLEO=(214,252,255)                        # cuore luminoso delle anime
STELLA=(190,226,255)                        # punte chiare dell'End
def tela(w,h,v=-1): return [[v]*w for _ in range(h)]
def disegna(C,R,extra={}):
    im=Image.new('RGBA',(len(C[0]),len(C)))
    for y,r in enumerate(C):
        for x,v in enumerate(r):
            if v==-1: continue
            col=extra[v] if v in extra else R[max(0,min(len(R)-1,v))]
            im.putpixel((x,y),col+(255,))
    return im
def rett(C,x0,y0,x1,y1,v):
    for y in range(y0,y1+1):
        for x in range(x0,x1+1): C[y][x]=v
def rilievo(C,x0,y0,x1,y1,b,incassato=False):
    """riquadro con la regola della guida: alto +2, sinistra +1, basso secondo scuro, destra scuro"""
    rett(C,x0,y0,x1,y1,b)
    su,sx,giu,dx=(b+2,b+1,1,2) if not incassato else (1,2,b+2,b+1)
    for x in range(x0,x1+1): C[y0][x]=su; C[y1][x]=giu
    for y in range(y0,y1+1): C[y][x0]=sx if y!=y1 else giu; C[y][x1]=dx if y!=y0 else su
def venatura(C,x0,y0,x1,y1,seed,verticale=True,ogni=4):
    rnd=random.Random(seed)
    for y in range(y0,y1+1):
        for x in range(x0,x1+1):
            if C[y][x]<0: continue
            if (verticale and (x-x0)%ogni==ogni-1) or (not verticale and (y-y0)%ogni==ogni-1): C[y][x]=max(1,C[y][x]-2)
            elif rnd.random()<0.10: C[y][x]=max(1,min(7,C[y][x]+rnd.choice((-1,1))))
def buco(C,pts):
    for x,y in pts: C[y][x]=-1
def timbro(C,cx,cy,forma,b,wrap=True):
    """forma disegnata a mano ('#'), ombreggiata con la guida"""
    P={(x,y) for y,r in enumerate(forma) for x,c in enumerate(r) if c in '#*'}
    H,W=len(C),len(C[0])
    pre=''
    if isinstance(b,str): pre,b=b[0],int(b[1:])
    for (x,y) in P:
        v=b
        if (x,y-1) not in P: v=b+2
        elif (x-1,y) not in P: v=b+1
        if (x,y+1) not in P: v=1
        elif (x+1,y) not in P: v=2
        if forma[y][x]=='*': v='*'
        elif pre: v=pre+str(max(0,min(7,v)))
        X,Y=(cx+x)%W,(cy+y)%H
        if wrap or (0<=cx+x<W and 0<=cy+y<H): C[Y][X]=v
def punti(C,pts,v):
    for x,y in pts: C[y%len(C)][x%len(C[0])]=v

# ================= PORTE (16x32) e BOTOLE (16x16) =================
def porta_jacaranda():
    C=tela(16,32); rilievo(C,0,0,15,31,4); rett(C,1,1,14,30,4); venatura(C,1,1,14,30,1,True,5)
    for y in range(0,32): C[y][0]=6; C[y][15]=1
    for x in range(16): C[0][x]=6; C[31][x]=1
    # finestra ad arco con grata a fiore
    arco={3:(6,9),4:(5,10)}
    for y in range(3,13):
        a,b=arco.get(y,(4,11))
        for x in range(a,b+1): C[y][x]=-1
        C[y][a-1]=2; C[y][b+1]=6
    for x in range(6,10): C[2][x]=2
    for y in range(3,13): C[y][7]=5; C[y][8]=5
    for x in range(4,12): C[8][x]=5
    for (x,y) in [(5,5),(10,5),(5,11),(10,11),(6,6),(9,6),(6,10),(9,10)]: C[y][x]=5
    for x in range(4,12): C[13][x]=6
    # pannello basso con fiore intagliato
    rilievo(C,3,17,12,28,4)
    for (x,y) in [(7,20),(8,20),(6,21),(9,21),(5,22),(10,22),(6,23),(9,23),(7,24),(8,24)]: C[y][x]=6
    C[22][7]=1; C[22][8]=1; C[21][7]=2; C[23][8]=2
    C[18][13]=0; C[19][13]=0; C[18][12]=7
    return C
def botola_jacaranda():
    C=tela(16,16); rilievo(C,0,0,15,15,4); venatura(C,1,1,14,14,2,True,5)
    for y in range(16): C[y][0]=6; C[y][15]=1
    for x in range(16): C[0][x]=6; C[15][x]=1
    petalo=[(0,0),(1,0),(-1,1),(0,1),(1,1),(2,1),(0,2),(1,2)]
    for cx,cy in ((7,2),(3,6),(11,6),(7,10)):
        buco(C,[(cx+a,cy+b) for a,b in petalo])
        for a,b in [(0,-1),(1,-1)]: C[cy+b][cx+a]=2
        for a,b in [(0,3),(1,3)]: C[cy+b][cx+a]=6
    rilievo(C,6,6,9,9,5)
    return C
def porta_faggio():
    C=tela(16,32); rett(C,0,0,15,31,4); venatura(C,0,0,15,31,3,True,4)
    for y in range(32): C[y][0]=6; C[y][15]=1
    for x in range(16): C[0][x]=6; C[31][x]=1
    rilievo(C,1,15,14,17,4); rilievo(C,1,27,14,29,4)
    for i in range(10):                  # controvento diagonale tra le due traverse
        x=2+i; y=26-i
        C[y][x]=6; C[y][x+1]=5; C[y+1][x+1]=2
    # oblò rotondo
    O={4:(6,9),5:(5,10),6:(4,11),7:(4,11),8:(4,11),9:(4,11),10:(5,10),11:(6,9)}
    for y,(a,b) in O.items():
        for x in range(a,b+1): C[y][x]=-1
        C[y][a-1]=2 if y>7 else 6; C[y][b+1]=6 if y>7 else 2
    for x in range(6,10): C[3][x]=2; C[12][x]=6
    for y in range(4,12): C[y][7]=3
    C[21][12]=0; C[22][12]=0; C[21][11]=7
    return C
def botola_faggio():
    C=tela(16,16); rett(C,0,0,15,15,4); venatura(C,0,0,15,15,4,True,4)
    for y in range(16): C[y][0]=6; C[y][15]=1
    for x in range(16): C[0][x]=6; C[15][x]=1
    rilievo(C,1,2,14,4,4); rilievo(C,1,11,14,13,4)
    for i in range(6): C[10-i][4+i]=6; C[10-i][5+i]=5; C[11-i][5+i]=2
    for (x,y) in [(7,7),(8,7),(7,8),(8,8)]: C[y][x]=-1
    return C
def porta_palo_verde():
    C=tela(16,32); rett(C,0,0,15,31,4)
    for y in range(32): C[y][0]=6; C[y][1]=5; C[y][14]=2; C[y][15]=1
    for x in range(16): C[0][x]=6; C[31][x]=1
    for y in range(2,15):              # persiana a lamelle: si vede attraverso
        r=(y-2)%3
        for x in range(2,14): C[y][x]=[6,4,-1][r]
    for x in range(2,14): C[15][x]=6; C[16][x]=4
    rett(C,2,17,13,30,4); venatura(C,2,17,13,30,5,False,4)
    for i in range(12):                # saetta a diagonale
        x=2+i; y=29-i
        C[y][x]=6; C[y-1][x]=5
        if y+1<=30: C[y+1][x]=2
    C[20][12]=0; C[21][12]=7
    return C
def botola_palo_verde():
    C=tela(16,16); rett(C,0,0,15,15,4)
    for y in range(16): C[y][0]=6; C[y][1]=5; C[y][14]=2; C[y][15]=1
    for x in range(16): C[0][x]=6; C[1][x]=5; C[14][x]=2; C[15][x]=1
    for y in range(2,14):
        r=(y-2)%3
        for x in range(2,14): C[y][x]=[6,4,-1][r]
    for y in range(2,14): C[y][7]=3; C[y][8]=4
    return C
def porta_anime():
    C=tela(16,32); rett(C,0,0,15,31,1)
    for y in range(32): C[y][0]=5; C[y][15]=0
    for x in range(16): C[0][x]=5; C[31][x]=0
    for y in range(1,31):              # costole verticali come ossa, con fessure fra l'una e l'altra
        for i,x in enumerate((2,6,10)):
            C[y][x]=6; C[y][x+1]=5; C[y][x+2]=3
        C[y][1]=2; C[y][5]=1; C[y][9]=1; C[y][13]=1; C[y][14]=2
    for y in list(range(4,12))+list(range(19,27)):   # fessure aperte dove filtra la luce
        for x in (5,9,13): C[y][x]=-1
    rilievo(C,1,14,14,16,5); rilievo(C,1,28,14,30,5)
    for (x,y) in [(3,2),(7,2),(11,2),(3,15),(7,15),(11,15),(3,29),(7,29),(11,29)]: C[y][x]='*'
    return C
def botola_anime():
    C=tela(16,16); rett(C,0,0,15,15,1)
    for y in range(16): C[y][0]=5; C[y][15]=0
    for x in range(16): C[0][x]=5; C[15][x]=0
    for y in range(1,15):
        for x in (2,6,10): C[y][x]=6; C[y][x+1]=5; C[y][x+2]=3
    for y in range(3,13):
        for x in (5,9,13): C[y][x]=-1
    rilievo(C,1,7,14,8,5)
    for (x,y) in [(3,7),(7,7),(11,7)]: C[y][x]='*'
    return C
def porta_end():
    C=tela(16,32); rilievo(C,0,0,15,31,4); rett(C,1,1,14,30,3)
    for y in range(32): C[y][0]=6; C[y][15]=0
    for x in range(16): C[0][x]=6; C[31][x]=0
    # finestra a rombo con stella
    for y in range(3,14):
        w=6-abs(y-8)
        for x in range(8-w,8+w): C[y][x]=-1
        if 8-w-1>=1: C[y][8-w-1]=6 if y<8 else 2
        if 8+w<=14: C[y][8+w]=2 if y<8 else 6
    for y in range(3,14): C[y][7]='*' if y==8 else 5
    for x in range(3,13): C[8][x]=5
    C[8][7]='*'
    # pannelli bassi a gradoni (chevron) in rilievo
    for k,y0 in enumerate((17,23)):
        rilievo(C,2,y0,13,y0+4,4)
        for i in range(5): C[y0+1+min(i,4-i)][3+i*2]=6; C[y0+1+min(i,4-i)][4+i*2]=6
    C[19][13]='*'
    return C
def botola_end():
    C=tela(16,16); rilievo(C,0,0,15,15,3)
    for y in range(16): C[y][0]=6; C[y][15]=0
    for x in range(16): C[0][x]=6; C[15][x]=0
    for y in range(2,14):
        w=6-abs(y-8) if y<=8 else 6-abs(y-7)
        w=max(0,min(5,w))
        for x in range(8-w,8+w): C[y][x]=-1
    for y in range(2,14): C[y][7]=5
    for x in range(2,14): C[7][x]=5
    C[7][7]='*'
    return C

# ================= ALBERELLI (16x16, trasparenti) =================
def alberello(nome):
    C=tela(16,16)
    if nome=='jacaranda':      # tronchetto sottile biforcato, tre ciuffi di fiori lilla
        for y in range(9,16): C[y][7]=3; C[y][8]=2
        C[9][6]=3; C[8][5]=3; C[9][9]=2; C[8][10]=2; C[7][10]=2
        for cx,cy in ((2,3),(8,0),(9,5)):
            timbro(C,cx,cy,[".##.","####","####",".##."],'F4',False)
        timbro(C,4,6,[".##","###",".#."],'F4',False)
    elif nome=='beech':        # foglie ovali con la nervatura
        for y in range(6,16): C[y][7]=3; C[y][8]=2
        for cx,cy,f in ((1,6,["..##.",".####","#####",".###."]),(9,4,[".##..","####.","#####",".###."]),(3,1,[".##.","####","####",".##."]),(9,9,[".##..","####.","####.",".##.."])):
            timbro(C,cx,cy,f,'F4',False)
        punti(C,[(3,8),(4,8),(11,6),(12,6),(5,3),(11,11)],'F2')
    elif nome=='palo_verde':   # rametti verdi a zig-zag, foglioline, fiori gialli
        for (x,y) in [(7,15),(7,14),(8,13),(8,12),(7,11),(6,10),(6,9),(5,8),(5,7),(8,11),(9,10),(10,9),(10,8),(11,7),(11,6),(7,8),(7,7),(8,6),(8,5),(8,4)]: C[y][x]='C5'
        for (x,y) in [(4,6),(4,7),(3,5),(12,5),(12,6),(13,4),(9,3),(7,3),(9,4),(6,8)]: C[y][x]='F5'
        for (x,y) in [(3,4),(13,3),(8,2),(4,9),(12,8)]: C[y][x]='G1'
        for (x,y) in [(2,5),(14,4),(9,2)]: C[y][x]='G0'
    elif nome=='soul':         # germoglio curvo con un bulbo a fiamma azzurra
        for (x,y) in [(8,15),(8,14),(7,13),(7,12),(7,11),(8,10),(8,9),(7,8)]: C[y][x]='C4'
        timbro(C,5,2,["..#..",".###.",".###.","#####","#####",".###."],'F4',False)
        punti(C,[(7,5),(7,6)],'N'); punti(C,[(6,12),(5,12),(8,11),(9,11)],'F4')
    elif nome=='end':          # stelo dritto e una stella di cristallo con stelline
        for y in range(7,16): C[y][7]='C3'; C[y][8]='C2'
        timbro(C,4,0,["...#...","..###..","#######",".#####.","..###..",".#...#."],'F4',False)
        punti(C,[(7,2)],'S'); punti(C,[(12,7),(2,8)],'S'); punti(C,[(11,7),(13,7),(12,6),(12,8),(1,8),(3,8)],'F5')
    return C
# ================= FOGLIE (16x16) =================
def foglie(nome):
    rnd=random.Random(hash(nome)%1000)
    if nome=='jacaranda':      # grappoli di fiori a trombetta, fondo scuro con qualche buco
        C=tela(16,16,2)
        for cx,cy in ((0,0),(6,1),(11,0),(3,5),(9,6),(14,5),(0,10),(6,11),(11,11)):
            timbro(C,cx,cy,[".###.","#####","#####",".###."],5)
        punti(C,[(2,1),(8,2),(13,1),(5,6),(11,7),(1,11),(8,12),(13,12)],7)
        buco(C,[(5,4),(10,4),(15,9),(4,15),(10,15),(15,15)])
    elif nome=='beech':        # foglie ovali sovrapposte con la nervatura centrale
        C=tela(16,16,1)
        for cx,cy in ((0,0),(8,1),(4,5),(12,6),(0,10),(8,11)):
            timbro(C,cx,cy,["..###.",".#####","######",".####."],4)
        for cx,cy in ((0,0),(8,1),(4,5),(12,6),(0,10),(8,11)):
            punti(C,[(cx+2,cy+2),(cx+3,cy+2),(cx+4,cy+1)],2)
        buco(C,[(6,0),(14,4),(3,9),(11,10),(6,15),(15,15)])
    elif nome=='palo_verde':   # foglioline minuscole e rade, fiori gialli
        C=tela(16,16,-1)
        for (x,y) in [(0,0),(3,1),(6,0),(9,2),(12,1),(1,4),(5,4),(8,5),(11,4),(14,5),(2,7),(6,8),(10,8),(13,9),(0,10),(4,11),(8,12),(11,12),(14,13),(2,14),(6,15),(10,15)]:
            timbro(C,x,y,["##.","###"],4)
        for (x,y) in [(2,2),(10,6),(5,10),(13,12),(8,0)]: C[y][x]='G1'; C[(y+1)%16][x]='G0'
    elif nome=='soul':         # fronde a fiamma rivolte in alto, luminose
        C=tela(16,16,1)
        for cx,cy in ((0,1),(5,0),(10,2),(2,8),(8,7),(13,9),(5,13)):
            timbro(C,cx,cy,["..#..",".###.",".###.","#####",".###."],4)
        for cx,cy in ((0,1),(5,0),(10,2),(2,8),(8,7),(13,9),(5,13)): C[(cy+2)%16][(cx+2)%16]='N'
    elif nome=='end':          # stelle di cristallo su fondo blu notte, coi buchi
        C=tela(16,16,1)
        for cx,cy in ((1,1),(9,0),(5,6),(13,6),(1,11),(9,11)):
            timbro(C,cx,cy,[".#.","###",".#."],4)
            C[(cy+1)%16][(cx+1)%16]='S'
        for (x,y) in [(5,2),(12,3),(2,7),(9,8),(15,10),(5,13),(13,14)]: C[y][x]=3
        buco(C,[(7,3),(15,2),(10,5),(3,9),(12,10),(7,15),(0,15)])
    return C
def colora(C,nome):
    L=LEGNI[nome]; A,Cr,F=L['assi'],L['corteccia'],L['foglie']
    im=Image.new('RGBA',(len(C[0]),len(C)))
    for y,r in enumerate(C):
        for x,v in enumerate(r):
            if v==-1: continue
            if v=='*': col=NUCLEO if nome=='soul' else (STELLA if nome=='end' else A[7])
            elif v=='N': col=NUCLEO
            elif v=='S': col=STELLA
            elif isinstance(v,str) and v[0]=='G': col=GIALLO[int(v[1])]
            elif isinstance(v,str) and v[0]=='F': col=F[int(v[1:])] if len(v)>1 else F[4]
            elif isinstance(v,str) and v[0]=='C': col=Cr[int(v[1:])]
            else: col=A[max(0,min(7,v))]
            im.putpixel((x,y),col+(255,))
    return im
def colora_foglie(C,nome,base_rampa='foglie'):
    F=LEGNI[nome][base_rampa]
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=C[y][x]
            if v==-1: continue
            if v=='S': col=STELLA
            elif v=='N': col=NUCLEO
            elif isinstance(v,str) and v[0]=='G': col=GIALLO[int(v[1])]
            else: col=F[max(0,min(7,v))]
            im.putpixel((x,y),col+(255,))
    return im
# alberelli: 'F4' ecc. nei timbri arriva come stringa base -> sistemo i valori numerici dei timbri
def timbro_colori(C):
    for y in range(len(C)):
        for x in range(len(C[0])):
            v=C[y][x]
            if isinstance(v,str) and v.startswith('F') and len(v)>1 and v[1:].lstrip('-').isdigit(): pass
    return C
def ritocchi(n):
    d=f'{OUT}{n}/'; L=LEGNI[n]; Cr,A=L['corteccia'],L['assi']
    log=Image.open(d+'log.png'); sl=Image.open(d+'stripped_log.png')
    def put(im,pts,col):
        for x,y in pts: im.putpixel((x%16,y%16),col+(255,))
    if n=='beech':
        # corteccia liscia del faggio con gli "occhi" scuri dei rami caduti (a baffo)
        lis=Image.new('RGBA',(16,16)); rnd=random.Random(3)
        for y in range(16):
            for x in range(16): lis.putpixel((x,y),Cr[[4,5,5,5,6,5,4,5][(x+rnd.randrange(2))%8]]+(255,))
        for x in range(16): lis.putpixel((x,0),Cr[6]+(255,))
        put(lis,[(3,4),(4,5),(5,5),(6,5),(7,4)],Cr[1]); put(lis,[(4,4),(5,4),(6,4)],Cr[2])
        put(lis,[(10,11),(11,12),(12,12),(13,11)],Cr[1]); put(lis,[(11,11),(12,11)],Cr[2])
        put(lis,[(13,2),(1,9),(8,14)],Cr[3]); lis.save(d+'log.png')
        # legno scortecciato: i raggi del faggio, piccoli trattini scuri orizzontali
        put(sl,[(2,3),(3,3),(9,5),(10,5),(5,9),(6,9),(12,10),(13,10),(1,13),(2,13),(8,14),(9,14)],A[2]); sl.save(d+'stripped_log.png')
    if n=='palo_verde':
        # corteccia verde liscia con le lenticelle chiare e qualche macchia scura
        put(log,[(2,2),(9,4),(5,8),(13,9),(3,13),(10,14)],Cr[7]); put(log,[(2,3),(9,5),(5,9),(13,10),(3,14),(10,15)],Cr[1]); log.save(d+'log.png')
        # sotto la corteccia il legno ha le venature verdi del cambio
        put(sl,[(4,y) for y in range(0,16,2)]+[(11,y) for y in range(1,16,2)],L['corteccia'][5]); sl.save(d+'stripped_log.png')
    if n=='soul':
        # nelle crepe del gambo scorre la luce delle anime
        put(log,[(3,1),(4,2),(4,3),(11,6),(12,7),(12,8),(6,11),(7,12),(7,13)],NUCLEO); log.save(d+'log.png')
        put(sl,[(7,y) for y in range(16) if y%3!=2]+[(8,y) for y in range(16) if y%3==2],(150,230,255)); sl.save(d+'stripped_log.png')
    if n=='end':
        put(log,[(4,3),(12,9),(7,14)],STELLA); log.save(d+'log.png')
        put(sl,[(3,5),(11,12)],STELLA); sl.save(d+'stripped_log.png')
    if n=='jacaranda':
        # licheni grigio-verdi nelle fessure della corteccia
        put(log,[(2,6),(3,6),(10,2),(11,2),(12,3),(6,12),(7,12)],(120,128,104)); log.save(d+'log.png')

PORTE={'jacaranda':(porta_jacaranda,botola_jacaranda),'beech':(porta_faggio,botola_faggio),'palo_verde':(porta_palo_verde,botola_palo_verde),'soul':(porta_anime,botola_anime),'end':(porta_end,botola_end)}
if __name__=='__main__':
    for n in LEGNI:
        fai(n)
        P,B=PORTE[n]; p=colora(P(),n)
        p.crop((0,0,16,16)).save(f'{OUT}{n}/door_top.png'); p.crop((0,16,16,32)).save(f'{OUT}{n}/door_bottom.png')
        colora(B(),n).save(f'{OUT}{n}/trapdoor.png')
        colora_foglie(foglie(n),n).save(f'{OUT}{n}/leaves.png')
        colora(alberello(n),n).save(f'{OUT}{n}/sapling.png')
        ritocchi(n)
