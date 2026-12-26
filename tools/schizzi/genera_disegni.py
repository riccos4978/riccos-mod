"""Per ogni oggetto della mod con un'icona piatta: disegno a matita (grafite.py) in textures/font/ricettario,
un carattere del font riccos:ricettario per disegno, e la tabella oggetto -> carattere in data/riccos/fd/disegni.json
(il server la legge per scrivere le pagine del ricettario)."""
import json, os, re, sys
sys.path.insert(0,'.')
from grafite import grafite
A='/home/claude/riccos-mod/src/main/resources/assets/riccos/'
D='/home/claude/riccos-mod/src/main/resources/data/riccos/fd/'
os.makedirs(A+'textures/font/ricettario',exist_ok=True); os.makedirs(A+'font',exist_ok=True)
def layer0(item):
    s=open(A+f'items/{item}.json').read()
    m=re.findall(r'"model": ?"riccos:(item/[a-z0-9_/]+)"',s)
    if not m: return None
    mp=A+'models/'+m[-1]+'.json'          # l'ultimo è il fallback nei select
    if not os.path.exists(mp): return None
    t=json.load(open(mp)).get('textures',{}).get('layer0')
    if not t or not t.startswith('riccos:'): return None
    p=A+'textures/'+t.split(':')[1]+'.png'
    return p if os.path.exists(p) else None
# solo cibi e bevande: sono loro le ricette del ricettario (elenco preparato da cibi.py)
CIBI=json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'cibi.json')))
prov=[]; tab=[]; cp=0xE000
for it in CIBI:
    p=layer0(it) if os.path.exists(A+f'items/{it}.json') else None
    if not p: continue
    grafite(p).save(A+f'textures/font/ricettario/{it}.png')
    prov.append({"type":"bitmap","file":f"riccos:font/ricettario/{it}.png","ascent":8,"height":32,"chars":[chr(cp)]})
    tab.append([it,cp]); cp+=1
json.dump({"providers":prov},open(A+'font/font_ricettario.json','w'),indent=1)
json.dump(tab,open(D+'disegni.json','w'))
print(len(tab),'disegni')
