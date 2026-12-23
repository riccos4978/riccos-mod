"""Copia tutti i file dell'ulivo per i 5 legni nuovi, con le texture approvate. Niente generazione."""
import os, re, json, shutil
R='/home/claude/riccos-mod/src/main/resources/'
os.chdir(R)
NUOVI={'jacaranda':'jacaranda','beech':'beech','palo_verde':'palo_verde','spirit':'soul','void':'end'}   # id -> cartella texture
SENZA_BARCA={'spirit','void'}
IT={'jacaranda':'di jacaranda','beech':'di faggio','palo_verde':'di palo verde','spirit':'delle anime','void':"dell'End"}
EN={'jacaranda':'Jacaranda','beech':'Beech','palo_verde':'Palo Verde','spirit':'Spirit','void':'Void'}
SALTA=re.compile(r'fruiting_olive|olive_sparsi|olive_altopiano|olive_grove|salamoia|focaccia_olive|insalata_olive|olio_oliva|olive_trunk|olive_foliage|uliveto')
files=[l.strip() for l in open('/tmp/olive_files.txt') if l.strip()]
extra=['assets/riccos/textures/entity/boat/olive.png','assets/riccos/textures/entity/chest_boat/olive.png','data/riccos/worldgen/feature/olive.json',
       'assets/riccos/models/block/stump/olive.json','assets/minecraft/textures/gui/hanging_signs/olive.png','assets/minecraft/textures/gui/signs/olive.png']
files=[f for f in files+extra if not SALTA.search(f) and 'worldgen' not in f]
TEX={'olive_planks.png':'planks','olive_log.png':'log','olive_log_top.png':'log_top','stripped_olive_log.png':'stripped_log','stripped_olive_log_top.png':'stripped_log_top',
     'olive_leaves.png':'leaves','olive_sapling.png':'sapling','olive_door_top.png':'door_top','olive_door_bottom.png':'door_bottom','olive_trapdoor.png':'trapdoor','olive_shelf.png':'shelf',
     'olive_campfire_log_1.png':'campfire_log_1','olive_campfire_log_2.png':'campfire_log_2','carved_olive.png':'carved','carved_olive_top.png':'carved_top'}
def tex_di(f):
    b=os.path.basename(f)
    if '/stump/' in f: return 'stump_top'
    if '/shutter/' in f: return 'shutter_item' if '/item/' in f else 'shutter'
    if '/fd/' in f: return b.replace('olive_','').replace('.png','')
    if '/gui/hanging_signs/' in f: return 'gui_hanging_sign'
    if '/gui/signs/' in f: return 'gui_sign'
    if '/entity/chest_boat/' in f: return 'chest_boat_entity'
    if '/entity/boat/' in f: return 'boat_entity'
    if '/item/campfire/' in f: return 'campfire_base'
    if '/textures/item/' in f: return {'olive_boat.png':'boat_item','olive_chest_boat.png':'chest_boat_item','olive_sign.png':'sign_item','olive_door.png':'door_item','olive_hanging_sign.png':'hanging_sign_item'}[b]
    if b=='olive_sign.png': return 'sign'
    if b=='olive_hanging_sign.png': return 'hanging_sign'
    return TEX[b]
n=0
for w,cart in NUOVI.items():
    for f in files:
        if w in SENZA_BARCA and 'boat' in f: continue
        q=f.replace('olive',w)
        os.makedirs(os.path.dirname(q),exist_ok=True)
        if f.endswith('.png'):
            shutil.copy(f'/tmp/legni/{cart}/{tex_di(f)}.png',q)
        else:
            t=open(f).read()
            t=re.sub(r'(?<![a-z])olive(?=[_"/])', w, t)
            open(q,'w').write(t)
        n+=1
print('file copiati',n)
# alberi (solo per far crescere gli alberelli: nessuna generazione nel mondo)
D='/tmp/dump/data/data/minecraft/worldgen/feature/'
BASE={'jacaranda':('cherry','cherry'),'beech':('fancy_oak','oak'),'palo_verde':('acacia','acacia'),'spirit':('birch','birch'),'void':('spruce','spruce')}
for w,(feat,legno) in BASE.items():
    t=open(D+feat+'.json').read().replace(f'minecraft:{legno}_log',f'riccos:{w}_log').replace(f'minecraft:{legno}_leaves',f'riccos:{w}_leaves')
    open(f'data/riccos/worldgen/feature/{w}.json','w').write(t)
# tag e file condivisi: dove c'è una voce dell'ulivo, aggiungo quella dei legni nuovi
def varianti(s):
    if not isinstance(s,str) or 'olive' not in s or SALTA.search(s) or s in ('riccos:olive','#riccos:olive'): return []
    out=[]
    for w in NUOVI:
        if w in SENZA_BARCA and 'boat' in s: continue
        out.append(re.sub(r'(?<![a-z])olive(?=[_"/]|$)',w,s))
    return [o for o in out if o!=s]
def espandi(o):
    if isinstance(o,list):
        r=[]
        for e in o:
            r.append(espandi(e))
            if isinstance(e,str): r+= [v for v in varianti(e) if v not in o]
            elif isinstance(e,dict) and any('olive' in str(v) for v in e.values()) and not SALTA.search(json.dumps(e)):
                for w in NUOVI:
                    if w in SENZA_BARCA and 'boat' in json.dumps(e): continue
                    r.append(json.loads(re.sub(r'(?<![a-z])olive(?=[_"/])',w,json.dumps(e))))
        return r
    if isinstance(o,dict):
        r={}
        for k,v in o.items():
            r[k]=espandi(v)
            if 'olive' in k and not SALTA.search(k):
                for w in NUOVI:
                    if w in SENZA_BARCA and 'boat' in k: continue
                    k2=re.sub(r'(?<![a-z])olive(?=[_"/]|$)',w,k)
                    if k2 not in o: r[k2]=json.loads(re.sub(r'(?<![a-z])olive(?=[_"/])',w,json.dumps(v)))
        return r
    return o
toccati=0
fatti=set(f.replace('olive',w) for w in NUOVI for f in files)|set(files)
for base in ('data','assets'):
    for dp,_,fs in os.walk(base):
        for fn in fs:
            p=os.path.join(dp,fn)
            if not fn.endswith('.json') or p in fatti or 'lang' in p: continue
            t=open(p).read()
            if 'olive' not in t: continue
            try: j=json.loads(t)
            except Exception: continue
            j2=espandi(j)
            if j2!=j: json.dump(j2,open(p,'w'),indent=2,ensure_ascii=False); toccati+=1
print('file condivisi aggiornati',toccati)
# lingue
L='assets/riccos/lang/'; it=json.load(open(L+'it_it.json')); en=json.load(open(L+'en_us.json'))
for k in list(it):
    if 'olive' in k and not SALTA.search(k) and k not in ('item.riccos.olive','block.riccos.olive'):
        for w in NUOVI:
            if w in SENZA_BARCA and 'boat' in k: continue
            k2=re.sub(r'(?<![a-z])olive(?=[_.]|$)',w,k)
            it[k2]=it[k].replace("d'ulivo",IT[w])
            if k in en: en[k2]=en[k].replace('Olive',EN[w])
json.dump(it,open(L+'it_it.json','w'),indent=2,ensure_ascii=False); json.dump(en,open(L+'en_us.json','w'),indent=2,ensure_ascii=False)
print('ok')
