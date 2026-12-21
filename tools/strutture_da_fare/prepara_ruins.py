# Prepara le end ruins di Riccardo (end_ruin, end_ruin2, end_ruin3) per la generazione.
import nbtlib
from nbtlib import Compound, List, Int, String
D='/home/claude/riccos-mod/tools/strutture_da_fare/end_ruins/'; OUT='/home/claude/riccos-mod/src/main/resources/data/riccos/structure/end_ruins/'
import os; os.makedirs(OUT,exist_ok=True)
for i,f in enumerate(['end_ruin.nbt','end_ruin2.nbt','end_ruin3.nbt'],1):
    n=nbtlib.load(D+f); pal=n['palette']
    aria=next(k for k,p in enumerate(pal) if str(p['id'])=='minecraft:air')
    sosp=cont=0
    for b in n['blocks']:
        nome=str(pal[int(b['state'])]['id'])
        if nome=='minecraft:structure_block': b['state']=Int(aria); b.pop('nbt',None)
        elif nome in ('minecraft:chest','minecraft:barrel'):
            b['nbt'].pop('Items',None); b['nbt']['LootTable']=String('riccos:chests/end_ruin'); cont+=1
        elif nome=='riccos:suspicious_end_stone':
            t=b.get('nbt',Compound({'id':String('minecraft:brushable_block')})); t['LootTable']=String('riccos:archaeology/end_ruin'); b['nbt']=t; sosp+=1
    if i==1:
        # la tenda della prima è un blocco più in basso delle altre: aggiungo uno strato di end stone sotto, così tutte hanno la tenda alla stessa altezza
        es=next(k for k,p in enumerate(pal) if str(p['id'])=='minecraft:end_stone')
        sx,sy,sz=map(int,n['size'])
        for b in n['blocks']: b['pos'][1]=Int(int(b['pos'][1])+1)
        for x in range(sx):
            for z in range(sz): n['blocks'].append(Compound({'pos':List[Int]([Int(x),Int(0),Int(z)]),'state':Int(es)}))
        n['size']=List[Int]([Int(sx),Int(sy+1),Int(sz)])
    # l'aria "di fuori" diventa vuoto di struttura, così la rovina non scava il terreno intorno:
    # resta aria solo dove è chiusa da blocchi su tutti e quattro i lati nello stesso strato (la buca dentro le rovine)
    # e dentro la tenda (dal pavimento in su, dove ci sono i pali)
    sx,sy,sz=map(int,n['size'])
    g={tuple(map(int,b['pos'])):str(pal[int(b['state'])]['id']) for b in n['blocks']}
    pali=[p for p,v in g.items() if v=='minecraft:oak_fence']
    ty=min(p[1] for p in pali)
    # la tenda è tutto quello che sta sotto il telo (lastre di lana) e i pali
    telo=pali+[p for p,v in g.items() if v.endswith('wool_slab')]
    tx0,tx1=min(p[0] for p in telo),max(p[0] for p in telo); tz0,tz1=min(p[2] for p in telo),max(p[2] for p in telo)
    def pieno(x,y,z): return g.get((x,y,z),'minecraft:air')!='minecraft:air'
    def chiuso(x,y,z):
        for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):
            k=1
            while 0<=x+dx*k<sx and 0<=z+dz*k<sz and not pieno(x+dx*k,y,z+dz*k): k+=1
            if not (0<=x+dx*k<sx and 0<=z+dz*k<sz): return False
        return True
    # lo scavo, colonna per colonna: dove la rovina è più bassa del pavimento della tenda (la buca e la scala)
    # o sotto la tenda, l'aria resta fino in cima, così lo scavo è a cielo aperto e la terra non entra;
    # sulle colonne della collinetta l'aria sopra non si piazza, così la rovina si attacca al terreno
    cima={}
    for (x,y,z),v in g.items():
        if v!='minecraft:air': cima[(x,z)]=max(cima.get((x,z),-1),y)
    def scavata(x,z):
        if tx0<=x<=tx1 and tz0<=z<=tz1: return True
        return cima.get((x,z),-1) < ty-1
    tenuti=[]
    for b in n['blocks']:
        x,y,z=map(int,b['pos'])
        if g[(x,y,z)]=='minecraft:air' and not scavata(x,z) and not chiuso(x,y,z): continue
        # l'end stone normale non si piazza: ci pensa il terreno dell'isola; resta solo la forma del cratere (l'aria) e il resto
        if g[(x,y,z)]=='minecraft:end_stone': continue
        tenuti.append(b)
    print('  aria tolta',len(n['blocks'])-len(tenuti))
    n['blocks']=List[Compound](tenuti)
    n.save(OUT+f'ruin_{i}.nbt'); print(f'ruin_{i}', list(map(int,n['size'])), 'contenitori',cont,'sospetti',sosp)
