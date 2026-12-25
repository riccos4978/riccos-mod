import sys; sys.path.insert(0,'.')
import coloranti3 as C, random
from PIL import Image, ImageDraw, ImageFont
def specchio(q): 
    top=[r+r[::-1] for r in q]; return top+top[::-1]
def felce():
    g=[['3']*16 for _ in range(16)]
    # stelo in diagonale dal basso a sinistra all'alto a destra, foglioline che si accorciano verso la punta
    lung=[0,4,4,4,3,3,3,3,2,2,2,1,1,0]
    for i in range(14):
        x,y=1+i,14-i; g[y][x]='0'
        L=lung[i]
        for k in range(1,L+1):  # fogliolina in alto a sinistra e in basso a destra, storte di un pixel come quelle vere
            for (dx,dy) in ((-k,-k+ (1 if k>2 else 0)),(k-(1 if k>2 else 0),k)):
                xx,yy=x+dx,y+dy
                if 0<=xx<16 and 0<=yy<16 and g[yy][xx]=='3': g[yy][xx]='1' if k<L else '0'
    g[15][0]='2'; g[15][1]='2'; g[14][0]='2'
    return [''.join(r) for r in g]
G={}
G['forest_B']=specchio(["22033333","20333300","03333011","33330111","33000111","33011101","30111110","30111102"])
G['cream_A']=specchio(["13333330","31333302","33333021","33330211","33302111","33021100","30211002","02110022"])
G['cream_B']=G['cream_A']
G['mauve']=["3333300000333333","3333011011033333","3330101101103333","0000110110110003","0101011011010110","0110101331011010",
"3011011331101103","3301103333011033","3001110330111003","0110101001011010","0101101001101010","3011010330101103",
"3300110330110223","3333000330022222","3333333322222023","3333333222220233"]
PAL={'forest_A':[(16,42,28),(46,104,70),(110,76,44),(214,226,200)],'forest_B':[(16,42,28),(46,104,70),(120,82,46),(214,226,200)],
     'cream_A':[(150,104,58),(208,164,110),(255,252,240),(238,224,190)],'cream_B':[(30,58,120),(70,110,170),(255,252,240),(238,224,190)],
     'mauve':[(84,30,64),(176,106,150),(96,132,78),(222,200,232)]}
NOMI={'forest_A':'1 felce','forest_B':'1 maiolica verde','cream_A':'2 maiolica caramello','cream_B':'3 maiolica blu','mauve':'4 malva con foglie'}
C.ns['SFONDO']['mauve']=[(208,184,222),(236,220,240)]
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
S=96; out=Image.new('RGB',(4*(S+56)+20,2*S+70),(40,38,48)); d=ImageDraw.Draw(out)
for i,(k,g) in enumerate(G.items()):
    c=k.split('_')[0]; C.ns['MOTIVI'][c]=g; C.ns['SMALTO'][c]=PAL[k]; m=C.smaltata(c); m.save(f'/tmp/smalto_{k}.png')
    x=20+i*(S+56); out.paste(m.resize((S,S),0),(x,30)); out.paste(C.girandola(m).resize((S,S),0),(x,S+40))
    d.text((x,8),NOMI[k],font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/smaltate_nuove_v2.png')
