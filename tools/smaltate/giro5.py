import sys; sys.path.insert(0,'/tmp/glz'); from remix import *; from gen import griglia
exec(open('/tmp/glz/giro2.py').read().split("R={")[0].split("from PIL import ImageDraw")[1])
from PIL import ImageDraw
def mezzo(z,w): return [[z[y][x] if x<8 else w[y][15-x] for x in range(16)] for y in range(16)]
P['bordeaux']=pal(0.96,0.10,0.40,0.95)
P['mauve']=pal(0.86,0.30,0.40,0.78)
# le scelte di Riccardo finora sono tutte "miste" (quarto da un'altra, metà e metà, contorni sovrapposti): stessa strada
R={
 'bordeaux':[lambda: mezzo(zone('red'),zone('magenta')), lambda: quadrante(zone('pink'),zone('black'),3,2), lambda: sovrapponi(zone('purple'),zone('orange'),0,0), lambda: mezzo(zone('brown'),zone('light_blue'))],
 'cream':[lambda: mezzo(zone('white'),zone('gray')), lambda: quadrante(zone('yellow'),zone('light_gray'),3,2), lambda: sovrapponi(zone('white'),zone('lime'),0,0), lambda: mezzo(zone('yellow'),zone('green'))],
 'mauve':[lambda: mezzo(zone('pink'),zone('blue')), lambda: quadrante(zone('magenta'),zone('cyan'),3,2), lambda: sovrapponi(zone('pink'),zone('brown'),0,0), lambda: mezzo(zone('white'),zone('magenta'))],
 'sage':[lambda: mezzo(zone('green'),zone('gray')), lambda: quadrante(zone('light_gray'),zone('lime'),3,2), lambda: sovrapponi(zone('cyan'),zone('black'),0,0), lambda: mezzo(zone('light_gray'),zone('blue'))],
}
IT={'bordeaux':'bordeaux','cream':'crema','mauve':'malva','sage':'salvia'}
S=4; cw=32*S+16
img=Image.new('RGB',(4*cw+110,4*(32*S+26)),(45,45,45)); d=ImageDraw.Draw(img)
for r,(c,ops) in enumerate(R.items()):
    y=r*(32*S+26); d.text((8,y+60),IT[c],fill='white')
    for k,op in enumerate(ops):
        t=colora(op(),P[c],seme=r*19+k+300); t.save(f'/tmp/glz/r5_{c}_{k+1}.png')
        a=griglia(t).resize((32*S,32*S),Image.NEAREST); x=110+k*cw
        img.paste(a,(x,y+18)); d.text((x,y+4),f'{c[:2].upper()}{k+11}',fill='white')
img.save('/mnt/user-data/outputs/terracotte_nuove.png')
