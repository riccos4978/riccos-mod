"""Persiane dei legni nuovi (faggio, jacaranda, palo verde, anime, End): rifatte sulle persiane vanilla-style della mod
che hanno la linea in mezzo e i pezzi continui, ricolorate con la tavolozza delle assi di ogni legno."""
from PIL import Image, ImageDraw, ImageFont
B='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
L=lambda c:.3*c[0]+.59*c[1]+.11*c[2]
# legno nuovo -> persiana da cui prende la forma
FORMA={'beech':'spruce','jacaranda':'acacia','palo_verde':'mangrove','spirit':'dark_oak','void':'jungle'}
def tavolozza(legno):
    im=Image.open(B+legno+'_planks.png').convert('RGB'); return sorted(im.get_flattened_data(),key=L)   # tutti i pixel: conta quanto è usato ogni tono
def ricolora(src,pal):
    im=Image.open(B+'shutter/'+src+'_shutter.png').convert('RGBA'); px=im.load()
    # ogni pixel prende il tono delle assi che sta nella stessa posizione in classifica di chiarezza:
    # così la persiana ha la stessa luminosità media delle assi, anche se la forma di partenza è più scura
    ls=sorted(L(px[x,y][:3]) for y in range(im.height) for x in range(im.width) if px[x,y][3])
    import bisect
    for y in range(im.height):
        for x in range(im.width):
            r,g,b,a=px[x,y]
            if a:
                q=(bisect.bisect_left(ls,L((r,g,b)))+bisect.bisect_right(ls,L((r,g,b))))/2/len(ls)
                px[x,y]=pal[min(len(pal)-1,int(q*len(pal)))]+(a,)
    return im
nuove={l:ricolora(s,tavolozza(l)) for l,s in FORMA.items()}
for l,im in nuove.items(): im.save(f'/home/claude/riccos-mod/tools/set/{l}_shutter.png')
# anteprima: l'atlante e la colonna di tre pezzi (come si vede in gioco), prima e dopo
W=4; f=ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf',12)
nomi={'beech':'faggio','jacaranda':'jacaranda','palo_verde':'palo verde','spirit':'anime','void':'End'}
out=Image.new('RGBA',(len(FORMA)*230+10,2*230+40),(40,38,48,255)); d=ImageDraw.Draw(out)
for i,l in enumerate(FORMA):
    x=10+i*230
    for r,(lab,im) in enumerate((('prima',Image.open(B+'shutter/'+l+'_shutter.png').convert('RGBA')),('nuova',nuove[l]))):
        y=10+r*230; col=im.crop((64,32,80,96)).resize((16*3,64*3),0); out.paste(col,(x,y),col)
        a=im.resize((144,144),0); out.paste(a,(x+60,y),a)
        d.text((x,y+198),f'{i+1} {nomi[l]} {lab}',fill=(255,220,120) if r else (180,180,180),font=f)
out.save('/home/claude/doc_img/persiane_nuove.png')
