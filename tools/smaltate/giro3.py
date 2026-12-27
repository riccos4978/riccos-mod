import sys; sys.path.insert(0,'/tmp/glz'); from remix import *; from gen import griglia
exec(open('/tmp/glz/giro2.py').read().split("R={")[0].split("from PIL import ImageDraw")[1])  # pal, antidiag, P
from PIL import ImageDraw
def mezzo(z,w):  # metà sinistra da z, metà destra da w specchiata
    return [[z[y][x] if x<8 else w[y][15-x] for x in range(16)] for y in range(16)]
def croce(z):  # simmetria a 4 vie dal quarto in alto a sinistra
    return [[z[y if y<8 else 15-y][x if x<8 else 15-x] for x in range(16)] for y in range(16)]
P['bordeaux']=pal(0.96,0.08,0.35,0.97)
P['mauve']=pal(0.86,0.13,0.30,0.97)
P['lilac']=pal(0.76,0.13,0.30,0.98)
R={
 'bordeaux':[lambda: croce(zone('orange')), lambda: mezzo(zone('red'),zone('brown')), lambda: antidiag(sovrapponi(zone('light_gray'),zone('red'),0,0))],
 'cream':[lambda: croce(zone('light_gray')), lambda: mezzo(zone('white'),zone('yellow')), lambda: antidiag(zone('brown'))],
 'lilac':[lambda: croce(zone('magenta')), lambda: antidiag(zone('lime')), lambda: mezzo(zone('purple'),zone('cyan'))],
 'mauve':[lambda: croce(zone('pink')), lambda: antidiag(zone('orange')), lambda: mezzo(zone('magenta'),zone('red'))],
 'ochre':[lambda: croce(zone('yellow')), lambda: antidiag(zone('brown')), lambda: mezzo(zone('orange'),zone('black'))],
 'sage':[lambda: croce(zone('green')), lambda: antidiag(zone('white')), lambda: mezzo(zone('gray'),zone('light_gray'))],
}
IT={'bordeaux':'bordeaux','cream':'crema','lilac':'lilla','mauve':'malva','ochre':'ocra','sage':'salvia'}
S=4; cw=32*S+16
img=Image.new('RGB',(3*cw+120,6*(32*S+26)),(45,45,45)); d=ImageDraw.Draw(img)
for r,(c,ops) in enumerate(R.items()):
    y=r*(32*S+26); d.text((8,y+60),IT[c],fill='white')
    for k,op in enumerate(ops):
        t=colora(op(),P[c],seme=r*13+k+90); t.save(f'/tmp/glz/r3_{c}_{k+1}.png')
        a=griglia(t).resize((32*S,32*S),Image.NEAREST); x=120+k*cw
        img.paste(a,(x,y+18)); d.text((x,y+4),f'{c[:2].upper()}{k+4}',fill='white')
img.save('/mnt/user-data/outputs/terracotte_nuove.png')
