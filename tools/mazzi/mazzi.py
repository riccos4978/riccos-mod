"""Mazzi di fiori secchi da appendere: il fiore secco dell'oggetto capovolto (i mazzi si seccano a testa in giù)
con lo spago che lo lega al soffitto o al chiodo sul muro."""
from PIL import Image, ImageDraw, ImageFont
I='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/item/'
V='/home/claude/jar264/assets/minecraft/textures/block/'
FIORI={'allium':'allium','camomilla':'chamomile','fiordaliso':'cornflower','margherita':'daisy','dente_di_leone':'dandelion','papavero':'poppy'}
SPAGO=[(150,116,70),(120,88,50),(176,142,92)]
def mazzo(it):
    im=Image.open(I+f'fiore_secco_{it}.png').convert('RGBA').transpose(Image.FLIP_TOP_BOTTOM)
    # punto dove i gambi si stringono: la riga più in alto con pixel, sotto la quale c'è la legatura
    alto=min(y for y in range(16) for x in range(16) if im.getpixel((x,y))[3]>0)
    xs=[x for x in range(16) if im.getpixel((x,alto))[3]>0]; cx=round(sum(xs)/len(xs))
    out=Image.new('RGBA',(16,16))
    im=im.transform(im.size,Image.AFFINE,(1,0,0,0,1,alto-3))   # i gambi iniziano alla riga 3
    if it=='camomilla':
        out.alpha_composite(im)   # la camomilla è già un mazzetto
    else:
        # la testa del fiore: il blocco di righe "larghe" più in basso; sopra c'è solo il gambo
        righe=[sum(im.getpixel((x,y))[3]>0 for x in range(16)) for y in range(16)]
        fondo=max(y for y in range(16) if righe[y]); testa=fondo
        while testa>0 and righe[testa-1]>=2 and fondo-testa<4: testa-=1   # al massimo 5 righe di fiore
        gambo=[im.getpixel((cx,y)) for y in range(4,testa) if im.getpixel((cx,y))[3]>0] or [(105,95,59,255)]
        fiore=im.crop((0,testa,16,fondo+1))
        # tre fiori: quello centrale più basso, i due laterali più su e aperti a ventaglio;
        # ogni gambo è una linea storta che parte dal nodo dello spago e arriva alla testa
        alt=fondo-testa+1
        for dx,cima in ((-4,15-alt-2),(4,15-alt-1),(0,16-alt)):
            hx,hy=cx+dx,cima
            x0,y0=cx,5; n=max(abs(hx-x0),abs(hy-1-y0),1)
            for k in range(n+1):
                x=round(x0+(hx-x0)*k/n); y=round(y0+(hy-1-y0)*k/n)
                if 0<=x<16 and 0<=y<16: out.putpixel((x,y),gambo[k%len(gambo)])
            out.alpha_composite(fiore,(dx,hy))
    for y in range(0,3): out.putpixel((cx,y),SPAGO[y%2])                    # spago dal soffitto
    # legatura: due giri di spago attorno ai gambi
    for x in range(cx-1,cx+2):
        if 0<=x<16: out.putpixel((x,3),SPAGO[0] if x!=cx+1 else SPAGO[1]); out.putpixel((x,4),SPAGO[1] if x!=cx-1 else SPAGO[2])
    return out
if __name__=='__main__':
    f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
    S=96; out=Image.new('RGB',(20+6*(S+30),2*S+80),(46,46,52)); d=ImageDraw.Draw(out)
    tavole=Image.open(V+'spruce_planks.png').convert('RGBA')
    for i,(it,en) in enumerate(FIORI.items()):
        m=mazzo(it); m.save(f'/tmp/mazzo_{en}.png')
        x=20+i*(S+30)
        bg=Image.new('RGBA',(16,16),(70,70,78,255)); bg.alpha_composite(m); out.paste(bg.convert('RGB').resize((S,S),0),(x,10))
        # appeso sotto un blocco di tavole, come si vedrebbe in gioco
        sc=Image.new('RGBA',(16,32),(150,190,230,255)); sc.alpha_composite(tavole,(0,0)); sc.alpha_composite(m,(0,16))
        out.paste(sc.convert('RGB').resize((S//2,S),0),(x+S//4,S+20))
        d.text((x,2*S+28),f'{i+1} {it.replace("_"," ")}',font=f,fill=(255,220,120))
    out.save('/mnt/user-data/outputs/mazzi_fiori_secchi.png')
