# Mette nella mod tutti i funghi approvati (21/12): modelli, texture, blockstate, oggetti, loot, nomi.
import json, os, shutil, copy
R='/home/claude/riccos-mod/src/main/resources/'; A=R+'assets/riccos/'; DT=R+'data/riccos/'
TEX=A+'textures/block/funghi/'; MOD=A+'models/block/funghi/'
os.makedirs(TEX,exist_ok=True); os.makedirs(MOD,exist_ok=True)
def tx(nome): shutil.copy('/tmp/funghi2/'+nome+'.png',TEX+nome+'.png'); return 'riccos:block/funghi/'+nome
def dump(o,p): os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w'),indent=1)
nomi={}
def ns(scr):   # esegue lo script della bozza e restituisce le sue funzioni e posizioni
    g={'__name__':'bozza'}; exec(open('/tmp/funghi2/'+scr).read(),g); return g
# ---------- funghi normali ----------
shutil.copy('/tmp/funghi/bozza/textures/gallinaccio.png','/tmp/funghi2/gallinaccio.png')
for bid,png,en,it in [('porcini','porcino','Porcini','Porcino'),('green_russula','colombina','Green Russula','Colombina verde'),
                      ('saffron_milk_cap','sanguinello','Saffron Milk Cap','Sanguinello'),('chanterelle','gallinaccio','Chanterelle','Gallinaccio')]:
    t=tx(png)
    dump({"parent":"minecraft:block/cross","render_type":"minecraft:cutout","textures":{"cross":t}},MOD+bid+'.json')
    dump({"variants":{"":{"model":f"riccos:block/funghi/{bid}"}}},A+f'blockstates/{bid}.json')
    dump({"parent":"minecraft:item/generated","textures":{"layer0":t}},A+f'models/item/{bid}.json')
    dump({"model":{"type":"minecraft:model","model":f"riccos:item/{bid}"}},A+f'items/{bid}.json')
    dump({"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":f"riccos:{bid}"}],"condition":{"type":"minecraft:survives_explosion"}}],"random_sequence":f"riccos:blocks/{bid}"},DT+f'loot_table/blocks/{bid}.json')
    nomi[bid]=(en,it)
# ---------- tappeti ----------
def tappeto(bid,quarti,en,it):
    for k in range(1,5): dump(quarti[k],MOD+f'{bid}_{k}.json')
    tutti=copy.deepcopy(quarti[1]); tutti['elements']=[e for k in range(1,5) for e in quarti[k]['elements']]; tutti['parent']='minecraft:block/block'
    dump(tutti,MOD+f'{bid}_tutti.json')
    mp=[]
    for k,amm in [(1,None),(2,'2|3|4'),(3,'3|4'),(4,'4')]:
        for f,y in [('north',0),('east',90),('south',180),('west',270)]:
            w={"facing":f}
            if amm: w["flower_amount"]=amm
            ap={"model":f"riccos:block/funghi/{bid}_{k}"}
            if y: ap["y"]=y
            mp.append({"apply":ap,"when":w})
    dump({"multipart":mp},A+f'blockstates/{bid}.json')
    dump({"model":{"type":"minecraft:model","model":f"riccos:block/funghi/{bid}_tutti"}},A+f'items/{bid}.json')
    mods=[{"type":"minecraft:set_count","condition":{"type":"minecraft:match_block","blocks":f"riccos:{bid}","state":{"flower_amount":str(n)}},"count":n} for n in (1,2,3,4)]+[{"type":"minecraft:explosion_decay"}]
    dump({"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":f"riccos:{bid}","modifier":mods}]}],"random_sequence":f"riccos:blocks/{bid}"},DT+f'loot_table/blocks/{bid}.json')
    nomi[bid]=(en,it)
def da_funzioni(fun,pos,textures):
    q={}
    for k in range(1,5):
        q[k]={"ambientocclusion":False,"textures":dict(textures,particle=list(textures.values())[0]),"elements":[e for (x,z,g) in pos[k] for e in fun(x,z,g)]}
    return q
