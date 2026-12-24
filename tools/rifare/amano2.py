exec(open("amano.py").read().split("\nD=[")[0])
def solchi(base_col, solchi, tagli=()):
    """Fessure verticali disegnate riga per riga: x della fessura per ogni riga (None = la cresta passa sopra)."""
    T=[[base_col[x] for x in range(16)] for y in range(16)]
    for s in solchi:
        for y,x in enumerate(s):
            if x is None: continue
            T[y][x%16]=1 if (y%5) else 0
            T[y][(x+1)%16]=min(8,T[y][(x+1)%16]+2)   # labbro illuminato a destra (luce da sinistra, fessura vista di sbieco)
            T[y][(x-1)%16]=max(1,T[y][(x-1)%16]-1)   # ombra a sinistra
    for (x,y,l) in tagli:
        for i in range(l): T[y][(x+i)%16]=2
    return T
JA=solchi([5,5,4,5,5,4,5,5,4,5,5,4,5,5,4,5],
  [[2,2,2,3,3,3,None,2,2,2,1,1,1,2,2,2],[6,6,7,7,7,7,7,6,6,None,None,6,6,6,6,6],
   [10,10,10,None,11,11,11,11,10,10,10,10,9,9,10,10],[14,14,13,13,13,None,14,14,14,14,15,15,15,14,14,14]],
  [(4,4,2),(8,12,2),(12,7,1),(0,13,1)])
def faggio():
    col=[5,5,6,6,5,5,4,5,5,6,6,6,5,5,4,4]
    T=[[col[x] for x in range(16)] for y in range(16)]
    for (x,y,l) in ((2,3,3),(9,6,4),(5,11,2),(12,13,3)):
        for i in range(l): T[y][(x+i)%16]=1
        T[y][(x-1)%16]=3; T[y][(x+l)%16]=3
        for i in range(l): T[(y-1)%16][(x+i)%16]=7
    for (x,y) in ((7,1),(14,9),(1,8)): T[y][x]=4
    return T
FAG=rampa(0.08,9,0.20,0.06,0.20,0.72)
def palo():
    col=[4,5,5,6,5,4,5,6,6,5,4,5,5,6,5,4]
    T=[[col[x] for x in range(16)] for y in range(16)]
    for (x,y0,l) in ((1,2,4),(6,9,3),(10,0,5),(13,7,4),(4,13,3),(8,4,2)):   # venature spezzate
        for j in range(l): T[(y0+j)%16][x]=3
    for (x,y) in ((4,3),(11,11)):
        for (a,b,v) in ((0,0,1),(1,0,2),(0,1,1),(1,1,2),(0,2,3),(-1,0,6),(-1,1,6),(0,-1,7),(1,-1,6),(2,0,4),(2,1,4),(1,2,4)):
            T[(y+b)%16][(x+a)%16]=v
    return T
PV=rampa(0.22,9,0.70,0.34,0.18,0.70,caldo=0.03)
def vene(percorsi, base=4):
    T=vuota(base)
    for y in range(16):
        for x in range(16):
            if (x*5+y*3)%13==0: T[y][x]=base+1
    pts=set()
    for p in percorsi:
        for (x,y) in p: pts.add((x%16,y%16))
    for (x,y) in pts:
        T[y][x]=1
    for (x,y) in pts:       # bordo chiaro in alto a sinistra della vena, ombra in basso a destra
        for (a,b,v) in ((-1,0,6),(0,-1,6),(1,0,3),(0,1,3)):
            q=((x+a)%16,(y+b)%16)
            if q not in pts: T[q[1]][q[0]]=v if T[q[1]][q[0]] in (base,base+1) else T[q[1]][q[0]]
    return T
A1=[(3,0),(3,1),(4,2),(4,3),(5,4),(5,5),(4,6),(4,7),(3,8),(3,9),(4,10),(5,11),(5,12),(4,13),(4,14),(3,15)]
A2=[(10,0),(11,1),(11,2),(12,3),(12,4),(11,5),(10,6),(10,7),(11,8),(12,9),(12,10),(13,11),(12,12),(11,13),(11,14),(10,15)]
A3=[(6,5),(7,6),(8,6),(9,7)]
A4=[(13,10),(14,9),(15,9),(16,8),(17,8),(18,8)]
ANI=vene([A1,A2,A3,A4])
def end():
    T=strutturaMod('willow_log'); T=[r[5:]+r[:5] for r in T]
    for (y,x0,x1) in ((4,0,7),(5,8,15),(11,4,11),(12,12,19)):   # crepe ad anello spezzate e sfalsate
        for x in range(x0,x1+1):
            T[y][x%16]=0 if x%4 else 1; T[(y+1)%16][x%16]=min(T[(y+1)%16][x%16]+1,8)
    return T
D=[
('1C','corteccia jacaranda','fessure verticali',tinta(JA,J,1,0.08)),
('2C','corteccia faggio','liscia, pochi segni netti',tinta(faggio(),FAG,3,0.06)),
('3C','corteccia palo verde','venature spezzate, più scura',tinta(palo(),PV,5,0.07)),
('4C','corteccia anime','rete di vene',tinta(ANI,AN,7,0.06,accendi([(4,3),(11,8),(8,6),(15,9)],CY))),
('5C','corteccia End','anelli spezzati',tinta(end(),EN,10,0.08,accendi([(2,4),(11,5),(6,11),(14,12)],(206,160,240)))),
]
V='/home/claude/jar264/assets/minecraft/textures/block/'
vic={'1C':'oak_log','2C':'birch_log','3C':'jungle_log','4C':'crimson_stem','5C':'warped_stem'}
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(5*(2*W+30)+10,W*2+52),(40,38,48)); d=ImageDraw.Draw(out)
for k,(n,nome,sub,im) in enumerate(D):
    x=10+k*(2*W+30); b=Image.open(V+vic[n]+'.png').convert('RGBA').crop((0,0,16,16))
    for j,ii in enumerate((im,b)):
        t=Image.new('RGBA',(16,32)); t.paste(ii,(0,0)); t.paste(ii,(0,16))
        out.paste(t.resize((W,2*W),Image.NEAREST),(x+j*(W+4),5))
    d.text((x,2*W+10),n+'  '+nome,fill=(240,240,240),font=f); d.text((x,2*W+26),sub+'  |  '+vic[n].replace('_',' '),fill=(185,185,195),font=f)
    im.save('m'+n+'.png')
out.save('/home/claude/doc_img/cortecce.png')
