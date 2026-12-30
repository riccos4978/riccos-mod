from PIL import Image, ImageDraw
import random
# rampa del ferro battuto: scuri più saturi (verso il blu-nero), chiari meno saturi
O=(22,22,32); D=(40,40,50); B=(62,62,70); L=(92,92,97); H=(124,124,126)
def ombreggia(rows, seme=1, piastra=False):
    """rows: 16 stringhe, '#' ferro, '.' vuoto, 'p' piastra piena, 'r' ribattino."""
    im=Image.new('RGBA',(16,16),(0,0,0,0)); px=im.load(); r=random.Random(seme)
    def f(x,y): return 0<=x<16 and 0<=y<16 and rows[y][x] in '#pr'
    for y in range(16):
        for x in range(16):
            c=rows[y][x]
            if c=='.': continue
            if c=='r': px[x,y]=H+(255,); continue
            su,sx,giu,dx=f(x,y-1),f(x-1,y),f(x,y+1),f(x+1,y)
            if not sx and not dx:          # tondino verticale sottile: corpo medio, punta in luce, piede in ombra
                col=L if not su else O if not giu else B
            elif not su and not giu:       # tondino orizzontale sottile
                col=L if not sx else O if not dx else B
            elif not su or not sx: col=L   # luce da in alto a sinistra
            elif not giu or not dx: col=O  # contorno in basso a destra, più scuro e saturo
            else: col=B if c=='#' else (D if (x*3+y)%5 else B)
            if r.random()<0.08: col={L:H,B:L,O:D,D:B}.get(col,col)   # sporco
            px[x,y]=col+(255,)
    return im
LANCE=["..##......##....",
       ".####....####...",
       "######..######..",
       "..##......##....",
       "################",
       "..##......##....",
       "..##......##....",
       "..##..#...##..#.",
       "..##.#.#..##.#.#",
       "..##..#...##..#.",
       "..##......##....",
       "..##......##....",
       "..##......##....",
       "################",
       "..##......##....",
       "..##......##...."]
RICCIOLI=["################",
          "##......##......",
          "##..###.##..###.",
          "##.#...###.#...#",
          "##.#.#..##.#.#..",
          "##..##..##..##..",
          "##......##......",
          "##...##.##...##.",
          "##..#..###..#..#",
          "##..#.#.##..#.#.",
          "##...#..##...#..",
          "##......##......",
          "##......##......",
          "################",
          "##......##......",
          "##......##......"]
ROMBI=["################",
       "#......##......#",
       ".#....#..#....#.",
       "..#..#....#..#..",
       "...##......##...",
       "...##......##...",
       "..#..#....#..#..",
       ".#....#..#....#.",
       "#......##......#",
       "#......##......#",
       ".#....#..#....#.",
       "..#..#....#..#..",
       "...##......##...",
       "...##......##...",
       "..#..#....#..#..",
       "################"]
PORTA_SU=["pppppppppppppppp",
          "pp...#....#...pp",
          "pp..###..###..pp",
          "pp...#....#...pp",
          "pp...#....#...pp",
          "pp..#.#..#.#..pp",
          "pp.#...##...#.pp",
          "pp.#..#..#..#.pp",
          "pp..##....##..pp",
          "pp...#....#...pp",
          "pp...#....#...pp",
          "pp...#....#...pp",
          "pp...#....#...pp",
          "pp...#....#...pp",
          "pp...#....#...pp",
          "pppppppppppppppp"]
PORTA_GIU=["pppppppppppppppp",
           "pprpppppppppprpp",
           "pppppppppppppppp",
           "pp...#....#...pp",
           "pp...#....#...pp",
           "pp..#.#..#.#..pp",
           "pp...#....#...pp",
           "pp...#....#...pp",
           "pppppppppppppppp",
           "pprpppppppppprpp",
           "pppppppppppppppp",
           "pppppppppppppppp",
           "pprpppppppppprpp",
           "pppppppppppppppp",
           "pppppppppppppppp",
           "pppppppppppppppp"]
BOTOLA=["pppppppppppppppp",
        "pr............rp",
        "p..#...##...#..p",
        "p.###.#..#.###.p",
        "p..#..#..#..#..p",
        "p..#...##...#..p",
        "p..#........#..p",
        "pppppppppppppppp",
        "pppppppppppppppp",
        "p..#........#..p",
        "p..#...##...#..p",
        "p..#..#..#..#..p",
        "p.###.#..#.###.p",
        "p..#...##...#..p",
        "pr............rp",
        "pppppppppppppppp"]
BLOCCO=["pppppppppppppppp",
        "prppppppppppprpp",
        "pppppppppppppppp",
        "ppp####pp####ppp",
        "ppp#pppppppp#ppp",
        "ppp#pp####pp#ppp",
        "ppppp#pppp#ppppp",
        "ppppp#pprp#ppppp",
        "ppppp#pppp#ppppp",
        "ppp#pp####pp#ppp",
        "ppp#pppppppp#ppp",
        "ppp####pp####ppp",
        "pppppppppppppppp",
        "prppppppppppprpp",
        "pppppppppppppppp",
        "pppppppppppppppp"]
