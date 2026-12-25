"""Tappeti dei lama per verde bosco, crema, turchese (teal) e malva."""
import sys; sys.path.insert(0,'.')
import numpy as np, lama
from PIL import Image, ImageDraw, ImageFont
from ricolora import trasforma
V='/home/claude/jar264/assets/minecraft/textures/'
RIF={'forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
def toni(c):
    a=np.array(trasforma(Image.open(V+f'block/{RIF[c]}_wool.png'),c).convert('RGB')).reshape(-1,3)
    return a[np.argsort(a.mean(axis=1))]
lama.toni_lana=toni
lama.MOTIVI['forest']={  # bosco sotto la neve: abeti scuri col tronco, fiocchi bianchi tra un albero e l'altro
 'dorso':[
  "..C.....C.....C.",
  "...A...C...A....",
  "..AAA.....AAA...",
  ".AAAAA.C.AAAAA.C",
  "..AAA.....AAA...",
  ".AAAAA...AAAAA..",
  "AAAAAAA.AAAAAAA.",
  "...B.......B....",
  "C..B..C....B..C."],
 'fianco':[
  "..C..","..A..",".AAA.","..A..",".AAA.","AAAAA","..B..","..B..","C...C"]}
lama.MOTIVI['cream']={  # tovaglia ricamata a punto croce: crocette color caramello e fiorellini rossi
 'dorso':[
  "A.A.....A.A.....",
  ".A.......A......",
  "A.A..B..A.A..B..",
  "....BCB.....BCB.",
  ".....B.......B..",
  "A.A.....A.A.....",
  ".A.......A......",
  "A.A..B..A.A..B..",
  "....BCB.....BCB."],
 'fianco':[
  "A.A..",".A...","A.A..","...B.","..BCB","...B.","A.A..",".A...","A.A.."]}
lama.MOTIVI['teal']={  # gioielli d'argento e turchese: fascia a gradini argento con una pietra rossa al centro
 'dorso':[
  "................",
  "C...C...C...C...",
  ".C.C.C.C.C.C.C.C",
  "..C...C...C...C.",
  "AAAAAAABBAAAAAAA",
  "..C...C...C...C.",
  ".C.C.C.C.C.C.C.C",
  "C...C...C...C...",
  "................"],
 'fianco':[
  ".....","C...C",".C.C.","..C..","AABAA","..C..",".C.C.","C...C","....."]}
lama.MOTIVI['mauve']={  # prato di malva: fiori a cinque petali con il cuore scuro e foglioline verdi
 'dorso':[
  "..B.........B...",
  ".BAB...C...BAB..",
  "..B...CC....B...",
  "..C........C....",
  "......B.........",
  ".....BAB.....C..",
  "..C...B.....CC..",
  ".CC...C.........",
  "...........B...."],
 'fianco':[
  ".....","..B..",".BAB.","..B..","..C..",".CC..",".....","...B.","....."]}
lama.ACCENTI['forest']=dict(A=(14,40,26),B=(96,64,36),C=(236,244,240),FR=[(84,56,32),(110,76,44),(140,100,60)])
lama.ACCENTI['cream']=dict(A=(170,118,64),B=(176,48,44),C=(240,200,90),FR=[(170,118,64),(196,148,90),(222,184,128)])
lama.ACCENTI['teal']=dict(A=(176,184,190),B=(168,52,40),C=(232,236,236),FR=[(150,156,162),(190,196,200),(226,230,232)])
lama.ACCENTI['mauve']=dict(A=(70,22,56),B=(210,150,190),C=(92,128,70),FR=[(92,128,70),(120,156,92),(160,190,126)])
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26)
    S=8; W,H=75*S,28*S
    voci=[('13','Verde bosco','forest'),('14','Crema','cream'),('15','Turchese','teal'),('16','Malva','mauve')]
    out=Image.new('RGBA',(2*(W+40)+40,2*(H+80)+30),(40,40,46,255)); d=ImageDraw.Draw(out)
    for i,(n,nome,c) in enumerate(voci):
        x=40+(i%2)*(W+40); y=20+(i//2)*(H+80)
        im=lama.fai(c); im.save(f'/tmp/lama_{c}.png')
        t=im.crop((0,12,75,40)).resize((W,H),Image.NEAREST); bg=Image.new('RGBA',(W,H),(70,70,78,255)); bg.alpha_composite(t); out.paste(bg,(x,y+40))
        d.text((x,y),f'{n}  tappeto lama {nome}',font=f,fill=(240,240,240))
    out.save('/mnt/user-data/outputs/tappeti_lama_nuovi.png')
