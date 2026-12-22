"""Ulivo disegnato a mano, pixel per pixel. Pochi colori, ognuno con un compito (guida di Riccardo):
O contorno/crepa (scuro e saturo), d ombra, m mezzo, b base, l luce, L riflesso (chiaro e poco saturo), . trasparente."""
from PIL import Image
def img(righe,pal):
    im=Image.new('RGBA',(16,16))
    for y,r in enumerate(righe):
        assert len(r)==16,(y,r,len(r))
        for x,ch in enumerate(r):
            if ch!='.': im.putpixel((x,y),pal[ch]+(255,))
    return im
# ---------------- foglie: ciuffi di foglioline strette e allungate, in diagonale come quelle dell'ulivo ----------------
FOGLIE={'O':(30,48,32),'d':(58,80,52),'m':(84,106,70),'b':(110,130,90),'l':(148,166,124),'L':(192,204,170)}
F=[
"dObl.dmbbLdOdmbl",
"OmlLdOdmblLmOdbL",
"dmbLbOOdmbllOmlL",
"OdmblmOOdmbOdmbl",
"lOdmbLlOOdmOOdmb",
"LbOdmbLl.OdmbOdm",
"bLdOdmblLOOdmblO",
"mbLdOOdmbLdOdmbl",
".mbldOOdmblLOdmL",
"dOmblmOdOmbllOmb",
"OdOmbLbOdOmbLdOm",
"bOdOmbLlOdOmblLO",
"lbOdOmblL.OdmblL",
"LlbOdOmbLdOOdmbl",
"bLlmOOdmblLdOOdm",
"mbLdmOOdmbLlmOOd",
]
# ---------------- corteccia: placche di larghezza diversa, crepe scure che si spostano, un nodo ----------------
CORT={'O':(40,36,30),'d':(72,66,54),'m':(102,96,82),'b':(128,122,104),'l':(156,150,130),'L':(184,180,162)}
C=[
"lbbmdOlbbdOLlbmd",
"lbmbdOLbmdOlbbmd",
"Lbbmd.Olbbd.Olbm".replace('.','O'),
"lbmbdOlbmdOOlbbd",
"lbbmdOLbbmdOlbmd",
"Lbmbm dOlbbmdOlb".replace(' ','O'),
"lbbmmdOLbmbdOlbm",
"ddOOdmOlbbmdOLbb",
"LlbbmOlbmbmdOlbm",
"lbmbdOLbbmdOlbmd",
"lbbmdOlbmbdOdddO",
"LbmbdOlbbmdOLlbm",
"lbbmdOOlbmdOlbbd",
"lbmmdOLbbmmdOlbm",
"Lbbmd OlbmbdOlbm".replace(' ','O'),
"lbmbdOlbbmdOLbmd",
]
# nodo sulla placca di destra (righe 4-6)
C=[list(r) for r in C]
for (x,y),ch in {(13,4):'d',(14,4):'m',(13,5):'O',(14,5):'d',(12,5):'l',(13,6):'d',(14,6):'m'}.items(): C[y][x]=ch
C=[''.join(r) for r in C]
# ---------------- cima del tronco: anelli storti fatti a mano, crepa, bordo di corteccia ----------------
LEGNO={'O':(92,58,32),'d':(136,96,58),'m':(170,130,86),'b':(196,160,112),'l':(220,192,146),'L':(236,216,176)}
T=[
"lbmbdmblbmdbmbld",
"bLLLLlLLLLLLlLLm",
"mLbbbbbbbbbbbbLd",
"bLbddddddddddbLm",
"dLbdlllllllldbLb",
"mLbdlbbbbbbldbLd",
"bLbdlbdddbbldbLm",
"mlbdlbdOdbldbLLb",
"bLbdlbdddbbldbLd",
"dLbdlbbbbbldbbLm",
"mLbdlllllldbbLlb",
"bLbbddddddbbLLLd",
"mLLbbbbbbbbLLlLm",
"dLlLLLLlLLLLLLLb",
"bmLLLLLLLLLLLlLd",
"dbmdbmdbdmbdbmdm",
]
# bordo di corteccia (prima/ultima riga e colonna) con i colori della corteccia; dentro il legno
def cima(righe,con_corteccia=True):
    im=Image.new('RGBA',(16,16))
    for y,r in enumerate(righe):
        for x,ch in enumerate(r):
            bordo=x in (0,15) or y in (0,15)
            pal=CORT if (bordo and con_corteccia) else LEGNO
            im.putpixel((x,y),pal[ch]+(255,))
    # crepa dal centro verso l'alto a destra
    for (x,y) in ((8,6),(9,5),(10,4)): im.putpixel((x,y),LEGNO['O']+(255,))
    return im
O='/tmp/mano/'
img(F,FOGLIE).save(O+'olive_leaves.png'); img(C,CORT).save(O+'olive_log.png'); cima(T).save(O+'olive_log_top.png'); cima(T,False).save(O+'stripped_olive_log_top.png')
print('ok')
