exec(open('/tmp/ferro/ferro.py').read().split('LANCE=')[0])
def tela(c='.'): return [[c]*16 for _ in range(16)]
def put(g,x,y,c='#'): g[y%16][x%16]=c
def sprite(g,x0,y0,s,spec=False):
    for j,row in enumerate(s):
        for i,ch in enumerate(row):
            if ch!='.': put(g,x0+(len(row)-1-i if spec else i),y0+j,ch)
def rows(g): return [''.join(r) for r in g]
# voluta disegnata a mano: una C che si arriccia verso l'interno
VOL=[".###.",
     "#...#",
     "#.#.#",
     "#..#.",
     ".#...",
     "..#..",
     "..#.."]
VOLG=[".##.",   # voluta piccola
      "#..#",
      "#.#.",
      ".#.."]
FOGLIA=["..##..",".####.","######",".####.","..##.."]
def anello(g,cx,cy):
    for dx,dy in [(0,-1),(1,-1),(-1,0),(2,0),(-1,1),(2,1),(0,2),(1,2)]: put(g,cx+dx,cy+dy)
# --- inferriate ---
def lira():
    g=tela()
    for x in range(16): put(g,x,0); put(g,x,1)
    for y in range(16): put(g,7,y); put(g,8,y)
    # due volute a specchio che salgono e due che scendono, attaccate al tondino centrale
    sprite(g,2,3,VOL); sprite(g,9,3,VOL,True)
    sprite(g,2,15-3-6,VOL[::-1]); sprite(g,9,15-3-6,VOL[::-1],True)
    for y in (9,10): put(g,6,y); put(g,9,y)
    for y in (5,6): put(g,6,y); put(g,9,y)
    return rows(g)
def recinto():
    g=tela()
    for b in (3,11):
        for y in range(3,16): put(g,b,y); put(g,b+1,y)
        sprite(g,b-2,0,FOGLIA)
    for x in range(16): put(g,x,6); put(g,x,15)
    anello(g,7,9); anello(g,15,9)
    for y in (7,8): put(g,7,y); put(g,8,y); put(g,15,y); put(g,0,y)
    for y in (12,13,14): put(g,7,y); put(g,8,y); put(g,15,y); put(g,0,y)
    return rows(g)
def rosone():
    g=tela()
    for i in range(16): put(g,i,0); put(g,0,i)
    # rombo con il fiore in mezzo
    for k in range(8): put(g,8+k,1+k); put(g,8-k,1+k); put(g,8+k,15-k); put(g,8-k,15-k)
    for dx,dy in [(0,-2),(0,2),(-2,0),(2,0),(-1,-1),(1,-1),(-1,1),(1,1)]: put(g,8+dx,8+dy)
    put(g,8,8,'r')
    return rows(g)
# --- porte ---
def porta_lira():
    su=tela('.'); giu=tela('.')
    for g in (su,giu):
        for y in range(16): put(g,0,y,'p'); put(g,1,y,'p'); put(g,14,y,'p'); put(g,15,y,'p')
    for x in range(16): put(su,x,0,'p'); put(su,x,1,'p'); put(giu,x,15,'p'); put(giu,x,14,'p')
    for y in range(2,16): put(su,7,y); put(su,8,y)
    sprite(su,2,3,VOL); sprite(su,9,3,VOL,True); sprite(su,3,10,VOLG); sprite(su,9,10,VOLG,True)
    for y in (5,6,11): put(su,6,y); put(su,9,y)
    for y in (0,1,2,3): put(giu,7,y); put(giu,8,y)
    for x in range(2,14):
        for y in range(4,14): put(giu,x,y,'p')
    for x in range(4,12): put(giu,x,6,'#'); put(giu,x,11,'#')
    for y in range(6,12): put(giu,4,y,'#'); put(giu,11,y,'#')
    for p in [(3,5),(12,5),(3,12),(12,12)]: put(giu,*p,'r')
    put(giu,12,8,'r')   # la maniglia
    return rows(su),rows(giu)
def porta_arco():
    su=tela('.'); giu=tela('.')
    for g in (su,giu):
        for y in range(16): put(g,0,y,'p'); put(g,15,y,'p')
    for x in range(16): put(su,x,0,'p'); put(giu,x,15,'p')
    # arco a tutto sesto con i raggi, come una lunetta
    arco=[(2,7),(2,6),(3,5),(3,4),(4,3),(5,2),(6,2),(7,1),(8,1),(9,2),(10,2),(11,3),(12,4),(12,5),(13,6),(13,7)]
    for p in arco: put(su,*p)
    for x in range(1,15): put(su,x,8)
    for p in [(7,2),(8,2),(7,3),(8,3),(7,4),(8,4),(7,5),(8,5),(7,6),(8,6),(7,7),(8,7),(4,5),(5,6),(6,7),(11,5),(10,6),(9,7)]: put(su,*p)
    for b in (4,7,8,11):
        for y in range(9,16): put(su,b,y)
        for y in range(0,9): put(giu,b,y)
    for x in range(1,15): put(giu,x,9)
    for x in range(1,15):
        for y in range(10,15): put(giu,x,y,'p')
    for p in [(2,11),(13,11),(2,13),(13,13)]: put(giu,*p,'r')
    put(giu,12,4,'r')
    return rows(su),rows(giu)
# --- botole ---
def botola_quadri():
    g=tela('.')
    for i in range(16): put(g,i,0,'p'); put(g,i,15,'p'); put(g,0,i,'p'); put(g,15,i,'p'); put(g,i,7,'p'); put(g,i,8,'p'); put(g,7,i,'p'); put(g,8,i,'p')
    for cx,cy in [(3,3),(11,3),(3,11),(11,11)]: anello(g,cx,cy)
    for p in [(1,1),(14,1),(1,14),(14,14)]: put(g,*p,'r')
    return rows(g)
def botola_croce():
    g=tela('.')
    for i in range(16): put(g,i,0,'p'); put(g,i,15,'p'); put(g,0,i,'p'); put(g,15,i,'p')
    for k in range(1,15): put(g,k,k); put(g,15-k,k)
    anello(g,7,7)
    for x in range(5,11): put(g,x,2); put(g,x,13)
    return rows(g)
# --- blocchi ---
def blocco_riquadri():
    g=tela('p')
    for x in range(16): put(g,x,7,'#'); put(g,x,8,'#')
    for y in range(16): put(g,7,y,'#'); put(g,8,y,'#')
    for cx,cy in [(3,3),(12,3),(3,12),(12,12)]: put(g,cx,cy,'r')
    return rows(g)
def blocco_fasce():
    g=tela('p')
    for y in (0,5,10,15):
        for x in range(16): put(g,x,y,'#')
    for y,xs in [(2,(2,7,12)),(7,(4,9,14)),(12,(2,7,12))]:
        for x in xs: put(g,x,y,'r')
    return rows(g)
