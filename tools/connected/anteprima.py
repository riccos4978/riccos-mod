from PIL import Image, ImageDraw
import sys; sys.path.insert(0,'/tmp/ctm'); from genera import TILES
LATI={'a':'TL','b':'TR','c':'BL','d':'BR'}
def rilevanti(b,a): return {x for x in a if not any(l in b for l in LATI[x])}
def pick(top,bot,left,right,tl,tr,bl,br):
    b=''.join(s for s,con in (('T',top),('B',bot),('L',left),('R',right)) if not con)
    a={s for s,con in (('a',tl),('b',tr),('c',bl),('d',br)) if not con}
    a={x for x in a if not any(l in b for l in LATI[x])}
    for i,(bb,aa) in enumerate(TILES):
        if set(bb)==set(b) and rilevanti(bb,aa)==a: return i
    raise Exception((b,a))
def muro(d,mask):
    H=len(mask); W=len(mask[0]); img=Image.new('RGBA',(W*16,H*16),(0,0,0,0))
    on=lambda x,y: 0<=y<H and 0<=x<W and mask[y][x]
    for y in range(H):
        for x in range(W):
            if not on(x,y): continue
            i=pick(on(x,y-1),on(x,y+1),on(x-1,y),on(x+1,y),on(x-1,y-1),on(x+1,y-1),on(x-1,y+1),on(x+1,y+1))
            img.paste(Image.open(f'{d}/{i}.png').convert('RGBA').crop((0,0,16,16)),(x*16,y*16))
    return img
O='/tmp/ctm/pack/assets/minecraft/optifine/ctm/'
mask=[[1,1,1,1],[1,1,1,0],[1,1,1,1],[0,1,1,1]]
cv=Image.new('RGBA',(4*276+20,320),(70,80,90,255)); d=ImageDraw.Draw(cv)
for i,(n,lab) in enumerate((('sea_lantern','1. lanterna del mare'),('amber_glass',"2. vetro d'ambra"),('gridded_glass','3. vetro a quadretti'),('red_stained_gridded_glass','4. vetro a quadretti rosso'))):
    cv.alpha_composite(muro(O+n,mask).resize((256,256),Image.NEAREST),(20+i*276,40)); d.text((20+i*276,12),lab,fill='white')
cv.save('/tmp/Vetri che si uniscono.png')
