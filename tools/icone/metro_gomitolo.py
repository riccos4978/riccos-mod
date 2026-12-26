"""Metro: lo spago coi nodi e i segni rossi spostato a sinistra, e in basso a destra il gomitolo da cui si tira."""
import sys; sys.path.insert(0,'.')
from metro_matassa import OP, CANAPA
from PIL import Image, ImageDraw, ImageFont
spago=OP['A spago coi nodi e i segni rossi']
G=["..ooo..",
   ".osmmo.",
   "osmsdmo",
   "omsdmso",
   "osdmsdo",
   ".odmsd.",
   "..ooo.."]
C={'s':CANAPA[0],'m':CANAPA[1],'d':CANAPA[3],'o':CANAPA[4]}
def fai(dx,dy,bx,by):
    im=Image.new('RGBA',(16,16)); im.alpha_composite(spago,(dx,dy))
    for y,r in enumerate(G):
        for x,ch in enumerate(r):
            if ch!='.' and 0<=bx+x<16 and 0<=by+y<16: im.putpixel((bx+x,by+y),C[ch]+(255,))
    return im
OPZ={'1 gomitolo in basso a destra':fai(-2,-1,9,9),'2 gomitolo più su':fai(-2,0,9,6),'3 gomitolo grande in basso':fai(-3,-2,8,8)}
f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
S=112; out=Image.new('RGB',(20+3*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(OPZ.items()):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120)); im.save(f'/tmp/gomitolo_{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')

def attaccato(dx,dy,ox=0):
    """il gomitolo copre l'ultimo pezzo di filo: lo metto sopra il pixel più in basso (e più a destra) dello spago"""
    s=Image.new('RGBA',(16,16)); s.alpha_composite(spago,(dx,dy))
    punti=[(x,y) for y in range(16) for x in range(16) if s.getpixel((x,y))[3]]
    ex,ey=max(punti,key=lambda p:(p[1],p[0]))
    return fai(dx,dy,ex-3+ox,ey-1)
OPZ={'1 gomitolo attaccato in fondo':attaccato(-3,-3),'2 un po\' più a destra':attaccato(-3,-3,2),'3 spago più a sinistra':attaccato(-4,-3,1)}
out=Image.new('RGB',(20+3*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(OPZ.items()):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120)); im.save(f'/tmp/gomitolo_{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')

def in_cima(dx,dy,ox=0,oy=0):
    """gomitolo sull'estremità in alto dello spago (il ricciolo che sale): lo copre col suo angolo in basso a sinistra"""
    s=Image.new('RGBA',(16,16)); s.alpha_composite(spago,(dx,dy))
    punti=[(x,y) for y in range(16) for x in range(16) if s.getpixel((x,y))[3]]
    ex,ey=min(punti,key=lambda p:(p[1],-p[0]))
    return fai(dx,dy,ex-1+ox,ey-5+oy)
OPZ={'1 gomitolo in cima':in_cima(-3,3),'2 spago più in basso':in_cima(-3,4,0,1),'3 gomitolo più a destra':in_cima(-4,3,2,1)}
out=Image.new('RGB',(20+3*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(OPZ.items()):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120)); im.save(f'/tmp/gomitolo_{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')

bb=spago.getbbox(); cx=-(bb[0]+bb[2]-16)//2   # spostamento che centra lo spago
OPZ={'1 centrato, più in basso':in_cima(cx,4,0,2),'2 ancora più in basso':in_cima(cx,5,0,2),'3 gomitolo più basso':in_cima(cx,4,0,3)}
out=Image.new('RGB',(20+3*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(OPZ.items()):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120)); im.save(f'/tmp/gomitolo_{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')
print(bb,cx)

# lo spago non può scendere più di un pixel (sotto finisce la texture): il gomitolo scende sul ricciolo e lo copre di più
OPZ={'1 gomitolo giù di 2':in_cima(cx,1,0,2),'2 gomitolo giù di 3':in_cima(cx,1,0,3),'3 gomitolo giù di 4':in_cima(cx,1,0,4)}
out=Image.new('RGB',(20+3*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(OPZ.items()):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120)); im.save(f'/tmp/gomitolo_{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')

# gomitolo più lavorato: i giri del filo incrociati in diagonale, luce in alto a sinistra, ombra in basso a destra
G[:]=["..554..",
      ".50124.",
      "5012134",
      "4102324",
      "5213234",
      ".42334.",
      "..454.."]
