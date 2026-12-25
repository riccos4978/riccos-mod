import sys; sys.path.insert(0,'.')
import numpy as np, lama
from PIL import Image, ImageDraw, ImageFont
from ricolora import trasforma
V='/home/claude/jar264/assets/minecraft/textures/'
RIF={'lilac':'purple','aquamarine':'cyan'}
def toni(c):
    a=np.array(trasforma(Image.open(V+f'block/{RIF[c]}_wool.png'),c).convert('RGB')).reshape(-1,3)
    return a[np.argsort(a.mean(axis=1))]
lama.toni_lana=toni
lama.MOTIVI['lilac']={  # campo di lavanda: file di spighe viola con lo stelo verde
 'dorso':[
  "..A...A...A...A.",
  ".ABA.ABA.ABA.ABA",
  "..A...A...A...A.",
  "..C...C...C...C.",
  "..C...C...C...C.",
  "C...C...C...C...",
  "A...A...A...A...",
  "BA.ABA.ABA.ABA..",
  "A...A...A...A..."],
 'fianco':[
  "..A..",".ABA.","..A..","..C..","..C..","C...C","A...A","BA.AB","A...A"]}
lama.MOTIVI['aquamarine']={  # vetro di mare: squame e una bolla di schiuma
 'dorso':[
  "B..B..B..B..B..B",
  ".BB.BB.BB.BB.BB.",
  "................",
  "..C......C......",
  ".C.C....C.C..AA.",
  "..C......C..A..A",
  "B..B..B..B..B..B",
  ".BB.BB.BB.BB.BB.",
  "................"],
 'fianco':[
  "B..B.",".BB.B",".....","..C..",".C.C.","..C..","B..B.",".BB.B","....."]}
lama.ACCENTI['lilac']=dict(A=(96,56,140),B=(150,108,196),C=(110,140,88),FR=[(110,140,88),(140,170,110),(210,226,170)])
lama.ACCENTI['aquamarine']=dict(A=(18,88,96),B=(40,140,144),C=(236,250,246),FR=[(220,236,232),(240,248,244),(255,255,255)])
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',26)
S=10; W,H=75*S,28*S
out=Image.new('RGBA',(2*(W+40)+40,H+130),(40,40,46,255)); d=ImageDraw.Draw(out)
for i,(n,nome,c) in enumerate([('1','Lilla','lilac'),('2','Acqua marina','aquamarine')]):
    x=40+i*(W+40); y=40
    im=lama.fai(c); im.save(f'/tmp/lama_{c}.png')
    t=im.crop((0,12,75,40)).resize((W,H),Image.NEAREST); bg=Image.new('RGBA',(W,H),(70,70,78,255)); bg.alpha_composite(t); out.paste(bg,(x,y+40))
    d.text((x,y),f'{n}  {nome}',font=f,fill=(240,240,240))
out.save('/mnt/user-data/outputs/tappeti_lama_nuovi.png')
