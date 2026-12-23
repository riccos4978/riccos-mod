import sys; sys.path.insert(0,'/home/claude/riccos-mod/tools/legni')
from varianti3 import *
V4='/tmp/varianti4/'; os.makedirs(V4,exist_ok=True)
GF=palette('azalea_leaves',95,0.9,1.0)
def sprite(righe):
    im=Image.new('RGBA',(16,16))
    for y,r in enumerate(righe):
        assert len(r)==16,(y,len(r),r)
        for x,c in enumerate(r):
            if c=='.': continue
            if c.isdigit(): col=LIL[min(len(LIL)-1,int(int(c)/8*(len(LIL)-1)+0.5))]
            elif c=='v': col=GF[2]
            elif c=='V': col=GF[-2]
            else: col=TR_J['cde'.index(c)+2]
            im.putpixel((x,y),col+(255,))
    return ombre(im)
JA=[  # 1: chioma a cupola fiorita, verde sotto
 ["................",".....678776.....","...4677877765...","..456787766554..","..345676655443..","...2344v44332...","....v12v211v....","......vdv.......",".......d........",".......de.......",".......d........","......cde.......",".......d........",".......de.......",".......d........","......ccdd......"],
  # 2: tronco a Y con due grappoli che ricadono
 ["................","...56.....65....","..4776...6774...","..3677d.d7763...","..2565.d.d5652..","...45..dd..54...","...34...d..43...","....2...d...2...","........d.......","........de......","........d.......",".......cd.......","........de......","........d.......","........de......",".......ccdd....."],
  # 3: foglie da felce in alto e un grappolo lilla che pende di lato
 ["................","......v.v.v.....",".....vVvVvVv....","....vV.d.Vv.....","...vV..d..Vv....","..v....d....v...",".......dd.......",".......d.4......",".......d.56.....",".......d.677....",".......d..76....","......cd...5....",".......d........",".......de.......",".......d........","......ccdd......"]]
for i,r in enumerate(JA): sprite(r).save(f'{V4}jac_alberello_{i+1}.png')
# palo verde: la 4.2 di prima, con solo due ritocchi (ombre della guida e un fiore in più in punta)
pv=Image.open(V2+'palo_alberello.png').convert('RGBA')
pv=ombre(pv); put(pv,[(8,1)],P_GIALLOF[-1]); put(pv,[(8,2)],P_GIALLOF[1])
pv.save(V4+'palo_alberello.png')
# End: un filo di ombra sullo stelo (solo il lato destro dello stelo, un tono)
e=Image.open(V3+'end_alberello.png').convert('RGBA')
for y in range(9,16):
    xs=[x for x in range(16) if e.getpixel((x,y))[3] and lum(e.getpixel((x,y))[:3])<60]
    if xs:
        x=max(xs); r,g,b,a=e.getpixel((x,y)); e.putpixel((x,y),(int(r*0.8),int(g*0.8),int(b*0.85),a))
e.save(V4+'end_alberello.png')