C.clear(); C.update({str(i):CANAPA[i] for i in range(6)})
im=in_cima(cx,1,0,3); im.save('/tmp/gomitolo_finale.png')
out=Image.new('RGB',(20+2*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,t) in enumerate([('gomitolo di prima',OPZ['2 gomitolo giù di 3']),('gomitolo più lavorato',im)]):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(t)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/borsa_metro.png')

G[:]=["..545..",
      ".50314.",
      "5031304",
      "4313032",
      "5130324",
      ".43234.",
      "..454.."]
im=in_cima(cx,1,0,3); im.save('/tmp/gomitolo_finale.png')
out=Image.new('RGB',(20+2*(S+90),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,t) in enumerate([('gomitolo di prima',OPZ['2 gomitolo giù di 3']),('gomitolo più lavorato',im)]):
    x=20+i*(S+90); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(t)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/borsa_metro.png')

VAR={
 'A giri incrociati':["..545..",".50314.","5031304","4313032","5130324",".43234.","..454.."],
 'B giri in orizzontale':["..545..",".40014.","5333334","4011104","5333334",".42234.","..454.."],
 'C più grande, con il capo che sporge':["..5455..",".401134.","50131135","41303134","51031325","43113234",".432334.","..4554.."],
}
out=Image.new('RGB',(20+3*(S+110),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,g) in enumerate(VAR.items()):
    G[:]=g; im=in_cima(cx,1,0,3 if len(g)==7 else 2); im.save(f'/tmp/gomitolo_{n[0]}.png')
    x=20+i*(S+110); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/borsa_metro.png')

# giri incrociati con più ombra: la metà in basso a destra scende di un tono, contorno in basso più scuro
G[:]=["..545..",
      ".50314.",
      "5031304",
      "4314143",
      "5141435",
      ".54345.",
      "..555.."]
im=in_cima(cx,1,0,3); im.save('/tmp/gomitolo_finale.png')
out=Image.new('RGB',(20+2*(S+110),S+60),(46,46,52)); d=ImageDraw.Draw(out)
G[:]=VAR['A giri incrociati']; prima=in_cima(cx,1,0,3)
for i,(n,t) in enumerate([('giri incrociati di prima',prima),('con più ombre',im)]):
    x=20+i*(S+110); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(t)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/borsa_metro.png')

# segni rossi anche sui giri del gomitolo, come quelli lungo la corda
G[:]=["..545..",
      ".50314.",
      "5031304",
      "4314143",
      "5141435",
      ".54345.",
      "..555.."]
s=Image.new('RGBA',(16,16)); s.alpha_composite(spago,(cx,1))
punti=[(x,y) for y in range(16) for x in range(16) if s.getpixel((x,y))[3]]
ex,ey=min(punti,key=lambda p:(p[1],-p[0])); bx,by=ex-1,ey-5+3
im=in_cima(cx,1,0,3)
from metro_matassa import ROSSO
for gx,gy,t in [(3,1,0),(4,2,1),(1,3,0),(2,4,1),(5,4,1)]:
    x,y=bx+gx,by+gy
    if 0<=x<16 and 0<=y<16: im.putpixel((x,y),ROSSO[t]+(255,))
im.save('/tmp/gomitolo_finale.png')
out=Image.new('RGB',(20+S+20,S+60),(46,46,52)); d=ImageDraw.Draw(out)
bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im); out.paste(bg.convert('RGB').resize((S,S),0),(20,10))
d.text((20,S+18),'con i segni rossi',font=f,fill=(255,220,120))
out.save('/mnt/user-data/outputs/borsa_metro.png')

def con_rossi(punti):
    im=in_cima(cx,1,0,3)
    for gx,gy,t in punti:
        x,y=bx+gx,by+gy
        if 0<=x<16 and 0<=y<16: im.putpixel((x,y),ROSSO[t]+(255,))
    return im
VR={'1 due segni':con_rossi([(4,1,0),(2,4,1)]),'2 tre segni sparsi':con_rossi([(4,1,0),(1,3,1),(5,4,1)]),'3 una riga rossa':con_rossi([(2,2,0),(3,3,0),(4,4,1)])}
out=Image.new('RGB',(20+3*(S+80),S+60),(46,46,52)); d=ImageDraw.Draw(out)
for i,(n,im) in enumerate(VR.items()):
    x=20+i*(S+80); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
    out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120)); im.save(f'/tmp/gomitolo_r{n[0]}.png')
out.save('/mnt/user-data/outputs/borsa_metro.png')
