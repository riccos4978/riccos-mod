from PIL import Image
exec(open('guida.py').read().split('# ---------- salice')[0])
src=open('salice.py').read(); exec(src[src.index('G=['):src.index('def tono')])
VERDE=rampa(0.30,9,0.78,0.38,0.16,0.62,caldo=-0.03)
R=set((x,y) for y in range(16) for x in range(16) if D[y][x]=='X')
F=lambda x,y:(x,y) in R
T=[[0]*16 for _ in range(16)]
for y in range(16):
    for x in range(16):
        if x==0 or y==0: v=5 if (x+y)%4 else 6
        elif x==15 or y==15: v=0
        elif x==1 or y==1: v=4 if not(x==14 or y==14) else 3
        elif x==14 or y==14: v=1
        elif F(x,y):
            v=7-(y-2)//5                      # le fronde si scuriscono scendendo
            if not F(x-1,y) and not F(x,y-1): v=8      # riflesso in alto a sinistra
            elif not F(x+1,y) and not F(x,y+1): v=max(2,v-2)  # lato in ombra
        else:
            v=2 if (x*7+y*3)%5 else 1
            if F(x-1,y) or F(x,y-1) or F(x-1,y-1): v=0
        T[y][x]=max(0,min(8,v))
salva(sporca(T,0.10),VERDE,'E_carved_willow.png')
