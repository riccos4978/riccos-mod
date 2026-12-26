"""Due strade per i disegni del ricettario.
A: solo sagoma a matita arrotondata e tratteggio regolare nelle ombre (pulito, ma si riconosce solo la forma).
B: illustrazione a matita: l'icona in grafite (toni di grigio caldo, come matita su carta) con la sagoma arrotondata
   ripassata a matita; i dettagli restano perché vengono dai toni, non da linee calcolate."""
import random
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import schizzi2
I=schizzi2.I; GRAFITE=(58,54,50)
def contorno(png,N=32):
    src=Image.open(png).convert('RGBA').crop((0,0,16,16)); big=src.resize((N*2,N*2),Image.NEAREST)
    a=big.split()[3].filter(ImageFilter.GaussianBlur(2.2)).point(lambda v:255 if v>110 else 0).resize((N,N),Image.LANCZOS).point(lambda v:255 if v>127 else 0)
    return a
def A(png,seme=0):
    sv=schizzi2.schizzo.__code__
    r=random.Random(seme); N=32; a=contorno(png)
    src=Image.open(png).convert('RGBA').crop((0,0,16,16)).resize((64,64),Image.NEAREST)
    L=src.convert('L').filter(ImageFilter.GaussianBlur(1.6)).resize((N,N),Image.LANCZOS)
    m=lambda x,y: 0<=x<N and 0<=y<N and a.getpixel((x,y))>0
    out=Image.new('RGBA',(N,N))
    for y in range(N):
        for x in range(N):
            if not m(x,y): continue
            if any(not m(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1))): out.putpixel((x,y),GRAFITE+(240 if (not m(x+1,y) or not m(x,y+1)) else 190,)); continue
            l=L.getpixel((x,y))/255
            if l<0.42 and (x+y)%3==0: out.putpixel((x,y),GRAFITE+(130,))
            if l<0.24 and (x-y)%3==0: out.putpixel((x,y),GRAFITE+(130,))
    return out
def B(png,seme=0):
    r=random.Random(seme); N=32; a=contorno(png)
    src=Image.open(png).convert('RGBA').crop((0,0,16,16)).resize((N,N),Image.NEAREST)
    g=src.convert('L').filter(ImageFilter.GaussianBlur(0.6))
    m=lambda x,y: 0<=x<N and 0<=y<N and a.getpixel((x,y))>0
    out=Image.new('RGBA',(N,N))
    for y in range(N):
        for x in range(N):
            if not m(x,y): continue
            if any(not m(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1))):
                out.putpixel((x,y),GRAFITE+(235 if (not m(x+1,y) or not m(x,y+1)) else 185,)); continue
            l=g.getpixel((x,y))/255 if src.getpixel((x,y))[3] else 0.9
            al=int(max(0,0.95-l)*230*r.uniform(0.9,1.05))           # più scuro = più grafite
            if al>12: out.putpixel((x,y),GRAFITE+(min(220,al),))
    return out
