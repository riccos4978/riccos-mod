# Prepara le tane di Riccardo: via lo structure block (diventa terra) e, per quelle con l'entrata di lato,
# un buco nel tetto proprio sopra l'entrata: da fuori si vede solo un blocco aperto.
import nbtlib, glob, os
from nbtlib import Int, String, Compound
D='/home/claude/riccos-mod/tools/strutture_da_fare/tane/'; OUT='/home/claude/riccos-mod/src/main/resources/data/riccos/structure/tane/'
os.makedirs(OUT,exist_ok=True)
# buco nel tetto sopra l'entrata di lato (quelle con il buco già nel tetto non sono in lista)
BUCHI={'tana1.nbt':(5,2,3),'tana2.nbt':(5,2,3),'tana3.nbt':(5,2,3),'tana4.nbt':(5,2,3),'tana_dappled_forest1.nbt':(5,2,3),'tana_dappled_forest2.nbt':(5,2,3),
       'tana_deserto1.nbt':(3,2,4),'tana_deserto2.nbt':(3,2,4),'tana_deserto3.nbt':(0,2,1),
       'tana_pale_forest1.nbt':(5,2,1),'tana_pale_forest2.nbt':(5,2,1),'tana_pale_forest3.nbt':(5,2,1)}
for f in sorted(glob.glob(D+'*.nbt')):
    n=nbtlib.load(f); pal=n['palette']
    def idx(nome):
        for i,p in enumerate(pal):
            if str(p['id'])==nome and 'properties' not in p: return i
        pal.append(Compound({'id':String(nome)})); return len(pal)-1
    terra=idx('minecraft:dirt'); aria=idx('minecraft:air')
    sosp=next((i for i,p in enumerate(pal) if str(p['id'])=='riccos:suspicious_dirt'),None)
    if sosp is None:
        pal.append(Compound({'id':String('riccos:suspicious_dirt'),'properties':Compound({'dusted':String('0')})})); sosp=len(pal)-1
    for b in n['blocks']:
        nm=str(pal[int(b['state'])]['id']); x,y,z=map(int,b['pos'])
        if nm=='minecraft:structure_block': b['state']=Int(terra); b.pop('nbt',None)
        if nm=='minecraft:gravel':
            # la ghiaia diventa terra sospetta (richiesta di Riccardo)
            b['state']=Int(sosp); nm='riccos:suspicious_dirt'
        if nm=='riccos:suspicious_dirt':
            t=b.get('nbt',Compound({'id':String('minecraft:brushable_block')})); t['LootTable']=String('riccos:archaeology/tana'); b['nbt']=t
        if (x,y,z)==BUCHI.get(os.path.basename(f)): b['state']=Int(aria)
    nome=os.path.basename(f).replace('tana_dappled_forest','dappled_').replace('tana_deserto','deserto_').replace('tana_pale_forest','pale_').replace('tana','tana_')
    n.save(OUT+nome); print(nome)
