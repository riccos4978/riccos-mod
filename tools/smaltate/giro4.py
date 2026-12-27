import sys; sys.path.insert(0,'/tmp/glz'); from remix import *; from gen import griglia
exec(open('/tmp/glz/giro2.py').read().split("R={")[0].split("from PIL import ImageDraw")[1])
from PIL import ImageDraw
def mezzo(z,w): return [[z[y][x] if x<8 else w[y][15-x] for x in range(16)] for y in range(16)]
def croce(z): return [[z[y if y<8 else 15-y][x if x<8 else 15-x] for x in range(16)] for y in range(16)]
def croce2(z): return [[z[y if y>=8 else 15-y][x if x>=8 else 15-x] for x in range(16)] for y in range(16)]  # dal quarto in basso a destra
P['bordeaux']=pal(0.96,0.08,0.35,0.97)
P['mauve']=pal(0.86,0.30,0.40,0.78)
R={
 'bordeaux':[lambda: croce2(zone('magenta')), lambda: croce(zone('cyan')), lambda: croce2(zone('purple')), lambda: antidiag(zone('gray'))],
 'cream':[lambda: croce2(zone('white')), lambda: croce(zone('red')), lambda: croce2(zone('lime')), lambda: specchio_diag(zone('light_blue'))],
 'mauve':[lambda: croce2(zone('pink')), lambda: croce(zone('blue')), lambda: croce2(zone('yellow')), lambda: mezzo(zone('pink'),zone('purple'))],
 'sage':[lambda: croce2(zone('green')), lambda: croce(zone('black')), lambda: croce2(zone('light_gray')), lambda: antidiag(zone('cyan'))],
}
IT={'bordeaux':'bordeaux','cream':'crema','mauve':'malva','sage':'salvia'}
S=4; cw=32*S+16
img=Image.new('RGB',(4*cw+110,4*(32*S+26)),(45,45,45)); d=ImageDraw.Draw(img)
for r,(c,ops) in enumerate(R.items()):
    y=r*(32*S+26); d.text((8,y+60),IT[c],fill='white')
    for k,op in enumerate(ops):
        t=colora(op(),P[c],seme=r*17+k+200); t.save(f'/tmp/glz/r4_{c}_{k+1}.png')
        a=griglia(t).resize((32*S,32*S),Image.NEAREST); x=110+k*cw
        img.paste(a,(x,y+18)); d.text((x,y+4),f'{c[:2].upper()}{k+7}',fill='white')
img.save('/mnt/user-data/outputs/terracotte_nuove.png')