if __name__=='__main__':
    L=['zuppa_pesce','risotto_zucca','spezzatino_montone','polpette_salsa','manzo_umido','zuppa_zucca','te_camomilla','fd/ratatouille','pollo_arrosto','torta_fragole']
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=112; carta=(236,226,196)
    out=Image.new('RGB',(90+len(L)*(S+12),3*(S+10)+40),(46,46,52)); d=ImageDraw.Draw(out)
    for k,t in enumerate(['icona','A','B']): d.text((10,10+k*(S+10)+S//2),t,font=f,fill=(255,220,120))
    for i,n in enumerate(L):
        x=90+i*(S+12)
        ic=Image.open(I+n+'.png').convert('RGBA').crop((0,0,16,16)); bg=Image.new('RGBA',(16,16),carta+(255,)); bg.alpha_composite(ic)
        out.paste(bg.convert('RGB').resize((S,S),0),(x,10))
        for k,fn in enumerate((A,B)):
            sk=fn(I+n+'.png',i); bg=Image.new('RGBA',(32,32),carta+(255,)); bg.alpha_composite(sk)
            out.paste(bg.convert('RGB').resize((S,S),0),(x,10+(k+1)*(S+10)))
        d.text((x,3*(S+10)+14),f'{i+1} {n.split("/")[-1].replace("_"," ")}',font=f,fill=(230,230,230))
    out.save('/mnt/user-data/outputs/ricettario_disegni.png')

def B2(png,seme=0):
    """B con più dettagli: toni più contrastati, righe di matita leggere dove nell'icona due colori sono molto diversi
    (bordo del piatto, pezzi di cibo, frutta), tratteggio solo nelle ombre più scure."""
    r=random.Random(seme); N=32; a=contorno(png)
    s16=Image.open(png).convert('RGBA').crop((0,0,16,16))
    src=s16.resize((N,N),Image.NEAREST)
    g=src.convert('L').filter(ImageFilter.GaussianBlur(0.45))
    m=lambda x,y: 0<=x<N and 0<=y<N and a.getpixel((x,y))>0
    def diff(p,q): return sum(abs(p[i]-q[i]) for i in range(3))
    out=Image.new('RGBA',(N,N))
    for y in range(N):
        for x in range(N):
            if not m(x,y): continue
            if any(not m(x+dx,y+dy) for dx,dy in((1,0),(-1,0),(0,1),(0,-1))):
                out.putpixel((x,y),GRAFITE+(240 if (not m(x+1,y) or not m(x,y+1)) else 190,)); continue
            p=src.getpixel((x,y))
            l=g.getpixel((x,y))/255 if p[3] else 0.92
            l=max(0,min(1,(l-0.12)*1.25))                                # più contrasto
            al=int(max(0,0.92-l)*205*r.uniform(0.9,1.05))
            # riga di dettaglio sul bordo tra due pixel dell'icona molto diversi (solo sul lato in basso/destra del blocco 2x2)
            if x%2==1 and x+1<N and src.getpixel((x+1,y))[3] and diff(p,src.getpixel((x+1,y)))>150: al=max(al,165)
            if y%2==1 and y+1<N and src.getpixel((x,y+1))[3] and diff(p,src.getpixel((x,y+1)))>150: al=max(al,165)
            if l<0.22 and (x+y)%3==0: al=max(al,200)
            if al>14: out.putpixel((x,y),GRAFITE+(min(225,al),))
    return out
if __name__=='__main__':
    L=['zuppa_pesce','risotto_zucca','spezzatino_montone','polpette_salsa','manzo_umido','zuppa_zucca','te_camomilla','fd/ratatouille','pollo_arrosto','torta_fragole']
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=112; carta=(236,226,196)
    out=Image.new('RGB',(90+len(L)*(S+12),3*(S+10)+40),(46,46,52)); d=ImageDraw.Draw(out)
    for k,t in enumerate(['icona','B','B più dettagli']): d.text((6,10+k*(S+10)+S//2),t,font=f,fill=(255,220,120))
    for i,n in enumerate(L):
        x=90+i*(S+12)
        ic=Image.open(I+n+'.png').convert('RGBA').crop((0,0,16,16)); bg=Image.new('RGBA',(16,16),carta+(255,)); bg.alpha_composite(ic)
        out.paste(bg.convert('RGB').resize((S,S),0),(x,10))
        for k,fn in enumerate((B,B2)):
            sk=fn(I+n+'.png',i); bg=Image.new('RGBA',(32,32),carta+(255,)); bg.alpha_composite(sk)
            out.paste(bg.convert('RGB').resize((S,S),0),(x,10+(k+1)*(S+10)))
        d.text((x,3*(S+10)+14),f'{i+1} {n.split("/")[-1].replace("_"," ")}',font=f,fill=(230,230,230))
    out.save('/mnt/user-data/outputs/ricettario_disegni.png')
