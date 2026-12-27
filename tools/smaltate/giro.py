import sys; sys.path.insert(0,'/tmp/glz'); from remix import *; from gen import griglia
from PIL import ImageDraw
def pal(hb,ha):
    return [ramp(hb,4,0.90,0.70,0.22,0.40), ramp(hb,5,0.80,0.45,0.45,0.80), ramp(ha,5,0.75,0.40,0.55,0.92), ramp(hb,4,0.30,0.08,0.85,1.0)]
C={'bordeaux':(0.96,0.10),'coral':(0.02,0.50),'cream':(0.10,0.07),'forest':(0.38,0.12),'lilac':(0.75,0.28),'mauve':(0.86,0.30),'ochre':(0.10,0.02),'sage':(0.27,0.75),'teal':(0.50,0.11)}
IT={'bordeaux':'bordeaux','coral':'corallo','cream':'crema','forest':'bosco','lilac':'lilla','mauve':'malva','ochre':'ocra','sage':'salvia','teal':'verde acqua'}
P={k:pal(*v) for k,v in C.items()}
P['cream']=[ramp(0.08,4,0.75,0.55,0.30,0.50),ramp(0.10,5,0.45,0.25,0.65,0.88),ramp(0.06,5,0.70,0.45,0.45,0.75),ramp(0.11,4,0.20,0.05,0.90,1.0)]
P['sage']=[ramp(0.30,4,0.6,0.45,0.25,0.42),ramp(0.27,5,0.40,0.20,0.50,0.80),ramp(0.12,5,0.35,0.15,0.75,0.95),ramp(0.20,4,0.15,0.04,0.88,1.0)]
R={
 'bordeaux':[lambda: specchio_diag(zone('magenta')), lambda: sovrapponi(zone('pink'),zone('red'),0,0)],
 'coral':[lambda: quadrante(zone('light_blue'),zone('orange'),3,2), lambda: specchio_diag(zone('lime'))],
 'cream':[lambda: specchio_diag(zone('purple')), lambda: sovrapponi(zone('white'),zone('cyan'),0,0)],
 'forest':[lambda: specchio_diag(zone('green')), lambda: quadrante(zone('brown'),zone('lime'),0,1)],
 'lilac':[lambda: specchio_diag(zone('light_gray')), lambda: sovrapponi(zone('yellow'),zone('blue'),0,0)],
 'mauve':[lambda: specchio_diag(zone('pink')), lambda: quadrante(zone('magenta'),zone('white'),3,0)],
 'ochre':[lambda: specchio_diag(zone('orange')), lambda: sovrapponi(zone('brown'),zone('black'),0,0)],
 'sage':[lambda: specchio_diag(zone('gray')), lambda: quadrante(zone('cyan'),zone('purple'),3,2)],
 'teal':[lambda: specchio_diag(zone('blue')), lambda: sovrapponi(zone('light_blue'),zone('green'),0,0)],
}
S=4; cw=32*S+16
img=Image.new('RGB',(2*cw+130,9*(32*S+26)),(45,45,45)); d=ImageDraw.Draw(img)
for r,(c,ops) in enumerate(R.items()):
    y=r*(32*S+26); d.text((8,y+60),IT[c],fill='white')
    for k,op in enumerate(ops):
        t=colora(op(),P[c],seme=r*7+k); t.save(f'/tmp/glz/rx_{c}_{k+1}.png')
        a=griglia(t).resize((32*S,32*S),Image.NEAREST); x=130+k*cw
        img.paste(a,(x,y+18)); d.text((x,y+4),f'{c[:2].upper()}{k+1}',fill='white')
img.save('/mnt/user-data/outputs/terracotte_nuove.png')
