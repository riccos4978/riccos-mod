"""Gemme nuove con forme proprie (non ricolorate dallo zaffiro):
- rubino: prismi corti e tozzi a punta smussata, rosso scuro, il blocco a faccette quadrate come una pietra tagliata;
- topazio: un cristallo lungo e largo a punta, con due piccoli di lato, oro-arancio; blocco a faccette diagonali grandi;
- acquamarina: tante colonne sottili e dritte a testa piatta (come il berillo), azzurro-verde; blocco a colonne verticali;
- opale: niente punte, noduli tondi lattiginosi con le macchie di colore dentro; blocco bianco latte con i lampi colorati.
Ogni cristallo ha la faccia sinistra in luce, la destra in ombra, il contorno più scuro e più saturo; un po' di sporco."""
from PIL import Image, ImageDraw, ImageFont
import colorsys, random
def rampa(h,n,ss,sc,v0,v1,caldo=0.0):
    return [tuple(int(c*255) for c in colorsys.hsv_to_rgb((h+caldo*(1-i/(n-1)))%1,ss+(sc-ss)*i/(n-1),v0+(v1-v0)*i/(n-1))) for i in range(n)]
R={'ruby':rampa(0.985,9,0.97,0.40,0.18,1.0,caldo=-0.02),'topaz':rampa(0.095,9,1.0,0.42,0.34,1.0,caldo=-0.04),
   'aquamarine':rampa(0.485,9,0.88,0.22,0.20,1.0,caldo=0.04),'opal':rampa(0.60,9,0.28,0.04,0.50,1.0,caldo=0.25)}
