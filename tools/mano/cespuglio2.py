exec(open('/tmp/g2/disegna2.py').read().split('def stadio(n,out):')[0])
def fragolina2(im,x,y,seed):
    m={(x,y),(x+1,y),(x+2,y),(x,y+1),(x+1,y+1),(x+2,y+1),(x+1,y+2)}
    guida(im,m,ROSSO,seed); im.putpixel((x+1,y+1),(248,226,118,255))
    im.putpixel((x+1,y-1),STELO[0]+(255,))
FOGLIE={0:[(6,12,0.8),(10,12,0.75)],
        1:[(4,11,0.85),(12,11,0.85),(8,9,0.95),(8,13,0.8)],
        2:[(3,11,0.9),(13,11,0.9),(8,8,1.0),(5,7,0.8),(11,7,0.8),(8,12,0.9)],
        3:[(3,10,0.9),(13,10,0.9),(8,7,1.0),(5,6,0.8),(11,6,0.8),(8,11,0.9)]}
def stadio(n,out):
    im=Image.new('RGBA',(16,16))
    if n==3:
        for (x,y) in ((1,12),(5,13),(9,11),(12,13)): stelo(im,8,15,x+1,y-1)
    for i,(cx,cy,sc) in enumerate(sorted(FOGLIE[n],key=lambda f:f[1])):   # dietro (in alto) prima
        stelo(im,8,15,round(cx),min(15,round(cy+1.5*sc)))
        foglia3(im,cx,cy,sc,10*n+i)
    if n==2:
        for (x,y) in ((3,10),(12,11),(7,12),(9,8)): fiore(im,x,y)
    if n==3:
        for i,(x,y) in enumerate(((1,12),(5,13),(9,11),(12,13))): fragolina2(im,x,y,40+i)
    im.save(out)
for n in range(4): stadio(n,f'frag_{n}.png')
