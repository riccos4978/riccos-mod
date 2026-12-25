"""Genera tutte le risorse dei 4 colori nuovi (bordeaux, corallo, salvia, ocra) copiando quelle del colore vanilla
più vicino (rosso, rosso, verde, giallo): nomi rinominati, texture ricolorate con ricolora.trasforma.
1) i blocchi "vanilla" (lana, cemento, terracotta, vetro, candele...) dal gioco, nel namespace riccos;
2) tutte le famiglie colorate della mod; 3) varianti dei vasi da fiori e delle cornici; 4) tag, nomi, ricette dei coloranti."""
import os, re, json, glob, shutil, sys
sys.path.insert(0, os.path.dirname(__file__))
from ricolora import trasforma
from PIL import Image
R='/home/claude/riccos-mod/src/main/resources/'
VD='/tmp/vd/'                       # dati e modelli vanilla estratti dal jar
VT='/home/claude/jar264/assets/minecraft/textures/'
QUI=os.path.dirname(os.path.abspath(__file__))+'/'
RIF={'bordeaux':'red','coral':'red','sage':'green','ochre':'yellow','lilac':'purple','aquamarine':'cyan','forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
_solo=os.environ.get('SOLO'); RIF={k:v for k,v in RIF.items() if not _solo or k in _solo.split(',')}
IT={'bordeaux':'bordeaux','coral':'corallo','sage':'salvia','ochre':'ocra','lilac':'lilla','aquamarine':'acqua marina','forest':'verde bosco','cream':'crema','teal':'turchese','mauve':'malva'}
EN={'bordeaux':'Bordeaux','coral':'Coral','sage':'Sage','ochre':'Ochre','lilac':'Lilac','aquamarine':'Aquamarine','forest':'Forest Green','cream':'Cream','teal':'Teal','mauve':'Mauve'}
VAN_TIPI=['wool','wool_slab','wool_stairs','carpet','concrete','concrete_slab','concrete_stairs','concrete_powder','terracotta',
          'glazed_terracotta','stained_glass','stained_glass_pane','candle']
MOD_TIPI=['brick_slab','brick_stairs','brick_wall','bricks','candelabra','canvas_sign','canvas_wall_sign','hanging_canvas_sign','wall_hanging_canvas_sign',
          'chandelier','concrete_wall','farm_pot','flower_pot','glow_item_frame','item_frame','mud_brick_slab','mud_brick_stairs','mud_brick_wall','mud_bricks',
          'paintbrush','planter','stained_gridded_glass','stained_gridded_glass_pane','terracotta_brick_slab','terracotta_brick_stairs','terracotta_brick_wall',
          'terracotta_bricks','terracotta_panels','terracotta_shingle_slab','terracotta_shingle_stairs','terracotta_shingle_wall','terracotta_shingles',
          'terracotta_slab','terracotta_stairs','terracotta_wall','vase','froglight']
ITA_PRE=['candelabro','lampadario','pennello','vaso_agricolo','fioriera','vaso_fiori','vaso','canvas']
CARTELLE=['vasi_fiori','decorated_pot']
creati=[]
def scrivi(path,contenuto):
    os.makedirs(os.path.dirname(path),exist_ok=True)
    if isinstance(contenuto,Image.Image): contenuto.save(path)
    else: open(path,'w').write(contenuto)
    creati.append(path)
def sost(testo,r,n):
    """rinomina i riferimenti al colore r in n: id e texture vanilla del colore passano nel namespace riccos"""
    tipi='|'.join(sorted(VAN_TIPI+['dye']+MOD_TIPI,key=len,reverse=True))
    testo=re.sub(r'minecraft:(block/|item/)?'+r+r'_('+tipi+r')(?![a-z])', lambda m:'riccos:'+(m.group(1) or '')+n+'_'+m.group(2), testo)
    testo=re.sub(r'(?<![a-z_])'+r+r'_('+tipi+r')(?![a-z])', lambda m:n+'_'+m.group(1), testo)
    for p in ITA_PRE: testo=re.sub(r'(?<![a-z_])'+p+'_'+r+r'(?![a-z_])', p+'_'+n, testo)
    for c in CARTELLE: testo=testo.replace(c+'/'+r+'/', c+'/'+n+'/')
    return testo
def nome_file(path,r,n):
    d,f=os.path.split(path)
    for c in CARTELLE: d=d.replace('/'+c+'/'+r, '/'+c+'/'+n)
    return os.path.join(d,sost(f,r,n))
def appartiene(path,r):
    f=os.path.basename(path)[:-5] if path.endswith('.json') else os.path.basename(path)[:-4]
    if any(('/'+c+'/'+r+'/') in path or path.endswith('/'+c+'/'+r) for c in CARTELLE): return True
    tipi=VAN_TIPI+['dye']+MOD_TIPI
    if any(re.fullmatch(r+'_'+t+r'(_.*)?',f) for t in MOD_TIPI): return True
    if any(re.fullmatch(p+'_'+r+r'(_.*)?',f) for p in ITA_PRE): return True
    return False
for n,r in RIF.items():
    # 1) blocchi vanilla del colore
    for t in VAN_TIPI:
        for sub in ('items','blockstates'):
            f=f'{VD}assets/minecraft/{sub}/{r}_{t}.json'
            if os.path.exists(f): scrivi(f'{R}assets/riccos/{sub}/{n}_{t}.json',sost(open(f).read(),r,n))
        for f in glob.glob(f'{VD}assets/minecraft/models/block/{r}_{t}*.json')+glob.glob(f'{VD}assets/minecraft/models/item/{r}_{t}*.json'):
            rel=f.split('/models/')[1]
            if t=='candle' and 'cake' in rel: continue
            if t in ('concrete','terracotta','wool','stained_glass') and re.search(r'_(powder|slab|stairs|pane|glazed)',rel.replace(f'{r}_{t}','')): continue
            scrivi(f'{R}assets/riccos/models/'+sost(rel,r,n),sost(open(f).read(),r,n))
        lt=f'{VD}data/minecraft/loot_table/blocks/{r}_{t}.json'
        if os.path.exists(lt): scrivi(f'{R}data/riccos/loot_table/blocks/{n}_{t}.json',sost(open(lt).read(),r,n))
        for tex in glob.glob(f'{VT}block/{r}_{t}*.png')+glob.glob(f'{VT}item/{r}_{t}*.png'):
            rel=tex.split('/textures/')[1]
            if t=='glazed_terracotta': continue
            if t in ('concrete','terracotta','wool','stained_glass') and re.search(r'_(powder|pane|glazed)',rel.replace(f'{r}_{t}','')): continue
            scrivi(f'{R}assets/riccos/textures/'+sost(rel,r,n),trasforma(Image.open(tex),n,tex))
    shutil.copy(QUI+f'{n}_glazed_terracotta.png',f'{R}assets/riccos/textures/block/{n}_glazed_terracotta.png')
    shutil.copy(QUI+f'{n}_dye.png',f'{R}assets/riccos/textures/item/{n}_dye.png')
    scrivi(f'{R}assets/riccos/items/{n}_dye.json',json.dumps({"model":{"type":"minecraft:model","model":f"riccos:item/{n}_dye"}},indent=1))
    scrivi(f'{R}assets/riccos/models/item/{n}_dye.json',json.dumps({"parent":"minecraft:item/generated","textures":{"layer0":f"riccos:item/{n}_dye"}},indent=1))
    for rc in ['dye_{r}_wool','dye_{r}_wool_slab','dye_{r}_wool_stairs','dye_{r}_carpet','{r}_carpet','{r}_concrete_powder','{r}_concrete_slab','{r}_concrete_stairs',
               '{r}_concrete_slab_from_{r}_concrete_stonecutting','{r}_concrete_stairs_from_{r}_concrete_stonecutting','{r}_glazed_terracotta','{r}_stained_glass',
               '{r}_stained_glass_pane','{r}_stained_glass_pane_from_glass_pane','{r}_terracotta','{r}_wool_slab','{r}_wool_stairs','{r}_candle']:
        f=VD+'data/minecraft/recipe/'+rc.format(r=r)+'.json'
        if os.path.exists(f): scrivi(R+'data/riccos/recipe/'+rc.format(r=n)+'.json',sost(open(f).read(),r,n))
    # 2) famiglie della mod
    for f in glob.glob(R+'**/*',recursive=True):
        if not os.path.isfile(f) or not (f.endswith('.json') or f.endswith('.png')): continue
        if '/lang/' in f or not appartiene(f,r): continue
        q=nome_file(f,r,n)
        if q==f or os.path.exists(q) and q in creati: continue
        if f.endswith('.png'): scrivi(q,trasforma(Image.open(f),n,f))
        else: scrivi(q,sost(open(f).read(),r,n))
print('file creati',len(creati))
json.dump(creati,open(QUI+'creati_'+(_solo or 'tutti').replace(',','_')+'.json','w'))
