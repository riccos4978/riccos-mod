exec(open('rifai.py').read().split("J=rampa")[0])
# la stessa tavolozza del porfido levigato e dei mattoni (che vanno bene), più due toni per i cristalli
PO=[(114,49,82),(125,58,94),(137,68,105),(148,78,117),(159,89,130),(171,101,143),(182,114,156),(192,127,167),(201,140,177)]
C1,C2,CS=(206,150,184),(194,130,170),(132,62,100)
# cristalli di feldspato: rettangolini chiari con l'ombra in basso a destra, messi a mano
RET={'o':[(0,0),(1,0)],'v':[(0,0),(0,1)],'q':[(0,0),(1,0),(0,1),(1,1)],'l':[(0,0),(1,0),(2,0)],'p':[(0,0)]}
def cristalli(lista):
    def f(im,T):
        for (x,y,k) in lista:
            pts=RET[k]
            for (a,b) in pts:
                if 0<=x+a<16 and 0<=y+b<16: im.putpixel((x+a,y+b),(C1 if (a,b)==(0,0) else C2)+(255,))
            for (a,b) in pts:   # ombra sotto e a destra
                for (u,w) in ((a+1,b),(a,b+1)):
                    if (u,w) not in pts and 0<=x+u<16 and 0<=y+w<16: im.putpixel((x+u,y+w),CS+(255,))
    return f
D=[
('6A','porfido grezzo','solo pietra, più chiaro',fai('andesite',PO,21)),
('6B','porfido grezzo','cristalli appena accennati',fai('andesite',PO,21,extra=cristalli([(2,2,'o'),(9,1,'v'),(5,6,'q'),(11,8,'o'),(1,11,'v'),(7,12,'l'),(13,13,'p')]))),
('6C','porfido grezzo','strati (tufo), più chiaro',fai('tuff',PO,22)),
]
CI=rampa(0.15,9,0.70,0.22,0.55,0.98,caldo=-0.035)
ZA=rampa(0.61,9,0.68,0.22,0.38,1.0)
D+= [('7','porfido levigato','quello di prima',Image.open('/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/pietre/polished_porphyry.png').convert('RGBA')),('8','mattoni di porfido','quelli di prima',Image.open('/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/pietre/porphyry_bricks.png').convert('RGBA'))]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(2*W+30)+20,2*(W+52)+10),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=15+(k%3)*(2*W+30); y=10+(k//3)*(W+52)
    out.paste(im.resize((W,W),Image.NEAREST),(x,y))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    out.paste(t.resize((W,W),Image.NEAREST),(x+W+4,y))
    d.text((x,y+W+4),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,y+W+20),sub,fill=(185,185,195),font=f)
    im.save('p'+n+'.png') if n.startswith('6') else None
out.save('/home/claude/doc_img/porfido.png')
