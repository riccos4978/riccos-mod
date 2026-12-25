"""Verde bosco, altri stili di smaltata: edera, scozzese, mosaico di foglie, abeti all'orizzonte."""
import sys; sys.path.insert(0,'.')
import coloranti3 as C
from PIL import Image, ImageDraw, ImageFont
EDERA=["3333333233333333","3300333233333333","3011033233333333","0111103233300333","3011102333011033","3300023330111103",
"3333323300111033","3333233322000333","2222333333333333","3332333333333333","3300233333330033","3011103333301103",
"0111110333011110","3011103333301103","3300033333330033","3333333333333333"]
def scozzese():
    # fasce del tessuto: 0 scuro largo, 1 verde, 2 riga marrone sottile, 3 riga chiara sottile; intreccio a diagonale (saia)
    fasce="1111000011121131"
    g=[]
    for y in range(16):
        r=''
        for x in range(16):
            a,b=fasce[y],fasce[x]
            r+= (a if (x+y)%2==0 else b) if a!=b else a
        g.append(r)
    return g
MOSAICO=["1110333330222201","1110333330222201","1101333303222011","0010033033220111","2220000000000111","2203111103330000",
"2031111103333302","0311111033333022","0311110333333022","3011110333330222","3301100000000222","3330022220111000",
"3330222220111103","0002222201111033","1102222011111033","1110000011110333"]
ORIZZONTE=["3333333333333333","3313333333333133","3333333033333333","3333330103333333","3330301110303333","3301011111010333",
"3011101110111033","0111110101111103","0111101110111110","1111011111011111","1110111111101111","0000000000000000",
"2222222222222222","2202222222022222","2222220222222202","0000000000000000"]
OP=[('1 edera',EDERA,[(16,42,28),(46,104,70),(110,76,44),(214,226,200)],[(196,214,184),(226,234,212)]),
    ('2 scozzese',scozzese(),[(14,36,24),(40,92,60),(132,90,48),(206,196,146)],[(40,92,60),(40,92,60)]),
    ('3 mosaico di foglie',MOSAICO,[(16,40,26),(46,104,70),(160,118,52),(150,190,140)],[(140,182,130),(162,200,150)]),
    ('4 abeti all\'orizzonte',ORIZZONTE,[(14,38,24),(40,90,58),(112,78,44),(206,222,214)],[(190,210,206),(222,232,228)])]
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',13)
    S=96; out=Image.new('RGB',(4*(S+70)+20,2*S+70),(40,38,48)); d=ImageDraw.Draw(out)
    for i,(n,q,pal,sf) in enumerate(OP):
        C.ns['MOTIVI']['forest']=q; C.ns['SMALTO']['forest']=pal; C.ns['SFONDO']['forest']=sf
        m=C.smaltata('forest'); m.save(f'/tmp/bosco3_{i+1}.png')
        x=20+i*(S+70); out.paste(m.resize((S,S),0),(x,30)); out.paste(C.girandola(m).resize((S,S),0),(x,S+40)); d.text((x,8),n,font=f,fill=(255,220,120))
    out.save('/mnt/user-data/outputs/smaltata_verde_bosco.png')