LAMPI=[(255,120,170),(120,230,150),(110,170,255),(255,210,110)]   # macchie dell'opale
def vuoto(): return [[None]*16 for _ in range(16)]
def prisma(g,x0,base,larg,alt,punta,piatta=False):
    """prisma verticale: colonne x0..x0+larg-1, dalla riga base in su per alt righe, con la punta di 'punta' righe"""
    for i in range(larg):
        x=x0+i
        if not 0<=x<16: continue
        # quanto si accorcia la punta su questa colonna
        dist=min(i,larg-1-i); cut=0 if piatta else max(0,punta-dist*max(1,punta//max(1,larg//2)))
        top=base-alt+1+cut
        for y in range(max(0,top),base+1):
            if larg<=2:     # colonnine sottili: un lato in luce e uno in ombra, la cima chiara
                g[y][x]=(8 if i==0 else 5) if y==top else (6 if i==0 else 3)
                continue
            bordo = i==0 or i==larg-1 or y==top
            sinistra = i < larg/2
            t = 1 if bordo else (6 if sinistra else 4)
            if not bordo and y==top+1: t=8 if sinistra else 6      # spigolo in luce in cima
            if not bordo and i==larg//2 and larg>=4: t=7         # spigolo centrale
            g[y][x]=t
def nodulo(g,cx,cy,rx,ry,r):
    for y in range(16):
        for x in range(16):
            d=((x-cx)/rx)**2+((y-cy)/ry)**2
            if d<=1.0:
                t=1 if d>0.72 else (7 if (x<cx and y<cy) else 5)
                if d<0.18 and x<=cx and y<=cy: t=8
                g[y][x]=t if g[y][x] is None or t==1 else max(g[y][x],t)
    return g
def lampi(g,r,n):
    for _ in range(n):
        x,y=r.randrange(16),r.randrange(16)
        if g[y][x] not in (None,1): g[y][x]=('L',r.randrange(4))
def disegna(g,R,r,sporco=0.08):
    im=Image.new('RGBA',(16,16),(0,0,0,0))
    for y in range(16):
        for x in range(16):
            t=g[y][x]
            if t is None: continue
            if isinstance(t,tuple): im.putpixel((x,y),LAMPI[t[1]]+(255,)); continue
            if t not in (1,8) and r.random()<sporco: t=max(1,min(8,t+r.choice((-1,1))))
            im.putpixel((x,y),R[t]+(255,))
    return im
def blocco(gem,r):
    g=[[4]*16 for _ in range(16)]
    if gem=='ruby':        # struttura del blocco d'ametista vanilla (cristallo compatto), toni del rubino
        g=struttura('amethyst_block')
    elif gem=='topaz':     # grandi faccette diagonali
        for y in range(16):
            for x in range(16):
                k=(x+y)%8; j=(x-y)%8
                g[y][x]=2 if k==0 or j==0 else (7 if k<3 else 5 if k<6 else 4)
    elif gem=='aquamarine':# colonne verticali larghe 3 con lo spigolo chiaro
        for y in range(16):
            for x in range(16):
                lx=(x+(y//8)*1)%4; g[y][x]=[7,5,4,2][lx]
                if y%8==0: g[y][x]=min(g[y][x],3)
    else:                  # opale: bianco latte con le onde lattiginose e i lampi
        for y in range(16):
            for x in range(16): g[y][x]=6 if ((x*3+y*5)%7)<4 else 7
        lampi(g,r,22)
    return g
def struttura(nome):
    im=Image.open('/home/claude/jar264/assets/minecraft/textures/block/'+nome+'.png').convert('RGB').crop((0,0,16,16))
    L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]; ls=sorted(L(p) for p in im.get_flattened_data())
    import bisect
    return [[max(1,min(8,int((bisect.bisect_left(ls,L(im.getpixel((x,y))))+0.5)/256*8)+1)) for x in range(16)] for y in range(16)]
def germogliante(gem,r):
    if gem=='ruby': return struttura('budding_amethyst')
    g=blocco(gem,r)
    for cx,cy in ((3,4),(11,3),(7,10),(13,12),(2,13)):   # incavi scuri dove nascono le gemme, col germe chiaro
        for dy in (-1,0,1):
            for dx in (-1,0,1):
                if 0<=cx+dx<16 and 0<=cy+dy<16: g[cy+dy][cx+dx]=1
        g[cy][cx]=8 if gem!='opal' else ('L',r.randrange(4))
    return g
def gemma(gem,stadio,r):
    """stadio 0 piccola, 1 media, 2 grande, 3 grappolo; sempre appoggiata in basso (riga 15)"""
    g=vuoto()
    if gem=='ruby':
        forme=[[(6,4,5,2)],[(5,5,7,2),(11,3,4,1)],[(4,7,10,3),(11,4,6,1),(1,3,4,1)],[(5,7,10,2),(1,5,6,2),(10,6,7,2),(12,4,3,1)]]
        for x0,l,a,p in forme[stadio]: prisma(g,x0,15,l,a,p)
    elif gem=='topaz':
        forme=[[(6,4,6,2)],[(6,4,10,3),(3,2,4,1)],[(5,5,10,3),(2,3,4,2)],[(5,6,14,4),(1,3,6,2),(11,3,7,2)]]
        for x0,l,a,p in forme[stadio]: prisma(g,x0,15,l,a,p)
    elif gem=='aquamarine':
        forme=[[(6,2,6),(8,2,4)],[(5,2,9),(7,3,7),(10,2,5)],[(5,2,10),(8,3,8),(11,2,5),(3,2,4)],[(3,2,9),(5,3,14),(8,2,11),(10,3,15),(13,2,8),(1,2,5)]]
        for x0,l,a in forme[stadio]: prisma(g,x0,15,l,a,0,piatta=True)
    else:
        forme=[[(7.5,13,3,2.6)],[(7.5,12,4,3.4),(12,14,1.8,1.5)],[(7.5,11,4.5,3.8),(3,13.5,2.2,1.8),(12,13,2.6,2.2)],
               [(7.5,9.5,5.5,5),(3,12.5,3,2.6),(12.5,12,3,2.8),(8,14,3,1.5)]]
        for cx,cy,rx,ry in forme[stadio]: nodulo(g,cx,cy,rx,ry,r)
        lampi(g,r,[2,4,8,12][stadio])
    return g
def frammento(gem,r):
    g=vuoto()
    if gem=='ruby':   # taglio a brillante: corona, cintura, padiglione a punta
        righe=["     111111     ","    18877661    ","   1877766541   ","  111111111111  ","   1766554431   ","    17655431    ","     176531     ","      1531      ","       11       "]
        y0=4
    elif gem=='topaz':# taglio a smeraldo allungato con gli angoli smussati
        righe=["    11111111    ","   1888777661   ","   1811111151   ","   1717665431   ","   1716554431   ","   1611111131   ","   1655443321   ","    11111111    "]
        y0=4
    elif gem=='aquamarine': # pezzo di colonna esagonale inclinato
        righe=["        111     ","       18761    ","      187651    ","     1876541    ","    18765431    ","   18765431     ","  1876543 1     ","  176543 1      ","  1654311       ","   11111        "]
        y0=3
    else:             # cabochon tondo con i lampi
        righe=["     111111     ","   1188777611   ","  187877666651  ","  177766665551  ","  176666655541  ","  166665555441  ","   1155554411   ","     111111     "]
        y0=4
    for j,riga in enumerate(righe):
        for x,c in enumerate(riga):
            if c not in ' ': g[y0+j][x]=int(c)
    if gem=='opal': lampi(g,r,7)
    return g
NOMI={'ruby':'rubino','topaz':'topazio','aquamarine':'acquamarina','opal':'opale'}
PEZZI=[('blocco','{g}_block',blocco),('germogliante','budding_{g}',germogliante),('gemma piccola','small_{g}_bud',lambda g,r:gemma(g,0,r)),
       ('gemma media','medium_{g}_bud',lambda g,r:gemma(g,1,r)),('gemma grande','large_{g}_bud',lambda g,r:gemma(g,2,r)),
       ('grappolo','{g}_cluster',lambda g,r:gemma(g,3,r)),('frammento','{g}_shard',frammento)]
W=80; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11); fb=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf',14)
out=Image.new('RGB',(130+len(PEZZI)*(W+16),len(NOMI)*(W+34)+10),(40,38,48)); d=ImageDraw.Draw(out); n=1
for row,(gem,nome) in enumerate(NOMI.items()):
    y=8+row*(W+34); d.text((10,y+W//2-8),nome,fill=(255,255,255),font=fb)
    for i,(lab,fn,fun) in enumerate(PEZZI):
        r=random.Random(gem+lab); im=disegna(fun(gem,r),R[gem],r, sporco=0.10 if i<2 else 0.05)
        im.save(fn.format(g=gem)+'.png')
        bg=Image.new('RGBA',(16,16),(40,38,48,255)); bg.alpha_composite(im); x=130+i*(W+16)
        out.paste(bg.convert('RGB').resize((W,W),0),(x,y)); d.text((x,y+W+4),f'{n} {lab}',fill=(255,220,120),font=f); n+=1
out.save('/home/claude/doc_img/gemme_nuove.png')
