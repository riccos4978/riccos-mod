"""Importa una casa del vasaio salvata con lo structure block e la mette nei villaggi.

Uso: python3 tools/importa_casa_vasaio.py <file.nbt> <nome> <bioma>   (bioma: plains, desert, taiga, savanna, snowy)
- porta chiusa, structure block tolti, aria sopra il tetto tagliata
- jigsaw d'ingresso (quello sul bordo) girato verso l'esterno e collegato alle strade
- jigsaw per il villager nel pavimento interno
- cassa con la loot table del vasaio
- vasi: dentro (sotto un tetto) diventano cotti, fuori crudi; poi il processore riccos:vasi_casuali li varia a caso
- aggiunta al pool delle case (normale e zombie) col peso indicato
"""
import sys, json, os, nbtlib
from nbtlib import String, Int, Compound, List
src, nome, bioma = sys.argv[1], sys.argv[2], sys.argv[3]
peso = int(sys.argv[4]) if len(sys.argv) > 4 else 40
R = 'src/main/resources/'
f = nbtlib.load(src); pal = f['palette']
nm = lambda s: str(s.get('id', s.get('Name')))
def props(s): return {k: str(v) for k, v in s.get('properties', s.get('Properties', {})).items()}
def stato(name, pr):
    for i, s in enumerate(pal):
        if nm(s) == name and props(s) == pr: return Int(i)
    pal.append(Compound({'id': String(name), **({'properties': Compound({k: String(v) for k, v in pr.items()})} if pr else {})}))
    return Int(len(pal) - 1)
size = list(map(int, f['size']))
grid = {tuple(map(int, b['pos'])): nm(pal[int(b['state'])]) for b in f['blocks']}
def tetto(x, y, z): return any(grid.get((x, yy, z), 'minecraft:air') not in ('minecraft:air',) for yy in range(y + 1, size[1]))
def chiuso(x, y, z):
    # dentro = tetto sopra e muro in tutte e 4 le direzioni orizzontali
    if not tetto(x, y, z): return False
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        k = 1
        while True:
            q = (x + dx * k, y, z + dz * k)
            if q not in grid: return False
            if grid[q] != 'minecraft:air' and 'pot' not in grid[q] and 'vaso' not in grid[q] and 'fioriera' not in grid[q]: break
            k += 1
    return True
COTTO = {'riccos:vaso_crudo': 'minecraft:decorated_pot', 'riccos:vaso_agricolo_crudo': 'riccos:vaso_agricolo',
         'riccos:fioriera_crudo': 'riccos:fioriera', 'riccos:vaso_fiori_crudo': 'minecraft:flower_pot'}
CRUDO = {v: k for k, v in COTTO.items()}
COL = "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black".split()
for c in COL:
    CRUDO[f'riccos:vaso_{c}'] = 'riccos:vaso_crudo'; CRUDO[f'riccos:vaso_agricolo_{c}'] = 'riccos:vaso_agricolo_crudo'; CRUDO[f'riccos:fioriera_{c}'] = 'riccos:fioriera_crudo'
def stati_per(nome_blocco, pr):
    if nome_blocco == 'minecraft:decorated_pot': return {'facing': pr.get('facing', 'north'), 'cracked': 'false', 'waterlogged': 'false'}
    if nome_blocco == 'minecraft:flower_pot': return {'colore': '0'}
    if nome_blocco in ('riccos:vaso_crudo', 'riccos:vaso_fiori_crudo'): return {}
    return {'facing': pr.get('facing', 'north'), 'terra': pr.get('terra', '0')}
aria = stato('minecraft:air', {})
villager = None
for b in f['blocks']:
    s = pal[int(b['state'])]; n = nm(s); pr = props(s); p = tuple(map(int, b['pos']))
    if n == 'minecraft:structure_block':
        b['state'] = aria; b.pop('nbt', None)
    elif n.endswith('_door') and pr.get('open') == 'true':
        pr['open'] = 'false'; b['state'] = stato(n, pr)
    elif n == 'minecraft:jigsaw':
        x, y, z = p
        fr = 'west' if x == 0 else 'east' if x == size[0] - 1 else 'north' if z == 0 else 'south' if z == size[2] - 1 else None
        if fr is None: raise SystemExit(f'jigsaw in {p} non è sul bordo della struttura')
        # il jigsaw delle strade sta nello strato SOPRA il vialetto: se l'hai messo nel terreno (y=0),
        # lo sposto su di uno e al suo posto metto il vialetto, così la casa non viene un blocco più alta
        fin = 'minecraft:air'
        if y == 0:
            sopra = next((c for c in f['blocks'] if tuple(map(int, c['pos'])) == (x, 1, z)), None)
            if sopra is None or nm(pal[int(sopra['state'])]) != 'minecraft:air': raise SystemExit('sopra il jigsaw deve esserci aria')
            nbt_j = b['nbt']
            terreno = sum(1 for q, nn in grid.items() if q[1] == 0 and nn != 'minecraft:air') > sum(1 for q, nn in grid.items() if q[1] == 0) // 2
            b['state'] = stato('minecraft:dirt_path' if terreno else 'minecraft:air', {}); b.pop('nbt', None)
            b = sopra; b['nbt'] = nbt_j
        b['state'] = stato('minecraft:jigsaw', {'orientation': fr + '_up'})
        b['nbt'].update({'joint': String('aligned'), 'name': String('minecraft:building_entrance'), 'target': String('minecraft:building_entrance'),
                         'pool': String(f'minecraft:village/{bioma}/streets'), 'final_state': String(fin)})
    elif n in ('minecraft:chest', 'minecraft:barrel'):
        b['nbt'].pop('Items', None); b['nbt']['LootTable'] = String('riccos:chests/village/village_potter')
    elif n in COTTO or n in CRUDO or (n == 'minecraft:flower_pot'):
        dentro = chiuso(*p)
        dest = (CRUDO.get(n, n) if not dentro else COTTO.get(n, n)) if n != 'minecraft:flower_pot' else (n if dentro else 'riccos:vaso_fiori_crudo')
        if dest != n: b['state'] = stato(dest, stati_per(dest, pr)); b.pop('nbt', None)
