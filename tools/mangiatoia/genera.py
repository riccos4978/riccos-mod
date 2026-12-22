"""Genera abbeveratoio (pietra, solo acqua) e mangiatoie di legno: modelli, stati, oggetti, ricette, loot, lingue."""
import json,os,sys,glob,math
sys.path.insert(0,os.path.dirname(__file__))
import modelli as M
from PIL import Image
R=os.path.join(os.path.dirname(__file__),'../../src/main/resources')
A=R+'/assets/riccos'; D=R+'/data/riccos'
def w(p,o):
    os.makedirs(os.path.dirname(p),exist_ok=True); json.dump(o,open(p,'w'),indent=1)
def pulisci(m):
    for e in m['elements']:
        for k in ('from','to'): e[k]=[round(v,3) for v in e[k]]
    return m
# ---------------- abbeveratoio ----------------
ABB={'lato':'minecraft:block/stone_bricks','bordo':'minecraft:block/smooth_stone','fondo':'minecraft:block/stone','particle':'minecraft:block/stone_bricks'}
def senza_ferro(m):
    m['elements']=[e for e in m['elements'] if not any(f['texture']=='#ferro' for f in e['faces'].values())]; return m
parti={'corpo':M.abb_corpo(),'inizio':senza_ferro(M.abb_capo(0)),'fine':senza_ferro(M.abb_capo(1))}
for n,m in parti.items():
    m['textures']=dict(ABB); w(f'{A}/models/block/fattoria/abbeveratoio_{n}.json',pulisci(m))
w(f'{A}/models/block/fattoria/abbeveratoio_acqua.json',M.abb_acqua())
w(f'{A}/models/item/abbeveratoio.json',{'parent':'minecraft:block/block','textures':dict(ABB),'elements':sum((m['elements'] for m in parti.values()),[])})
for f in glob.glob(f'{A}/models/block/fattoria/abbeveratoio_*_[1-4].json'): os.remove(f)
for f in ('abbeveratoio_lato','mangiatoia_semi','mangiatoia_ortaggi'):
    if os.path.exists(f'{A}/textures/block/{f}.png'): os.remove(f'{A}/textures/block/{f}.png')
