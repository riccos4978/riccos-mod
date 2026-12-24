exec(open('rifai.py').read().split("J=rampa")[0])
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
def strutturaMod(nome):
    im=Image.open(M+nome+'.png').convert('RGB').crop((0,0,16,16))
    ls=[lum(im.getpixel((x,y))) for y in range(16) for x in range(16)]; l0,l1=min(ls),max(ls)
    return [[round((lum(im.getpixel((x,y)))-l0)/(l1-l0)*8) for x in range(16)] for y in range(16)]
def faiMod(base,R,seed,p=0.10,extra=None):
    T=sporca(strutturaMod(base),p,seed); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16): im.putpixel((x,y),R[T[y][x]]+(255,))
    if extra: extra(im,T)
    return im
def nelleFessure(col,seed,quanti):
    """Accende qualche pixel nelle fessure più scure (le scelgo fra i punti più scuri, non a pioggia)."""
    def f(im,T):
        r=random.Random(seed)
        scuri=[(x,y) for y in range(16) for x in range(16) if T[y][x]<=1]
        r.shuffle(scuri)
        presi=[]
        for p in scuri:
            if all(abs(p[0]-q[0])+abs(p[1]-q[1])>3 for q in presi): presi.append(p)
            if len(presi)>=quanti: break
        for (x,y) in presi:
            im.putpixel((x,y),col+(255,))
            if y+1<16 and T[y+1][x]<=2: im.putpixel((x,y+1),tuple(int(c*0.7) for c in col)+(255,))
    return f
J=rampa(0.06,9,0.40,0.12,0.18,0.64)
FAG=rampa(0.08,9,0.16,0.05,0.26,0.74)
PV=rampa(0.21,9,0.72,0.34,0.22,0.80,caldo=0.03)
AN=rampa(0.56,9,0.38,0.10,0.14,0.62)
EN=rampa(0.71,9,0.58,0.26,0.13,0.55)
D=[
('1A','corteccia jacaranda','fessurata (olivo)',faiMod('olive_log',J,1)),
('1B','corteccia jacaranda','a fessure lunghe (salice)',faiMod('willow_log',J,2)),
('2A','corteccia faggio','liscia (baobab)',faiMod('baobab_log',FAG,3)),
('2B','corteccia faggio','liscia, rugosa (olivo)',faiMod('olive_log',FAG,4,p=0.05)),
('3A','corteccia palo verde','liscia (baobab)',faiMod('baobab_log',PV,5)),
('3B','corteccia palo verde','a fessure (salice)',faiMod('willow_log',PV,6)),
('4A','corteccia anime','fessure luminose (salice)',faiMod('willow_log',AN,7,extra=nelleFessure((110,220,232),7,5))),
('4B','corteccia anime','scaglie luminose (palma)',faiMod('palm_log',AN,8,extra=nelleFessure((110,220,232),8,5))),
('5A','corteccia End','a scaglie (palma)',faiMod('palm_log',EN,9)),
('5B','corteccia End','fessure accese (salice)',faiMod('willow_log',EN,10,extra=nelleFessure((206,160,240),10,4))),
]
W=96; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
cols=4; rows=3
out=Image.new('RGB',(cols*(2*W+30)+20,rows*(W+52)+10),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=15+(k%cols)*(2*W+30); y=10+(k//cols)*(W+52)
    out.paste(im.resize((W,W),Image.NEAREST),(x,y))
    t=Image.new('RGBA',(32,32)); [t.paste(im,(a,b)) for a in (0,16) for b in (0,16)]
    out.paste(t.resize((W,W),Image.NEAREST),(x+W+4,y))
    d.text((x,y+W+4),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,y+W+20),sub,fill=(185,185,195),font=f)
    im.save('c'+n+'.png')
out.save('/home/claude/doc_img/cortecce.png')
