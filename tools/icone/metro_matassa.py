"""Metro: matassa di spago per misurare, quasi come lo spago o il guinzaglio vanilla ma diversa:
color canapa, nodi a distanza regolare e qualche segno colorato."""
from PIL import Image, ImageDraw, ImageFont
import colorsys
V='/tmp/vv/assets/minecraft/textures/item/'
def lum(p): return 0.3*p[0]+0.59*p[1]+0.11*p[2]
CANAPA=[(244,234,206),(222,206,168),(192,170,126),(150,124,82),(96,76,46),(58,44,26)]
def canapa(im):
    """toni dell'oggetto vanilla rimappati sulla corda di canapa, dal più chiaro al più scuro"""
    cs=sorted({im.getpixel((x,y))[:3] for x in range(16) for y in range(16) if im.getpixel((x,y))[3]},key=lum,reverse=True)
    m={c:CANAPA[round(i*(len(CANAPA)-1)/max(1,len(cs)-1))] for i,c in enumerate(cs)}
    out=im.copy()
    for y in range(16):
        for x in range(16):
            p=im.getpixel((x,y))
            if p[3]: out.putpixel((x,y),m[p[:3]]+(255,))
    return out
NODO=[(150,118,74),(104,78,44)]; ROSSO=[(214,58,48),(150,30,30)]
def segna(im,punti):
    im=im.copy()
    for x,y,c,t in punti:
        if 0<=x<16 and 0<=y<16: im.putpixel((x,y),{'n':NODO,'r':ROSSO}[c][t]+(255,))
    return im
OP={}
# A: lo spago vanilla, più corposo, con tre nodi e due segni rossi
s=canapa(Image.open(V+'string.png').convert('RGBA'))
OP['A spago coi nodi e i segni rossi']=segna(s,[(7,7,'n',0),(8,7,'n',1),(11,8,'n',0),(11,9,'n',1),(5,11,'n',0),(6,11,'n',1),(3,8,'r',0),(3,9,'r',1),(12,11,'r',0),(13,11,'r',1),(10,1,'n',1),(10,2,'n',0)])
# B: il guinzaglio vanilla (corda arrotolata) color canapa, nodi lungo il giro e il capo libero con un nodo grosso
l=canapa(Image.open(V+'lead.png').convert('RGBA'))
OP['B rotolo di corda coi nodi']=segna(l,[(5,2,'n',0),(6,2,'n',1),(11,5,'n',0),(11,6,'n',1),(7,7,'n',0),(8,7,'n',1),(10,12,'r',0),(10,13,'r',1),(4,13,'n',0),(5,13,'n',1),(3,12,'r',0)])
# C: come B, ma i nodi sono tutti rossi a distanza uguale, come le tacche di un metro
OP['C rotolo con le tacche rosse']=segna(l,[(5,2,'r',0),(6,2,'r',1),(11,5,'r',0),(11,6,'r',1),(7,7,'r',0),(8,7,'r',1),(10,11,'r',0),(10,12,'r',1),(4,13,'r',0),(5,13,'r',1)])
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=112; out=Image.new('RGB',(20+5*(S+80),S+60),(46,46,52)); d=ImageDraw.Draw(out)
    voci=[('spago vanilla',Image.open(V+'string.png').convert('RGBA')),('guinzaglio vanilla',Image.open(V+'lead.png').convert('RGBA'))]+list(OP.items())
    for i,(n,im) in enumerate(voci):
        x=20+i*(S+80); bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(im)
        out.paste(bg.convert('RGB').resize((S,S),0),(x,10)); d.text((x,S+18),n,font=f,fill=(255,220,120) if n[1]==' ' else (190,190,190))
        if n[1]==' ': im.save(f'/tmp/matassa_{n[0]}.png')
    out.save('/mnt/user-data/outputs/borsa_metro.png')