# rosso (versione 2): texture vanilla, pezzi diversi per ogni cappello
g=ns('rosso2.py'); g['n'][0]=0
q={k:{"ambientocclusion":False,"textures":{"particle":"minecraft:block/red_mushroom_block","cappello":"minecraft:block/red_mushroom_block","sotto":"minecraft:block/mushroom_block_inside","gambo":"minecraft:block/mushroom_stem"},
      "elements":[e for (x,z,gg) in g['POS'][k] for e in g['rosso'](x,z,gg)]} for k in range(1,5)}
tappeto('red_mushroom_carpet',q,'Red Mushroom Carpet','Tappeto di funghi rossi')
# marrone: quello della prima bozza
q={}
for k in range(1,5):
    d=json.load(open(f'/tmp/funghi/bozza/models/funghetti/marroni_{k}.json')); d.pop('render_type',None); q[k]=d
tappeto('brown_mushroom_carpet',q,'Brown Mushroom Carpet','Tappeto di funghi marroni')
# porcini
g=ns('tappeti3.py')
tappeto('porcini_carpet',da_funzioni(g['porcino'],g['POS']['porcino'],{"cappello":tx('t_porcino_cappello'),"sotto":tx('t_porcino_sotto'),"gambo":tx('t_porcino_gambo')}),'Porcini Carpet','Tappeto di porcini')
# gallinacci (versione 4)
g=ns('gallinacci3.py')
tappeto('chanterelle_carpet',da_funzioni(g['gall'],g['POS'],{"cappello":tx('t_gall_cappello'),"lamelle":tx('t_gall_lamelle'),"gambo":tx('t_gall_gambo')}),'Chanterelle Carpet','Tappeto di gallinacci')
# cremini e prugnoli
g=ns('resto.py')
tappeto('cremino_carpet',da_funzioni(g['cupola'],g['POS']['crem'],{"cappello":tx('t_crem_cappello'),"cima":tx('t_crem_cima'),"sotto":tx('t_crem_sotto'),"gambo":tx('t_crem_gambo')}),'Cremino Carpet','Tappeto di cremini')
tappeto('prugnolo_carpet',da_funzioni(g['tozzo'],g['POS']['prug'],{"cappello":tx('t_prug_cappello'),"cima":tx('t_prug_cima'),"sotto":tx('t_prug_sotto'),"gambo":tx('t_prug_gambo')}),'Prugnolo Carpet','Tappeto di prugnoli')
# ---------- mensole (forma nuova) ----------
base=json.load(open('/tmp/funghi2/mensola_nuova_3.json'))
def mensola_modelli(bid_modelli,texture):
    for k in (1,2,3):
        d=json.load(open(f'/tmp/funghi2/mensola_nuova_{k}.json')); d['textures']={"t":texture,"particle":texture}
        dump(d,A+f'models/block/{bid_modelli}_{k}.json')
vecchio_bs=json.load(open(A+'blockstates/fungo_mensola.json')); vecchia_loot=open(DT+'loot_table/blocks/fungo_mensola.json').read()
for bid,png,en,it in [('banded_shelf_fungus','m_coda_tacchino','Banded Shelf Fungus','Fungo a mensola a bande'),('golden_shelf_fungus','m_sulfureo','Golden Shelf Fungus','Fungo a mensola dorato')]:
    mensola_modelli(bid,tx(png))
    dump(json.loads(json.dumps(vecchio_bs).replace('riccos:block/fungo_mensola_',f'riccos:block/{bid}_')),A+f'blockstates/{bid}.json')
    dump({"model":{"type":"minecraft:model","model":f"riccos:block/{bid}_3"}},A+f'items/{bid}.json')
    open(DT+f'loot_table/blocks/{bid}.json','w').write(vecchia_loot.replace('riccos:fungo_mensola',f'riccos:{bid}'))
    nomi[bid]=(en,it)
# le due vecchie con la forma nuova (stessi nomi di file, così i blocchi nel mondo restano)
mensola_modelli('fungo_mensola',tx('m_quercia_scura')); mensola_modelli('fungo_mensola_betulla',tx('m_betulla'))
# pale shelf mushroom: forma del vanilla (1 = piccolo, 2-3 = grande)
V='/home/claude/jar264/assets/minecraft/models/block/'
for st in ('stage0','stage1'):
    d=json.load(open(V+f'shelf_mushroom_{st}.json'))
    d['textures']={"large":tx(f'pale_shelf_mushroom_{st}'),"mat1":tx('pale_shelf_mushroom_particle'),"particle":"#mat1"}
    if st=='stage0': d['textures']['small']=d['textures']['large']
    dump(d,MOD+f'pale_shelf_mushroom_{st}.json')
