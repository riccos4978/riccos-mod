import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from mobili import *
def riquadro(C,y0,interno):
    """come le persiane della mod: cornice a due toni (luce in alto a sinistra), dentro il disegno del legno"""
    for y in range(y0,y0+16):
        for x in range(16): C[y][x]=4
    for i in range(16):
        C[y0][i]=6; C[y0+i][0]=6; C[y0+15][i]=1; C[y0+i][15]=1
    for i in range(1,15):
        C[y0+1][i]=5; C[y0+i][1]=5; C[y0+14][i]=2; C[y0+i][14]=2
    for i in range(2,14):                 # bordo dell'incasso: ombra in alto a sinistra, luce in basso a destra
        C[y0+2][i]=2; C[y0+i][2]=2; C[y0+13][i]=5; C[y0+i][13]=5
    for y in range(3,13):
        for x in range(3,13): C[y0+y][x]=interno[y-3][x-3]
    C[y0][15]=3; C[y0+15][0]=3
def griglia(righe,mappa_):
    return [[mappa_[c] for c in r] for r in righe]
INTERNI={
# jacaranda: graticcio a rombi, con un fiorellino lilla dove le liste si incrociano
'jacaranda':griglia(["3536333635","5363636353","3635*53635","3363636363","3536333635","5363636353","3635*53635","3363636363","3536333635","5363636353"],{'3':3,'5':5,'6':6,'*':'L'}),
# faggio: tavolette a spina di pesce
'beech':griglia(["6541265412","5412654126","4126541265","1265412654","2654126541","6541265412","5412654126","4126541265","1265412654","2654126541"],{c:int(c) for c in '0123456789'}),
# palo verde: doghe verticali con una croce di Sant'Andrea sopra
'palo_verde':griglia(["6243462434","2634436242","4263446324","4426436344","4442664434","4436624434","4364426344","3644442634","6444444263","4434243426"],{c:int(c) for c in '0123456789'}),
# anime: grata di costole con la luce delle anime nelle fessure
'soul':griglia(["6516516516","5*15*15*15","5115115115","6516516516","5*15*15*15","5115115115","6516516516","5*15*15*15","5115115115","6516516516"],{'6':6,'5':5,'1':1,'*':'*'}),
# End: occhio di ender a mandorla incassato, con la pupilla luminosa
'end':griglia(["3333333333","3332222333","3226666223","2665555662","2655*45562","2655445562","2665555662","3226666223","3332222333","3333333333"],{'2':2,'3':3,'4':4,'5':5,'6':6,'*':'*'}),
}
def pannello2(nome):
    C=tela(16,32)
    interno=INTERNI[nome]
    riquadro(C,0,interno); riquadro(C,16,interno)
    return C
def colora2(C,nome):
    LIL=[(196,160,226),(232,206,250)]
    im=colora([[ (v if v!='L' else 7) for v in r] for r in C],nome)
    for y,r in enumerate(C):
        for x,v in enumerate(r):
            if v=='L': im.putpixel((x,y),(222,196,246,255))
    return im
if __name__=='__main__':
    for n in ('jacaranda','beech','palo_verde','soul','end'):
        L=LEGNI[n]; A=L['assi']; d=f'{OUT}{n}/'
        base=rimappa_rango(MOD+'block/shutter/oak_shutter.png',A,metallo,7)
        pan=colora2(pannello2(n),n)
        for gx,gy in ((4,2),(0,4),(2,4),(4,4)): base.paste(pan,(gx*16,gy*16))
        anta=pan.resize((7,14),Image.NEAREST); item=Image.new('RGBA',(16,16)); item.paste(anta,(1,1)); item.paste(anta,(8,1))
        oak=Image.open(MOD+'block/shutter/oak_shutter.png').convert('RGBA')
        for gx,gy in ((0,0),(2,0),(4,0),(0,2)):
            for y in range(16):
                for x in range(16):
                    if oak.getpixel((gx*16+x,gy*16+y))[3]>0 and not metallo(oak.getpixel((gx*16+x,gy*16+y))):
                        q=pan.getpixel((x,y)); base.putpixel((gx*16+x,gy*16+y),q)
        base.save(d+'shutter.png'); item.save(d+'shutter_item.png')
    # palma e baobab restano come sono: tolgo la persiana nuova del baobab
    import os
    for f in ('shutter.png','shutter_item.png'):
        p=f'{OUT}baobab/{f}'
        if os.path.exists(p): os.remove(p)
    # intagliato: un solo disegno, anche sulla cima
    for n in ('jacaranda','beech','palo_verde','soul','end','palm','baobab'):
        Image.open(f'{OUT}{n}/carved.png').save(f'{OUT}{n}/carved_top.png')
