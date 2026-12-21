"""Texture pack di vetri e lanterne che si uniscono (formato CTM di OptiFine, serve la mod Continuity)."""
import os, shutil, json, zipfile
from PIL import Image
# bordi (T,B,L,R) e angoli interni (a=alto-sx, b=alto-dx, c=basso-sx, d=basso-dx) dei 47 pezzi del metodo ctm
TILES=[('TBLR','abcd'),('TBL','abcd'),('TB','abcd'),('TBR','abcd'),('TL','abcd'),('TR','abcd'),('L','abcd'),('T','abcd'),('','acd'),('','abc'),
('','bd'),('','cd'),('TLR','abcd'),('TL','abc'),('T','ab'),('TR','abd'),('BL','abcd'),('BR','abcd'),('B','abcd'),('R','abcd'),
('','bcd'),('','abd'),('','ab'),('','ac'),('LR','abcd'),('L','ac'),('',''),('R','bd'),('L','abc'),('T','abd'),
('L','acd'),('T','abc'),('','d'),('','c'),('','ad'),('','bc'),('BLR','abcd'),('BL','acd'),('B','cd'),('BR','bcd'),
('B','acd'),('R','bcd'),('B','bcd'),('R','abd'),('','b'),('','a'),('','abcd')]
def pezzo(base,bordi,angoli,k,c):
    """base 16x16: dove il lato è unito tolgo la cornice (copio la fascia più interna), poi rimetto gli angoli interni."""
    S=base.size[0]; im=base.copy()
    if 'T' not in bordi: im.paste(im.crop((0,k,S,2*k)),(0,0))
    if 'B' not in bordi: im.paste(im.crop((0,S-2*k,S,S-k)),(0,S-k))
    if 'L' not in bordi: im.paste(im.crop((k,0,2*k,S)),(0,0))
    if 'R' not in bordi: im.paste(im.crop((S-2*k,0,S-k,S)),(S-k,0))
    for a,(x,y),lati in (('a',(0,0),'TL'),('b',(S-c,0),'TR'),('c',(0,S-c),'BL'),('d',(S-c,S-c),'BR')):
        if a in angoli and not any(l in bordi for l in lati): im.paste(base.crop((x,y,x+c,y+c)),(x,y))
    return im
def pezzo_griglia(base,bordi,angoli,k,c,riga=None):
    """vetro a quadretti: la cornice in alto e a sinistra resta (fa da riga della griglia),
    quella a destra e in basso sparisce dove c'è un vicino, così i quadretti restano quadretti.
    Con riga: la cornice di sopra/sinistra, dove c'è un vicino, prende il colore delle righe interne."""
    S=base.size[0]; im=base.copy()
    if riga is not None:
        if 'T' not in bordi: im.paste(base.crop((0,riga,S,riga+1)),(0,0))
        if 'L' not in bordi: im.paste(base.crop((riga,0,riga+1,S)),(0,0))
        if 'T' not in bordi and 'L' not in bordi: im.putpixel((0,0),base.getpixel((riga,riga)))
        elif 'T' not in bordi: im.putpixel((0,0),base.getpixel((0,0)))
        elif 'L' not in bordi: im.putpixel((0,0),base.getpixel((0,0)))
    if 'R' not in bordi: im.paste(im.crop((S-2,0,S-1,S)),(S-1,0))
    if 'B' not in bordi: im.paste(im.crop((0,S-2,S,S-1)),(0,S-1))
    return im
