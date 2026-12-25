"""Tappeti dei lama nei colori nuovi: stessa sagoma e stesse frange del vanilla, toni presi dalla lana del colore,
motivi nuovi disegnati a mano sul dorso (pannello 20x11) e sul fianco (8x11)."""
from PIL import Image
import numpy as np
V='/home/claude/jar264/assets/minecraft/textures/entity/equipment/llama_body/'
R='/home/claude/riccos-mod/src/main/resources/assets/'
OUT=R+'minecraft/textures/entity/equipment/llama_body/'
base=np.array(Image.open(V+'red.png').convert('RGBA')).astype(int)
op=base[:,:,3]>0
giallo=op&(base[:,:,0]>240)&(base[:,:,1]>140)&(base[:,:,2]<30)
lum=base[:,:,:3].mean(axis=2)

def toni_lana(c):
    a=np.array(Image.open(R+f'riccos/textures/block/{c}_wool.png').convert('RGB')).reshape(-1,3)
    a=a[np.argsort(a.mean(axis=1))]
    return a
def rampa(cols):  # lista di 3-4 colori dal scuro al chiaro
    return [np.array(c) for c in cols]
def pick(rmp,t):
    t=min(max(t,0),0.999); return rmp[int(t*len(rmp))]

# lettere dei motivi: . = lascia il fondo, A/B/C = accenti (scuro, medio, chiaro), D = fondo scuro, L = fondo chiaro
MOTIVI={
 'bordeaux':{  # tappeto persiano: medaglione a rombo oro e rosa antico, angoli
  'dorso':[ # 16x9 a partire da x=56,y=15
   "B..............B",
   "...............A",
   ".......CC.......",
   "......CAAC......",
   ".....CABBAC.....",
   "......CAAC......",
   ".......CC.......",
   "A...............",
   "B..............B"],
  'fianco':[  # 5x9 a partire da x=29,y=15
   ".....",
   "..C..",
   ".CAC.",
   "..C..",
   ".....",
   "..C..",
   ".CAC.",
   "..C..",
   "....."]},
 'coral':{  # mare: onda turchese con cresta bianca, conchiglie
  'dorso':[
   "....C.......C...",
   "................",
   "C..CC..C..CC..C.",
   ".CCBBCCBCCBBCCBC",
   "BBAABBABBAABBABB",
   "AA..AA..AA..AA..",
   "................",
   "..C.....C....C..",
   "................"],
  'fianco':[
   ".....",
   "..C..",
   ".....",
   "C.CC.",
   "BBBBC",
   "AAAAB",
   ".....",
   ".C...",
   "....."]},
 'sage':{  # rametto di salvia: foglie scure, stelo chiaro, fiorellini
  'dorso':[
   "..........B.....",
   "...B.....BAB.C..",
   "..BAB...BA.C....",
   "...BCB.BA..C....",
   "....CCCCCCC.....",
   "...BAB.BA.BAB...",
   "..BA....BA..B...",
   "..B......B......",
   "................"],
  'fianco':[
   ".....",
   "..B..",
   ".BAB.",
   "..C..",
   "..C..",
   ".BCB.",
   "BA.AB",
   "..C..",
   "....."]},
 'ochre':{  # kilim: zig-zag terracotta e bruno, puntini
  'dorso':[
   "C...C...C...C...",
   "................",
   "A...A...A...A...",
   "BA.ABA.ABA.ABA.A",
   ".BAB.BAB.BAB.BAB",
   "..B...B...B...B.",
   "................",
   "..C...C...C...C.",
   "................"],
  'fianco':[
   "C...C",
   ".....",
   "A...A",
   "BA.AB",
   ".BAB.",
   "..B..",
   ".....",
   "..C..",
   "....."]},
}
ACCENTI={  # A scuro, B medio, C chiaro; FRANGIA = colore delle frange e righe delle cinghie (3 toni)
 'bordeaux':dict(A=(150,98,28),B=(214,160,52),C=(232,170,170),FR=[(150,98,28),(204,148,44),(236,190,86)]),
 'coral':dict(A=(22,112,118),B=(48,164,160),C=(246,240,226),FR=[(22,112,118),(44,152,150),(96,198,190)]),
 'sage':dict(A=(70,90,58),B=(96,118,80),C=(232,226,200),FR=[(196,188,156),(222,214,184),(240,236,214)]),
 'ochre':dict(A=(150,62,36),B=(92,54,30),C=(246,226,170),FR=[(92,54,30),(126,74,40),(150,62,36)]),
}
def fai(c):
    lana=toni_lana(c)
    fondo=lana[int(len(lana)*0.08):int(len(lana)*0.95)]
    out=np.zeros_like(base)
    fl=lum[op&~giallo]; lo,hi=fl.min(),fl.max()
    gl=lum[giallo]; glo,ghi=gl.min(),gl.max()
    fr=rampa(ACCENTI[c]['FR'])
    for y,x in zip(*np.nonzero(op)):
        if giallo[y,x]:
            out[y,x,:3]=pick(fr,(lum[y,x]-glo)/max(1,ghi-glo))
        else:
            out[y,x,:3]=fondo[int((lum[y,x]-lo)/max(1,hi-lo)*(len(fondo)-1))]
        out[y,x,3]=255
    for nome,(x0,y0) in (('dorso',(56,15)),('fianco',(29,15))):
        for dy,riga in enumerate(MOTIVI[c][nome]):
            for dx,k in enumerate(riga):
                if k=='.' or not op[y0+dy,x0+dx] or giallo[y0+dy,x0+dx]: continue
                col=np.array(ACCENTI[c][k])
                # piccola variazione di tono dal rumore del vanilla, come lo "sporco" della guida
                v=(lum[y0+dy,x0+dx]-lum[op&~giallo].mean())*0.25
                out[y0+dy,x0+dx,:3]=np.clip(col+v,0,255)
    return Image.fromarray(out.astype(np.uint8),'RGBA')
if __name__=='__main__':
    import sys
    dest=sys.argv[1] if len(sys.argv)>1 else '/tmp/lama_'
    for c in MOTIVI: fai(c).save(dest+c+'.png')
