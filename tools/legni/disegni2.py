import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from disegni import *
# ---------- ALBERELLI disegnati pixel per pixel ----------
# cifre = foglie (0 scuro..7 chiaro), lettere a..h = corteccia 0..7, g/y = giallo, n = cuore luminoso, s = stella, . = vuoto
ALB={
'jacaranda':["................","....4565..565...","...467765676764.","..35766435667653","..2465533345642.","...2321.d.2321..",".......ed.......","......e.ed......","........ed......","........ed......","........ed......",".......fed......","........ed......","........ed......","........ed......","........ed......"],
'beech':["......45........",".....4676.......",".....5675..45...","..44..353.4676..",".4676..d..5675..",".5675..d...353..","..353..de..d....","....d..d..d.....",".....dde.d......",".......ded......","........d.......","........de......","........d.......","........de......","........d.......","........de......"],
'palo_verde':["...g.......g....","..g4y..5..y4g...","...5f.464.f5....","....f..f..f.....",".45..f.f.f..54..","..5f..ff.f..f5..","....f.fff.f.....",".....ffef.......","......fe........",".......fe.......","..g....fe.......",".4y5f.fe........","..5..fee........",".......fe.......",".......fe.......","......feef......"],
'soul':["................",".......5........","......576.......","......676.......",".....56n65......",".....6nnn6......",".....56n65......","......454.......",".......c........","......c.........","......cb........",".......cb.......","...4...cb..4....","..35..cb...53...","...3c.cb.c3.....","......cbb......."],
'end':[".......7........","......676.......","....4.7s7.4.....","...4677s7764....","....3456543.....","......575.......",".......5........",".......b........","..s....b....s...",".s6s...bc..s6s..","..s....bc...s...",".......bc.......",".......bc.......","......bbc.......",".......bc.......","......bbcc......"],
}
def da_testo(righe,nome):
    L=LEGNI[nome]; F,Cr=L['foglie'],L['corteccia']; im=Image.new('RGBA',(16,16))
    for y,r in enumerate(righe):
        assert len(r)==16,(nome,y,len(r))
        for x,c in enumerate(r):
            if c=='.': continue
            if c.isdigit(): col=F[int(c)]
            elif c in 'abcdef' or c=='h': col=Cr['abcdefgh'.index(c)]
            elif c=='g': col=GIALLO[1]
            elif c=='y': col=GIALLO[0]
            elif c=='n': col=NUCLEO
            elif c=='s': col=STELLA
            im.putpixel((x,y),col+(255,))
    return im
# ---------- FOGLIE: tante foglie piccole sovrapposte, quelle dietro più scure ----------
def foglie2(nome):
    rnd=random.Random(len(nome)*7)
    def ombra(C,cx,cy,forma,b,punta=None):
        P={(x,y) for y,r in enumerate(forma) for x,c in enumerate(r) if c!='.'}
        for (x,y) in P:
            v=b
            if (x,y-1) not in P: v=b+2
            elif (x-1,y) not in P: v=b+1
            if (x,y+1) not in P: v=max(0,b-2)
            elif (x+1,y) not in P: v=max(0,b-1)
            if forma[y][x]=='m': v=max(0,b-1)          # nervatura
            if forma[y][x]=='*': v=punta
            C[(cy+y)%16][(cx+x)%16]=v
    if nome=='jacaranda':
        C=tela(16,16,1); f=[".##.","####","####",".##."]; g=[".#.","###",".#."]
        for (x,y) in [(1,1),(9,0),(5,4),(13,4),(0,9),(8,9),(4,13),(12,13)]: ombra(C,x,y,f,3)
        for (x,y) in [(5,0),(12,1),(1,5),(9,5),(4,9),(12,9),(0,13),(8,13)]: ombra(C,x,y,f,5)
        for (x,y) in [(3,3),(11,3),(7,7),(15,7),(3,11),(11,11),(7,15)]: ombra(C,x,y,g,4)
        buco(C,[(4,3),(15,3),(0,7),(11,8),(6,12),(15,12)])
    elif nome=='beech':
        C=tela(16,16,1); f=[".##.","#mm#","####"]; g=["##.","#m#",".##"]
        for (x,y) in [(0,0),(6,1),(12,0),(3,5),(10,5),(0,10),(7,10),(13,11)]: ombra(C,x,y,f,3)
        for (x,y) in [(3,1),(9,3),(14,4),(0,6),(6,7),(12,8),(3,12),(10,13)]: ombra(C,x,y,g,5)
        buco(C,[(5,0),(15,8),(2,9),(9,9),(6,15),(14,15)])
    elif nome=='palo_verde':
        C=tela(16,16,-1); f=["##","#."]; g=[".#","##"]
        for (x,y) in [(0,0),(4,1),(9,0),(13,1),(2,4),(7,3),(11,5),(15,4),(0,8),(5,7),(9,9),(13,8),(3,11),(7,12),(11,12),(15,12),(1,14),(5,15),(10,15),(14,15)]: ombra(C,x,y,f,4)
        for (x,y) in [(2,2),(6,5),(10,2),(14,6),(1,6),(8,10),(4,9),(12,10),(6,14),(13,14),(0,12),(10,7)]: ombra(C,x,y,g,5)
        for (x,y) in [(3,0),(11,3),(6,9),(14,10),(2,13),(9,14)]: C[y][x]='G1'; C[(y+1)%16][x]='G0'
    elif nome=='soul':
        C=tela(16,16,1); f=[".*.","###","###",".#."]; g=["*.","##","#."]
        for (x,y) in [(0,0),(5,1),(10,0),(13,4),(2,5),(7,6),(11,9),(0,11),(5,12),(14,12)]: ombra(C,x,y,f,4,'N')
        for (x,y) in [(4,4),(9,3),(15,8),(1,9),(8,11),(12,14),(3,15)]: ombra(C,x,y,g,3,6)
    elif nome=='end':
        C=tela(16,16,1); f=[".#.","#*#",".#."]
        for (x,y) in [(1,1),(8,0),(13,3),(4,5),(10,7),(0,9),(6,11),(13,11),(2,14),(9,14)]: ombra(C,x,y,f,4,'S')
        for (x,y) in [(5,2),(11,1),(1,6),(8,5),(14,8),(4,9),(10,12),(15,14)]: C[y][x]=3; C[(y+1)%16][x]=2
        buco(C,[(7,3),(15,1),(3,8),(11,10),(7,15),(0,13),(13,6)])
    return C
