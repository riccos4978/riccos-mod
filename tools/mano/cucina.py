exec(open('/tmp/g2/guida2.py').read())
import colorsys
I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
def hsv(c): return colorsys.rgb_to_hsv(*[v/255 for v in c])
def rgb(h,s,v): return tuple(int(min(1,max(0,q))*255) for q in colorsys.hsv_to_rgb(h%1,s,v))
VIOLA=rampa(0.85,ss=0.70,sc=0.25,v0=0.10,v1=0.62,caldo=0.06)     # oliva nera
VERDOL=rampa(0.19,ss=0.85,sc=0.35,v0=0.18,v1=0.80,caldo=0.03)    # oliva verde
FOG=rampa(0.24,ss=0.55,sc=0.18,v0=0.20,v1=0.78,caldo=-0.02)
def oliva(im,x,y,R,seed):   # 3x4
    m={(x,y),(x+1,y),(x+2,y),(x,y+1),(x+1,y+1),(x+2,y+1),(x,y+2),(x+1,y+2),(x+2,y+2),(x+1,y+3)} - {(x+1,y+3)}
    m|={(x+1,y-1)}
    guida(im,m,R,seed)
def olivina(im,x,y,R):      # 2x2 per piatti e barattolo
    im.putpixel((x,y),R[6]+(255,)); im.putpixel((x+1,y),R[3]+(255,)); im.putpixel((x,y+1),R[2]+(255,)); im.putpixel((x+1,y+1),R[0]+(255,))
# 1. olive (oggetto): rametto con due foglie e tre olive
im=Image.new('RGBA',(16,16))
for (x,y) in ((12,1),(11,2),(10,3),(9,4),(8,5),(7,6),(6,7)): im.putpixel((x,y),(92,70,40,255))
guida(im,ell(12.0,4.6,-35,3.4,1.7),FOG,1); guida(im,ell(5.2,4.2,32,3.2,1.6),FOG,2)
oliva(im,3,8,VIOLA,3); oliva(im,8,9,VERDOL,4); oliva(im,6,11,VIOLA,5)
im.save('olive.png')
# 2. olive in salamoia: barattolo del miele, miele -> salamoia verdina, con olive dentro
b=Image.open(I+'barattolo_miele.png').convert('RGBA'); p=b.load()
for y in range(4,14):
    for x in range(16):
        r,g,bb,a=p[x,y]
        if a and r>g+40 and g>bb:
            h,s,v=hsv((r,g,bb)); p[x,y]=rgb(0.17,s*0.55,v*0.92)+(a,)
for (x,y,R) in ((5,8,VIOLA),(8,9,VERDOL),(6,11,VERDOL),(9,12,VIOLA),(10,7,VIOLA)): olivina(b,x,y,R)
b.save('olive_in_salamoia.png')
# 3. olio d'oliva: bottiglia del succo, blu -> oro-verde
s=Image.open(I+'succo_mirtilli.png').convert('RGBA'); p=s.load()
for y in range(16):
    for x in range(16):
        r,g,bb,a=p[x,y]
        if a and bb>r+25:
            h,sa,v=hsv((r,g,bb)); t=v
            p[x,y]=rgb(0.15+0.05*(1-t),0.88-0.30*t,min(0.92,v*1.10+0.08))+(a,)
s.save('olio_oliva.png')
# 4. focaccia alle olive: le erbette diventano olive
f=Image.open(I+'focaccia.png').convert('RGBA'); p=f.load()
for (x,y) in ((4,6),(12,6),(9,7),(4,8),(8,9),(6,10),(11,10)):
    if p[x,y][3]: p[x,y]=VIOLA[1]+(255,); 
    if p[x+1,y][3]: p[x+1,y]=VIOLA[4]+(255,)
f.save('focaccia_olive.png')
# 5. insalata con olive: insalata di pomodori con olive sparse
s=Image.open(I+'insalata_pomodoro.png').convert('RGBA')
for (x,y,R) in ((3,4,VIOLA),(7,6,VERDOL),(11,4,VIOLA),(9,8,VIOLA),(5,7,VERDOL)): olivina(s,x,y,R)
s.save('insalata_olive.png')
# 6. fragole con panna: cupola di panna nella ciotola, fragole sopra
m=Image.open(I+'macedonia.png').convert('RGBA'); p=m.load()
for y in range(0,9):
    for x in range(16): p[x,y]=(0,0,0,0)
PANNA=rampa(0.09,ss=0.28,sc=0.04,v0=0.52,v1=1.0,caldo=0.02)
guida(m,{q for q in ell(7.5,8.4,0,5.8,4.6) if q[1]<=9},PANNA,7)
ROSSO2=rampa(0.99,ss=0.92,sc=0.45,v0=0.30,v1=0.98,caldo=-0.03)
FORMA=["XXX","XXX",".X."]
for (x0,y0,sd) in ((4,4,1),(9,5,2)):
    mm={(x0+i,y0+j) for j,r in enumerate(FORMA) for i,c in enumerate(r) if c=='X'}; guida(m,mm,ROSSO2,sd)
    m.putpixel((x0+1,y0+1),(246,222,112,255)); m.putpixel((x0+1,y0-1),(62,118,40,255)); m.putpixel((x0+2,y0-1),(96,152,56,255))
m.save('fragole_con_panna.png')
