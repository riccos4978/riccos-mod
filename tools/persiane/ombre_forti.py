"""Tante ombre e sfumature sulle persiane dei legni della mod (tranne palma, salice e pioppo), da sole e in coppia,
e icone nuove per i cinque legni nuovi. La forma resta identica: cambiano solo i toni.
1. rilievo: sotto e a destra di un pixel più chiaro si fa ombra (più scuro e più saturo); sopra e a sinistra di uno più scuro
   c'è il riflesso (più chiaro e meno saturo);
2. luce da sinistra: ogni anta passa da un po' più chiara a sinistra a più scura a destra;
3. l'ombra della cornice: la colonna e la riga subito dentro il bordo destro e quello basso scuriscono."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
SING=[(64,32),(64,48),(32,64),(32,80),(0,64),(0,80),(64,64),(64,80)]
DOPP=[(1,2),(33,2),(65,2),(1,34)]
def tono(c,kv,ks):
    h,s,v=colorsys.rgb_to_hsv(*[a/255 for a in c[:3]]); return tuple(round(a*255) for a in colorsys.hsv_to_rgb(h,max(0,min(1,s*ks)),max(0,min(1,v*kv))))+(c[3],)
def faccia(px,q,x0,y0,larghe):
    for y in range(16):
        for x in range(16):
            p=px[x0+x,y0+y]
            if not p[3]: continue
            kv,ks=1.0,1.0
            su=px[x0+x,y0+y-1] if y>0 else None; sx=px[x0+x-1,y0+y] if x>0 else None
            giu=px[x0+x,y0+y+1] if y<15 else None; dx=px[x0+x+1,y0+y] if x<15 else None
            if (su and su[3] and L(su)>L(p)+14) or (sx and sx[3] and L(sx)>L(p)+14): kv*=0.76; ks*=1.18
            elif (giu and giu[3] and L(giu)<L(p)-14) or (dx and dx[3] and L(dx)<L(p)-14): kv*=1.09; ks*=0.9
            lx=x%larghe; t=lx/(larghe-1)
            if 0<lx<larghe-1: kv*=1.07-0.20*t; ks*=0.95+0.12*t
            if lx==larghe-2 or y==14: kv*=0.88; ks*=1.08
            q[x0+x,y0+y]=tono(p,kv,ks)
def icona(atl):
    """icona: la persiana da sola (due ante strette) ridotta a 12x13 togliendo colonne e righe che non portano il disegno"""
    f=atl.crop((1,34,17,50)); cols=[0,1,2,4,6,7]; rows=[0,1,2,3,4,5,6,7,8,9,12,14,15]
    ic=Image.new('RGBA',(16,16),(0,0,0,0))
    for j,yy in enumerate(rows):
        for h in (0,8):
            for i,xx in enumerate(cols): ic.putpixel((2+(6 if h else 0)+i,3+j),f.getpixel((h+xx,yy)))
    return ic
LEGNI=['beech','jacaranda','palo_verde','spirit','void','olive','baobab','charcoal']
NUOVI=['beech','jacaranda','palo_verde','spirit','void']
nomi={'beech':'faggio','jacaranda':'jacaranda','palo_verde':'palo verde','spirit':'anime','void':'End','olive':'olivo','baobab':'baobab','charcoal':'carbonizzato'}
S={'upper':(32,64),'middle':(0,64),'lower':(64,64)}; D={'upper':(1,2),'middle':(33,2),'lower':(65,2)}
H=56; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGBA',(10+len(LEGNI)*(4*H+40),2*(3*H+30)+30),(40,38,48,255)); d=ImageDraw.Draw(out)
for i,l in enumerate(LEGNI):
    a=Image.open(B+'block/shutter/'+l+'_shutter.png').convert('RGBA'); n=a.copy(); px=a.load(); q=n.load()
    for x0,y0 in SING: faccia(px,q,x0,y0,16)
    for x0,y0 in DOPP: faccia(px,q,x0,y0,8)
    n.save(l+'_shutter.png')
    if l in NUOVI: icona(n).save(l+'_shutter_icona.png')
    x=10+i*(4*H+40)
    for r,(lab,im) in enumerate((('prima',a),('dopo',n))):
        y=10+r*(3*H+30)
        for j,ruolo in enumerate(('upper','middle','lower')):
            for k,(R_,w) in enumerate(((S,1),(D,1))):
                xx,yy=R_[ruolo]; t=im.crop((xx,yy,xx+16,yy+16)).resize((H,H),0); out.paste(t,(x+k*(2*H+10),y+j*H),t)
                if k==0: t2=t.transpose(Image.FLIP_LEFT_RIGHT); out.paste(t2,(x+H,y+j*H),t2)
        d.text((x,y+3*H+4),f'{i+1} {nomi[l]} {lab}',fill=(255,220,120) if r else (180,180,180),font=f)
out.save('/home/claude/doc_img/persiane_ombre_forti.png')
# icone
ic=Image.new('RGBA',(10+len(NUOVI)*2*80,120),(40,38,48,255)); di=ImageDraw.Draw(ic)
for i,l in enumerate(NUOVI):
    x=10+i*160
    for k,im in enumerate((Image.open(B+'item/shutter/'+l+'_shutter.png').convert('RGBA'),Image.open(l+'_shutter_icona.png'))):
        t=im.resize((64,64),0); ic.paste(t,(x+k*72,10),t)
    di.text((x,84),f'{i+1} {nomi[l]}: prima | dopo',fill=(255,220,120),font=f)
ic.save('/home/claude/doc_img/persiane_icone.png')