# ---------- FAGGIO: corteccia grigia liscia, chiazzata, con gli occhi ----------
def faggio_corteccia():
    Cr=LEGNI['beech']['corteccia']; rnd=random.Random(11)
    T=[[4 if (x+y//5)%5 else 5 for x in range(16)] for y in range(16)]
    for x,y in [(2,1),(3,1),(2,2),(9,0),(10,0),(10,1),(13,6),(14,6),(14,7),(5,9),(6,9),(6,10),(1,13),(2,13),(11,12),(12,12),(12,13)]: T[y][x]=6
    for x,y in [(7,3),(7,4),(0,6),(15,6),(9,10),(4,14),(14,14)]: T[y][x]=3
    for x,y in [(3,5),(4,6),(5,6),(6,6),(7,5)]: T[y][x]=1                 # occhio a baffo
    for x,y in [(4,5),(5,5),(6,5)]: T[y][x]=2
    for x,y in [(10,12),(11,13),(12,13),(13,12)]: T[y][x]=1
    for x,y in [(11,12),(12,12)]: T[y][x]=2
    for y in range(16):
        for x in range(16):
            if rnd.random()<0.08: T[y][x]=max(1,min(7,T[y][x]+rnd.choice((-1,1))))
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),Cr[T[y][x]]+(255,))
    return im
# ---------- PORTA dell'END: occhio di ender come finestra, rami di chorus intarsiati ----------
def porta_end2():
    C=tela(16,32); rett(C,0,0,15,31,3)
    for y in range(32): C[y][0]=6; C[y][1]=5; C[y][14]=1; C[y][15]=0
    for x in range(16): C[0][x]=6; C[31][x]=0
    # finestra a mandorla (occhio): vuota, con la pupilla a rombo luminosa al centro
    M={4:(6,9),5:(4,11),6:(3,12),7:(3,12),8:(4,11),9:(6,9)}
    for y,(a,b) in M.items():
        for x in range(a,b+1): C[y][x]=-1
        C[y][a-1]=2 if y<7 else 6; C[y][b+1]=6 if y<7 else 2
    for x in range(6,10): C[3][x]=2; C[10][x]=6
    for (x,y) in [(7,5),(8,5),(7,6),(8,6),(7,7),(8,7),(7,8),(8,8)]: C[y][x]=4
    C[6][7]='*'; C[7][8]='*'
    for x in range(2,14): C[12][x]=5; C[13][x]=2
    # pannello basso con un ramo di chorus in rilievo
    rett(C,2,15,13,29,2)
    for x in range(2,14): C[15][x]=1; C[29][x]=5
    for y in range(15,30): C[y][2]=1; C[y][13]=4
    ramo=[(7,28),(7,27),(7,26),(7,25),(8,24),(8,23),(9,22),(10,22),(10,21),(10,20),(8,22),(7,21),(6,21),(5,20),(5,19),(5,18),(8,25),(9,25),(10,25),(11,24),(11,23),(6,24),(5,24),(4,23),(4,22)]
    for x,y in ramo: C[y][x]=6; C[y+1][x]=min(C[y+1][x],1) if (x,y+1) not in ramo else C[y+1][x]
    for x,y in [(10,19),(5,17),(11,22),(4,21)]: C[y][x]='*'
    C[22][3]=0; C[23][3]='*'
    return C
if __name__=='__main__':
    for n in LEGNI:
        da_testo(ALB[n],n).save(f'{OUT}{n}/sapling.png')
        colora_foglie(foglie2(n),n).save(f'{OUT}{n}/leaves.png')
    faggio_corteccia().save(f'{OUT}beech/log.png')
    p=colora(porta_end2(),'end'); p.crop((0,0,16,16)).save(f'{OUT}end/door_top.png'); p.crop((0,16,16,32)).save(f'{OUT}end/door_bottom.png')
