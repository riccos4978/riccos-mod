from PIL import Image
import random, json, os, colorsys, shutil
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
def arte(rows,P,nome):
    im=Image.new('RGBA',(16,16),(0,0,0,0)); p=im.load()
    off=16-len(rows)
    for y,r in enumerate(rows):
        for x,c in enumerate(r):
            if c!='.': p[x,y+off]=P[c]+(255,)
    im.save(nome); return im
# ---------- 3 funghi normali ----------
arte([
"......dmmd......",
"....dmllhlmd....",
"...dmlhhlllmd...",
"...ommmmmmmmo...",
"....okkkkkko....",
".....swsws......",
".....swwss......",
"....swwwsss.....",
"....sswwsss.....",
".....sssss......",
],{'o':(70,38,20),'d':(98,56,30),'m':(128,78,42),'l':(152,98,56),'h':(174,122,74),'k':(196,178,120),'s':(214,202,170),'w':(234,226,204)},'porcino.png')
arte([
"......mllm......",
"....dmlhhlmd....",
"...dmmlllmmmd...",
"...odkkkkkkdo...",
"......vsv.......",
"......vsv.......",
"......vss.......",
".....vvsv.......",
],{'o':(58,24,78),'d':(88,40,112),'m':(118,62,146),'l':(146,88,172),'h':(172,120,196),'k':(104,52,132),'v':(126,84,150),'s':(150,110,170)},'ametista.png')
arte([
".......hh.......",
".....hwwwhs.....",
"....hwwwwwss....",
"....wwwwwwsb....",
"....swwwwssb....",
".....sssssb.....",
"......bbbb......",
],{'h':(250,248,240),'w':(236,232,218),'s':(212,204,184),'b':(176,164,138)},'vescia.png')
# ---------- texture per i tappeti ----------
def rumore(nome,cols,seed,pesi=None):
    random.seed(seed); im=Image.new('RGBA',(16,16)); p=im.load()
    for y in range(16):
        for x in range(16): p[x,y]=random.choices(cols,weights=pesi)[0]+(255,)
    im.save(nome)
rumore('gambesecche_cappello.png',[(190,150,104),(176,136,92),(206,170,124),(160,120,80)],1,[4,3,2,1])
rumore('gambesecche_sotto.png',[(214,192,158),(200,176,140)],2)
rumore('gambesecche_gambo.png',[(222,204,170),(208,188,152)],3)
rumore('coprino_cappello.png',[(226,222,212),(206,200,190),(178,172,164),(120,114,110)],4,[4,3,2,1])
rumore('coprino_sotto.png',[(70,64,64),(52,48,50)],5)
rumore('coprino_gambo.png',[(238,236,230),(222,218,210)],6)
rumore('ametista_cappello.png',[(146,88,172),(118,62,146),(172,120,196),(100,50,128)],7,[4,3,2,1])
rumore('ametista_sotto.png',[(126,84,150),(110,70,136)],8)
rumore('ametista_gambo.png',[(150,110,170),(136,96,158)],9)
# ---------- 3 funghi a mensola: sopra il cappello (8 righe), sotto la parte inferiore ----------
base=Image.open(R+'textures/block/fungo_mensola.png').convert('RGB')
def lum(c): return (0.3*c[0]+0.59*c[1]+0.11*c[2])/255
def mensola(nome,sopra,sotto):
    im=Image.new('RGBA',(16,16)); p=im.load(); b=base.load()
    for y in range(16):
        for x in range(16):
            l=lum(b[x,y])
            if y<8: c=sopra(x,y,l)
            else: c=sotto(x,y,l)
            p[x,y]=tuple(int(v) for v in c)+(255,)
    im.save(nome)
def mix(a,b,t): return [a[i]+(b[i]-a[i])*t for i in range(3)]
# coda di tacchino: bande marrone, crema e grigio-blu
bande=[(92,64,48),(168,150,120),(96,104,116),(140,110,82),(200,188,160),(84,90,104),(120,90,64),(212,202,176)]
mensola('coda_tacchino.png',lambda x,y,l: mix(bande[y],[c*1.1 for c in bande[y]],(l-0.3)*1.4),lambda x,y,l: mix((206,196,170),(226,218,196),l))
# polypore sulfureo (chicken of the woods): arancio con bordo giallo
mensola('sulfureo.png',lambda x,y,l: mix((214,104,30),(244,170,46),y/7*0.8+(l-0.3)*0.6),lambda x,y,l: mix((236,200,60),(250,226,110),l))
# orecchione (pleurotus): grigio-beige, sotto bianco
mensola('orecchione.png',lambda x,y,l: mix((128,120,112),(176,168,156),(l-0.25)*1.8),lambda x,y,l: mix((222,216,204),(240,236,226),l))