def pezzo_luce(base,bordi,angoli,k,c):
    """froglight: dove c'è un vicino la fascia del bordo prende i pixel del centro, così non resta la sfumatura scura."""
    S=base.size[0]; im=base.copy(); m=S//2-k//2
    if 'T' not in bordi: im.paste(base.crop((0,m,S,m+k)),(0,0))
    if 'B' not in bordi: im.paste(base.crop((0,m,S,m+k)),(0,S-k))
    if 'L' not in bordi: im.paste(im.crop((m,0,m+k,S)),(0,0))
    if 'R' not in bordi: im.paste(im.crop((m,0,m+k,S)),(S-k,0))
    # dove il bordo resta, i pezzi di bordo vicini a un lato unito si raccordano col centro
    if 'T' in bordi and 'L' not in bordi: im.paste(base.crop((m,0,m+k,k)),(0,0))
    if 'T' in bordi and 'R' not in bordi: im.paste(base.crop((m,0,m+k,k)),(S-k,0))
    if 'B' in bordi and 'L' not in bordi: im.paste(base.crop((m,S-k,m+k,S)),(0,S-k))
    if 'B' in bordi and 'R' not in bordi: im.paste(base.crop((m,S-k,m+k,S)),(S-k,S-k))
    if 'L' in bordi and 'T' not in bordi: im.paste(base.crop((0,m,k,m+k)),(0,0))
    if 'R' in bordi and 'T' not in bordi: im.paste(base.crop((S-k,m,S,m+k)),(S-k,0))
    if 'L' in bordi and 'B' not in bordi: im.paste(base.crop((0,m,k,m+k)),(0,S-k))
    if 'R' in bordi and 'B' not in bordi: im.paste(base.crop((S-k,m,S,m+k)),(S-k,S-k))
    for a,(x,y),lati in (('a',(0,0),'TL'),('b',(S-c,0),'TR'),('c',(0,S-c),'BL'),('d',(S-c,S-c),'BR')):
        if a in angoli and not any(l in bordi for l in lati): im.paste(base.crop((x,y,x+c,y+c)),(x,y))
    return im
def libreria(png,cartella,nome='bookshelf'):
    os.makedirs(cartella,exist_ok=True); b=Image.open(png).convert('RGBA'); S=b.size[0]
    def senza(im,lato):
        im=im.copy()
        if lato=='L': im.paste(b.crop((1,0,2,S)),(0,0))
        else: im.paste(b.crop((S-2,0,S-1,S)),(S-1,0))
        return im
    pezzi=[senza(b,'R'), senza(senza(b,'L'),'R'), senza(b,'L'), b]  # 0 inizio, 1 mezzo, 2 fine, 3 da sola
    for i,im in enumerate(pezzi): im.save(f'{cartella}/{i}.png')
    open(f'{cartella}/{nome}.properties','w').write(f'method=horizontal\nmatchBlocks=minecraft:bookshelf\nmatchTiles=minecraft:block/{nome}\ntiles=0-3\nfaces=sides\nconnect=block\n')
def genera(base_png, cartella, blocchi, tile_id, k=1, c=1, mcmeta=None, griglia=False, riga=None, luce=False):
    os.makedirs(cartella,exist_ok=True)
    src=Image.open(base_png).convert('RGBA'); S=src.size[0]; frames=src.size[1]//S
    for i,(b,a) in enumerate(TILES):
        out=Image.new('RGBA',(S,S*frames))
        for f in range(frames):
            fr=src.crop((0,f*S,S,(f+1)*S)); out.paste(pezzo_griglia(fr,b,a,k,c,riga) if griglia else (pezzo_luce(fr,b,a,k,c) if luce else pezzo(fr,b,a,k,c)),(0,f*S))
        out.save(f'{cartella}/{i}.png')
        if mcmeta: shutil.copy(mcmeta,f'{cartella}/{i}.png.mcmeta')
    for nome,blocco,facce in blocchi:
        p=f'method=ctm\nmatchBlocks={blocco}\nmatchTiles={tile_id}\ntiles=0-46\nconnect=block\n'+(f'faces={facce}\n' if facce else '')
        open(f'{cartella}/{nome}.properties','w').write(p)
