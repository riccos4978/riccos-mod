"""Dopo genera.py per i colori nuovi: sistema tutto quello che genera.py non sa fare da solo
(vasi, cornici, vasi da fiori, tag, nomi, stendardi, liste delle ricette per ritingere, miscele, nomi vecchi, finimenti, lama, regali)."""
import json, glob, os, re, sys
sys.path.insert(0,'/home/claude/riccos-mod/tools/colori')
os.chdir('/home/claude/riccos-mod/src/main/resources')
NUOVI={'forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
IT={'forest':'verde bosco','cream':'crema','teal':'turchese','mauve':'malva'}; EN={'forest':'Forest Green','cream':'Cream','teal':'Teal','mauve':'Mauve'}
ORD=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black','bordeaux','coral','sage','ochre','lilac','aquamarine','forest','cream','teal','mauve']
ns=lambda c:'minecraft' if ORD.index(c)<16 else 'riccos'
VD='/tmp/vd/'
creati=json.load(open('/home/claude/riccos-mod/tools/colori/creati_forest_cream_teal_mauve.json'))
def wj(p,d): os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(d,open(p,'w'),indent=1,ensure_ascii=False)
# vasi: colore giusto nel modello dell'oggetto; vasi da fiori: cartella del colore giusto
for n in NUOVI:
    p=f'assets/riccos/items/{n}_vase.json'
    if os.path.exists(p): s=open(p).read(); open(p,'w').write(re.sub(r'"colore": "[a-z_]+"',f'"colore": "{n}"',s))
for p in creati:
    if not p.endswith('.json') or not os.path.exists(p): continue
    m=re.search(r'(forest|cream|teal|mauve)',p); n=m.group(1); r=NUOVI[n]
    s=open(p).read(); s2=s.replace(f'vasi_fiori/{r}"',f'vasi_fiori/{n}"')
    if s2!=s: open(p,'w').write(s2)
# cornici
f='assets/riccos/blockstates/colored_frame_model.json'; d=json.load(open(f))
for n,r in NUOVI.items():
    i=ORD.index(n)+1
    for l in ('false','true'): d['variants'][f'colore={i},luminosa={l}']={'model':f'riccos:block/cornici/{n}'+('_luminosa' if l=='true' else '')}
    for suf in ('','_luminosa'):
        s=open(f'assets/riccos/models/block/cornici/{r}{suf}.json').read()
        open(f'assets/riccos/models/block/cornici/{n}{suf}.json','w').write(s.replace(f'cornici/{r}_',f'cornici/{n}_'))
wj(f,d)
# vasi da fiori: varianti dei colori nuovi in tutti i blockstate col colore
cnt=0
for f in glob.glob('assets/*/blockstates/*.json'):
    d=json.load(open(f)); v=d.get('variants')
    if not v or not any(re.match(r'colore=\d+$',k) for k in v): continue
    add={}
    for n,r in NUOVI.items():
        k=f'colore={ORD.index(r)+1}'
        if k in v: add[f'colore={ORD.index(n)+1}']=json.loads(json.dumps(v[k]).replace(f'/{r}/',f'/{n}/'))
    if add: v.update(add); wj(f,d); cnt+=1
print('vasi da fiori',cnt)
# tag
VAN=['wool','wool_slab','wool_stairs','carpet','concrete','concrete_slab','concrete_stairs','concrete_powder','terracotta','glazed_terracotta','stained_glass','stained_glass_pane','candle','dye','bed','shulker_box','candle_cake','banner','wall_banner','harness','bundle','cushion']
esiste=lambda n: os.path.exists(f'data/riccos/loot_table/blocks/{n}.json') or os.path.exists(f'assets/riccos/items/{n}.json')
def nuovi_per(vals):
    out=[]
    for v in vals:
        if not isinstance(v,str): continue
        m=re.fullmatch(r'(minecraft|riccos):(green|yellow|cyan|pink)_([a-z_]+)',v)
        if not m: continue
        nsx,r,t=m.groups()
        if nsx=='minecraft' and t not in VAN: continue
        for n,rr in NUOVI.items():
            if rr==r and esiste(f'{n}_{t}'): out.append(f'riccos:{n}_{t}')
    return out
tot=0
for f in glob.glob(VD+'data/minecraft/tags/**/*.json',recursive=True):
    add=nuovi_per(json.load(open(f))['values'])
    if not add: continue
    q='data/minecraft/tags/'+f.split('/data/minecraft/tags/')[1]
    d=json.load(open(q)) if os.path.exists(q) else {'replace':False,'values':[]}
    for a in add:
        if a not in d['values']: d['values'].append(a); tot+=1
    wj(q,d)
for q in glob.glob('data/*/tags/**/*.json',recursive=True):
    d=json.load(open(q)); add=[a for a in nuovi_per(d.get('values',[])) if a not in d['values']]
    if add: d['values']+=add; tot+=len(add); wj(q,d)
print('tag',tot)
# nomi
IT_V={'wool':'Lana {}','wool_slab':'Lastra di lana {}','wool_stairs':'Scale di lana {}','carpet':'Tappeto {}','concrete':'Cemento {}','concrete_slab':'Lastra di cemento {}',
 'concrete_stairs':'Scale di cemento {}','concrete_powder':'Cemento {} in polvere','terracotta':'Terracotta {}','glazed_terracotta':'Terracotta smaltata {}',
 'stained_glass':'Vetro {}','stained_glass_pane':'Lastra di vetro {}','candle':'Candela {}','dye':'Colorante {}','banner':'Stendardo {}','wall_banner':'Stendardo {}',
 'bed':'Letto {}','shulker_box':'Scatola di shulker {}','candle_cake':'Torta con candela {}','harness':'Finimenti {}','bundle':'Sacchetto {}','cushion':'Cuscino {}','froglight':'Luce di rana {}'}
EN_V={'wool':'{} Wool','wool_slab':'{} Wool Slab','wool_stairs':'{} Wool Stairs','carpet':'{} Carpet','concrete':'{} Concrete','concrete_slab':'{} Concrete Slab',
 'concrete_stairs':'{} Concrete Stairs','concrete_powder':'{} Concrete Powder','terracotta':'{} Terracotta','glazed_terracotta':'{} Glazed Terracotta',
 'stained_glass':'{} Stained Glass','stained_glass_pane':'{} Stained Glass Pane','candle':'{} Candle','dye':'{} Dye','banner':'{} Banner','wall_banner':'{} Banner',
 'bed':'{} Bed','shulker_box':'{} Shulker Box','candle_cake':'Cake with {} Candle','harness':'{} Harness','bundle':'{} Bundle','cushion':'{} Cushion','froglight':'{} Froglight'}
ITEMS={'dye','harness','bundle','cushion'}
IT_COL={'green':r'\b(verde)\b','yellow':r'\b(giall[oa])\b','cyan':r'\b(ciano)\b','pink':r'\b(rosa)\b'}
for lang in ('it_it','en_us'):
    p=f'assets/riccos/lang/{lang}.json'; d=json.load(open(p)); add={}
    for n,r in NUOVI.items():
        for t in IT_V:
            add[f'{"item" if t in ITEMS else "block"}.riccos.{n}_{t}']=(IT_V if lang=='it_it' else EN_V)[t].format(IT[n] if lang=='it_it' else EN[n])
        for k,v in list(d.items()):
            m=re.fullmatch(r'(block|item)\.riccos\.(.*)',k)
            if not m: continue
            path=m.group(2)
            if not re.search(r'(^|_)'+r+r'(_|$)',path) or any(x in path for x in ('sponge','froglight','flowers','tulip','fiori','orchid')): continue
            np_=re.sub(r'(^|_)'+r+r'(_|$)',lambda x:x.group(1)+n+x.group(2),path,count=1)
            if not (os.path.exists(f'assets/riccos/items/{np_}.json') or os.path.exists(f'assets/riccos/blockstates/{np_}.json')): continue
            nv=re.sub(IT_COL[r],IT[n],v,count=1) if lang=='it_it' else re.sub(r'\b'+r.capitalize()+r'\b',EN[n],v,count=1)
            add[f'{m.group(1)}.riccos.{np_}']=nv
    for k,v in add.items(): d.setdefault(k,v)
    wj(p,d)
# stendardi
def tr(s,r,n): return s.replace(f'minecraft:{r}_wool',f'riccos:{n}_wool').replace(f'minecraft:{r}_banner',f'riccos:{n}_banner').replace(f'minecraft:blocks/{r}_banner',f'riccos:blocks/{n}_banner').replace(f'"color": "{r}"',f'"color": "{n}"')
for n,r in NUOVI.items():
    for sub,nm in [('assets/minecraft/blockstates/','banner'),('assets/minecraft/blockstates/','wall_banner'),('assets/minecraft/items/','banner')]:
        open(sub.replace('minecraft','riccos')+f'{n}_{nm}.json','w').write(tr(open(f'{VD}{sub}{r}_{nm}.json').read(),r,n))
    open(f'data/riccos/loot_table/blocks/{n}_banner.json','w').write(tr(open(f'{VD}data/minecraft/loot_table/blocks/{r}_banner.json').read(),r,n))
    for rc in ['banner','banner_duplicate']: open(f'data/riccos/recipe/{n}_{rc}.json','w').write(tr(open(f'{VD}data/minecraft/recipe/{r}_{rc}.json').read(),r,n))
for kind in ('block','item'):
    p=f'data/minecraft/tags/{kind}/banners.json'; d=json.load(open(p))
    for n in NUOVI:
        for x in ([f'riccos:{n}_banner',f'riccos:{n}_wall_banner'] if kind=='block' else [f'riccos:{n}_banner']):
            if x not in d['values']: d['values'].append(x)
    wj(p,d)
# ricette per ritingere: liste di tutti i colori
for tipo in ('wool','carpet','wool_slab','wool_stairs','bed','cushion','harness'):
    tmpl=json.load(open(f'{VD}data/minecraft/recipe/dye_red_{tipo}.json'))
    for c in ORD:
        d=json.loads(json.dumps(tmpl))
        for i,ing in enumerate(d['ingredients']):
            if isinstance(ing,list): d['ingredients'][i]=[f'{ns(x)}:{x}_{tipo}' for x in ORD if x!=c]
            elif isinstance(ing,str) and ing.endswith('_dye'): d['ingredients'][i]=f'{ns(c)}:{c}_dye'
        d['result']['id']=f'{ns(c)}:{c}_{tipo}'
        wj(f'data/{ns(c)}/recipe/dye_{c}_{tipo}.json',d)
# miscele dei coloranti nuovi (2 coloranti)
for c,ing in {'forest':['minecraft:green_dye','minecraft:black_dye'],'cream':['minecraft:yellow_dye','minecraft:white_dye'],'teal':['minecraft:cyan_dye','minecraft:lime_dye'],'mauve':['minecraft:pink_dye','minecraft:gray_dye']}.items():
    wj(f'data/riccos/recipe/{c}_dye_from_'+'_'.join(i.split(':')[1].replace('_dye','') for i in ing)+'.json',
       {"type":"minecraft:crafting_shapeless","category":"misc","group":f"{c}_dye","ingredients":ing,"result":{"id":f"riccos:{c}_dye","count":2}})
# nomi vecchi italiani anche per i colori nuovi
p='data/riccos/nomi_vecchi.json'; d=json.load(open(p))
pre={'candelabro':'candelabra','fioriera':'planter','lampadario':'chandelier','pennello':'paintbrush','vaso_agricolo':'farm_pot','vaso_fiori':'flower_pot','vaso':'vase'}
for c in NUOVI:
    for k,v in pre.items(): d[f'{k}_{c}']=f'{c}_{v}'
wj(p,d)
print('ok')
