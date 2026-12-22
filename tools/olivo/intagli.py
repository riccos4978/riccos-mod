import random
from PIL import Image
def scala(c6): return dict(zip('OdmblL',c6))
OLIVO=scala([(94,64,40),(138,102,68),(171,135,95),(195,162,122),(213,185,146),(230,210,176)])
WP=sorted({p[:3] for p in Image.open('/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/willow_planks.png').convert('RGBA').getdata()},key=sum)
import colorsys
def schiari(c,v,sat):
    h,s_,vv=colorsys.rgb_to_hsv(*[x/255 for x in c]); return tuple(int(min(1,x)*255) for x in colorsys.hsv_to_rgb(h,s_*sat,min(1,vv*v)))
SALICE=scala([WP[0],WP[1],WP[3],WP[5],schiari(WP[6],1.08,0.9),schiari(WP[6],1.2,0.78)])
def rilievo(mot,P,seed):
    r=random.Random(seed); im=Image.new('RGBA',(16,16)); px=im.load()
    R=lambda x,y: 0<=x<12 and 0<=y<12 and mot[y][x]=='#'
    for y in range(16):
        for x in range(16):
            if y==0: c='L'
            elif y==15: c='O'
            elif x==0: c='l'
            elif x==15: c='O'
            elif y==1: c='l' if x<14 else 'b'
            elif y==14: c='d'
            elif x==1: c='b'
            elif x==14: c='d'
            else:
                ix,iy=x-2,y-2
                if R(ix,iy):
                    if not R(ix-1,iy) or not R(ix,iy-1): c='L'
                    elif not R(ix+1,iy) or not R(ix,iy+1): c='b'
                    else: c='l'
                else:
                    c='O' if ((R(ix-1,iy) and R(ix,iy-1)) or (iy==0 and ix==0)) else 'd' if (R(ix-1,iy) or R(ix,iy-1) or R(ix-1,iy-1) or iy==0 or ix==0) else 'm'
            px[x,y]=P[c]+(255,)
    ordine='OdmblL'
    for _ in range(12):
        x,y=r.randrange(2,14),r.randrange(2,14); c=px[x,y][:3]; vals=[P[q] for q in ordine]
        k=vals.index(c)
        if 1<=k<=4: px[x,y]=vals[k+r.choice((-1,1))]+(255,)
    return im
OLIVO_LATO=[   # rametto d'olivo: stelo dritto, coppie di foglie e due olive in basso
".....##.....",
"....####....",
".##..##..##.",
"####.##.####",
".###.##.###.",
"...#.##.#...",
".##..##..##.",
"####.##.####",
".###.##.###.",
"...#.##.#...",
"..##.##.##..",
".###....###.",
]
OLIVO_SOPRA=[  # quattro foglie a croce e un'oliva al centro
".....##.....",
"....####....",
"....####....",
".....##.....",
".##......##.",
"####.##.####",
"####.##.####",
".##......##.",
".....##.....",
"....####....",
"....####....",
".....##.....",
]
SALICE_LATO=[  # ramo ad arco e rami che pendono, con le foglioline (la versione che ti piaceva)
"############",
"##........##",
"#.##.##.##.#",
"..#..##..#..",
".###.#..###.",
"..#..##..#..",
"..#..#...#..",
".###.##.###.",
"..#..#...#..",
"..#..##..#..",
".###.#..###.",
"..#......#..",
]
SALICE_SOPRA=[  # corona di foglie
"....####....",
"..##....##..",
".#..####..#.",
".#.#....#.#.",
"#.#..##..#.#",
"#.#.####.#.#",
"#.#.####.#.#",
"#.#..##..#.#",
".#.#....#.#.",
".#..####..#.",
"..##....##..",
"....####....",
]
O='/tmp/olivo/out/'
rilievo(OLIVO_LATO,OLIVO,1).save(O+'carved_olive.png'); rilievo(OLIVO_SOPRA,OLIVO,2).save(O+'carved_olive_top.png')
rilievo(SALICE_LATO,SALICE,3).save(O+'carved_willow.png'); rilievo(SALICE_SOPRA,SALICE,4).save(O+'carved_willow_top.png')
