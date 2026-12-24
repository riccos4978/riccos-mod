exec(open('pietre3.py').read().split("CI=rampa")[0])
def tufo_mosso():
    """La struttura del tufo, ma specchiata e spostata, così non è più il tufo vanilla."""
    T=struttura('tuff'); T=[r[::-1] for r in T]; T=T[6:]+T[:6]
    return T
def strati_mossi(linee):
    """Strati che salgono e scendono e si interrompono: ogni linea è una lista di (x, y) messa a mano."""
    def f(im,T):
        for linea in linee:
            for (x,y) in linea:
                im.putpixel((x%16,y%16),PO[0]+(255,))                 # strato scuro, non il tono più scuro
                im.putpixel((x%16,(y+1)%16),PO[7]+(255,))             # sotto, la faccia illuminata
                if (x+y)%3==0: im.putpixel((x%16,(y-1)%16),PO[2]+(255,))   # sfumatura sopra, a tratti
    return f
def fai_T(T,R,seed,p,extra):
    T=sporca(T,p,seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),R[T[y][x]]+(255,))
    extra(im,T); return im
L1=[[(0,4),(1,4),(2,5),(3,5),(4,5),(5,4),(6,4)],[(9,6),(10,6),(11,7),(12,7),(13,6),(14,6),(15,5)],[(3,11),(4,11),(5,12),(6,12),(7,12),(8,11),(9,11),(10,11)],[(12,13),(13,14),(14,14),(15,14),(16,13)]]
L2=[[(1,2),(2,2),(3,3),(4,3),(5,3)],[(8,4),(9,4),(10,5),(11,5),(12,4),(13,4)],[(14,9),(15,9),(16,10),(17,10),(18,9),(19,9),(20,10)],[(6,9),(7,10),(8,10)],[(2,13),(3,13),(4,14),(5,14),(6,13),(7,13),(8,13),(9,14)]]
D=[
('6E','porfido grezzo','strati mossi e spezzati',fai('tuff',PO,23,p=0.05,extra=strati_mossi(L1))),
('6F','porfido grezzo','tufo rigirato + strati mossi',fai_T(tufo_mosso(),PO,24,0.05,strati_mossi(L2))),
('6D','porfido grezzo','quella di prima',Image.open('s6D.png').convert('RGBA')),
]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(3*(2*W+30)+20,W+62),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=15+k*(2*W+30); y=10
    out.paste(im.resize((W,W),Image.NEAREST),(x,y))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    out.paste(t.resize((W,W),Image.NEAREST),(x+W+4,y))
    d.text((x,y+W+4),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,y+W+20),sub,fill=(185,185,195),font=f)
    im.save('s'+n+'.png')
out.save('/home/claude/doc_img/porfido.png')