# villager: pavimento coperto, con 2 blocchi d'aria sopra, il più vicino al centro
NOVIL = ('air', 'jigsaw', 'chest', 'barrel', 'bed', 'pot', 'vaso', 'fioriera', 'door', 'carpet', 'slab', 'stairs', 'trapdoor', 'fence', 'wall', 'pane', 'torch', 'lantern')
cand = [p for p, n in grid.items() if p[1] >= 0 and not any(k in n for k in NOVIL) and grid.get((p[0], p[1] + 1, p[2])) == 'minecraft:air'
        and grid.get((p[0], p[1] + 2, p[2])) == 'minecraft:air' and chiuso(p[0], p[1] + 1, p[2])]
if cand:
    cx = sum(p[0] for p in cand) / len(cand); cz = sum(p[2] for p in cand) / len(cand)
    v = min(cand, key=lambda p: (p[1] == 0, p[1], (p[0] - cx) ** 2 + (p[2] - cz) ** 2))
    for b in f['blocks']:
        if tuple(map(int, b['pos'])) == v:
            fin = nm(pal[int(b['state'])])
            b['state'] = stato('minecraft:jigsaw', {'orientation': 'up_north'})
            b['nbt'] = Compound({'id': String('minecraft:jigsaw'), 'joint': String('rollable'), 'final_state': String(fin), 'name': String('minecraft:bottom'),
                                 'pool': String(f'minecraft:village/{bioma}/villagers'), 'target': String('minecraft:bottom'), 'placement_priority': Int(0), 'selection_priority': Int(0)})
# strato del terreno (y=0): l'aria lì non va salvata, altrimenti scava buchi nel terreno attorno alla casa
# (case senza erba sotto, tipo deserto e neve: così resta il terreno del posto, sabbia, neve...)
f['blocks'] = List[Compound]([b for b in f['blocks'] if not (int(b['pos'][1]) == 0 and nm(pal[int(b['state'])]) == 'minecraft:air')])
# taglia l'aria sopra
top = max(int(b['pos'][1]) for b in f['blocks'] if nm(pal[int(b['state'])]) != 'minecraft:air')
f['blocks'] = List[Compound]([b for b in f['blocks'] if int(b['pos'][1]) <= top]); f['size'][1] = Int(top + 1)
out = f'{R}data/riccos/structure/village/{bioma}/houses/{nome}.nbt'
os.makedirs(os.path.dirname(out), exist_ok=True); f.save(out, gzipped=True)
print('salvata', out, list(map(int, f['size'])), 'villager in', v if cand else None)

# pool delle case (normale e zombie) + processori (quelli vanilla della casa + vasi casuali)
def pool_vanilla(rel):
    mod = f'{R}data/minecraft/worldgen/template_pool/village/{bioma}/{rel}'
    van = f'tools/vanilla/template_pool/village/{bioma}/{rel}'
    if os.path.exists(mod): return json.load(open(mod)), mod
    if os.path.exists(van): return json.load(open(van)), mod
    raise SystemExit(f'manca il pool vanilla {van}: scaricalo col workflow inspect')
for rel, zombie in (('houses.json', False), ('zombie/houses.json', True)):
    d, dest = pool_vanilla(rel)
    vanilla = next(e for e in d['elements'] if 'minecraft:' in str(e['element'].get('location', '')))
    proc_van = vanilla['element']['processors']
    pl = f'vasaio_{"zombie_" if zombie else ""}{bioma}'
    pv = json.load(open(f'tools/vanilla/processor_list/{proc_van.split(":")[1]}.json')) if isinstance(proc_van, str) else proc_van
    pv = {'processors': pv['processors'] + [{'processor_type': 'riccos:vasi_casuali'}]}
    os.makedirs(f'{R}data/riccos/worldgen/processor_list', exist_ok=True)
    json.dump(pv, open(f'{R}data/riccos/worldgen/processor_list/{pl}.json', 'w'), indent=1)
    loc = f'riccos:village/{bioma}/houses/{nome}'
    d['elements'] = [e for e in d['elements'] if e['element'].get('location') != loc]
    d['elements'].insert(0, {'element': {'element_type': 'minecraft:single_pool_element', 'location': loc, 'processors': f'riccos:{pl}', 'projection': 'rigid'}, 'weight': peso})
    os.makedirs(os.path.dirname(dest), exist_ok=True); json.dump(d, open(dest, 'w'), indent=1)
print('aggiunta ai villaggi', bioma, 'peso', peso)
