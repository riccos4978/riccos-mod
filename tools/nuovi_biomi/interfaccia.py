"""Anteprima dell'interfaccia della cazzuola: tooltip tipo bundle con 9 posti e barra della scorta."""
from PIL import Image, ImageDraw, ImageFont
import numpy as np
G='/home/claude/jar264/assets/minecraft/textures/gui/sprites/'
B='/home/claude/jar264/assets/minecraft/textures/block/'
def sp(p): return Image.open(G+p).convert('RGBA')
def nove(img,b,w,h):
    """Ridimensiona a nove fette come fa il gioco."""
    W,H=img.size; out=Image.new('RGBA',(w,h))
    xs=[(0,b,0,b),(b,W-b,b,w-b),(W-b,W,w-b,w)]; ys=[(0,b,0,b),(b,H-b,b,h-b),(H-b,H,h-b,h)]
    for sx0,sx1,dx0,dx1 in xs:
        for sy0,sy1,dy0,dy1 in ys:
            if dx1>dx0 and dy1>dy0: out.paste(img.crop((sx0,sy0,sx1,sy1)).resize((dx1-dx0,dy1-dy0),0),(dx0,dy0))
    return out
def cubo(nome):
    """Icona isometrica di un blocco, come nell'inventario (16x16)."""
    t=Image.open(B+nome+'.png').convert('RGBA').crop((0,0,16,16))
    out=Image.new('RGBA',(64,64))
    import math
    def face(img,coeffs,shade):
        a=np.array(img).astype(float); a[...,:3]*=shade; im=Image.fromarray(a.clip(0,255).astype('uint8'))
        return im.transform((64,64),Image.AFFINE,coeffs,Image.NEAREST)
    s=4; # scala interna
    # sopra: rombo
    top=t.resize((64,64),0).rotate(45,expand=True,resample=0); top=top.resize((64,32),0)
    sopra=Image.new('RGBA',(64,64)); sopra.paste(top,(0,0),top)
    # lati: parallelogrammi
    L=t.resize((32,32),0); a=np.array(L).astype(float); a[...,:3]*=0.8; L=Image.fromarray(a.astype('uint8'))
    R=t.resize((32,32),0); a=np.array(R).astype(float); a[...,:3]*=0.6; R=Image.fromarray(a.astype('uint8'))
    sx=Image.new('RGBA',(64,64)); dx=Image.new('RGBA',(64,64))
    for x in range(32):
        col=L.crop((x,0,x+1,32)); sx.paste(col,(x,16+x//2),col)
        col=R.crop((x,0,x+1,32)); dx.paste(col,(32+x,32-x//2),col)
    out.alpha_composite(sx); out.alpha_composite(dx); out.alpha_composite(sopra)
    return out.resize((16,16),Image.LANCZOS)
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',8)
S=4
blocchi=[('bricks',12),('bricks',0),('mossy_stone_bricks',6),('cracked_stone_bricks',8),('stone_bricks',20),(None,0),('tuff_bricks',5),(None,0),(None,0)]
blocchi=[('bricks',24),('mossy_stone_bricks',6),('cracked_stone_bricks',8),('stone_bricks',20),('tuff_bricks',5),(None,0),(None,0),(None,0),(None,0)]
tot=sum(n for _,n in blocchi); MAX=9*64
# barra della scorta: stesso disegno della barra del bundle, ricolorata in azzurro
fill=sp('container/bundle/bundle_progressbar_fill.png'); a=np.array(fill).astype(int)
m=a[...,3]>0; g=a[m][:,:3].mean(1,keepdims=True)
a[m,:3]=(g/255*np.array([90,170,230])).astype(int)
fill_az=Image.fromarray(a.astype('uint8')); fill_az.save('cazzuola_barra_scorta.png')
def tooltip(sel):
    w,h=3*24+40,3*24+62
    tip=Image.new('RGBA',(w,h))
    tip.alpha_composite(nove(sp('tooltip/background.png'),9,w,h)); tip.alpha_composite(nove(sp('tooltip/frame.png'),10,w,h))
    d=ImageDraw.Draw(tip)
    d.text((8,6),'Cazzuola',fill=(255,255,255),font=font)
    for i,(b,n) in enumerate(blocchi):
        x=20+(i%3)*24; y=18+(i//3)*24
        bg=sp('container/bundle/slot_background.png'); tip.alpha_composite(bg,(x,y))
        if i==sel: tip.alpha_composite(sp('container/bundle/slot_highlight_back.png'),(x,y))
        if b:
            tip.alpha_composite(cubo(b),(x+4,y+4))
            d.text((x+21-6*len(str(n)),y+14),str(n),fill=(255,255,255),font=font)
        if i==sel: tip.alpha_composite(sp('container/bundle/slot_highlight_front.png'),(x,y))
    # barra
    by=18+72+4; bw=w-16
    tip.alpha_composite(nove(sp('container/bundle/bundle_progressbar_border.png'),2,bw,12),(8,by))
    fw=max(2,int((bw-2)*tot/MAX)); tip.alpha_composite(nove(fill_az,2,fw,10),(9,by+1))
    d.text((8,by+15),f'{tot}/{MAX} blocchi',fill=(170,170,170),font=font)
    if sel is not None and blocchi[sel][0]:
        d.text((8,by+25),f'{round(100*blocchi[sel][1]/tot)}% di probabilità',fill=(120,200,255),font=font)
    return tip
t1=tooltip(None); t2=tooltip(0)
out=Image.new('RGB',((t1.width*2+30)*S,(t1.height+10)*S),(54,52,60))
for i,t in enumerate((t1,t2)):
    big=t.resize((t.width*S,t.height*S),0); out.paste(big,((5+i*(t.width+20))*S,5*S),big)
out.save('/home/claude/doc_img/cazzuola_interfaccia.png')
