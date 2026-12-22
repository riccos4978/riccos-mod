import sys; sys.path.insert(0,'/tmp/olivo')
from PIL import Image
import importlib.util
spec=importlib.util.spec_from_file_location('p','/tmp/olivo/persiane.py')
T='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
O='/tmp/olivo/out/derivate/'
L={'O':(94,64,40),'d':(138,102,68),'m':(171,135,95),'b':(195,162,122),'l':(213,185,146),'L':(230,210,176)}
src_mod=open('/tmp/olivo/persiane.py').read().split('def ridisegna')[0]
exec(src_mod)
def disegna(nome,idx,stile,out):
    src=Image.open(T+nome.replace('olive','willow')).convert('RGBA'); im=Image.open(O+nome).convert('RGBA'); p=im.load()
    for z in componenti(src,idx):
        xs=[a for a,_ in z]; ys=[b for _,b in z]; x0,x1,y0,y1=min(xs),max(xs),min(ys),max(ys); H=y1-y0+1; mid=y0+H//2
        for (x,y) in z:
            if stile=='A':   # veneziana con traverso a metà
                if H>=8 and y in (mid-1,mid): c='l' if y==mid-1 else 'm'
                else:
                    k=(y-y0)%2; c='l' if k==0 else 'd'
                    if x==x0 and k==1: c='O'
            else:            # scuro a tavole verticali con due traverse
                if H>=8 and y in (y0+2,y1-2): c='l'
                elif H>=8 and y in (y0+3,y1-1): c='d'
                else:
                    j=(x-x0)%3; c='O' if j==2 else ('l' if j==0 else 'b')
                    if j==0 and (y*7+x)%5==0: c='L'
            p[x,y]=L[c]+(255,)
    im.save(out); return im
for st in 'AB':
    disegna('block/shutter/olive_shutter.png',6,st,f'/tmp/olivo/persiana_{st}.png')
    disegna('item/shutter/olive_shutter.png',1,st,f'/tmp/olivo/persiana_{st}_item.png')
