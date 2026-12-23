exec(open('/home/claude/riccos-mod/tools/pietre/pietre.py').read().split("PEZZI=")[0])
import random, os
os.chdir('/tmp/v4')
OLI=rampa(0.229,12,0.75,0.40,0.38,0.90,0.046)
def img(T):
    im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),OLI[max(0,min(11,T[y][x]))]+(255,))
    return im
rnd=random.Random(5)
def nodulo(T,cx,cy,forma):
    # forma: righe del nodulo disegnate a mano, '#' pieno; luce in alto a sinistra, ombra in basso a destra
    pts=[(x,y) for y,r in enumerate(forma) for x,c in enumerate(r) if c=='#']
    S=set(pts)
    for x,y in pts:
        v=8
        if (x,y-1) not in S or (x-1,y) not in S: v=10
        if (x,y+1) not in S or (x+1,y) not in S: v=6
        T[(cy+y)%16][(cx+x)%16]=v
    for x,y in pts:
        if (x,y+1) not in S: T[(cy+y+1)%16][(cx+x)%16]=1      # ombra portata sulla massa scura
    T[(cy+1)%16][(cx+1)%16]=11                                   # riflesso vetroso
F1=[".##.","####","####",".##."]
F2=[".###.","#####","#####","####.",".##.."]
F3=["##.","###",".##"]
F4=[".##","###","##."]
def lato():
    T=[[1+rnd.choice((0,0,0,1)) for x in range(16)] for y in range(16)]
    nodulo(T,3,1,F2); nodulo(T,10,4,F3); nodulo(T,4,9,F1); nodulo(T,9,11,F2)
    for y in range(16): T[y][0]=max(T[y][0],4); T[y][1]=max(T[y][1],3); T[y][14]=min(T[y][14],1); T[y][15]=0
    return T
img(lato()).save('olivina_col_lato.png')
def cima():
    T=[[1+rnd.choice((0,0,0,1)) for x in range(16)] for y in range(16)]
    nodulo(T,2,2,F1); nodulo(T,9,3,F3); nodulo(T,5,8,F2); nodulo(T,11,10,F1); nodulo(T,1,11,F3)
    for i in range(16):
        T[0][i]=5; T[i][0]=5; T[15][i]=0; T[i][15]=0
    return T
img(cima()).save('olivina_col_cima.png')
