import random
def disco(r,cx=0,cz=0,angoli=True):
    out=[]
    for x in range(-r,r+1):
        for z in range(-r,r+1):
            if not angoli and abs(x)==r and abs(z)==r: continue
            if x*x+z*z<=r*r+r: out.append((x,z))
    return out
def anello(r,ri):
    return [(x,z) for (x,z) in disco(r) if x*x+z*z>ri*ri+ri]
def porcino(h=4):
    b=[]
    for y in range(h):                    # gambo grosso, più largo in basso
        for x,z in (disco(1) if y<h-1 else [(0,0),(1,0),(-1,0),(0,1),(0,-1)]): b.append((x,y,z,'gambo'))
    y=h
    for x,z in disco(3,angoli=False): b.append((x,y,z,'cap'))
    for x,z in disco(2): b.append((x,y+1,z,'cap'))
    for x,z in disco(1,angoli=False): b.append((x,y+2,z,'cap'))
    return b
def colombina(h=5):
    b=[(0,y,0,'gambo') for y in range(h)]
    for x,z in disco(3,angoli=False): b.append((x,h,z,'cap'))
    for x,z in disco(2,angoli=False): b.append((x,h+1,z,'cap'))
    return b
def sanguinello(h=4):
    b=[(0,y,0,'gambo') for y in range(h)]
    for x,z in disco(1): b.append((x,h,z,'cap'))
    for x,z in anello(3,1): b.append((x,h+1,z,'cap'))
    for x,z in disco(1): 
        if (x,z)!=(0,0): b.append((x,h+1,z,'cap'))   # conca bassa: solo il centro resta incavato
    return b
def gallinaccio(h=4,seme=3):
    random.seed(seme); b=[(0,y,0,'gambo') for y in range(h)]
    for x,z in disco(1): b.append((x,h,z,'cap'))
    for x,z in anello(2,1): b.append((x,h+1,z,'cap'))
    for x,z in anello(3,2):
        b.append((x,h+2,z,'cap'))
        if random.random()<0.25: b.append((x,h+3,z,'cap'))   # bordo ondulato
    return b
