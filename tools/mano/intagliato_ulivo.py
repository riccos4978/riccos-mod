from PIL import Image
import colorsys, random
exec(open('guida.py').read().split('# ---------- salice')[0])
pl=Image.open('/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/olive_planks.png').convert('RGB')
def lum(c): return .3*c[0]+.59*c[1]+.11*c[2]
cs=sorted([pl.getpixel((x,y)) for x in range(16) for y in range(16)],key=lum)
h,s,v=colorsys.rgb_to_hsv(*[c/255 for c in cs[len(cs)//2]])
R=rampa(h,9,min(1,s*1.6),s*0.7,lum(cs[0])/255*0.55,min(1,lum(cs[-1])/255*1.08))
X=set()
for y in range(2,14): X|={(7,y),(8,y)}                       # stelo centrale (come prima)
# coppie di foglie strette, inclinate verso l'alto, a destra e a sinistra
for (y0,lato) in ((4,1),(7,-1),(10,1),(5,-1),(11,-1),(8,1)):
    for i in range(4):
        x=(9+i) if lato>0 else (6-i); y=y0-(i//2)
        if 2<=x<=13: X.add((x,y)); 
        if 2<=x<=13 and i<3: X.add((x,y+1))
OL={(3,13),(4,13),(12,13),(13,13)}                             # olive ai piedi
OL2=set()
for (a,b) in ((2,8),(12,2)): OL2|={(a,b),(a+1,b),(a,b+1),(a+1,b+1)}
X|=OL2
Fx=lambda x,y:(x,y) in X
T=[[0]*16 for _ in range(16)]
for y in range(16):
    for x in range(16):
        if y==0: v=8 if x%5 else 7
        elif x==0: v=7
        elif y==15 or x==15: v=0
        elif y==1 or x==1: v=6
        elif y==14 or x==14: v=1
        elif Fx(x,y):
            if (x,y) in OL2: v=5 if (not Fx(x-1,y) and not Fx(x,y-1)) else 2
            elif not Fx(x-1,y) and not Fx(x,y-1): v=8
            elif not Fx(x+1,y) and not Fx(x,y+1): v=4
            else: v=6
        else:
            v=3 if (x*7+y*3)%5 else 2
            if Fx(x-1,y) or Fx(x,y-1): v=1
        T[y][x]=v
salva(sporca(T,0.09,4),R,'G_carved_olive.png')
