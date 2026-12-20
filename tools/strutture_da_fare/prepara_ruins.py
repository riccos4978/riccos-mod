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
    n.save(OUT+f'ruin_{i}.nbt'); print(f'ruin_{i}', list(map(int,n['size'])), 'contenitori',cont,'sospetti',sosp)
