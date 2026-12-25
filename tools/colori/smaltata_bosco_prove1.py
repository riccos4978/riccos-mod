import sys; sys.path.insert(0,'.')
import coloranti3 as C
from PIL import Image, ImageDraw, ImageFont
def specchio(q):
    top=[r+r[::-1] for r in q]; return top+top[::-1]
OTTO=["22033330","20333001","03330111","33301110","33011100","30011002","30110022","01100222"]
QUERCE=["33333333","30003333","30110333","30111033","33011103","33301110","33330112","33333122"]
FOGLIE=["33333333","30033333","30103303","30110010","33011110","33301112","30001122","30011222"]
P=[(16,42,28),(46,104,70),(120,82,46),(214,226,200)]
OP=[('1 stella verde',OTTO,P),('2 quattro foglie e ghianda',QUERCE,P),('3 foglie lobate',FOGLIE,P)]
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
S=96; out=Image.new('RGB',(3*(S+90)+20,2*S+70),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,q,pal) in enumerate(OP):
    C.ns['MOTIVI']['forest']=specchio(q); C.ns['SMALTO']['forest']=pal; m=C.smaltata('forest'); m.save(f'/tmp/bosco_{i+1}.png')
    x=20+i*(S+90); out.paste(m.resize((S,S),0),(x,30)); out.paste(C.girandola(m).resize((S,S),0),(x,S+40)); d.text((x,8),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/smaltata_verde_bosco.png')
