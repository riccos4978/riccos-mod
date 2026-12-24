exec(open("sfuma.py").read().split("\nD=[")[0])
def jac2(solchi, larghi, tagli, nodi):
    """Fessure a distanza irregolare, alcune larghe 2; creste con venatura interna; tagli orizzontali brevi; qualche nodo."""
    col=[5,4,5,6,5,5,4,4,5,6,6,5,4,5,5,6]
    T=[[col[x] for x in range(16)] for y in range(16)]
    vena=[(1,0,5),(8,3,6),(12,9,4),(5,10,5),(14,1,3)]          # venature interne alle creste (più scure di 1)
    for (x,y0,l) in vena:
        for j in range(l): T[(y0+j)%16][x]=max(2,T[(y0+j)%16][x]-1)
    for k,s in enumerate(solchi):
        for y,x in enumerate(s):
            if x is None: continue
            w=2 if (k,y) in larghi else 1
            for i in range(w): T[y][(x+i)%16]=0 if (i==0 and y%4==1) else 1
            T[y][(x+w)%16]=min(8,T[y][(x+w)%16]+2); T[y][(x-1)%16]=max(2,T[y][(x-1)%16]-1)
    for (x,y,l) in tagli:
        for i in range(l): T[y][(x+i)%16]=1
        for i in range(l): T[(y+1)%16][(x+i)%16]=min(8,T[(y+1)%16][(x+i)%16]+1)
    for (x,y) in nodi:
        for (a,b,v) in ((0,0,1),(1,0,2),(0,1,2),(1,1,3),(-1,0,6),(0,-1,6),(2,1,4),(1,2,4)): T[(y+b)%16][(x+a)%16]=v
    return T
SJ1=[[1,1,1,2,2,2,2,None,1,1,0,0,0,1,1,1],[5,5,6,6,6,6,6,5,5,5,None,None,5,5,5,5],
     [9,9,9,None,10,10,10,10,9,9,9,9,8,8,9,9],[14,14,13,13,13,13,None,14,14,14,14,15,15,15,14,14]]
LJ1={(0,4),(0,5),(1,12),(1,13),(2,7),(3,1),(3,2),(3,9)}
SJ2=[[2,2,3,3,3,None,2,2,2,1,1,1,1,2,2,2],[7,7,7,8,8,8,8,7,None,None,7,7,6,6,7,7],[12,12,11,11,None,12,12,12,13,13,13,13,12,12,None,12]]
LJ2={(0,2),(0,3),(0,11),(1,4),(1,5),(1,13),(2,8),(2,9)}
J1=jac2(SJ1,LJ1,[(10,6,2),(2,13,2),(6,2,1)],[(11,12)])
J2=jac2(SJ2,LJ2,[(3,7,3),(9,13,2),(13,3,2)],[(4,1),(14,9)])
def anime2(vene_l, spesse):
    """Base a fibre irregolari (non un colore unico), vene di spessore variabile, poche luci tenui."""
    T=vuota(4)
    fibre=[(0,0,7),(2,5,9),(6,1,6),(8,9,8),(13,3,7),(15,10,6),(5,12,5),(11,0,4)]
    for (x,y0,l) in fibre:
        for j in range(l):
            X=(x+j//3)%16; Y=(y0+j)%16; T[Y][X]=5 if j%4 else 3
    for (x,y) in ((3,3),(9,6),(14,14),(1,10),(7,15),(12,2)): T[y][x]=3
    pts=set()
    for p in vene_l:
        for (x,y) in p: pts.add((x%16,y%16))
    for (x,y) in list(pts):
        if (x,y) in spesse: pts.add(((x+1)%16,y))
    for (x,y) in pts: T[y][x]=1
    for (x,y) in pts:
        for (a,b,v) in ((-1,0,6),(0,-1,6),(1,0,3),(0,1,2)):
            q=((x+a)%16,(y+b)%16)
            if q not in pts and T[q[1]][q[0]]>=3: T[q[1]][q[0]]=v
    for (x,y) in [p for p in pts if (p[0]*3+p[1])%7==0]: T[y][x]=0
    return T
A1b=[(3,0),(3,1),(4,2),(4,3),(5,4),(6,5),(5,6),(4,7),(4,8),(3,9),(3,10),(4,11),(5,12),(5,13),(4,14),(3,15)]
A2b=[(11,0),(11,1),(12,2),(13,3),(12,4),(11,5),(10,6),(10,7),(11,8),(11,9),(12,10),(13,11),(13,12),(12,13),(11,14),(11,15)]
A3b=[(6,5),(7,6),(8,7),(9,7)]
A4b=[(13,11),(14,10),(15,10),(16,9),(17,9)]
A5b=[(5,12),(6,13),(7,13),(8,14)]
ANI2=anime2([A1b,A2b,A3b,A4b],{(4,2),(5,4),(4,8),(12,2),(10,6),(13,11)})
ANI3=anime2([A1b,A2b,A3b,A5b],{(3,0),(6,5),(3,10),(11,1),(11,8),(12,13)})
def tenui(punti,col):
    def f(im,T):
        for (x,y) in punti: im.putpixel((x,y),col+(255,))
        for (x,y) in punti:
            for (a,b) in ((1,0),(0,1)):
                c=im.getpixel(((x+a)%16,(y+b)%16)); im.putpixel(((x+a)%16,(y+b)%16),tuple((c[i]+col[i])//2 for i in range(3))+(255,))
    return f
CYt=(92,190,204)
D=[
('1E','corteccia jacaranda','fessure irregolari, nodo',tinta(scala(J1),J,11,0.12)),
('1F','corteccia jacaranda','tre fessure larghe, due nodi',tinta(scala(J2),J,12,0.12)),
('4E','corteccia anime','fibre + vene spesse, luci tenui',tinta(scala(ANI2,(0,1)),AN,13,0.10,tenui([(4,3),(11,8),(14,10)],CYt))),
('4F','corteccia anime','vene diverse, due luci',tinta(scala(ANI3,(0,1)),AN,14,0.10,tenui([(5,5),(12,13)],CYt))),
]
V='/home/claude/jar264/assets/minecraft/textures/block/'
vic={'1':'oak_log','4':'crimson_stem'}
prima={'1':'m1D','4':'m4C'}
W=112; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
out=Image.new('RGB',(2*(4*W+40)+10,2*(2*W+52)),(40,38,48)); d=ImageDraw.Draw(out)
for k in range(2):
    g=['1','4'][k]; nuove=[x for x in D if x[0].startswith(g)]
    x=10; y=5+k*(2*W+52)
    serie=[(prima[g]+'.png','attuale')]+[(None,n) for n,_,_,_ in nuove]+[(V+vic[g]+'.png',vic[g].replace('_',' '))]
    imgs=[Image.open(prima[g]+'.png').convert('RGBA')]+[im for _,_,_,im in nuove]+[Image.open(V+vic[g]+'.png').convert('RGBA').crop((0,0,16,16))]
    for j,(ii,(_,et)) in enumerate(zip(imgs,serie)):
        t=Image.new('RGBA',(16,32)); t.paste(ii,(0,0)); t.paste(ii,(0,16))
        out.paste(t.resize((W,2*W),Image.NEAREST),(x+j*(W+8),y)); d.text((x+j*(W+8),y+2*W+6),et,fill=(235,235,235),font=f)
    for n,nome,sub,im in nuove: im.save('m'+n+'.png')
    d.text((x,y+2*W+24),' | '.join(n+': '+sub for n,_,sub,_ in nuove),fill=(185,185,195),font=f)
out.save('/home/claude/doc_img/jacaranda_anime.png')
