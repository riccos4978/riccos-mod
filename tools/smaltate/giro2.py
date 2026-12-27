import sys; sys.path.insert(0,'/tmp/glz'); from remix import *; from gen import griglia
from PIL import ImageDraw
def antidiag(z):  # simmetria sull'altra diagonale
    return [[z[y][x] if x+y<=15 else z[15-x][15-y] for x in range(16)] for y in range(16)]
def pal(hb,ha,sa=0.55,va=0.85):
    return [ramp(hb,4,0.85,0.65,0.22,0.40), ramp(hb,5,0.75,0.40,0.45,0.80), ramp(ha,5,sa,sa*0.5,va*0.6,va), ramp(hb,4,0.25,0.06,0.85,1.0)]
P={
 'bordeaux':pal(0.96,0.11,0.45,0.95),
 'cream':[ramp(0.07,4,0.65,0.5,0.35,0.55),ramp(0.10,5,0.40,0.20,0.70,0.92),ramp(0.08,5,0.55,0.35,0.55,0.80),ramp(0.12,4,0.15,0.04,0.92,1.0)],
 'lilac':pal(0.75,0.80,0.35,0.95),
 'mauve':pal(0.86,0.33,0.35,0.70),
 'ochre':[ramp(0.07,4,0.85,0.7,0.35,0.55),ramp(0.11,5,0.90,0.55,0.60,0.95),ramp(0.03,5,0.75,0.5,0.45,0.75),ramp(0.12,4,0.30,0.08,0.88,1.0)],
 'sage':[ramp(0.32,4,0.55,0.40,0.25,0.42),ramp(0.27,5,0.35,0.18,0.55,0.82),ramp(0.12,5,0.30,0.12,0.80,0.97),ramp(0.22,4,0.12,0.03,0.90,1.0)],
}
R={
 'bordeaux':[lambda: antidiag(zone('red')), lambda: quadrante(zone('purple'),zone('pink'),3,2), lambda: sovrapponi(zone('yellow'),zone('magenta'),0,0)],
 'cream':[lambda: antidiag(zone('white')), lambda: specchio_diag(zone('yellow')), lambda: quadrante(zone('gray'),zone('black'),3,2)],
 'lilac':[lambda: specchio_diag(zone('cyan')), lambda: antidiag(zone('purple')), lambda: quadrante(zone('light_gray'),zone('white'),0,2)],
 'mauve':[lambda: antidiag(zone('pink')), lambda: specchio_diag(zone('magenta')), lambda: sovrapponi(zone('purple'),zone('white'),0,0)],
 'ochre':[lambda: antidiag(zone('yellow')), lambda: specchio_diag(zone('black')), lambda: quadrante(zone('orange'),zone('red'),3,2)],
 'sage':[lambda: antidiag(zone('green')), lambda: specchio_diag(zone('light_gray')), lambda: quadrante(zone('gray'),zone('cyan'),0,1)],
}
IT={'bordeaux':'bordeaux','cream':'crema','lilac':'lilla','mauve':'malva','ochre':'ocra','sage':'salvia'}
S=4; cw=32*S+16
img=Image.new('RGB',(3*cw+120,6*(32*S+26)),(45,45,45)); d=ImageDraw.Draw(img)
for r,(c,ops) in enumerate(R.items()):
    y=r*(32*S+26); d.text((8,y+60),IT[c],fill='white')
    for k,op in enumerate(ops):
        t=colora(op(),P[c],seme=r*11+k+50); t.save(f'/tmp/glz/r2_{c}_{k+1}.png')
        a=griglia(t).resize((32*S,32*S),Image.NEAREST); x=120+k*cw
        img.paste(a,(x,y+18)); d.text((x,y+4),f'{c[:2].upper()}{k+1}',fill='white')
img.save('/mnt/user-data/outputs/terracotte_nuove.png')
