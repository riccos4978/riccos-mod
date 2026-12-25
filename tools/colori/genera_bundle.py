import os, re, json, glob, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from ricolora import trasforma
from PIL import Image
R='/home/claude/riccos-mod/src/main/resources/'
VD='/tmp/vd/'; VT='/home/claude/jar264/assets/minecraft/textures/'
RIF={'bordeaux':'red','coral':'red','sage':'green','ochre':'yellow','lilac':'purple','aquamarine':'cyan','forest':'green','cream':'yellow','teal':'cyan','mauve':'pink'}
import os as _os
_solo=_os.environ.get('SOLO'); RIF={k:v for k,v in RIF.items() if not _solo or k in _solo.split(',')}
ORD=['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black','bordeaux','coral','sage','ochre','lilac','aquamarine','forest','cream','teal','mauve']
ns=lambda c:'minecraft' if ORD.index(c)<16 else 'riccos'
def sost(s,r,n):
    s=re.sub(r'minecraft:(item/)?'+r+r'_(bundle|cushion|wool_slab|dye)(?![a-z])',lambda m:'riccos:'+(m.group(1) or '')+n+'_'+m.group(2),s)
    return s
def w(p,c):
    os.makedirs(os.path.dirname(p),exist_ok=True)
    c.save(p) if isinstance(c,Image.Image) else open(p,'w').write(c)
for n,r in RIF.items():
    for t in ('bundle','cushion'):
        w(f'{R}assets/riccos/items/{n}_{t}.json',sost(open(f'{VD}assets/minecraft/items/{r}_{t}.json').read(),r,n))
        for f in glob.glob(f'{VD}assets/minecraft/models/item/{r}_{t}*.json'):
            w(f'{R}assets/riccos/models/item/'+os.path.basename(f).replace(r,n,1),sost(open(f).read(),r,n))
        for tex in glob.glob(f'{VT}item/{r}_{t}*.png'):
            w(f'{R}assets/riccos/textures/item/'+os.path.basename(tex).replace(r,n,1),trasforma(Image.open(tex),n))
    w(f'{R}assets/minecraft/textures/entity/cushion/{n}_cushion.png',trasforma(Image.open(f'{VT}entity/cushion/{r}_cushion.png'),n))
    w(f'{R}data/riccos/recipe/{n}_bundle.json',sost(open(f'{VD}data/minecraft/recipe/{r}_bundle.json').read(),r,n))
    w(f'{R}data/riccos/recipe/{n}_cushion.json',sost(open(f'{VD}data/minecraft/recipe/{r}_cushion.json').read(),r,n))
# ritingere i cuscini: tutti e 20
for c in ORD:
    d=json.load(open(f'{VD}data/minecraft/recipe/dye_red_cushion.json'))
    for i,ing in enumerate(d['ingredients']):
        if isinstance(ing,list): d['ingredients'][i]=[f'{ns(x)}:{x}_cushion' for x in ORD if x!=c]
        else: d['ingredients'][i]=f'{ns(c)}:{c}_dye'
    d['result']['id']=f'{ns(c)}:{c}_cushion'
    out=f'{R}data/{"minecraft" if ns(c)=="minecraft" else "riccos"}/recipe/dye_{c}_cushion.json'
    w(out,json.dumps(d,indent=1))
for k in ('bundles','cushions'):
    p=f'{R}data/minecraft/tags/item/{k}.json'
    d=json.load(open(p)) if os.path.exists(p) else {'replace':False,'values':[]}
    for n in RIF:
        x=f'riccos:{n}_{k[:-1]}'
        if x not in d['values']: d['values'].append(x)
    w(p,json.dumps(d,indent=1))
IT={'bordeaux':'bordeaux','coral':'corallo','sage':'salvia','ochre':'ocra','lilac':'lilla','aquamarine':'acqua marina','forest':'verde bosco','cream':'crema','teal':'turchese','mauve':'malva'}
EN={'bordeaux':'Bordeaux','coral':'Coral','sage':'Sage','ochre':'Ochre','lilac':'Lilac','aquamarine':'Aquamarine','forest':'Forest Green','cream':'Cream','teal':'Teal','mauve':'Mauve'}
for lang in ('it_it','en_us'):
    p=f'{R}assets/riccos/lang/{lang}.json'; d=json.load(open(p))
    for n in RIF:
        d[f'item.riccos.{n}_bundle']=f'Sacchetto {IT[n]}' if lang=='it_it' else f'{EN[n]} Bundle'
        d[f'item.riccos.{n}_cushion']=f'Cuscino {IT[n]}' if lang=='it_it' else f'{EN[n]} Cushion'
    json.dump(d,open(p,'w'),indent=1,ensure_ascii=False)
print('ok')
