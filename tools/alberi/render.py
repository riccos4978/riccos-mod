"""Rendering isometrico di alberi a blocchi, con le texture vere."""
from PIL import Image, ImageDraw
M='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
A=12; H=14; N=8
def carica(w):
    t=lambda n: Image.open(M+n).convert('RGBA').crop((0,0,16,16))
    return {'log':(t(f'{w}_log.png'),t(f'{w}_log_top.png')),'leaves':(t(f'{w}_leaves.png'),t(f'{w}_leaves.png'))}
def disegna_(vox,w,size=(1400,1400),extra=None):
    tex=carica(w)
    if extra: tex.update(extra)
    im=Image.new('RGBA',size,(0,0,0,0)); d=ImageDraw.Draw(im)
    xs=[k[0] for k in vox]; zs=[k[2] for k in vox]; ys=[k[1] for k in vox]
    cx=size[0]//2-((max(xs)+min(xs))/2-(max(zs)+min(zs))/2)*A
    cy=size[1]//2+(max(ys)+min(ys))/2*H-((max(xs)+min(xs)+max(zs)+min(zs))/2)*A/2
    # scala per far stare tutto
    P=lambda x,y,z:(cx+(x-z)*A, cy+(x+z)*A/2-y*H)
    def faccia(c0,du,dv,img,ombra,flip=False):
        for i in range(N):
            for j in range(N):
                u=(i+0.5)/N; v=(j+0.5)/N
                px=img.getpixel((min(15,int(u*16)),min(15,int((1-v if flip else v)*16))))
                if px[3]<128: continue
                col=tuple(int(c*ombra) for c in px[:3])+(255,)
                a=(c0[0]+du[0]*i/N+dv[0]*j/N, c0[1]+du[1]*i/N+dv[1]*j/N)
                pts=[a,(a[0]+du[0]/N,a[1]+du[1]/N),(a[0]+du[0]/N+dv[0]/N,a[1]+du[1]/N+dv[1]/N),(a[0]+dv[0]/N,a[1]+dv[1]/N)]
                d.polygon(pts,fill=col)
    for (x,y,z) in sorted(vox,key=lambda k:(k[0]+k[2],k[1])):
        t=vox[(x,y,z)]; lato,cima=tex[t]
        if (x,y+1,z) not in vox or t=='leaves':
            c0=P(x,y+1,z); du=(P(x+1,y+1,z)[0]-c0[0],P(x+1,y+1,z)[1]-c0[1]); dv=(P(x,y+1,z+1)[0]-c0[0],P(x,y+1,z+1)[1]-c0[1])
            faccia(c0,du,dv,cima,1.0)
        if (x,y,z+1) not in vox or t=='leaves':
            c0=P(x,y+1,z+1); du=(P(x+1,y+1,z+1)[0]-c0[0],P(x+1,y+1,z+1)[1]-c0[1]); dv=(0,H)
            faccia(c0,du,dv,lato,0.80)
        if (x+1,y,z) not in vox or t=='leaves':
            c0=P(x+1,y+1,z+1); du=(P(x+1,y+1,z)[0]-c0[0],P(x+1,y+1,z)[1]-c0[1]); dv=(0,H)
            faccia(c0,du,dv,lato,0.64)
    return im

def disegna(vox,w,size=(460,460),extra=None):
    im=disegna_(vox,w,extra=extra); bb=im.getbbox(); im=im.crop(bb)
    k=min((size[0]-20)/im.size[0],(size[1]-20)/im.size[1],2.2)
    im=im.resize((int(im.size[0]*k),int(im.size[1]*k)),Image.NEAREST)
    o=Image.new('RGBA',size,(0,0,0,0)); o.paste(im,((size[0]-im.size[0])//2,size[1]-10-im.size[1]),im); return o
