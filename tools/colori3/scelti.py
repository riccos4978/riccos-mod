import prove as P
from PIL import Image, ImageDraw
SCELTI=[('1 verde bosco','green',(30,70,46),'green',(46,74,60),['green','sage','cyan','lime']),
        ('2 crema','white',(236,226,196),'white',(224,202,160),['white','light_gray','yellow','ochre']),
        ('3 turchese','cyan',(16,166,168),'cyan',(54,112,124),['cyan','aquamarine','light_blue','blue']),
        ('4 malva','pink',(170,110,132),'pink',(182,136,140),['magenta','pink','lilac','purple'])]
S=56; W=72; out=Image.new('RGB',(20+6*W+60,4*(2*S+60)+20),(40,40,46)); d=ImageDraw.Draw(out)
for r,(n,sc,cc,st,tc,vic) in enumerate(SCELTI):
    y=10+r*(2*S+60)
    d.text((20,y),n+'   (a destra i colori più vicini)',font=P.FB,fill=(240,240,240)); y+=24
    voci=[(n.split(' ',1)[1],P.ricolora(P.V+f'{sc}_concrete.png',cc),P.ricolora(P.V+f'{st}_terracotta.png',tc))]+[(P.NOMI[c],P.tex(c,'concrete'),P.tex(c,'terracotta')) for c in vic]
    for i,(nm,co,te) in enumerate(voci):
        x=20+i*W+(0 if i==0 else 40)
        out.paste(co.resize((S,S),0),(x,y)); out.paste(te.resize((S,S),0),(x,y+S+4))
        d.text((x,y+2*S+8),nm,font=P.F,fill=(255,230,120) if i==0 else (210,210,210))
out.save('/mnt/user-data/outputs/prove_colori_scelti.png')
