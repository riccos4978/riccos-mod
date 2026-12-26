"""Corone con le gemme del materiale (le palette sono quelle dei trim, vanilla e della mod)."""
import numpy as np, colorsys, os
from PIL import Image, ImageDraw, ImageFont
V='/tmp/v264/assets/minecraft/textures/palettes/trim/'
R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/'
NUOVI={'citrine':'citrine_shard','sapphire':'sapphire_shard','rose_quartz':'rose_quartz_shard'}
def palette_da(png):
    """8 toni dal più chiaro al più scuro presi dai colori del frammento (come le palette vanilla: chiaro e saturo in cima, scurissimo in fondo)"""
    a=np.array(Image.open(png).convert('RGBA')).reshape(-1,4); a=a[a[:,3]>0][:,:3].astype(float)
    a=a[np.argsort(-a.mean(1))]; chiaro=a[:max(1,len(a)//8)].mean(0); medio=a[len(a)//3:2*len(a)//3].mean(0); scuro=a[-max(1,len(a)//8):].mean(0)
    out=[]
    for i in range(8):
        t=i/7
        c=chiaro*(1-t/0.35)+medio*(t/0.35) if t<0.35 else medio*(1-(t-0.35)/0.65)+scuro*0.55*((t-0.35)/0.65)
        h,s,v=colorsys.rgb_to_hsv(*(c/255)); s=min(1,s*(1+0.5*t)); c=np.array(colorsys.hsv_to_rgb(h,s,v))*255   # i toni scuri più saturi
        out.append(tuple(int(x) for x in c))
    return out
def palette(m):
    if m in NUOVI: V2=R+'palettes/trim/'; im=Image.open(V2+m+'.png').convert('RGB'); return [im.getpixel((x,0)) for x in range(im.width)]   # le palette dei trim della mod
    im=Image.open(V+m+'.png').convert('RGB'); return [im.getpixel((x,0)) for x in range(8)]
MATERIALI=['amethyst','copper','diamond','emerald','gold','iron','lapis','netherite','quartz','redstone','resin','citrine','sapphire','rose_quartz']
CORONE={'copper':'rame','iron':'ferro','golden':'oro','diamond':'diamante','netherite':'netherite'}
# gemme: (x,y,tono) con tono 0 riflesso, 1 pieno, 2 ombra; luce in alto a sinistra
GEMME_ICONA=[(7,5,0),(8,5,1),(7,6,1),(8,6,2),(5,6,1),(10,6,1)]
GEMME_TESTA=[(11,10,0),(12,10,2),(3,10,1),(4,10,2),(19,10,1),(20,10,2),(27,10,1),(28,10,2)]
def incastona(im,gemme,pal,bordo=None):
    im=im.copy(); T=[pal[0],pal[2],pal[4]]
    for x,y,t in gemme:
        if im.getpixel((x,y))[3]>0: im.putpixel((x,y),T[t]+(255,))
    return im
def icona(c,m): return incastona(Image.open(R+f'item/corona_{CORONE[c]}.png').convert('RGBA'),GEMME_ICONA,palette(m))
def testa(c,m): return incastona(Image.open(R+f'entity/equipment/humanoid/{c}_crown.png').convert('RGBA'),GEMME_TESTA,palette(m))
if __name__=='__main__':
    for m in NUOVI: 
        p=Image.new('RGB',(8,1)); [p.putpixel((i,0),c) for i,c in enumerate(palette(m))]; p.save(f'/tmp/pal_{m}.png')
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',11)
    IT={'amethyst':'ametista','copper':'rame','diamond':'diamante','emerald':'smeraldo','gold':'oro','iron':'ferro','lapis':'lapislazzuli','netherite':'netherite','quartz':'quarzo','redstone':'redstone','resin':'resina','citrine':'citrino','sapphire':'zaffiro','rose_quartz':'quarzo rosa'}
    S=64; out=Image.new('RGB',(120+len(MATERIALI)*(S+12),len(CORONE)*(S+16)+40+90),(46,46,52)); d=ImageDraw.Draw(out)
    for j,m in enumerate(MATERIALI): d.text((120+j*(S+12),8),f'{j+1} {IT[m]}',font=f,fill=(255,220,120))
    for i,c in enumerate(CORONE):
        y=28+i*(S+16); d.text((10,y+S//2-6),'corona '+CORONE[c],font=f,fill=(240,240,240))
        for j,m in enumerate(MATERIALI):
            bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(icona(c,m)); out.paste(bg.convert('RGB').resize((S,S),0),(120+j*(S+12),y))
    # palette dei 3 cristalli nuovi, accanto ai frammenti
    y=28+len(CORONE)*(S+16)+6; d.text((10,y+20),'palette nuove',font=f,fill=(240,240,240))
    for j,m in enumerate(NUOVI):
        x=120+j*260; out.paste(Image.open(R+'item/'+NUOVI[m]+'.png').convert('RGB').resize((48,48),0),(x,y))
        out.paste(Image.open(f'/tmp/pal_{m}.png').resize((8*20,40),0),(x+60,y+4)); d.text((x+60,y+50),IT[m],font=f,fill=(255,220,120))
    out.save('/mnt/user-data/outputs/corone_gemme.png')
