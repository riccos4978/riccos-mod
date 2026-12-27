import sys, random, colorsys
sys.path.insert(0,"/tmp/glz"); sys.path.insert(0,"/home/claude/riccos-mod/tools/smaltate"); from gen import lum; from disegno import rampa as ramp
from PIL import Image
V='/home/claude/jar264/assets/minecraft/textures/block/'
def zone(c, n=4):
    """mappa 16x16 di livelli 0..n-1 per luminosità (0 scuro)"""
    im=Image.open(V+c+'_glazed_terracotta.png').convert('RGB'); px=im.load()
    cols=sorted({px[x,y] for x in range(16) for y in range(16)},key=lum)
    L=[lum(k) for k in cols]; lo,hi=L[0],L[-1]
    return [[min(n-1,int((lum(px[x,y])-lo)/(hi-lo+1e-6)*n)) for x in range(16)] for y in range(16)]
def rot(z,k):
    for _ in range(k%4): z=[[z[15-x][y] for x in range(16)] for y in range(16)]
    return z
def specchio_diag(z):
    # il triangolo in basso a sinistra copia quello in alto a destra (simmetria sulla diagonale)
    return [[z[y][x] if x>=y else z[x][y] for x in range(16)] for y in range(16)]
def quadrante(z,w,q,k=0):
    w=rot(w,k); z=[r[:] for r in z]; ox,oy=(q%2)*8,(q//2)*8
    for y in range(8):
        for x in range(8): z[oy+y][ox+x]=w[oy+y][ox+x]
    return z
def sovrapponi(z,w,liv=0,su=0):
    # i pixel più scuri di w diventano il livello 'su' sopra z (contorni presi da un altro disegno)
    return [[su if w[y][x]==liv else z[y][x] for x in range(16)] for y in range(16)]
def colora(z,pal,seme=1,sporco=0.10):
    """pal: lista di rampe per livello (scuro->chiaro). bordo verso un livello diverso: luce da in alto a sinistra."""
    r=random.Random(seme); im=Image.new('RGBA',(16,16))
    for y in range(16):
        for x in range(16):
            k=z[y][x]; ram=pal[k]; n=len(ram); i=n//2
            sx=z[y][(x-1)%16]!=k or z[(y-1)%16][x]!=k
            dx=z[y][(x+1)%16]!=k or z[(y+1)%16][x]!=k
            if sx and not dx: i=min(n-1,i+1)
            elif dx and not sx: i=max(0,i-1)
            elif not sx and not dx and r.random()<sporco: i=max(0,min(n-1,i+r.choice((-1,1))))
            im.putpixel((x,y),ram[i]+(255,))
    return im