bs=json.loads(json.dumps(vecchio_bs))
for k,v in bs['variants'].items():
    v['model']='riccos:block/funghi/pale_shelf_mushroom_'+('stage0' if 'mensole=1' in k else 'stage1')
dump(bs,A+'blockstates/pale_shelf_mushroom.json')
dump({"model":{"type":"minecraft:model","model":"riccos:block/funghi/pale_shelf_mushroom_stage1"}},A+'items/pale_shelf_mushroom.json')
open(DT+'loot_table/blocks/pale_shelf_mushroom.json','w').write(vecchia_loot.replace('riccos:fungo_mensola','riccos:pale_shelf_mushroom'))
nomi['pale_shelf_mushroom']=('Pale Shelf Mushroom','Fungo a mensola pallido')
# ---------- blocchi dei funghi giganti (gambo = quello vanilla) ----------
VB=json.load(open('/home/claude/jar264/assets/minecraft/blockstates/brown_mushroom_block.json'))
for bid,en,it in [('porcini_block','Porcini Block','Blocco di porcino'),('green_russula_block','Green Russula Block','Blocco di colombina'),('saffron_milk_cap_block','Saffron Milk Cap Block','Blocco di sanguinello')]:
    shutil.copy(f'/tmp/funghi3/{bid}.png',A+f'textures/block/{bid}.png'); shutil.copy(f'/tmp/funghi3/{bid}_inside.png',A+f'textures/block/{bid}_inside.png')
    dump({"parent":"minecraft:block/template_single_face","textures":{"texture":f"riccos:block/{bid}"}},A+f'models/block/{bid}.json')
    dump({"parent":"minecraft:block/template_single_face","textures":{"texture":f"riccos:block/{bid}_inside"}},A+f'models/block/{bid}_inside.json')
    dump({"parent":"minecraft:block/cube_all","textures":{"all":f"riccos:block/{bid}"}},A+f'models/block/{bid}_inventory.json')
    dump(json.loads(json.dumps(VB).replace('minecraft:block/brown_mushroom_block',f'riccos:block/{bid}').replace('minecraft:block/mushroom_block_inside',f'riccos:block/{bid}_inside')),A+f'blockstates/{bid}.json')
    dump({"model":{"type":"minecraft:model","model":f"riccos:block/{bid}_inventory"}},A+f'items/{bid}.json')
    dump({"type":"minecraft:block","pools":[{"rolls":1,"entries":[{"type":"minecraft:item","name":f"riccos:{bid}"}],"condition":{"type":"minecraft:survives_explosion"}}],"random_sequence":f"riccos:blocks/{bid}"},DT+f'loot_table/blocks/{bid}.json')
    nomi[bid]=(en,it)
# anche il gallinaccio gigante usa il gambo vanilla
for f in ['blockstates/chanterelle_stem.json','items/chanterelle_stem.json','models/block/chanterelle_stem.json','models/block/chanterelle_stem_inventory.json','textures/block/chanterelle_stem.png']:
    if os.path.exists(A+f): os.remove(A+f)
if os.path.exists(DT+'loot_table/blocks/chanterelle_stem.json'): os.remove(DT+'loot_table/blocks/chanterelle_stem.json')
for lang,i in (('en_us',0),('it_it',1)):
    f=A+f'lang/{lang}.json'; d=json.load(open(f)); d.pop('block.riccos.chanterelle_stem',None)
    for k,v in nomi.items(): d[f'block.riccos.{k}']=v[i]
    json.dump(d,open(f,'w'),indent=2,ensure_ascii=False)
f=R+'data/minecraft/tags/block/mineable/axe.json'; d=json.load(open(f)); d['values']=[v for v in d['values'] if v!='riccos:chanterelle_stem']+[f'riccos:{b}' for b in ('porcini_block','green_russula_block','saffron_milk_cap_block')]; json.dump(d,open(f,'w'),indent=1)
json.dump(sorted(nomi),open('/tmp/funghi2/blocchi_nuovi.json','w'))
print(sorted(nomi))
