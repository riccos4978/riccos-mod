import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from persiane2 import *
def interno(nome):
    T=[[3]*10 for _ in range(10)]
    if nome=='jacaranda':      # graticcio a rombi largo: liste chiare con l'ombra sotto, fiorellino agli incroci
        for y in range(10):
            for x in range(10):
                a=(x+y)%5==0; b=(x-y)%5==0
                if a or b: T[y][x]=6
                if a and b: T[y][x]='L'
        for y in range(9,0,-1):
            for x in range(10):
                if T[y-1][x] in (6,'L') and T[y][x]==3: T[y][x]=2
    elif nome=='beech':        # spina di pesce vera: a sinistra "/" e a destra "\", tavolette a 4 toni
        for y in range(10):
            for x in range(10):
                k=(x+y)%4 if x<5 else ((9-x)+y)%4
                T[y][x]=[6,5,3,2][k]
            T[y][4]=min(T[y][4],2); T[y][5]=min(T[y][5],3)
    elif nome=='palo_verde':   # doghe verticali con la croce di Sant'Andrea in rilievo
        for y in range(10):
            for x in range(10): T[y][x]=[5,4,4,2][x%4] if x%4 else 5
        for i in range(10):
            for x in (i,9-i):
                T[i][x]=6
                if i+1<10 and T[i+1][x]!=6: T[i+1][x]=2
    elif nome=='soul':         # costole con la luce delle anime nelle fessure
        for y in range(10):
            for x in range(10):
                T[y][x]=[6,5,1][x%3]
                if x%3==2 and y%3==1: T[y][x]='*'
        for x in range(10): T[0][x]=max(2,T[0][x]-1) if T[0][x]!='*' else '*'
    elif nome=='end':          # occhio a mandorla, palpebra chiara sopra e ombra sotto, pupilla luminosa
        # contorno scuro, bianco dell'occhio chiaro, iride scura e pupilla luminosa: si legge anche da lontano
        M=["3333333333","3311111133","3177777713","1776226771","176**22671","1762222671","1776226771","3166666613","3311111133","3333333333"]
        T=[[('*' if c=='*' else int(c)) for c in r] for r in M]
    return T
def riquadro2(C,y0,I,seed):
    riquadro(C,y0,I)
    rnd=random.Random(seed)
    for y in range(3,13):      # sfumatura: incasso più chiaro in alto, più scuro in basso
        for x in range(3,13):
            v=C[y0+y][x]
            if isinstance(v,int):
                if y<=4: v=min(7,v+1)
                elif y>=11: v=max(1,v-1)
                if rnd.random()<0.10: v=max(1,min(7,v+rnd.choice((-1,1))))
                C[y0+y][x]=v
    for x in range(3,13):      # ombra portata dal bordo alto dell'incasso
        if isinstance(C[y0+3][x],int): C[y0+3][x]=max(1,C[y0+3][x]-1)
    for i in range(1,15):      # cornice: sporco leggero lungo i bordi
        if rnd.random()<0.12: C[y0+1][i]=6
        if rnd.random()<0.12: C[y0+14][i]=1
if __name__=='__main__':
    for n in ('jacaranda','beech','palo_verde','soul','end'):
        L=LEGNI[n]; A=L['assi']; d=f'{OUT}{n}/'
        I=interno(n); C=tela(16,32); riquadro2(C,0,I,1); riquadro2(C,16,I,2)
        pan=colora2(C,n)
        base=rimappa_rango(MOD+'block/shutter/oak_shutter.png',A,metallo,7)
        for gx,gy in ((4,2),(0,4),(2,4),(4,4)): base.paste(pan,(gx*16,gy*16))
        oak=Image.open(MOD+'block/shutter/oak_shutter.png').convert('RGBA')
        for gx,gy in ((0,0),(2,0),(4,0),(0,2)):
            for y in range(16):
                for x in range(16):
                    if oak.getpixel((gx*16+x,gy*16+y))[3]>0 and not metallo(oak.getpixel((gx*16+x,gy*16+y))): base.putpixel((gx*16+x,gy*16+y),pan.getpixel((x,y)))
        # icona: due ante come quelle della palma (sagoma stretta), col disegno rimpicciolito
        it=Image.new('RGBA',(16,16)); anta=pan.resize((6,14),Image.NEAREST)
        it.paste(anta,(2,1)); it.paste(anta,(8,1))
        for y in range(1,15): it.putpixel((1,y),A[1]+(255,)); it.putpixel((14,y),A[0]+(255,))
        base.save(d+'shutter.png'); it.save(d+'shutter_item.png')
