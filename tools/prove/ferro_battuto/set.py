exec(open('/tmp/ferro/forme.py').read())
import os, random
os.chdir('/tmp/ferro')
def mix(a,b,t): return tuple(int(a[k]*(1-t)+b[k]*t) for k in range(3))
def sfumata(rows, seme, yoff=0, tot=16):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); px=im.load(); r=random.Random(seme)
    def f(x,y): return 0<=x<16 and 0<=y<16 and rows[y][x] in '#prq'
    for y in range(16):
        for x in range(16):
            c=rows[y][x]
            if c=='.': continue
            if c=='r': px[x,y]=H+(255,); continue
            s,sx,g,dx=f(x,y-1),f(x-1,y),f(x,y+1),f(x+1,y)
            if c=='q': col=mix(L,B,0.35) if (y>0 and rows[y-1][x]=='p') or (x>0 and rows[y][x-1]=='p') else mix(O,D,0.45)
            elif x==0 and rows[y][1]=='.' and c=='#': col=mix(L,B,0.35)
            elif x==15 and rows[y][14]=='.' and c=='#': col=mix(O,D,0.45)
            elif not sx and not dx: col=mix(L,B,0.5) if not s else mix(O,D,0.5) if not g else B
            elif not s and not g: col=mix(L,B,0.4) if not sx else mix(O,D,0.5) if not dx else B
            elif not s or not sx: col=mix(L,B,0.35)
            elif not g or not dx: col=mix(O,D,0.45)
            else:
                col=B if c=='#' else D
                if c=='p' and (not f(x-2,y) or not f(x,y-2)): col=mix(D,B,0.5)
            col=mix(col,mix(col,O,0.5),(y+yoff)/tot*0.35)
            if r.random()<0.06: col=mix(col,L,0.25)
            px[x,y]=col+(255,)
    return im
S_=[".###..","#...#.","#.##..","#.....",".#....","..##..","....#.",".....#","..##.#",".#...#","..###."]
def cornice(g,c='p'):
    for i in range(16): put(g,i,0,c); put(g,i,15,c); put(g,0,i,c); put(g,15,i,c)
# --- botole ---
def t_anelli():
    g=tela(); cornice(g)
    for i in range(16): put(g,i,7); put(g,i,8); put(g,7,i); put(g,8,i)
    for cx,cy in [(3,3),(11,3),(3,11),(11,11)]: anello(g,cx,cy)
    for p in [(1,1),(14,1),(1,14),(14,14)]: put(g,*p,'r')
    return rows(g)
def t_croce():
    g=tela(); cornice(g)
    for k in range(1,15): put(g,k,k); put(g,15-k,k)
    anello(g,7,7)
    return rows(g)
def t_ricci():
    g=tela(); cornice(g)
    for y in range(16): put(g,7,y); put(g,8,y)
    sprite(g,1,2,S_); sprite(g,9,2,S_,True)
    for p in [(1,1),(14,1),(1,14),(14,14)]: put(g,*p,'r')
    return rows(g)
# --- cancelli (pannello tra i pali) ---
def c_ricci():
    g=tela()
    for y in range(16): put(g,0,y); put(g,1,y); put(g,14,y); put(g,15,y)
    for x in range(16): put(g,x,3); put(g,x,14)
    for y in range(3,15): put(g,7,y); put(g,8,y)
    sprite(g,2,4,S_[:10]); sprite(g,9,4,S_[:10],True)
    # punte a lancia in cima ai montanti
    for b in (0,7,14):
        put(g,b,1); put(g,b+1,1); put(g,b,2); put(g,b+1,2); put(g,b,0) if b<14 else None; put(g,b+1,0) if b>0 else None
    return rows(g)
def c_arco():
    g=tela()
    for y in range(16): put(g,0,y); put(g,1,y); put(g,14,y); put(g,15,y)
    for x in range(16): put(g,x,14)
    arco=[(2,6),(2,5),(3,4),(4,3),(5,2),(6,2),(7,1),(8,1),(9,2),(10,2),(11,3),(12,4),(13,5),(13,6)]
    for p in arco: put(g,*p)
    for x in range(2,14): put(g,x,7)
    for b in (4,7,8,11):
        for y in range(2,15):
            if g[y][b]=='.' and (y>=7 or b in (7,8)): put(g,b,y)
    for p in [(4,5),(5,6),(11,5),(10,6)]: put(g,*p)
    return rows(g)
# --- blocchi ---
def b_ricciolo():
    g=tela('p')
    for i in range(16): put(g,i,0,'q'); put(g,0,i,'q')
    # un ricciolo grande a rilievo sulla piastra
    big=[".####...","#....#..","#.##..#.","#.#.#.#.","#..#..#.",".#....#.","..####..","........"]
    for j,row in enumerate(big):
        for i,ch in enumerate(row):
            if ch=='#': put(g,4+i,4+j,'q')
    for p in [(2,2),(13,2),(2,13),(13,13)]: put(g,*p,'r')
    return rows(g)
def b_fasce():
    g=tela('p')
    for y in (0,8):
        for x in range(16): put(g,x,y,'q')
    for y in range(16): put(g,0,y,'q')
    for y,xs in [(3,(3,8,13)),(11,(3,8,13))]:
        for x in xs: put(g,x,y,'r')
    return rows(g)
