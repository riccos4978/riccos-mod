exec(open('rifai.py').read().split("J=rampa")[0])
PO=[(114,49,82),(125,58,94),(137,68,105),(148,78,117),(159,89,130),(171,101,143),(182,114,156),(192,127,167),(201,140,177)]
def strati(righe):
    def f(im,T):
        for (y,x0,x1) in righe:
            for x in range(x0,x1+1):
                im.putpixel((x%16,y),PO[1]+(255,))
                im.putpixel((x%16,(y+1)%16),PO[6]+(255,))
    return f
CI=rampa(0.15,9,0.70,0.22,0.55,0.98,caldo=-0.035)
ZA=rampa(0.61,9,0.68,0.22,0.38,1.0)
RQ=rampa(0.94,9,0.46,0.14,0.58,1.0,caldo=0.02)
D=[
('6C','porfido grezzo','tufo, più pulito',fai('tuff',PO,22,p=0.05)),
('6D','porfido grezzo','tufo con strati marcati',fai('tuff',PO,23,p=0.05,extra=strati([(4,0,6),(5,9,15),(10,3,12),(14,11,19)]))),
('11','quarzo rosa (blocco)','come citrino e zaffiro',fai('amethyst_block',RQ,24,p=0.06)),
('9A','citrino (blocco)','scelto',fai('amethyst_block',CI,17,p=0.06)),
('10A','zaffiro (blocco)','scelto, più chiaro',fai('amethyst_block',ZA,19,p=0.06)),
]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(2*W+30)+20,2*(W+52)+10),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=15+(k%3)*(2*W+30); y=10+(k//3)*(W+52)
    out.paste(im.resize((W,W),Image.NEAREST),(x,y))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    out.paste(t.resize((W,W),Image.NEAREST),(x+W+4,y))
    d.text((x,y+W+4),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,y+W+20),sub,fill=(185,185,195),font=f)
    im.save('s'+n+'.png')
out.save('/home/claude/doc_img/porfido.png')
