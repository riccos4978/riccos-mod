"""Cazzuola con i 9 posti come 'campioni': un blocco per posto, i blocchi veri li prende dall'inventario."""
from PIL import Image, ImageDraw, ImageFont
import numpy as np
from interfaccia import sp, nove, cubo
font=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',8)
S=4
# blocco, quanti ne hai nell'inventario
campioni=[('bricks',37),('bricks',37),('mossy_stone_bricks',12),('cracked_stone_bricks',0),('tuff_bricks',20),(None,0),(None,0),(None,0),(None,0)]
validi=[c for c in campioni if c[0] and c[1]>0]
def tooltip(sel):
    w,h=3*24+40,3*24+52
    tip=Image.new('RGBA',(w,h))
    tip.alpha_composite(nove(sp('tooltip/background.png'),9,w,h)); tip.alpha_composite(nove(sp('tooltip/frame.png'),10,w,h))
    d=ImageDraw.Draw(tip); d.text((8,6),'Cazzuola',fill=(255,255,255),font=font)
    for i,(b,n) in enumerate(campioni):
        x=20+(i%3)*24; y=18+(i//3)*24
        tip.alpha_composite(sp('container/bundle/slot_background.png'),(x,y))
        if i==sel: tip.alpha_composite(sp('container/bundle/slot_highlight_back.png'),(x,y))
        if b:
            c=cubo(b)
            if n==0:  # finito nell'inventario: il campione si spegne
                a=np.array(c).astype(float); a[...,:3]*=0.35; a[...,3]*=0.7; c=Image.fromarray(a.astype('uint8'))
            tip.alpha_composite(c,(x+4,y+4))
        if i==sel: tip.alpha_composite(sp('container/bundle/slot_highlight_front.png'),(x,y))
    y0=18+72+4
    if sel is None:
        d.text((8,y0),f'{len(validi)} blocchi pronti su {sum(1 for c in campioni if c[0])}',fill=(170,170,170),font=font)
        d.text((8,y0+11),'Mattoni crepati finiti',fill=(230,110,100),font=font)
    else:
        b,n=campioni[sel]; p=round(100*sum(1 for c in validi if c[0]==b)/len(validi))
        d.text((8,y0),f'Nell\'inventario: {n}',fill=(170,170,170),font=font)
        d.text((8,y0+11),f'{p}% di probabilità',fill=(120,200,255),font=font)
    return tip
t1=tooltip(None); t2=tooltip(0)
out=Image.new('RGB',((t1.width*2+30)*S,(t1.height+10)*S),(54,52,60))
for i,t in enumerate((t1,t2)):
    big=t.resize((t.width*S,t.height*S),0); out.paste(big,((5+i*(t.width+20))*S,5*S),big)
out.save('/home/claude/doc_img/cazzuola_interfaccia.png')
