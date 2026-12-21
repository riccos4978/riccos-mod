import guida as G, sfumature as S, random, colorsys
from ascii import mk
from PIL import Image, ImageDraw
ORIG='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/natura/'
F={}
F['lime']=("""
....#..#.#..#...
...##.##.##.##..
..#.##.###.##.#.
.##..###.###..#.
.#.#.##.#.##.##.
..###.#####.##..
.#.##.##.##.#.#.
..#.####.####.#.
...##.##.##.##..
...#.######.#...
....###..###....
.....######.....
......####......
.......##.......
.......##.......
......####......""","""
...#.#.#.#.#....
..#.#######.#...
.#.###.#.###.#..
..#.#######.#...
.#.###.#.###.#..
..##.#####.##...
....#######.....
.....#####......
......###.......
.......#........""")
F['light_blue']=("""
.##......##..##.
.##.##...##..##.
..#.##.#.##.##..
..####.##.####..
...##..##..##...
.##.##.##.##.##.
.##..######..##.
..##..####..##..
...##.####.##...
....########....
.....######.....
......####......
.......##.......
......####......""","""
.##...##..##...##
..#.#..#..#..#.#.
..###..##.#.###..
...##...###.##...
.##.##..##.##.##.
..##.##.##.##.##.
...###.####.##...
.....########....
.......####......
........##.......""")
F['orange']=("""
.#...#..#...#..#
.#..#...#..#...#
..#.#..#...#..#.
..#..#.#..#..#..
.#...#.#..#..#..
.#..#...#.#.#...
..#.#...#.#.#...
..#..#..##..#...
...#.#..#..#....
...#..#.#.#.....
....#.#.#.#.....
.....######.....
......####......
.......##.......""","""
.#..#..#.#..#..#
.#..#..#.#..#.#.
..#.#..#.#.#..#.
..#..#.#.#.#.#..
...#.#.#.#.#.#..
...#..#.##.#....
....#.#.##.#....
.....######.....
......####......
.......##.......""")
def morbido(m,P,seed):
    r=random.Random(seed); im=Image.new('RGBA',(16,16),(0,0,0,0)); p=im.load(); E=lambda x,y:(x,y) not in m
    ys=[y for x,y in m]; y0,y1=min(ys),max(ys)
    for x,y in m:
        t=1+int((y-y0)/(y1-y0+1)*4.5)          # in alto chiaro, in basso scuro
        if E(x,y-1): t-=1                       # punte e bordo sopra: toni chiari
        if E(x-1,y) and not E(x+1,y): t-=1      # lato in luce
        if E(x+1,y) and not E(x-1,y): t+=1      # lato in ombra
        if E(x,y+1) and y<y1: t+=2              # bordo sotto: scuro saturo
        if r.random()<.2: t+=r.choice((-1,1))  # sporco
        p[x,y]=P[max(0,min(8,t))]+(255,)
    return im
def morto_da(im):  # coralli originali -> morti: stessa luminosita, grigio-beige
    im=im.convert('RGBA'); p=im.load()
    for y in range(16):
        for x in range(16):
            r_,g,b,a=p[x,y]
            if a:
                l=(.3*r_+.59*g+.11*b)/255; c=tuple(int(v*255) for v in colorsys.hsv_to_rgb(.09,.12+.08*(1-l),min(1,.18+.78*l)))
                p[x,y]=c+(a,)
    return im
out={}
for c in ['lime','green','turquoise','light_blue','orange']:
    for k in ('_coral','_coral_fan'):
        if c in F:
            i=0 if k=='_coral' else 1
            out[c+k]=morbido(mk(F[c][i]),S.pal8(G.BASE[c]),c+k); out['dead_'+c+k]=morbido(mk(F[c][i]),S.pal8m(G.BASE[c]),c+k)
        else:
            out[c+k]=Image.open(ORIG+c+k+'.png').convert('RGBA'); out['dead_'+c+k]=morto_da(out[c+k])
import os; os.makedirs('fin4',exist_ok=True)
for k,im in out.items(): im.save('fin4/'+k+'.png')
W=82; cv=Image.new('RGBA',(150+4*W,40+5*W),(34,62,100,255)); d=ImageDraw.Draw(cv)
for i,t in enumerate(['corallo','ventaglio','corallo morto','ventaglio morto']): d.text((150+i*W,12),t,fill='white')
for r_,col in enumerate(['lime','green','turquoise','light_blue','orange']):
    d.text((8,40+r_*W+20),f"{r_+1}. {col.replace('_',' ')}",fill='white')
    d.text((8,40+r_*W+36),'(nuovo)' if col in F else '(originale)',fill=(200,200,200))
    for i,k in enumerate([col+'_coral',col+'_coral_fan','dead_'+col+'_coral','dead_'+col+'_coral_fan']):
        cv.alpha_composite(out[k].resize((64,64),Image.NEAREST),(150+i*W,40+r_*W))
cv.save('/tmp/Coralli v4.png')
