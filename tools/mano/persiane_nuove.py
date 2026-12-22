from PIL import Image
exec(open('/tmp/olivo/persiane.py').read().split('def ridisegna')[0])
def tavolozza(legno):
    pl=Image.open(f'{T}block/{legno}_planks.png').convert('RGB')
    cs=sorted([pl.getpixel((x,y)) for x in range(16) for y in range(16)],key=lum)
    q=lambda f: cs[int(f*(len(cs)-1))]
    sc=lambda c,k: tuple(max(0,min(255,int(v*k))) for v in c)
    return {'O':sc(q(0),0.72),'d':q(0.08),'m':q(0.35),'b':q(0.6),'l':q(0.9),'L':sc(q(1),1.08)}
def intreccio(x,y,x0,y0,x1,y1):
    cx,cy=(x-x0)//2,(y-y0)//2; a,b=(x-x0)%2,(y-y0)%2
    if (cx+cy)%2: return 'l' if b==0 else 'm'      # fascia orizzontale: luce sopra, ombra sotto
    return 'b' if a==0 else 'd'                    # fascia verticale: luce a sinistra
def traversa(x,y,x0,y0,x1,y1):
    W,H=x1-x0+1,y1-y0+1
    if H>=8 and y in (y0+1,y1-1): return 'l'
    if H>=8 and y in (y0+2,y1): return 'd'
    # diagonale da in basso a sinistra a in alto a destra
    t=(y1-1-y)/(max(1,H-3)); dx=x0+t*(W-1)
    diag=W>=8
    if diag and H>=8 and y0+2<y<y1-1 and abs(x-dx)<1.0: return 'L'
    if diag and H>=8 and y0+2<y<y1-1 and 1.0<=x-dx<2.0: return 'O'
    j=(x-x0)%3
    return 'O' if j==2 else ('b' if j==0 else 'm')
def fai(legno,stile):
    P=tavolozza(legno)
    for kind,src_idx in (('block',2),('item',1)):
        f=f'{kind}/shutter/{legno}_shutter.png'
        guida=Image.open(f'{T}{kind}/shutter/palm_shutter.png').convert('RGBA')
        im=Image.open(T+f).convert('RGBA'); p=im.load()
        for z in componenti(guida,src_idx):
            xs=[a for a,_ in z]; ys=[b for _,b in z]; bb=(min(xs),min(ys),max(xs),max(ys))
            for (x,y) in z: p[x,y]=P[stile(x,y,*bb)]+(255,)
        im.save(f'/tmp/mano/{kind}_{legno}_shutter.png')
fai('palm',intreccio); fai('baobab',traversa)
W=Image.new('RGBA',(2*(384+10)+2*(128+10),384),(40,40,46))
for i,n in enumerate(('palm','baobab')):
    W.paste(Image.open(f'/tmp/mano/block_{n}_shutter.png').resize((384,384),Image.NEAREST),(i*394,0))
    it=Image.open(f'/tmp/mano/item_{n}_shutter.png').resize((128,128),Image.NEAREST); W.alpha_composite(it,(788+i*138,0))
W.save('/tmp/mano/pers.png')