if __name__=='__main__':
    R='/home/claude/riccos-mod/src/main/resources/assets/riccos/textures/block/'
    V='/tmp/ctm/v/assets/minecraft/textures/block/'
    O='/tmp/ctm/pack/assets/minecraft/optifine/ctm/'
    shutil.rmtree('/tmp/ctm/pack',ignore_errors=True)
    genera(V+'sea_lantern.png',O+'sea_lantern',[('sea_lantern','minecraft:sea_lantern',None)],'minecraft:block/sea_lantern',k=4,c=2,mcmeta=V+'sea_lantern.png.mcmeta')
    genera(R+'ambra/amber_glass.png',O+'amber_glass',[('amber_glass','riccos:amber_glass',None),('amber_glass_pane','riccos:amber_glass_pane','sides')],'riccos:block/ambra/amber_glass',griglia=True,riga=5)
    genera(R+'vetro_quadretti/gridded_glass.png',O+'gridded_glass',[('gridded_glass','riccos:gridded_glass',None),('gridded_glass_pane','riccos:gridded_glass_pane','sides')],'riccos:block/vetro_quadretti/gridded_glass',griglia=True)
    genera(R+'vetro_quadretti/tinted_gridded_glass.png',O+'tinted_gridded_glass',[('tinted_gridded_glass','riccos:tinted_gridded_glass',None),('tinted_gridded_glass_pane','riccos:tinted_gridded_glass_pane','sides')],'riccos:block/vetro_quadretti/tinted_gridded_glass',griglia=True)
    for col in ['white','light_gray','gray','black','brown','red','orange','yellow','lime','green','cyan','light_blue','blue','purple','magenta','pink']:
        n=f'{col}_stained_gridded_glass'
        genera(R+f'vetro_quadretti/{n}.png',O+n,[(n,'riccos:'+n,None),(n+'_pane','riccos:'+n+'_pane','sides')],'riccos:block/vetro_quadretti/'+n,griglia=True)
    # vetri vanilla (normale, oscurato e i 16 colorati, con i pannelli)
    genera(V+'glass.png',O+'vetro/glass',[('glass','minecraft:glass',None),('glass_pane','minecraft:glass_pane','sides')],'minecraft:block/glass')
    genera(V+'tinted_glass.png',O+'vetro/tinted_glass',[('tinted_glass','minecraft:tinted_glass',None),('tinted_glass_pane','riccos:tinted_glass_pane','sides')],'minecraft:block/tinted_glass')
    for col in ['white','light_gray','gray','black','brown','red','orange','yellow','lime','green','cyan','light_blue','blue','purple','magenta','pink']:
        n=f'{col}_stained_glass'
        genera(V+f'{n}.png',O+f'vetro/{n}',[(n,'minecraft:'+n,None),(n+'_pane','minecraft:'+n+'_pane','sides')],'minecraft:block/'+n)
    # librerie: si uniscono di fianco (4 pezzi: inizio, mezzo, fine, da sola)
    libreria(V+'bookshelf.png',O+'bookshelf')
    # le 11 varianti della pack riccos's extras
    for i in range(11): libreria(f'/tmp/extras/assets/minecraft/textures/block/bookshelf{i}.png',O+f'bookshelf_{i}',f'bookshelf{i}')
    # froglight: le 3 vanilla e le 13 colorate della mod, sia il lato che la cima
    F=[('minecraft','/home/claude/riccos-mod/src/main/resources/assets/minecraft/textures/block/',c) for c in ('ochre','verdant','pearlescent')]+[('riccos',R+'froglight/',c) for c in ('white','light_gray','gray','black','brown','red','orange','lime','cyan','light_blue','blue','magenta','pink')]
    for ns,cart,c in F:
        n=f'{c}_froglight'; tid=(f'minecraft:block/{n}' if ns=='minecraft' else f'riccos:block/froglight/{n}')
        for parte in ('side','top'):
            genera(cart+f'{n}_top.png',O+f'froglight/{n}_{parte}',[(f'{n}_{parte}',f'{ns}:{n}',None)],f'{tid}_{parte}',k=4,c=1,luce=True)
    json.dump({"pack":{"description":"§driccos's connected §7- vetri e lanterne che si uniscono (serve Continuity)","min_format":97,"max_format":110}},open('/tmp/ctm/pack/pack.mcmeta','w'),ensure_ascii=False)
