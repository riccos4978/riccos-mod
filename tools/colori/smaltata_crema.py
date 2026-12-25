import sys; sys.path.insert(0,'.')
import coloranti3 as C
from PIL import Image, ImageDraw, ImageFont
def specchio(q):
    top=[r+r[::-1] for r in q]; return top+top[::-1]
QUAD=["22033333","20333300","03333011","33330111","33000111","33011101","30111110","30111102"]
OTTO=["22033330","20333001","03330111","33301110","33011100","30011002","30110022","01100222"]
OP=[('1 rosone caramello',QUAD,[(130,86,44),(204,156,98),(255,250,236),(238,224,190)]),
    ('2 rosone bianco',QUAD,[(150,104,58),(252,246,228),(196,146,84),(232,214,176)]),
    ('3 stella a otto petali',OTTO,[(130,86,44),(204,156,98),(255,250,236),(238,224,190)])]
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
S=96; out=Image.new('RGB',(3*(S+70)+20,2*S+70),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,q,pal) in enumerate(OP):
    C.ns['MOTIVI']['cream']=specchio(q); C.ns['SMALTO']['cream']=pal; m=C.smaltata('cream'); m.save(f'/tmp/crema_{i+1}.png')
    x=20+i*(S+70); out.paste(m.resize((S,S),0),(x,30)); out.paste(C.girandola(m).resize((S,S),0),(x,S+40)); d.text((x,8),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/smaltata_crema.png')
