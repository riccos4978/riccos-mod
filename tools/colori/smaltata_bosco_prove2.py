import sys; sys.path.insert(0,'.')
import coloranti3 as C
from PIL import Image, ImageDraw, ImageFont
def specchio(q):
    top=[r+r[::-1] for r in q]; return top+top[::-1]
def orizz(h): return [r+r[::-1] for r in h]
ABETE=orizz(["33333330","31333301","33333011","33330111","33333011","33330111","33301111","33330111",
             "33301111","33011111","30111111","33000002","33333302","33333302","31330000","33333333"])
FRONDE=specchio(["33333333","30113333","31011133","31101113","33110111","33311011","33331102","33333122"])
FUNGHI=["3333333333333333","3333300000333333","3333022122033333","3330221222203333","3302222212220333","3302122222120333",
"3300000000000333","3333301110333333","3333301110330003","3333301110302203","3333011111012210","3333300000300003",
"3333333333330103","3333333333330103","3133333333300000","3333333333333333"]
VERDE=[(14,38,24),(214,230,200),(120,82,46),(46,98,64)]
OP=[('1 abete chiaro',ABETE,VERDE),('2 fronde a rosone',FRONDE,VERDE),('3 funghi',FUNGHI,[(14,38,24),(232,236,220),(176,40,34),(46,98,64)])]
C.ns['SFONDO']['forest']=[(38,84,54),(58,112,76)]
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
S=96; out=Image.new('RGB',(3*(S+90)+20,2*S+70),(40,38,48)); d=ImageDraw.Draw(out)
for i,(n,q,pal) in enumerate(OP):
    C.ns['MOTIVI']['forest']=q; C.ns['SMALTO']['forest']=pal; m=C.smaltata('forest'); m.save(f'/tmp/bosco2_{i+1}.png')
    x=20+i*(S+90); out.paste(m.resize((S,S),0),(x,30)); out.paste(C.girandola(m).resize((S,S),0),(x,S+40)); d.text((x,8),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/smaltata_verde_bosco.png')
