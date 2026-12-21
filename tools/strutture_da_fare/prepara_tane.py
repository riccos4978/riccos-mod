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
            t=b.get('nbt',Compound({'id':String('minecraft:brushable_block')})); t['LootTable']=String('riccos:archaeology/tana_pale' if 'pale' in os.path.basename(f) else 'riccos:archaeology/tana'); b['nbt']=t
        if (x,y,z)==BUCHI.get(os.path.basename(f)): b['state']=Int(aria)
    nome=os.path.basename(f).replace('tana_dappled_forest','dappled_').replace('tana_deserto','deserto_').replace('tana_pale_forest','pale_').replace('tana','tana_')
    if 'deserto' not in nome:
        # tetto: la terra normale diventa erba, così risaltano la terra brulla e quella con le radici;
        # se mancano, ne metto un paio di ciascuna
        import random; random.seed(nome+'tetto')
        sy=int(n['size'][1])-1
        def idx2(nm):
            for i,q in enumerate(pal):
                if str(q['id'])==nm and 'properties' not in q: return i
            pal.append(Compound({'id':String(nm)})); return len(pal)-1
        erba=None
        for i,q in enumerate(pal):
            if str(q['id'])=='minecraft:grass_block': erba=i
        if erba is None:
            pal.append(Compound({'id':String('minecraft:grass_block'),'properties':Compound({'snowy':String('false')})})); erba=len(pal)-1
        tetto=[b for b in n['blocks'] if int(b['pos'][1])==sy]
        for b in tetto:
            if str(pal[int(b['state'])]['id'])=='minecraft:dirt': b['state']=Int(erba)
        for tipo in ('minecraft:coarse_dirt','minecraft:rooted_dirt'):
            if not any(str(pal[int(b['state'])]['id'])==tipo for b in tetto):
                erbe=[b for b in tetto if int(b['state'])==erba]; random.shuffle(erbe)
                for b in erbe[:2]: b['state']=Int(idx2(tipo))
    if 'deserto' in nome:
        # pochissima terra brulla sul tetto (2 blocchi di sabbia), come segno della tana
        import random; random.seed(nome+'brulla')
        sy=int(n['size'][1])-1
        cd=next((i for i,q in enumerate(pal) if str(q['id'])=='minecraft:coarse_dirt'),None)
        if cd is None: pal.append(Compound({'id':String('minecraft:coarse_dirt')})); cd=len(pal)-1
        sab=[b for b in n['blocks'] if int(b['pos'][1])==sy and str(pal[int(b['state'])]['id'])=='minecraft:sand']; random.shuffle(sab)
        for b in sab[:2]: b['state']=Int(cd)
        # un po' di sabbia diventa sabbia sospetta: solo dove sotto c'è un blocco pieno, così non cade
        ss=next((i for i,q in enumerate(pal) if str(q['id'])=='minecraft:suspicious_sand'),None)
        if ss is None: pal.append(Compound({'id':String('minecraft:suspicious_sand'),'properties':Compound({'dusted':String('0')})})); ss=len(pal)-1
        g={tuple(map(int,b['pos'])):b for b in n['blocks']}
        def pieno(p): return p in g and str(pal[int(g[p]['state'])]['id']) in ('minecraft:sand','minecraft:sandstone')
        import random; random.seed(nome)
        cand=[b for b in n['blocks'] if str(pal[int(b['state'])]['id'])=='minecraft:sand' and int(b['pos'][1])<2 and (int(b['pos'][1])==0 or pieno((int(b['pos'][0]),int(b['pos'][1])-1,int(b['pos'][2]))))]
        # meglio quelle che toccano l'interno della tana (si vedono da dentro)
        def interno(b):
            x,y,z=map(int,b['pos'])
            return any(str(pal[int(g[q]['state'])]['id'])!='minecraft:sand' and str(pal[int(g[q]['state'])]['id'])!='minecraft:sandstone' for q in [(x+1,y,z),(x-1,y,z),(x,y,z+1),(x,y,z-1),(x,y+1,z)] if q in g)
        cand.sort(key=lambda b: not interno(b)); scelti=cand[:6]
        for b in scelti:
            b['state']=Int(ss); b['nbt']=Compound({'id':String('minecraft:brushable_block'),'LootTable':String('riccos:archaeology/tana_deserto')})
        print('  sabbia sospetta',len(scelti))
    n.save(OUT+nome); print(nome)
    if nome.startswith('tana_'):
        # versione per i biomi innevati: uguale, ma con le uova blu
        for q in pal:
            if str(q['id'])=='riccos:nido_gallina' and 'properties' in q:
                for k,v in q['properties'].items():
                    if k.startswith('uovo') and str(v) in ('bianco','marrone'): q['properties'][k]=String('blu')
        n.save(OUT+nome.replace('tana_','neve_')); print(nome.replace('tana_','neve_'))
