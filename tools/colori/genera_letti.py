"""Letti, shulker box e torte con candela nei colori nuovi: clonati dal colore vanilla di riferimento e ricolorati."""
import os, re, json, glob, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ricolora import trasforma
from PIL import Image
R='/home/claude/riccos-mod/src/main/resources/'
VD='/tmp/vd/'
VT='/home/claude/jar264/assets/minecraft/textures/'
RIF={'bordeaux':'red','coral':'red','sage':'green','ochre':'yellow','lilac':'purple','aquamarine':'cyan','forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
import os as _os
_solo=_os.environ.get('SOLO'); RIF={k:v for k,v in RIF.items() if not _solo or k in _solo.split(',')}
TIPI=['bed','shulker_box','candle_cake']
def sost(s,r,n):
    s=re.sub(r'minecraft:(block/|item/)?'+r+r'_(bed|shulker_box|candle_cake|candle|wool|dye)(?![a-z])',lambda m:'riccos:'+(m.group(1) or '')+n+'_'+m.group(2),s)
    s=s.replace(f'minecraft:shulker_{r}"',f'minecraft:shulker_{n}"')
    s=re.sub(r'(?<![a-z_])'+r+r'_(bed|shulker_box|candle_cake)',lambda m:n+'_'+m.group(1),s)
    return s
def w(p,c):
    os.makedirs(os.path.dirname(p),exist_ok=True)
    if isinstance(c,Image.Image): c.save(p)
    else: open(p,'w').write(c)
for n,r in RIF.items():
    for t in TIPI:
        for sub in ('items','blockstates'):
            f=f'{VD}assets/minecraft/{sub}/{r}_{t}.json'
            if os.path.exists(f): w(f'{R}assets/riccos/{sub}/{n}_{t}.json',sost(open(f).read(),r,n))
        for f in glob.glob(f'{VD}assets/minecraft/models/*/{r}_{t}*.json'):
            rel=f.split('/models/')[1]; w(f'{R}assets/riccos/models/'+sost(rel,r,n),sost(open(f).read(),r,n))
        lt=f'{VD}data/minecraft/loot_table/blocks/{r}_{t}.json'
        if os.path.exists(lt): w(f'{R}data/riccos/loot_table/blocks/{n}_{t}.json',sost(open(lt).read(),r,n))
        for tex in glob.glob(f'{VT}block/{r}_{t}*.png')+glob.glob(f'{VT}item/{r}_{t}*.png'):
            rel=tex.split('/textures/')[1]; w(f'{R}assets/riccos/textures/'+sost(rel,r,n),trasforma(Image.open(tex),n))
    w(f'{R}assets/minecraft/textures/entity/shulker/shulker_{n}.png',trasforma(Image.open(f'{VT}entity/shulker/shulker_{r}.png'),n))
    for rc in [f'{r}_bed',f'dye_{r}_bed',f'{r}_shulker_box']:
        f=f'{VD}data/minecraft/recipe/{rc}.json'
        if os.path.exists(f): w(f'{R}data/riccos/recipe/'+sost(rc,r,n)+'.json',sost(open(f).read(),r,n))
print('ok')