mp=[]
for ax,y in (('x',0),('z',90)):
    mp.append({'when':{'axis':ax},'apply':{'model':'riccos:block/fattoria/abbeveratoio_corpo','y':y}})
    mp.append({'when':{'axis':ax,'collegato_inizio':'false'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_inizio','y':y}})
    mp.append({'when':{'axis':ax,'collegato_fine':'false'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_fine','y':y}})
    mp.append({'when':{'axis':ax,'contenuto':'acqua'},'apply':{'model':'riccos:block/fattoria/abbeveratoio_acqua','y':y}})
w(f'{A}/blockstates/abbeveratoio.json',{'multipart':mp})
ric=json.load(open(f'{D}/recipe/abbeveratoio.json')); ric['key']['S']='minecraft:stone_bricks'; w(f'{D}/recipe/abbeveratoio.json',ric)
# ---------------- contenuti della mangiatoia ----------------
CR=f'{A}/textures/block/crate/'
def da_cassa(f):
    c=Image.open(CR+f+'.png').convert('RGBA').crop((2,2,14,14)); out=Image.new('RGBA',(16,16))
    for ox in (0,12):
        for oy in (0,12): out.paste(c,(ox,oy))
    return out
os.makedirs(f'{A}/textures/block/mangiatoia',exist_ok=True)
CASSE={'semi':'wheat_seeds_bag_top','carote':'carrot_crate_top','patate':'potato_crate_top','barbabietole':'beetroot_crate_top','mele':'apple_crate_top'}
TEXC={'grano':'minecraft:block/hay_block_top'}
for k,f in CASSE.items():
    da_cassa(f).save(f'{A}/textures/block/mangiatoia/cibo_{k}.png'); TEXC[k]=f'riccos:block/mangiatoia/cibo_{k}'
CIBI=['grano','semi','carote','patate','barbabietole','mele']
for k in CIBI:
    for q in (1,2,3,4):
        m=M.man_cibo(k,q); m['textures']={'c':TEXC[k],'particle':TEXC[k]}; w(f'{A}/models/block/fattoria/mangiatoia_cibo_{k}_{q}.json',pulisci(m))
# ---------------- mangiatoie nei legni ----------------
LEGNI=["oak","spruce","birch","jungle","acacia","dark_oak","mangrove","cherry","pale_oak","bamboo","crimson","warped","poplar","willow","baobab","palm","olive"]
it=json.load(open(f'{A}/lang/it_it.json')); en=json.load(open(f'{A}/lang/en_us.json'))
axe=json.load(open(f'{R}/data/minecraft/tags/block/mineable/axe.json'))
for l in LEGNI:
    ns='riccos' if l in ('willow','baobab','palm','olive') else 'minecraft'
    palo={'crimson':'crimson_stem','warped':'warped_stem','bamboo':'bamboo_block'}.get(l,l+'_log')
    T={'assi':f'{ns}:block/{l}_planks','palo':f'{ns}:block/{palo}','particle':f'{ns}:block/{l}_planks'}
    pp={'corpo':M.man_corpo(l),'inizio':M.man_capo(l,0),'fine':M.man_capo(l,1)}
    for n,m in pp.items(): m['textures']=dict(T); w(f'{A}/models/block/fattoria/mangiatoia_{l}_{n}.json',pulisci(m))
    w(f'{A}/models/item/mangiatoia_{l}.json',{'parent':'minecraft:block/block','textures':dict(T),'elements':sum((m['elements'] for m in pp.values()),[])})
    w(f'{A}/items/mangiatoia_{l}.json',{'model':{'type':'minecraft:model','model':f'riccos:item/mangiatoia_{l}'}})
    mp=[]
    for ax,y in (('x',0),('z',90)):
        mp.append({'when':{'axis':ax},'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_corpo','y':y}})
        mp.append({'when':{'axis':ax,'collegato_inizio':'false'},'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_inizio','y':y}})
        mp.append({'when':{'axis':ax,'collegato_fine':'false'},'apply':{'model':f'riccos:block/fattoria/mangiatoia_{l}_fine','y':y}})
        for k in CIBI:
            for q in (1,2,3,4):
                mp.append({'when':{'axis':ax,'cibo':k,'livello':str(q)},'apply':{'model':f'riccos:block/fattoria/mangiatoia_cibo_{k}_{q}','y':y}})
    w(f'{A}/blockstates/mangiatoia_{l}.json',{'multipart':mp})
    w(f'{D}/loot_table/blocks/mangiatoia_{l}.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':f'riccos:mangiatoia_{l}'}],'condition':{'type':'minecraft:survives_explosion'}}]})
    plank=f'{ns}:{l}_planks'
    w(f'{D}/recipe/mangiatoia_{l}.json',{'type':'minecraft:crafting_shaped','category':'misc','group':'mangiatoia','pattern':['P P','PPP','S S'],'key':{'P':plank,'S':'minecraft:stick'},'result':{'id':f'riccos:mangiatoia_{l}','count':2}})
    w(f'{D}/advancement/recipes/misc/mangiatoia_{l}.json',{'parent':'minecraft:recipes/root','criteria':{'has_planks':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':plank}]}},'has_the_recipe':{'trigger':'minecraft:recipe_unlocked','conditions':{'recipes':f'riccos:mangiatoia_{l}'}}},'requirements':[['has_planks','has_the_recipe']],'rewards':{'recipes':[f'riccos:mangiatoia_{l}']}})
    _c=it[f'block.riccos.credenza_{l}']; legno_it=_c.split(' di ',1)[1] if ' di ' in _c else _c.split(' d\'',1)[1]; legno_en=en[f'block.riccos.credenza_{l}'].rsplit(' ',1)[0]
    it[f'block.riccos.mangiatoia_{l}']=(f'Mangiatoia di {legno_it}' if ' di ' in _c else f"Mangiatoia d'{legno_it}"); en[f'block.riccos.mangiatoia_{l}']=f'{legno_en} Feeder'
    if f'riccos:mangiatoia_{l}' not in axe['values']: axe['values'].append(f'riccos:mangiatoia_{l}')
it['container.riccos.mangiatoia']='Mangiatoia'; en['container.riccos.mangiatoia']='Feeder'
it['block.riccos.abbeveratoio']='Abbeveratoio'; en.setdefault('block.riccos.abbeveratoio','Water Trough')
for f,j in ((f'{A}/lang/it_it.json',it),(f'{A}/lang/en_us.json',en)): json.dump(j,open(f,"w"),indent=2,ensure_ascii=False)
w(f'{R}/data/minecraft/tags/block/mineable/axe.json',axe)
print('ok')
