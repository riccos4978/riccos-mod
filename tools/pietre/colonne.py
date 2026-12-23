exec(open('/tmp/pietre/pietre.py').read().split("PEZZI=")[0])
import random, math
def da_toni(T,P,seed,oro=False):
    rnd=random.Random(seed); out=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            v=T[y][x]
            if 1<v<10 and rnd.random()<0.12: v+=rnd.choice((-1,1))
            out.putpixel((x,y),P[max(0,min(len(P)-1,v))]+(255,))
    if oro:
        for _ in range(9):
            x,y=rnd.randrange(16),rnd.randrange(2,14)
            if T[y][x]>=6: out.putpixel((x,y),ORO[1]+(255,)); out.putpixel((x,(y+1)%16),ORO[0]+(255,))
    return out
def lato():
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            if y in (0,15): v=2                                   # bordo
            elif y in (1,14): v=10 if y==1 else 4                 # modanatura: luce sopra, ombra sotto
            elif y in (2,13): v=7 if y==2 else 3
            else:
                f=x%4                                             # 4 scanalature
                v=[9,7,5,2][f]
                if (y in (3,12)): v=min(v,6)
            T[y][x]=v
    return T
def cima():
    T=[[0]*16 for _ in range(16)]
    for y in range(16):
        for x in range(16):
            r=math.hypot(x-7.5,y-7.5)
            if r>7.6: v=3
            elif r>6.6: v=1
            elif r>5.6: v=9 if (x+y)<15 else 5
            elif r>4.4: v=6
            elif r>3.4: v=2
            elif r>1.6: v=8 if (x+y)<15 else 6
            else: v=4
            T[y][x]=v
    return T
for nome,P,oro in (('giada',GIADA,False),('lapislazzuli',LAPIS,True)):
    da_toni(lato(),P,1,oro).save(f'{nome}_5.png'); da_toni(cima(),P,2,oro).save(f'{nome}_6.png')
